package com.rashmi.FinanceGo.crypto;

import java.security.SecureRandom;
import java.util.Base64;

public class KeyChain {

    private static final int KEY_BYTES = 32;

    private final FieldCrypto crypto;
    private final PasswordKeyDeriver deriver;
    private final int memoryKb;
    private final int iterations;
    private final int parallelism;
    private final SecureRandom random = new SecureRandom();

    public KeyChain(FieldCrypto crypto, PasswordKeyDeriver deriver,
                    int memoryKb, int iterations, int parallelism) {
        this.crypto = crypto;
        this.deriver = deriver;
        this.memoryKb = memoryKb;
        this.iterations = iterations;
        this.parallelism = parallelism;
    }

    public KeyChainSetup create(String password) {
        byte[] dataKey = randomKey();
        byte[] recoveryKey = randomKey();
        byte[] salt = deriver.newSalt();
        byte[] passwordKey = deriver.deriveKey(password, salt, memoryKb, iterations, parallelism);
        byte[] wrappedKeyPassword = crypto.encrypt(passwordKey, dataKey);
        byte[] wrappedKeyRecovery = crypto.encrypt(recoveryKey, dataKey);
        return new KeyChainSetup(dataKey, recoveryKey, salt, memoryKb, iterations,
                parallelism, wrappedKeyPassword, wrappedKeyRecovery);
    }
    public byte[] unlockWithPassword(String password, byte[] salt, int kdfMemoryKb,
                                     int kdfIterations, int kdfParallelism,
                                     byte[] wrappedKeyPassword) {
        byte[] passwordKey = deriver.deriveKey(password, salt, kdfMemoryKb, kdfIterations, kdfParallelism);
        return crypto.decrypt(passwordKey, wrappedKeyPassword);
    }

    public byte[] unlockWithRecoveryKey(byte[] recoveryKey, byte[] wrappedKeyRecovery) {
        return crypto.decrypt(recoveryKey, wrappedKeyRecovery);
    }

    public String encodeRecoveryKey(byte[] recoveryKey) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(recoveryKey);
    }

    public byte[] decodeRecoveryKey(String text) {
        try {
            return Base64.getUrlDecoder().decode(text.trim());
        } catch (IllegalArgumentException e) {
            throw new CryptoException("Invalid recovery key", e);
        }
    }

    private byte[] randomKey() {
        byte[] key = new byte[KEY_BYTES];
        random.nextBytes(key);
        return key;
    }
}