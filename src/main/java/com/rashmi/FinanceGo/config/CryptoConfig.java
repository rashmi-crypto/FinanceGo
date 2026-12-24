package com.rashmi.FinanceGo.config;

import com.rashmi.FinanceGo.crypto.FieldCrypto;
import com.rashmi.FinanceGo.crypto.KeyChain;
import com.rashmi.FinanceGo.crypto.PasswordKeyDeriver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CryptoConfig {
    @Bean
    public FieldCrypto fieldCrypto() {
        return new FieldCrypto();
    }
    @Bean
    public PasswordKeyDeriver passwordKeyDeriver() {
        return new PasswordKeyDeriver();
    }
    @Bean
    public KeyChain keyChain(FieldCrypto crypto, PasswordKeyDeriver deriver) {
        return new KeyChain(crypto, deriver,
                PasswordKeyDeriver.DEFAULT_MEMORY_KB,
                PasswordKeyDeriver.DEFAULT_ITERATIONS,
                PasswordKeyDeriver.DEFAULT_PARALLELISM);
    }
}
