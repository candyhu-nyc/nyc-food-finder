package com.communityfoodfinder.service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.time.Clock;

@Service
public class RateLimitService {
    private static final int MAX_GLOBAL_REQUESTS = 30;
    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_SIZE_MS = 60_000L;
    private static final int MAX_TRACKED_IPS = 10_000;
    private static final int MAX_DAILY_REQUESTS = 300;
    private static final long DAILY_WINDOW_SIZE_MS = 86_400_000L;
    private final Clock clock;

    private static class RequestRecord {
        private int count;
        private long windowStart;

        private RequestRecord(int count, long windowStart) {
            this.count = count;
            this.windowStart = windowStart;
        }

    }

    private final ConcurrentHashMap<String, RequestRecord> requestRecords = new ConcurrentHashMap<>();
    private int globalRequestCount = 0;
    private long globalWindowStart;
    private int dailyRequestCount = 0;
    private long dailyWindowStart;

    public RateLimitService() {
        this(Clock.systemUTC());
    }

    public RateLimitService(Clock clock) {
        this.clock = clock;
        this.globalWindowStart = clock.millis();
        this.dailyWindowStart = clock.millis();
    }

    public synchronized boolean isAllowed(String ipAddress) {
        long currentTime = clock.millis();
        if (currentTime - dailyWindowStart >= DAILY_WINDOW_SIZE_MS) {
            dailyRequestCount = 0;
            dailyWindowStart = currentTime;
        }

        if (dailyRequestCount >= MAX_DAILY_REQUESTS) {
            return false;
        }

        if (currentTime - globalWindowStart >= WINDOW_SIZE_MS) {
            globalRequestCount = 0;
            globalWindowStart = currentTime;
            }

        if (globalRequestCount >= MAX_GLOBAL_REQUESTS) {
            return false;
        }

        AtomicBoolean allowed = new AtomicBoolean(false);
        requestRecords.compute(ipAddress, (key, record) -> {
            long now = clock.millis();
            if (record == null) {

                if (requestRecords.size() >= MAX_TRACKED_IPS) {
                    return null;
                }

                allowed.set(true);
                return new RequestRecord(1, now);
            }

            if (now - record.windowStart >= WINDOW_SIZE_MS) {
                allowed.set(true);
                return new RequestRecord(1, now);
            }

            if (record.count >= MAX_REQUESTS) {
                return record;
            }

            record.count++;
            allowed.set(true);
            return record;

        });

            if (allowed.get()) {
                globalRequestCount++;
                dailyRequestCount++;
        }
            return allowed.get();
    }


    @Scheduled(fixedRate = 60_000)
    public synchronized void cleanupExpiredRecords() {
        for (String ipAddress : requestRecords.keySet()) {
            requestRecords.computeIfPresent(ipAddress, (key, record) -> {
                long now = clock.millis();

                if (now - record.windowStart >= WINDOW_SIZE_MS) {
                    return null;
                }
                return record;

            });
        }

    }

}