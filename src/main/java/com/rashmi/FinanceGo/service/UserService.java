package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.crypto.KeyChain;
import com.rashmi.FinanceGo.crypto.KeyChainSetup;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.EmailAlreadyExistsException;
import com.rashmi.FinanceGo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KeyChain keyChain;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, KeyChain keyChain) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.keyChain=keyChain;
    }
    public RegistrationResult register(String email, String rawPassword, String fullName) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }
        KeyChainSetup setup = keyChain.create(rawPassword);
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setKdfSalt(setup.salt());
        user.setKdfMemoryKb(setup.memoryKb());
        user.setKdfIterations(setup.iterations());
        user.setKdfParallelism(setup.parallelism());
        user.setWrappedKeyPassword(setup.wrappedKeyPassword());
        user.setWrappedKeyRecovery(setup.wrappedKeyRecovery());
        User saved=userRepository.save(user);
        return new RegistrationResult(saved, keyChain.encodeRecoveryKey(setup.recoveryKey()));
    }

}
