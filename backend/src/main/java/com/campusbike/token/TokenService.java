package com.campusbike.token;

import com.campusbike.user.User;
import com.campusbike.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {
    private static final Duration TOKEN_TTL = Duration.ofDays(7);

    private final AuthTokenRepository authTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public String issue(User user) {
        AuthToken token = new AuthToken();
        token.setToken(UUID.randomUUID().toString().replace("-", ""));
        token.setUserId(user.getId());
        token.setCreatedAt(LocalDateTime.now());
        token.setExpireAt(LocalDateTime.now().plus(TOKEN_TTL));
        authTokenRepository.save(token);
        return token.getToken();
    }

    @Transactional(readOnly = true)
    public User verify(String tokenValue) {
        if (tokenValue == null || tokenValue.isBlank()) return null;
        Optional<AuthToken> tokenOpt = authTokenRepository.findById(tokenValue);
        if (!tokenOpt.isPresent()) return null;
        AuthToken token = tokenOpt.get();
        if (token.getExpireAt().isBefore(LocalDateTime.now())) return null;
        return userRepository.findById(token.getUserId()).orElse(null);
    }
}
