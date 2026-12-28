package com.rashmi.FinanceGo.crypto;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryDataKeyStoreTest {
    private final InMemoryDataKeyStore store = new InMemoryDataKeyStore();

    @Test
    void get_returnsTheKey_afterPut() {
        byte[] key = new byte[]{1, 2, 3};
        store.put("s1", key, Instant.now().plusSeconds(60));
        assertArrayEquals(key, store.get("s1").orElseThrow());
    }
    @Test
    void get_returnsEmpty_whenExpired() {
        store.put("s1", new byte[]{1}, Instant.now().minusSeconds(1));
        assertTrue(store.get("s1").isEmpty());
    }
    @Test
    void get_returnsEmpty_forUnknownSession()
    {
        assertTrue(store.get("nope").isEmpty());
    }
    @Test
    void remove_deletesTheKey()
    {
        byte[] key = new byte[]{1, 2, 3};
        store.put("s1", key, Instant.now().plusSeconds(60));
        store.remove("s1");
        assertTrue(store.get("s1").isEmpty());
    }
    @Test
    void get_returnsACopy() {
        byte[] key = new byte[]{1, 2, 3};
        store.put("s1", key, Instant.now().plusSeconds(60));
        byte[] copy = store.get("s1").orElseThrow();
        copy[0] = 99;
        assertArrayEquals(new byte[]{1, 2, 3}, store.get("s1").orElseThrow());
    }
}
