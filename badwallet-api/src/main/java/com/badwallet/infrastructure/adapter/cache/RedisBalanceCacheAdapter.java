package com.badwallet.infrastructure.adapter.cache;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.BalanceCachePort;

@Component
public class RedisBalanceCacheAdapter
        implements BalanceCachePort {

    private static final String KEY_PREFIX =
            "wallet:balance:";

    private static final Duration CACHE_DURATION =
            Duration.ofMinutes(30);

    private final RedisTemplate<String, String> redisTemplate;

    public RedisBalanceCacheAdapter(
            RedisTemplate<String, String> redisTemplate
    ) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<BigDecimal> getBalance(Long walletId) {
        validateWalletId(walletId);

        String cachedValue = redisTemplate
                .opsForValue()
                .get(buildKey(walletId));

        if (cachedValue == null || cachedValue.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(new BigDecimal(cachedValue));
        } catch (NumberFormatException exception) {
            evictBalance(walletId);
            return Optional.empty();
        }
    }

    @Override
    public void saveBalance(
            Long walletId,
            BigDecimal balance
    ) {
        validateWalletId(walletId);

        if (balance == null) {
            throw new IllegalArgumentException(
                    "Le solde à mettre en cache est obligatoire."
            );
        }

        redisTemplate.opsForValue().set(
                buildKey(walletId),
                balance.toPlainString(),
                CACHE_DURATION
        );
    }

    @Override
    public void evictBalance(Long walletId) {
        validateWalletId(walletId);
        redisTemplate.delete(buildKey(walletId));
    }

    private String buildKey(Long walletId) {
        return KEY_PREFIX + walletId;
    }

    private void validateWalletId(Long walletId) {
        if (walletId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du portefeuille est obligatoire."
            );
        }
    }
}