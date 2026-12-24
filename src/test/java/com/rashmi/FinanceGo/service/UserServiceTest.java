package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.EmailAlreadyExistsException;
import com.rashmi.FinanceGo.repository.UserRepository;
import com.rashmi.FinanceGo.crypto.KeyChain;
import com.rashmi.FinanceGo.crypto.KeyChainSetup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private KeyChain keyChain;
    @InjectMocks private UserService userService;

    @Test
    void register_hashesPasswordAndSavesUser() {
        KeyChainSetup setup = new KeyChainSetup(new byte[32], new byte[32], new byte[16],
                1024, 1, 1, new byte[60], new byte[60]);
        when(userRepository.existsByEmail("a@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed-secret");
        when(keyChain.create("secret123")).thenReturn(setup);
        when(keyChain.encodeRecoveryKey(setup.recoveryKey())).thenReturn("recovery-text");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistrationResult result = userService.register("a@example.com", "secret123", "Alice");

        assertEquals("a@example.com", result.user().getEmail());
        assertEquals("hashed-secret", result.user().getPasswordHash());
        assertEquals("recovery-text", result.recoveryKey());
        assertSame(setup.wrappedKeyPassword(), result.user().getWrappedKeyPassword());
        assertSame(setup.wrappedKeyRecovery(), result.user().getWrappedKeyRecovery());
    }

    @Test
    void register_throws_whenEmailExists() {
        when(userRepository.existsByEmail("a@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.register("a@example.com", "secret123", "Alice"));

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(keyChain);
    }
}