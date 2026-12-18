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

- Key classes:
  - RateLimiterConfig - the knobs (max requests, window size), fixed at construction so every strategy can read them without locking.
  - RateLimitStrategy - the two-method contract every algorithm implements. The decision logic and the per-client state live behind it, which is why swapping strategies swaps both.
  - TokenBucketStrategy / SlidingWindowLogStrategy / FixedWindowCounterStrategy - the three algorithms. Each owns its own ConcurrentHashMap of per-client state in the shape that algorithm needs: a bucket, a deque of timestamps, or a counter.
  - RateLimiter - the single door clients knock on. It owns the active strategy reference and the lock that stops a strategy swap landing mid-request.
  - RateLimiterFactory - the one place that maps an algorithm name to a concrete strategy, so calling code never names a strategy class.

