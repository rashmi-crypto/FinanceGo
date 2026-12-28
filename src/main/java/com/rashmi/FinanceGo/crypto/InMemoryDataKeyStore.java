package com.rashmi.FinanceGo.crypto;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryDataKeyStore implements DataKeyStore {

    private record Entry(byte[] key, Instant expiresAt) {
    }

    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();

    @Override
    public void put(String sessionId, byte[] dataKey, Instant expiresAt) {
        Instant now = Instant.now();
        entries.values().removeIf(e -> !now.isBefore(e.expiresAt()));
        entries.put(sessionId, new Entry(dataKey.clone(), expiresAt));
    }

    @Override
    public Optional<byte[]> get(String sessionId) {
        Entry entry = entries.get(sessionId);
        if (entry == null) {
            return Optional.empty();
        }
        if (!Instant.now().isBefore(entry.expiresAt())) {
            remove(sessionId);
            return Optional.empty();
        }
        return Optional.of(entry.key().clone());
    }

    @Override
    public void remove(String sessionId) {
        Entry removed = entries.remove(sessionId);
        if (removed != null) {
            Arrays.fill(removed.key(), (byte) 0);
        }
    }
}