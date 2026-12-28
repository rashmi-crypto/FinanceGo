package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.crypto.DataKeyStore;
import com.rashmi.FinanceGo.crypto.KeyChain;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.InvalidCredentialsException;
import com.rashmi.FinanceGo.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final KeyChain keyChain;
    private final DataKeyStore dataKeyStore;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       KeyChain keyChain,
                       DataKeyStore dataKeyStore) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.keyChain = keyChain;
        this.dataKeyStore = dataKeyStore;
    }

    public String login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException());
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        if (user.getKdfSalt() == null || user.getWrappedKeyPassword() == null) {
            throw new InvalidCredentialsException();   // account from before encryption
        }
        byte[] dataKey = keyChain.unlockWithPassword(rawPassword, user.getKdfSalt(),
                user.getKdfMemoryKb(), user.getKdfIterations(), user.getKdfParallelism(),
                user.getWrappedKeyPassword());
        String sessionId = newSessionId();
        dataKeyStore.put(sessionId, dataKey,
                Instant.now().plusMillis(jwtService.getExpirationMs()));
        Arrays.fill(dataKey, (byte) 0);
        return jwtService.generateToken(user.getEmail(), sessionId);
    }

    private String newSessionId() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return;
        }
        try {
            String sessionId = jwtService.extractSessionId(authorizationHeader.substring(7));
            if (sessionId != null) {
                dataKeyStore.remove(sessionId);
            }
        } catch (JwtException e) {
        }
    }
}