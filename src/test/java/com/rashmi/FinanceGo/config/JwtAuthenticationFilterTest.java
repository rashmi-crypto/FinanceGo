package com.rashmi.FinanceGo.config;

import com.rashmi.FinanceGo.crypto.CryptoException;
import com.rashmi.FinanceGo.crypto.CurrentDataKey;
import com.rashmi.FinanceGo.crypto.DataKeyStore;
import com.rashmi.FinanceGo.repository.UserRepository;
import com.rashmi.FinanceGo.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock private JwtService jwtService;
    @Mock private UserRepository userRepository;
    @Mock
    private DataKeyStore dataKeyStore;
    @InjectMocks
    private JwtAuthenticationFilter filter;
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
        CurrentDataKey.clear();
    }

    private void withBearerToken() {
        request.addHeader("Authorization", "Bearer tok");
    }

    @Test
    void validSession_makesKeyAvailableDuringTheRequest_thenClearsIt() throws Exception {
        withBearerToken();
        byte[] key = new byte[]{1, 2, 3};
        when(jwtService.extractEmail("tok")).thenReturn("a@example.com");
        when(jwtService.extractSessionId("tok")).thenReturn("s1");
        when(dataKeyStore.get("s1")).thenReturn(Optional.of(key));
        when(userRepository.existsByEmail("a@example.com")).thenReturn(true);
        byte[][] seen = new byte[1][];
        FilterChain chain = (req, res) -> seen[0] = CurrentDataKey.require().clone();
        filter.doFilter(request, response, chain);
        assertArrayEquals(new byte[]{1, 2, 3}, seen[0]);
        assertThrows(CryptoException.class, CurrentDataKey::require);
    }

    @Test
    void keyIsClearedEvenWhenTheChainThrows() throws Exception {
        withBearerToken();
        when(jwtService.extractEmail("tok")).thenReturn("a@example.com");
        when(jwtService.extractSessionId("tok")).thenReturn("s1");
        when(dataKeyStore.get("s1")).thenReturn(Optional.of(new byte[]{1, 2, 3}));
        when(userRepository.existsByEmail("a@example.com")).thenReturn(true);
        FilterChain chain = (req, res) -> {
            throw new IllegalStateException("controller failed");
        };
        assertThrows(IllegalStateException.class,
                () -> filter.doFilter(request, response, chain));
        assertThrows(CryptoException.class, CurrentDataKey::require);
    }

    @Test
    void unknownSession_doesNotAuthenticate_butTheChainStillRuns() throws Exception {
        withBearerToken();
        when(jwtService.extractEmail("tok")).thenReturn("a@example.com");
        when(jwtService.extractSessionId("tok")).thenReturn("s1");
        when(dataKeyStore.get("s1")).thenReturn(Optional.empty());
        boolean[] chainRan = {false};
        FilterChain chain = (req, res) -> chainRan[0] = true;
        filter.doFilter(request, response, chain);
        assertTrue(chainRan[0]);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void invalidToken_doesNotAuthenticate() throws Exception {
        withBearerToken();
        when(jwtService.extractEmail("tok")).thenThrow(new JwtException("bad token"));
        boolean[] chainRan = {false};
        FilterChain chain = (req, res) -> chainRan[0] = true;
        filter.doFilter(request, response, chain);
        assertTrue(chainRan[0]);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(dataKeyStore);
    }
}
