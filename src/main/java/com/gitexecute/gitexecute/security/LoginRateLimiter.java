package com.gitexecute.gitexecute.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class LoginRateLimiter {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private record Entry(int failures, Instant first) {}

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginRateLimiter() {
        this(Clock.systemUTC());
    }

    LoginRateLimiter(Clock clock) { // para testes
        this.clock = clock;
    }

    // chame ANTES de conferir a senha
    public void check(String key) {
        Entry entry = entries.get(key);
        if (entry == null) return;
        if (expired(entry)) {
            entries.remove(key);
        } else if (entry.failures() >= MAX_FAILURES) {
            throw new TooManyAttemptsException();
        }
    }

    // chame quando a senha estiver errada
    public void failure(String key) {
        Instant now = clock.instant();
        entries.merge(key, new Entry(1, now),
                (old, fresh) -> expired(old) ? fresh : new Entry(old.failures() + 1, old.first()));
    }

    // chame quando o login der certo
    public void success(String key) {
        entries.remove(key);
    }

    private boolean expired(Entry entry) {
        return clock.instant().isAfter(entry.first().plus(WINDOW));
    }
}
