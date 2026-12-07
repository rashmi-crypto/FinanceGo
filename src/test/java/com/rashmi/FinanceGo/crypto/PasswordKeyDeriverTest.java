package com.rashmi.FinanceGo.crypto;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class PasswordKeyDeriverTest {

    private final PasswordKeyDeriver deriver = new PasswordKeyDeriver();
    @Test
    void deriveKey_returnsSameKey_forSameInputs() {
        byte[] salt = deriver.newSalt();
        byte[] a = deriver.deriveKey("secret1234", salt, 1024, 1, 1);
        byte[] b = deriver.deriveKey("secret1234", salt, 1024, 1, 1);
        assertArrayEquals(a, b);
    }

    @Test
    void deriveKey_returns32Bytes() {
        byte[] key = deriver.deriveKey("secret1234", deriver.newSalt(), 1024, 1, 1);
        assertEquals(32, key.length);
    }

    @Test
    void deriveKey_differs_forDifferentPassword() {
        byte[] salt = deriver.newSalt();
        byte[] a = deriver.deriveKey("secret1234", salt, 1024, 1, 1);
        byte[] b = deriver.deriveKey("secret1235", salt, 1024, 1, 1);
        assertFalse(Arrays.equals(a, b));
    }

    @Test
    void deriveKey_differs_forDifferentSalt() {
        byte[] a = deriver.deriveKey("secret1234", deriver.newSalt(), 1024, 1, 1);
        byte[] b = deriver.deriveKey("secret1234", deriver.newSalt(), 1024, 1, 1);
        assertFalse(Arrays.equals(a, b));
    }

    @Test
    void deriveKey_throws_whenPasswordEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> deriver.deriveKey("", deriver.newSalt(), 1024, 1, 1));
    }
    @Test
    void derivedKey_canLockAndUnlockData() {
        FieldCrypto crypto = new FieldCrypto();
        byte[] salt = deriver.newSalt();
        byte[] key = deriver.deriveKey("secret1234", salt, 1024, 1, 1);
        byte[] stored = crypto.encrypt(key, "data key goes here".getBytes(StandardCharsets.UTF_8));
        byte[] sameKeyLater = deriver.deriveKey("secret1234", salt, 1024, 1, 1);
        assertArrayEquals("data key goes here".getBytes(StandardCharsets.UTF_8),
                crypto.decrypt(sameKeyLater, stored));
    }
}