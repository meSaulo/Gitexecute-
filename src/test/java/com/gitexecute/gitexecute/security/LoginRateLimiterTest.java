package com.gitexecute.gitexecute.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimiterTest {

    // relógio que o teste controla
    static class FakeClock extends Clock {
        Instant now = Instant.parse("2026-01-01T10:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return this; }
        public Instant instant() { return now; }
    }

    private final FakeClock clock = new FakeClock();
    private final LoginRateLimiter limiter = new LoginRateLimiter(clock);

    private void fail(String key, int times) {
        for (int i = 0; i < times; i++) {
            limiter.check(key);
            limiter.failure(key);
        }
    }

    @Test
    void ate4ErrosAindaPodeTentar() {
        fail("ana|1.1.1.1", 4);
        limiter.check("ana|1.1.1.1");
    }

    @Test
    void naQuintaFalhaAProximaTentativaEhBloqueada() {
        fail("ana|1.1.1.1", 5);
        assertThrows(TooManyAttemptsException.class, () -> limiter.check("ana|1.1.1.1"));
    }

    @Test
    void outroEmailOuIpNaoEhAfetado() {
        fail("ana|1.1.1.1", 5);
        limiter.check("bia|1.1.1.1");
        limiter.check("ana|2.2.2.2");
    }

    @Test
    void depoisDe15MinutosOBloqueioAcaba() {
        fail("ana|1.1.1.1", 5);
        clock.now = clock.now.plus(Duration.ofMinutes(16));
        limiter.check("ana|1.1.1.1");
    }

    @Test
    void loginCorretoZeraOContador() {
        fail("caio|x", 4);
        limiter.success("caio|x");
        fail("caio|x", 4);
        limiter.check("caio|x");
    }
}
