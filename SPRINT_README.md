# Sprint 5: The Chaos Test (Failure Modes and Hardening)

## Objective
Test our horizontally-scaled system under failure conditions, hardening the client and server to survive server crashes and Redis network partitions cleanly.

---

## 1. Architecture Flow

### Scenario A: Server Crash & Failover
```mermaid
sequenceDiagram
    autonumber
    actor Browser as Browser Client
    participant S1 as Server 1 (8081)
    participant S2 as Server 2 (8082)

    Browser->>S1: Active WebSocket Connection
    Note over S1: S1 Crashes! (Kill -9)
    S1-->xBrowser: TCP FIN/RST received
    Note over Browser: UI turns Red (Disconnected)
    Note over Browser: Triggers Exponential Backoff with Jitter
    Browser->>S2: Reconnects to Server 2 (8082)
    Browser->>S2: HTTP GET /api/alerts (Synchronizes State)
    Note over Browser: UI turns Green (Connected)
```

### Scenario B: Redis Network Partition & Self-Healing
```mermaid
sequenceDiagram
    autonumber
    actor Alice as Alice (Browser A)
    actor Bob as Bob (Browser B)
    participant S1 as Server 1 (8081)
    participant S2 as Server 2 (8082)
    participant Redis as Redis DB (6379)

    Note over Alice, Redis: 1. Normal State (Read/Write Source of Truth)
    Alice->>S1: Claim Alert
    S1->>Redis: Write state to 'database:alerts'
    Redis-->>S1: Success ACK
    S1-->>Alice: Alert Claimed

    Note over Redis: 2. Redis Crashes! (Network Partition)
    Alice->>S1: Resolve Alert
    S1->xRedis: Attempt state write (Fails)
    Note over S1: Throws RedisConnectionFailureException
    S1-->>Alice: Error: Action Rejected (Consistency Guaranteed)

    Note over Redis: 3. Redis Restored & Self-Heals
    Bob->>S2: Refresh Page / Fetch Alerts
    S2->>Redis: Fetch 'database:alerts' Hash
    Redis-->>S2: Return persisted state
    S2-->>Bob: Render fresh alerts (Bob's UI self-heals)
```

---

## 2. Key Changes Made
* **Exponential Backoff with Jitter**: Implemented client-side reconnection algorithms in `dashboard.html` to prevent Reconnection Storms (Thundering Herd).
* **Server-Side Backpressure Limits**: Configured `WebSocketTransportRegistration` in `StompWebSocketConfig.java` to terminate slow consumers and protect JVM memory.
* **Hybrid DB + Signaling Pattern**: Refactored `AlertService.java` to store active alerts in a shared, persistent Redis Hash (`database:alerts`) instead of local memory, resolving state divergence and enabling self-healing.
