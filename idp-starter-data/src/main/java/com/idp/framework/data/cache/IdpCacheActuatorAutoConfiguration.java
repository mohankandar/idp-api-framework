package com.idp.framework.data.cache;

import com.idp.framework.data.redis.RedisAutoConfiguration;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * Registers the cache health indicator when actuator is present.
 */
@AutoConfiguration(after = RedisAutoConfiguration.class)
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(prefix = "idp.data", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(HealthIndicator.class)
@ConditionalOnProperty(prefix = "idp.cache", name = "enabled", havingValue = "true")
@ConditionalOnBean({CacheManager.class, RedisConnectionFactory.class})
public class IdpCacheActuatorAutoConfiguration {

  @Bean(name = "IdpCache")
  public HealthIndicator idpCacheHealthIndicator(CacheManager cacheManager,
      RedisConnectionFactory redisConnectionFactory) {
    return new IdpCacheHealthIndicator(cacheManager, redisConnectionFactory);
  }
}
