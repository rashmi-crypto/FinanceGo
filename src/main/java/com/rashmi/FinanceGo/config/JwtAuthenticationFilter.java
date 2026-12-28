package com.rashmi.FinanceGo.config;

import com.rashmi.FinanceGo.crypto.CurrentDataKey;
import com.rashmi.FinanceGo.crypto.DataKeyStore;
import com.rashmi.FinanceGo.repository.UserRepository;
import com.rashmi.FinanceGo.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.util.List;
import java.util.Optional;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final DataKeyStore dataKeyStore;
    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository, DataKeyStore dataKeyStore) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.dataKeyStore=dataKeyStore;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                try {
                    String email = jwtService.extractEmail(token);
                    String sessionId = jwtService.extractSessionId(token);
                    Optional<byte[]> dataKey = sessionId == null
                            ? Optional.empty()
                            : dataKeyStore.get(sessionId);
                    if (dataKey.isPresent() && userRepository.existsByEmail(email)) {
                        CurrentDataKey.set(dataKey.get());
                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(email, null, List.of());
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                } catch (JwtException e) {
                    // bad or expired token: the request stays unauthenticated
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            CurrentDataKey.clear();
        }
    }
}
