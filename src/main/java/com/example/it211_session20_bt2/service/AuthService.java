package com.example.it211_session20_bt2.service;

import com.example.it211_session20_bt2.entity.Account;
import com.example.it211_session20_bt2.entity.TokenSession;
import com.example.it211_session20_bt2.repository.AccountRepository;
import com.example.it211_session20_bt2.repository.TokenSessionRepository;
import com.example.it211_session20_bt2.security.CustomUserDetails;
import com.example.it211_session20_bt2.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TokenSessionRepository tokenSessionRepository;

    @Transactional
    public Map<String, String> login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = userDetails.getAccount();

        String accessToken = jwtUtils.generateAccessToken(account);
        String refreshToken = jwtUtils.generateRefreshToken(account.getUsername());

        TokenSession accessEntity = new TokenSession();
        accessEntity.setTokenValue(accessToken);
        accessEntity.setTokenType("ACCESS");
        accessEntity.setAccount(account);
        tokenSessionRepository.save(accessEntity);

        TokenSession refreshEntity = new TokenSession();
        refreshEntity.setTokenValue(refreshToken);
        refreshEntity.setTokenType("REFRESH");
        refreshEntity.setAccount(account);
        tokenSessionRepository.save(refreshEntity);

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    @Transactional
    public Map<String, String> refresh(String refreshTokenValue) {
        if (!jwtUtils.validateJwtToken(refreshTokenValue)) {
            throw new IllegalArgumentException("Invalid Refresh Token signature or expired JWT");
        }

        TokenSession tokenEntity = tokenSessionRepository.findByTokenValue(refreshTokenValue)
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token not found in database"));

        if (tokenEntity.isRevoked() || tokenEntity.isExpired() || !"REFRESH".equals(tokenEntity.getTokenType())) {
            throw new IllegalArgumentException("Refresh Token is revoked, expired, or invalid type");
        }

        Account account = tokenEntity.getAccount();
        String newAccessToken = jwtUtils.generateAccessToken(account);

        TokenSession newAccessEntity = new TokenSession();
        newAccessEntity.setTokenValue(newAccessToken);
        newAccessEntity.setTokenType("ACCESS");
        newAccessEntity.setAccount(account);
        tokenSessionRepository.save(newAccessEntity);

        return Map.of("accessToken", newAccessToken);
    }

    @Transactional
    public void logout(String currentTokenValue) {
        TokenSession tokenEntity = tokenSessionRepository.findByTokenValue(currentTokenValue)
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));

        if (tokenEntity.isRevoked() || tokenEntity.isExpired()) {
            throw new IllegalArgumentException("Token has already been revoked or expired");
        }

        Account account = tokenEntity.getAccount();

        List<TokenSession> activeSessions = tokenSessionRepository.findAllActiveTokensByAccountId(account.getId());

        activeSessions.stream().forEach(s -> {
            s.setRevoked(true);
            s.setExpired(true);
        });

        tokenSessionRepository.saveAll(activeSessions);
        SecurityContextHolder.clearContext();
    }
}
