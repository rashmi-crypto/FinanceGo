package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.crypto.DataKeyStore;
import com.rashmi.FinanceGo.crypto.KeyChain;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.InvalidCredentialsException;
import com.rashmi.FinanceGo.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private KeyChain keyChain;
    @Mock private DataKeyStore dataKeyStore;
    @InjectMocks private AuthService authService;

    private User userWithKeys() {
        User user = new User();
        user.setEmail("a@example.com");
        user.setPasswordHash("stored-hash");
        user.setKdfSalt(new byte[16]);
        user.setKdfMemoryKb(1024);
        user.setKdfIterations(1);
        user.setKdfParallelism(1);
        user.setWrappedKeyPassword(new byte[60]);
        return user;
    }

    private void stubSuccessfulLogin(User user, byte[] unlockedKey) {
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret1234", "stored-hash")).thenReturn(true);
        when(keyChain.unlockWithPassword("secret1234", user.getKdfSalt(), 1024, 1, 1,
                user.getWrappedKeyPassword())).thenReturn(unlockedKey);
        when(jwtService.getExpirationMs()).thenReturn(3600000L);
        when(jwtService.generateToken(eq("a@example.com"), anyString())).thenReturn("fake-token");
    }

    @Test
    void login_returnsToken_andStoresTheKey() {
        User user = userWithKeys();
        stubSuccessfulLogin(user, new byte[32]);
        String token = authService.login("a@example.com", "secret1234");
        assertEquals("fake-token", token);
        verify(dataKeyStore).put(anyString(), any(byte[].class), any(Instant.class));
    }

    @Test
    void login_usesTheSameSessionIdForStoreAndToken() {
        User user = userWithKeys();
        stubSuccessfulLogin(user, new byte[32]);
        authService.login("a@example.com", "secret1234");
        ArgumentCaptor<String> storedId = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> tokenId = ArgumentCaptor.forClass(String.class);
        verify(dataKeyStore).put(storedId.capture(), any(byte[].class), any(Instant.class));
        verify(jwtService).generateToken(eq("a@example.com"), tokenId.capture());
        assertEquals(storedId.getValue(), tokenId.getValue());
        assertEquals(43, storedId.getValue().length());
    }

    @Test
    void login_wipesItsOwnCopyOfTheKey() {
        User user = userWithKeys();
        byte[] unlocked = new byte[32];
        Arrays.fill(unlocked, (byte) 7);
        stubSuccessfulLogin(user, unlocked);
        authService.login("a@example.com", "secret1234");
        assertArrayEquals(new byte[32], unlocked);
    }

    @Test
    void login_throws_whenEmailNotFound() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());
        assertThrows(InvalidCredentialsException.class,
                () -> authService.login("notfound@example.com", "secret1234"));
        verifyNoInteractions(passwordEncoder, jwtService, keyChain, dataKeyStore);
    }

    @Test
    void login_throws_whenPasswordWrong() {
        User user = userWithKeys();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret1234", "stored-hash")).thenReturn(false);
        assertThrows(InvalidCredentialsException.class,
                () -> authService.login("a@example.com", "secret1234"));

        verifyNoInteractions(jwtService, keyChain, dataKeyStore);
    }

    @Test
    void login_throws_whenAccountHasNoKeys() {
        User user = new User();
        user.setEmail("a@example.com");
        user.setPasswordHash("stored-hash");
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret1234", "stored-hash")).thenReturn(true);
        assertThrows(InvalidCredentialsException.class,
                () -> authService.login("a@example.com", "secret1234"));
        verifyNoInteractions(jwtService, keyChain, dataKeyStore);
    }
    @Test
    void logout_removesTheSession() {
        when(jwtService.extractSessionId("tok")).thenReturn("s1");
        authService.logout("Bearer tok");
        verify(dataKeyStore).remove("s1");
    }

    @Test
    void logout_ignoresAnInvalidToken() {
        when(jwtService.extractSessionId("tok")).thenThrow(new JwtException("bad"));
        assertDoesNotThrow(() -> authService.logout("Bearer tok"));
        verifyNoInteractions(dataKeyStore);
    }

    @Test
    void logout_ignoresAMissingHeader() {
        authService.logout(null);
        verifyNoInteractions(jwtService, dataKeyStore);
    }
}