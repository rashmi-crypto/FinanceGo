package com.rashmi.FinanceGo.crypto;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class FieldCryptoTest {
    private final FieldCrypto crypto = new FieldCrypto();
    private final byte[] key = new byte[32];   // all zeros, fine for a test
    @Test
    void decrypt_returnsOriginal_afterEncrypt() {
        byte[] plaintext = "amount: 250.00".getBytes(StandardCharsets.UTF_8);
        byte[] stored = crypto.encrypt(key, plaintext);
        byte[] result = crypto.decrypt(key, stored);
        assertArrayEquals(plaintext, result);
    }
    @Test
    void encrypt_producesDifferentOutput_forSameInput() {
        byte[] plaintext = "same".getBytes(StandardCharsets.UTF_8);
        assertFalse(Arrays.equals(crypto.encrypt(key, plaintext), crypto.encrypt(key, plaintext)));
    }

    @Test
    void decrypt_throws_whenKeyIsWrong() {
        byte[] stored = crypto.encrypt(key, "secret".getBytes(StandardCharsets.UTF_8));
        byte[] otherKey = new byte[32];
        otherKey[0] = 1;
        assertThrows(CryptoException.class, () -> crypto.decrypt(otherKey, stored));
    }

    @Test
    void decrypt_throws_whenDataIsTampered() {
        byte[] stored = crypto.encrypt(key, "secret".getBytes(StandardCharsets.UTF_8));
        stored[stored.length - 1] ^= 1;   // flip one bit
        assertThrows(CryptoException.class, () -> crypto.decrypt(key, stored));
    }

    @Test
    void encrypt_throws_whenKeyIsWrongLength() {
        assertThrows(IllegalArgumentException.class,
                () -> crypto.encrypt(new byte[16], new byte[]{1}));
    }
}