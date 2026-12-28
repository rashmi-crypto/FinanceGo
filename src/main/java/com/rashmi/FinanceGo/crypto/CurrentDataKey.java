package com.rashmi.FinanceGo.crypto;

import java.util.Arrays;

public final class CurrentDataKey {
    private static final ThreadLocal<byte[]> HOLDER = new ThreadLocal<>();
    private CurrentDataKey() {
    }
    public static void set(byte[] key) {
        HOLDER.set(key);
    }

    public static byte[] require() {
        byte[] key = HOLDER.get();
        if (key == null) {
            throw new CryptoException("No data key available for this request", null);
        }
        return key;
    }

    public static void clear() {
        byte[] key = HOLDER.get();
        if (key != null) {
            Arrays.fill(key, (byte) 0);
        }
        HOLDER.remove();
    }
}