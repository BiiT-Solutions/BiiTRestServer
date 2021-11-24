package com.biit.server.security.userguard;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.HashMap;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(entityManagerFactoryRef = "userGuardManagerFactory", transactionManagerRef = "userGuardTransactionManager", basePackages = {
        "com.biit.server.security.persistence"})
@EntityScan({"com.biit.server.security.userguard"})
public class UserGuardDatabaseConfigurator {

    @Autowired
    private Environment environment;

    @Bean
    @ConfigurationProperties(prefix = "spring.userguard.datasource")
    public DataSource userGuardDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean userGuardManagerFactory(EntityManagerFactoryBuilder builder,
                                                                          @Qualifier("userGuardDataSource") DataSource dataSource) {
        final HashMap<String, Object> properties = new HashMap<String, Object>();
        properties.put("hibernate.hbm2ddl.auto", environment.getProperty("spring.userguard.datasource.hibernate.ddl-auto"));
        return builder.dataSource(dataSource).properties(properties).packages("com.biit.server.security").build();
    }

    @Bean
    public PlatformTransactionManager userGuardTransactionManager(
            @Qualifier("userGuardManagerFactory") EntityManagerFactory userGuardEntityManagerFactory) {
        return new JpaTransactionManager(userGuardEntityManagerFactory);
    }
}
