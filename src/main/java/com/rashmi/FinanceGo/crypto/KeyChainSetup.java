package com.rashmi.FinanceGo.crypto;

public record KeyChainSetup(byte[] dataKey,
                            byte[] recoveryKey,
                            byte[] salt,
                            int memoryKb,
                            int iterations,
                            int parallelism,
                            byte[] wrappedKeyPassword,
                            byte[] wrappedKeyRecovery) {
}
