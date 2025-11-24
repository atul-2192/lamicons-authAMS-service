package com.Lamicons.AuthAmsService.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericToStringSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis configuration for OTP storage and rate limiting.
 * Provides enterprise-grade Redis configuration with connection pooling.
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "app.redis", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RedisConfig {

    /**
     * Redis connection factory configuration
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        log.info("RedisConfig :: redisConnectionFactory() :: Configuring Redis connection factory");
        return new LettuceConnectionFactory();
    }

    /**
     * Redis template for OTP operations with proper serialization
     */
    @Bean(name = "otpRedisTemplate")
    public RedisTemplate<String, String> otpRedisTemplate(RedisConnectionFactory connectionFactory) {
        log.info("RedisConfig :: otpRedisTemplate() :: Configuring OTP Redis template");
        
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // Use String serialization for both keys and values
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        
        // Enable transaction support for atomicity
        template.setEnableTransactionSupport(true);
        
        template.afterPropertiesSet();
        
        log.info("RedisConfig :: otpRedisTemplate() :: OTP Redis template configured successfully");
        return template;
    }

    /**
     * Redis template for rate limiting with integer values
     */
    @Bean(name = "rateLimitRedisTemplate")
    public RedisTemplate<String, Integer> rateLimitRedisTemplate(RedisConnectionFactory connectionFactory) {
        log.info("RedisConfig :: rateLimitRedisTemplate() :: Configuring rate limit Redis template");
        
        RedisTemplate<String, Integer> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // String serialization for keys, Generic serialization for integer values
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericToStringSerializer<>(Integer.class));
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericToStringSerializer<>(Integer.class));
        
        // Enable transaction support for atomicity
        template.setEnableTransactionSupport(true);
        
        template.afterPropertiesSet();
        
        log.info("RedisConfig :: rateLimitRedisTemplate() :: Rate limit Redis template configured successfully");
        return template;
    }
}