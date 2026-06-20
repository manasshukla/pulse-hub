# Graph Report - pulse-hub  (2026-06-18)

## Corpus Check
- 18 files · ~5,777 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 115 nodes · 158 edges · 16 communities (13 shown, 3 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 3 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c6536cca`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- [[_COMMUNITY_Community 0|Community 0]]
- [[_COMMUNITY_Community 1|Community 1]]
- [[_COMMUNITY_Community 2|Community 2]]
- [[_COMMUNITY_Community 3|Community 3]]
- [[_COMMUNITY_Community 4|Community 4]]
- [[_COMMUNITY_Community 5|Community 5]]
- [[_COMMUNITY_Community 6|Community 6]]
- [[_COMMUNITY_Community 7|Community 7]]
- [[_COMMUNITY_Community 8|Community 8]]
- [[_COMMUNITY_Community 9|Community 9]]
- [[_COMMUNITY_Community 10|Community 10]]
- [[_COMMUNITY_Community 11|Community 11]]
- [[_COMMUNITY_Community 12|Community 12]]

## God Nodes (most connected - your core abstractions)
1. `AlertService` - 8 edges
2. `StompWebSocketConfig` - 5 edges
3. `Message` - 5 edges
4. `EchoWebSocketHandler` - 5 edges
5. `AlertRestController` - 4 edges
6. `RawWebSocketConfig` - 4 edges
7. `RedisConfig` - 4 edges
8. `Bean` - 4 edges
9. `AlertStompController` - 4 edges
10. `WebSocketSession` - 4 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Import Cycles
- None detected.

## Communities (16 total, 3 thin omitted)

### Community 0 - "Community 0"
Cohesion: 0.14
Nodes (10): Message, MessageListener, PostConstruct, Scheduled, AlertService, RedisMessageSubscriber, AlertEvent, Collection (+2 more)

### Community 1 - "Community 1"
Cohesion: 0.28
Nodes (9): RedisConfig, MessageListenerAdapter, Object, RedisConnectionFactory, RedisMessageListenerContainer, RedisMessageSubscriber, RedisTemplate, Bean (+1 more)

### Community 2 - "Community 2"
Cohesion: 0.29
Nodes (7): AlertRestController, GetMapping, PostMapping, ResponseEntity, AlertEvent, AlertService, Collection

### Community 3 - "Community 3"
Cohesion: 0.38
Nodes (6): CloseStatus, Override, TextMessage, TextWebSocketHandler, EchoWebSocketHandler, WebSocketSession

### Community 4 - "Community 4"
Cohesion: 0.31
Nodes (6): StompWebSocketConfig, MessageBrokerRegistry, Override, StompEndpointRegistry, WebSocketMessageBrokerConfigurer, WebSocketTransportRegistration

### Community 5 - "Community 5"
Cohesion: 0.38
Nodes (6): Map, MessageMapping, SimpMessageHeaderAccessor, AlertService, String, AlertStompController

### Community 6 - "Community 6"
Cohesion: 0.36
Nodes (6): RawWebSocketConfig, Bean, Override, WebSocketConfigurer, WebSocketHandler, WebSocketHandlerRegistry

### Community 7 - "Community 7"
Cohesion: 0.29
Nodes (6): Architecture Diagram, Core Concepts Covered, Learning Path & Milestones, PulseHub: Real-Time SRE Alert Dashboard, Running the Application, Sprint 1: The Live Alert Board

### Community 8 - "Community 8"
Cohesion: 0.47
Nodes (3): BeforeEach, Test, AlertWebSocketIntegrationTest

### Community 9 - "Community 9"
Cohesion: 0.50
Nodes (3): MetricsConsumer, KafkaListener, String

## Knowledge Gaps
- **17 isolated node(s):** `String`, `GetMapping`, `PostMapping`, `Override`, `String` (+12 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Message` connect `Community 0` to `Community 8`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Why does `RedisTemplate` connect `Community 1` to `Community 0`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `Message` (e.g. with `.seedInitialAlerts()` and `.simulateSystemAlert()`) actually correct?**
  _`Message` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `String`, `GetMapping`, `PostMapping` to the rest of the system?**
  _17 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Community 0` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._