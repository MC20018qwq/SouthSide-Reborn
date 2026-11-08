package dev.southside.server;

import java.util.concurrent.ConcurrentHashMap;
import java.time.Clock;
import static dev.southside.server.Problem.require;

/** Bounded per-process rate limiter by IP, account and operation. */
public final class Limits {
    private record Bucket(long window,int used) {}
    private final ConcurrentHashMap<String,Bucket> buckets=new ConcurrentHashMap<>();
    private final Clock clock;
    public Limits(Clock clock){this.clock=clock;}
    public void take(String key,int max) {
        long now=clock.millis(),window=now/60_000;
        if(buckets.size()>20_000)buckets.entrySet().removeIf(e->e.getValue().window()<window);
        require(buckets.size()<25_000 || buckets.containsKey(key),429,"BUSY");
        Bucket b=buckets.compute(key,(k,old)->old==null||old.window()!=window?new Bucket(window,1):new Bucket(window,old.used()+1));
        require(b.used()<=max,429,"RATE_LIMIT");
    }
}
