package com.hospital.hospital_management.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfig {

    // Cache name constants — used with @Cacheable(cacheNames = CacheNames.DEPARTMENTS)
    public static final String DEPARTMENTS = "departments";
    public static final String DOCTORS = "doctors";
    public static final String DOCTOR_BY_ID = "doctorById";
    public static final String MEDICINE_CATEGORIES = "medicineCategories";
    public static final String DASHBOARD_SUMMARY = "dashboardSummary";
    public static final String DASHBOARD_CHARTS = "dashboardCharts";
    public static final String LOW_STOCK_MEDICINES = "lowStockMedicines";

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        RedisSerializer<Object> valueSerializer = RedisSerializer.json();
        

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(valueSerializer));

        // Per-cache TTL overrides — data that changes rarely gets a longer TTL,
        // volatile dashboard data gets a short TTL to stay reasonably fresh.
        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        cacheConfigs.put(DEPARTMENTS, defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigs.put(DOCTORS, defaultConfig.entryTtl(Duration.ofMinutes(30)));
        cacheConfigs.put(DOCTOR_BY_ID, defaultConfig.entryTtl(Duration.ofMinutes(30)));
        cacheConfigs.put(MEDICINE_CATEGORIES, defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigs.put(DASHBOARD_SUMMARY, defaultConfig.entryTtl(Duration.ofMinutes(2)));
        cacheConfigs.put(DASHBOARD_CHARTS, defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put(LOW_STOCK_MEDICINES, defaultConfig.entryTtl(Duration.ofMinutes(5)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}