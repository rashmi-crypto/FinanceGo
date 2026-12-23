package com.rashmi.FinanceGo.crypto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class KeyChainTest {

    private final KeyChain keyChain =
            new KeyChain(new FieldCrypto(), new PasswordKeyDeriver(), 1024, 1, 1);

    @Test
    void unlockWithPassword_returnsTheDataKey() {
        KeyChainSetup setup = keyChain.create("secret1234");
        byte[] unlocked = keyChain.unlockWithPassword("secret1234", setup.salt(),
                setup.memoryKb(), setup.iterations(), setup.parallelism(),
                setup.wrappedKeyPassword());
        assertArrayEquals(setup.dataKey(), unlocked);
    }

    @Test
    void unlockWithRecoveryKey_returnsTheDataKey() {
        KeyChainSetup setup = keyChain.create("secret1234");
        byte[] unlocked = keyChain.unlockWithRecoveryKey(setup.recoveryKey(),
                setup.wrappedKeyRecovery());

        assertArrayEquals(setup.dataKey(), unlocked);
    }
    @Test
    void unlockWithPassword_throws_whenPasswordWrong()
    {
        KeyChainSetup setup = keyChain.create("secret1234");
        assertThrows(CryptoException.class, () -> keyChain.unlockWithPassword(
                "secret1235", setup.salt(), setup.memoryKb(), setup.iterations(),
                setup.parallelism(), setup.wrappedKeyPassword()));
    }
    @Test
    void recoveryKey_survivesEncodeAndDecode() {
        KeyChainSetup setup = keyChain.create("secret1234");
        String text = keyChain.encodeRecoveryKey(setup.recoveryKey());
        assertEquals(43, text.length());
        assertArrayEquals(setup.recoveryKey(), keyChain.decodeRecoveryKey(text));
    }
    @Test
    void decodeRecoveryKey_throws_whenTextIsGarbage() {
        assertThrows(CryptoException.class,
                () -> keyChain.decodeRecoveryKey("not a valid key!!"));
    }
}
