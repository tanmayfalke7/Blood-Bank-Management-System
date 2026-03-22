package org.backend.bbms.Config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache Configuration for Blood Bank Management System
 * Uses Caffeine cache for high-performance caching
 * 
 * Phase 9: Performance Optimization
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Cache names used throughout the application
     */
    public static final String COMPONENT_TYPES_CACHE = "componentTypes";
    public static final String STOCK_THRESHOLDS_CACHE = "stockThresholds";
    public static final String STORAGE_LOCATIONS_CACHE = "storageLocations";
    public static final String BLOOD_COMPATIBILITY_CACHE = "bloodCompatibility";
    public static final String STOCK_SUMMARY_CACHE = "stockSummary";
    public static final String EXPIRY_STATISTICS_CACHE = "expiryStatistics";

    /**
     * Configure Caffeine Cache Manager
     * 
     * Cache Strategy:
     * - Component Types: Rarely change, long TTL (1 hour)
     * - Stock Thresholds: Infrequently updated, medium TTL (30 minutes)
     * - Storage Locations: Relatively stable, medium TTL (30 minutes)
     * - Blood Compatibility: Static data, long TTL (1 hour)
     * - Stock Summary: Frequently accessed, short TTL (5 minutes)
     * - Expiry Statistics: Frequently accessed, short TTL (5 minutes)
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                COMPONENT_TYPES_CACHE,
                STOCK_THRESHOLDS_CACHE,
                STORAGE_LOCATIONS_CACHE,
                BLOOD_COMPATIBILITY_CACHE,
                STOCK_SUMMARY_CACHE,
                EXPIRY_STATISTICS_CACHE
        );

        cacheManager.setCaffeine(caffeineCacheBuilder());
        return cacheManager;
    }

    /**
     * Caffeine cache builder with default settings
     * 
     * Configuration:
     * - Maximum size: 1000 entries per cache
     * - Expire after write: 30 minutes (default)
     * - Record statistics: Enabled for monitoring
     */
    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .recordStats(); // Enable cache statistics
    }

    /**
     * Component Types Cache Builder
     * Long TTL since component types rarely change
     */
    @Bean
    public Caffeine<Object, Object> componentTypesCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats();
    }

    /**
     * Stock Summary Cache Builder
     * Short TTL for near real-time data
     */
    @Bean
    public Caffeine<Object, Object> stockSummaryCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(50)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats();
    }

    /**
     * Blood Compatibility Cache Builder
     * Very long TTL since compatibility rules are static
     */
    @Bean
    public Caffeine<Object, Object> bloodCompatibilityCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(200)
                .expireAfterWrite(24, TimeUnit.HOURS)
                .recordStats();
    }
}
