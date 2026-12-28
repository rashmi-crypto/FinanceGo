package com.rashmi.FinanceGo.crypto;

import java.time.Instant;
import java.util.Optional;

public interface DataKeyStore {
    void put(String sessionId, byte[] dataKey, Instant expiresAt);
    Optional<byte[]> get(String sessionId);
    void remove(String sessionId);
}