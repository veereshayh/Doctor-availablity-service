package com.doctoravailability.notification.config;

import java.util.Arrays;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@ConditionalOnProperty(name = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
public class FlywayMigrationConfig {

	@Bean(initMethod = "migrate")
	public Flyway flyway(Environment environment) {
		String datasourceUrl = environment.getRequiredProperty("spring.datasource.url");
		String migrationUser = environment.getProperty("spring.flyway.user",
				environment.getProperty("spring.datasource.username"));
		String migrationPassword = environment.getProperty("spring.flyway.password",
				environment.getProperty("spring.datasource.password"));
		String locations = environment.getProperty("spring.flyway.locations", "classpath:db/migration");

		return Flyway.configure()
				.dataSource(datasourceUrl, migrationUser, migrationPassword)
				.locations(locations.split(","))
				.load();
	}

	@Bean
	public static BeanFactoryPostProcessor entityManagerDependsOnFlyway() {
		return beanFactory -> {
			if (!beanFactory.containsBeanDefinition("entityManagerFactory")) {
				return;
			}
			BeanDefinition entityManagerFactory = beanFactory.getBeanDefinition("entityManagerFactory");
			String[] existingDependsOn = entityManagerFactory.getDependsOn();
			if (existingDependsOn == null) {
				entityManagerFactory.setDependsOn("flyway");
				return;
			}
			if (Arrays.asList(existingDependsOn).contains("flyway")) {
				return;
			}
			String[] dependsOn = Arrays.copyOf(existingDependsOn, existingDependsOn.length + 1);
			dependsOn[dependsOn.length - 1] = "flyway";
			entityManagerFactory.setDependsOn(dependsOn);
		};
	}
}
