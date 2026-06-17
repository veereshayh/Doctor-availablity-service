package com.doctoravailability.security.store;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class AuthProtectionStoreConfig {

	@Bean
	@ConditionalOnProperty(prefix = "app.security.redis", name = "enabled", havingValue = "true")
	public AuthProtectionStore redisAuthProtectionStore(ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
		StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
		if (redisTemplate == null) {
			return new InMemoryAuthProtectionStore();
		}
		return new RedisAuthProtectionStore(redisTemplate);
	}

	@Bean
	@ConditionalOnMissingBean(AuthProtectionStore.class)
	public AuthProtectionStore inMemoryAuthProtectionStore() {
		return new InMemoryAuthProtectionStore();
	}
}
