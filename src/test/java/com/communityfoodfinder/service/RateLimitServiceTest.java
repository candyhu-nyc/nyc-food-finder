package com.communityfoodfinder.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.time.Clock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RateLimitServiceTest {

    @Test
    void shouldAllowFirstRequest() {
        RateLimitService rateLimitService = new RateLimitService();
        boolean allowed = rateLimitService.isAllowed("192.0.2.1");
        assertTrue(allowed);
    }

    @Test
    void shouldRejectSixthRequestFromSameIp() {
        RateLimitService rateLimitService = new RateLimitService();

        String ipAddress = "192.0.2.1";

        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimitService.isAllowed(ipAddress));
        }

        assertFalse(rateLimitService.isAllowed(ipAddress));
    }

    @Test
    void shouldTrackDifferentIpsIndependently() {
        RateLimitService rateLimitService = new RateLimitService();

        String ip1 = "192.0.2.1";
        String ip2 = "192.0.2.2";

        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimitService.isAllowed(ip1));
        }

        assertFalse(rateLimitService.isAllowed(ip1));
        assertTrue(rateLimitService.isAllowed(ip2));
    }

    @Test
    void shouldResetAfterTimeWindowExpires() {
        Clock clock = mock(Clock.class);

        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);
        String ipAddress = "192.0.2.1";

            for (int i = 0; i < 5; i++) {
                assertTrue(rateLimitService.isAllowed(ipAddress));
            }

            assertFalse(rateLimitService.isAllowed(ipAddress));

            when(clock.millis()).thenReturn(59_999L);
            assertFalse(rateLimitService.isAllowed(ipAddress));

            when(clock.millis()).thenReturn(60_000L);
            assertTrue(rateLimitService.isAllowed(ipAddress));
        }

    @Test
    void shouldRejectRequestWhenGlobalLimitReached() {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);

        for (int i = 1; i <= 30; i++) {
            assertTrue(
                    rateLimitService.isAllowed("192.0.2." + i)
            );
        }

        assertFalse(
                rateLimitService.isAllowed("192.0.2.31")
        );
    }

    @Test
    void shouldRejectRequestWhenDailyLimitReached() {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);

        for (int minute = 0; minute < 10; minute++) {

            when(clock.millis()).thenReturn(minute * 60_000L);

            for (int i = 1; i <= 30; i++) {
                assertTrue(
                        rateLimitService.isAllowed("192.0.2." + i)
                );
            }
        }

        when(clock.millis()).thenReturn(600_000L);

        assertFalse(
                rateLimitService.isAllowed("192.0.2.31")
        );
    }
    @Test
    void shouldResetAfterDailyWindowExpires() {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);

        for (int minute = 0; minute < 10; minute++) {
            when(clock.millis()).thenReturn(minute * 60_000L);

            for (int i = 1; i <= 30; i++) {
                assertTrue(
                        rateLimitService.isAllowed("192.0.2." + i)
                );
            }
        }

        when(clock.millis()).thenReturn(86_399_999L);
        assertFalse(rateLimitService.isAllowed("192.0.2.31"));

        when(clock.millis()).thenReturn(86_400_000L);
        assertTrue(rateLimitService.isAllowed("192.0.2.31"));
    }

    @Test
    void shouldRejectNewIpWhenCapacityReached() {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);

        for (int i = 0; i < 10_000; i++) {
            when(clock.millis()).thenReturn(i * 86_400_000L);

            assertTrue(
                    rateLimitService.isAllowed("test-ip-" + i)
            );
        }

            when(clock.millis()).thenReturn(10_000 * 86_400_000L);
            assertFalse(
                    rateLimitService.isAllowed("new-ip")
        );

            assertTrue(
                    rateLimitService.isAllowed("test-ip-0")
        );
    }

    @Test
    void shouldRemoveExpiredRecords() {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);

        for (int i = 0; i < 10_000; i++) {
            when(clock.millis()).thenReturn(i * 86_400_000L);

            assertTrue(
                    rateLimitService.isAllowed("test-ip-" + i)
            );
        }

        when(clock.millis()).thenReturn(10_000 * 86_400_000L);

        assertFalse(rateLimitService.isAllowed("new-ip"));

        rateLimitService.cleanupExpiredRecords();

        assertTrue(rateLimitService.isAllowed("new-ip"));
    }

    @Test
    void shouldEnforceLimitUnderConcurrentRequests() throws Exception {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenReturn(0L);

        RateLimitService rateLimitService =
                new RateLimitService(clock);

        ExecutorService executor =
                Executors.newFixedThreadPool(20);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < 20; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    return rateLimitService.isAllowed("192.0.2.1");
                }));
            }

            start.countDown();

            int allowedCount = 0;

            for (Future<Boolean> result : results) {
                if (result.get(5, TimeUnit.SECONDS)) {
                    allowedCount++;
                }
            }

            assertEquals(5, allowedCount);

        } finally {
            executor.shutdownNow();
        }
    }
}

