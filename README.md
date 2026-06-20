# The System Design WebSocket Playbook

> 🚀 **Looking for the hands-on project implementation and sprint details?** Check out the [PulseHub Project & Sprint Guide](SPRINT_README.md) to see how this architecture was built step-by-step!

---

This is a highly visual, low-word-count, and diagram-heavy playbook designed for rapid revision before system design interviews. It explains WebSockets from Context-0 (basic concept) to Context-1 (distributed multi-server architecture) with clear packet lifecycles.

---

## 1. Context-0: What is a WebSocket? (The 60-Second Refresher)

### The Analogy
*   **HTTP (Stateless Mail)**: You send a letter (Request), the server sends a reply (Response), and the connection is torn down. To get new data, you must send another letter.
*   **WebSocket (Open Phone Line)**: You call the server once (Handshake). Both of you keep the phone line open. Either of you can speak (send data) at any millisecond without redialing.

### Stateless HTTP vs. Stateful WebSocket

```mermaid
sequenceDiagram
    autonumber
    Note over Client, Server: Stateless HTTP (Request-Response)
    Client->>Server: GET /api/alerts (Request)
    Server-->>Client: 200 OK [JSON Data] (Response)
    Note over Client, Server: Connection closes immediately. No state.

    Note over Client, Server: Stateful WebSocket (Persistent Connection)
    Client->>Server: GET /ws (HTTP Upgrade Handshake)
    Server-->>Client: 101 Switching Protocols
    Note over Client, Server: TCP Socket is pinned open!
    Server-->>Client: Push Live Alert (No HTTP headers, <5ms)
    Client->>Server: Send Claim Action (No HTTP headers, <5ms)
    Server-->>Client: Push Live Metric (No HTTP headers, <5ms)
```

---

## 2. The Real-Time Decision Tree

Use this tree on the whiteboard to defend your choice of real-time protocol:

```mermaid
graph TD
    Start([Real-Time Requirement?]) --> Bidirectional{Data Flow Direction?}
    
    Bidirectional -->|Bidirectional<br/>Client-to-Server & Server-to-Client| WS[WebSockets]
    Bidirectional -->|Unidirectional<br/>Server-to-Client Only| Latency{Is 2-3s Latency OK?}
    
    Latency -->|Yes - High Scale| CDN[CDN-Cached Short Polling]
    Latency -->|No - Sub-Second| SSE[Server-Sent Events]

    style WS fill:#e1f5fe,stroke:#0288d1,stroke-width:2px;
    style SSE fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px;
    style CDN fill:#fff8e1,stroke:#f57f17,stroke-width:2px;
```

---

## 3. Context-1: Multi-Server Whiteboard Architecture

This is the standard whiteboard architecture for scaling stateful connections to millions of users, showing the clean, layered top-to-bottom flow of events and the distributed synchronization loop.

```mermaid
flowchart TD
    subgraph Clients [1. Client Tier - Ephemeral TCP Sockets]
        Alice["SRE Alice (Browser A)"]
        Bob["SRE Bob (Browser B)"]
    end

    subgraph LB [2. Load Balancing Tier]
        Nginx["Nginx / AWS NLB<br/>(Consistent Hashing)"]
    end

    subgraph AppTier [3. Application Tier - Stateless Nodes]
        S1["PulseHub Server 1"]
        S2["PulseHub Server 2"]
    end

    subgraph Backplane [4. Distributed Backplane]
        RedisDB[("Redis Hash Database<br/>(Source of Truth)")]
        RedisPubSub["Redis Pub/Sub<br/>(Channel: pubsub:alerts)"]
    end

    %% Explicit vertical layout constraints to guarantee top-to-bottom stacking
    Alice ~~~ Nginx ~~~ S1 ~~~ RedisDB
    Bob ~~~ Nginx ~~~ S2 ~~~ RedisPubSub

    %% 1. Connection Phase (Ingress - Downward Flow)
    Alice ==>|1. wss:// Handshake| Nginx
    Bob ==>|1. wss:// Handshake| Nginx
    Nginx ==>|2. Pins TCP Tunnel| S1
    Nginx ==>|2. Pins TCP Tunnel| S2

    %% 2. Write Phase (Alice claims on Server 1 - Downward Flow)
    S1 ==>|3a. Write State| RedisDB
    S1 ==>|3b. Publish Claim| RedisPubSub

    %% 3. Broadcast Phase (Redis syncs both servers - Upward Flow)
    RedisPubSub ==>|4. Broadcast Sync| S1
    RedisPubSub ==>|4. Broadcast Sync| S2

    %% 4. Last-Mile Push (Upward Flow back to browsers)
    S1 ==>|5. WebSocket Push| Alice
    S2 ==>|5. WebSocket Push| Bob

    style Alice fill:#f5f5f7,stroke:#1d1d1f,stroke-width:2px;
    style Bob fill:#f5f5f7,stroke:#1d1d1f,stroke-width:2px;
    style Nginx fill:#f3e5f5,stroke:#7b1fa2,stroke-width:2px;
    style S1 fill:#e1f5fe,stroke:#0288d1,stroke-width:2px;
    style S2 fill:#e1f5fe,stroke:#0288d1,stroke-width:2px;
    style RedisDB fill:#ffebee,stroke:#c62828,stroke-width:2px;
    style RedisPubSub fill:#ffebee,stroke:#c62828,stroke-width:2px;
```

---

## 4. The Step-by-Step Packet Lifecycle (The Sequence of Events)

This is the exact sequence of events when **SRE Alice (on Server 1)** claims an alert, and how **SRE Bob (on Server 2)** is synchronized in real-time:

1.  **The Action**: Alice clicks "Claim" on her browser. Her browser sends a STOMP frame to `/app/alert.claim` over her open WebSocket connection to **Server 1**.
2.  **The DB Write**: Server 1 receives the claim. It queries the shared **Redis Hash Database** to verify the alert is `OPEN`, updates the status to `CLAIMED` in the database, and saves it.
3.  **The Redis Publish**: Server 1 publishes the updated `AlertEvent` JSON payload to the Redis Pub/Sub channel `pubsub:alerts`.
4.  **The Redis Fan-Out**: Redis receives the message and duplicates it, pushing it to **all subscribed servers** (Server 1 and Server 2) over their open subscription sockets.
5.  **The Last-Mile Broadcast**: 
    *   **Server 1** receives the message from Redis, looks up its local session registry, finds Alice's socket, and writes the bytes. **Alice's screen updates.**
    *   **Server 2** receives the message from Redis, looks up its local session registry, finds Bob's socket, and writes the bytes. **Bob's screen updates.**

---

## 5. The Three Golden Failure Modes & Whiteboard Defenses

### Failure Mode 1: The Reconnection Storm (Thundering Herd)
*   **The Scenario**: A server node crashes. 50,000 clients instantly disconnect and try to reconnect at the exact same millisecond, DDOS'ing the remaining healthy servers.
*   **The Whiteboard Defense**: Implement **Exponential Backoff with Jitter** on the client side.
    $$\text{Delay} = \min(2^{\text{attempt}} \times \text{Base}, \text{Max}) \pm \text{Random Jitter}$$

### Failure Mode 2: The Slow Consumer (JVM Out of Memory)
*   **The Scenario**: A client's network link is slow or their browser tab freezes. The server keeps trying to send high-frequency metrics. The OS socket blocks, forcing the server to queue messages in the JVM Heap until the JVM crashes with an OutOfMemoryError (OOM).
*   **The Whiteboard Defense**: Enforce **Server-Side Transport Limits** (Backpressure). If a client's outbound buffer exceeds a threshold (e.g., 512KB) or takes too long to send (e.g., 10s), the server forcefully terminates their connection to protect JVM memory.

### Failure Mode 3: The Split-Brain / Lost Update
*   **The Scenario**: Server 1 and Server 2 maintain local in-memory maps of state. Server 1 updates an alert, but the Redis Pub/Sub sync message is lost because Redis crashed. Server 1 and Server 2 now show different, inconsistent counts.
*   **The Whiteboard Defense**: Use the **Hybrid DB + Signaling Pattern**. Store the source of truth in a shared database (like a Redis Hash or PostgreSQL). Use Pub/Sub *only* to signal that a change occurred. If a sync message is lost, the client's next page refresh queries the persistent DB and self-heals.
