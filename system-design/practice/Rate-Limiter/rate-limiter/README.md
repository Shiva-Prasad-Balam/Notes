### Designing an In-Memory Rate Limiter

### Functional Requirements

- Support multiple rate limiting algorithms — Token Bucket, Sliding Window Log, and Fixed Window Counter
- Allow per-client/key rate limiting — each client identified by a unique key gets independent limits
- Provide a simple allowRequest(key) API that returns whether a request is allowed or denied
- Support configurable limits — max requests and time window size are configurable per limiter instance
- Allow runtime algorithm swapping — change the rate limiting strategy without restarting or rebuilding
- Expose current usage stats — remaining tokens/quota for a given client key

### Non-Functional Requirements

- Thread-safety — concurrent requests for the same or different keys must not corrupt internal state
```
Thread-safety = the code still behaves correctly when several threads run it at the same instant. Two requests for the same key arriving together must not both see “one token left” and both be allowed.
```
- O(1) decision time — Token Bucket and Fixed Window must decide in constant time; Sliding Window in O(n) worst case bounded by window size
```
O(1) = constant time, independent of how much data is held; O(n) = cost grows in step with n, here the number of timestamps still inside the window.
```
- Memory efficiency — automatic cleanup of stale client entries to prevent unbounded memory growth
```
Stale entry = per-key state belonging to a client that has stopped calling. Without a cleanup pass the map keeps one entry for every key ever seen, which is a slow memory leak.
```

### UML diagram

![rate-limiter UML diagram](./src/main/resources/uml-diagram.png)

