package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.repository.RefreshTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

public class TokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;

    public TokenCleanupScheduler(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Scheduled(cron = "0 0 3 * * ?") // Daily at 3:00 AM
    @Transactional
    public void purgeExpiredAndRevokedTokens() {
        OffsetDateTime threshold = OffsetDateTime.now().minusDays(7);
        refreshTokenRepository.deleteExpiredOrRevokedTokensOlderThan(threshold);
    }

}
