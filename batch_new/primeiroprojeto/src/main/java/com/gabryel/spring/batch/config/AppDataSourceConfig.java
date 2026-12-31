package com.gabryel.spring.batch.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Segundo banco: dados da aplicação, usados pelos readers e writers.
 *
 * O banco principal (tabelas de controle do Spring Batch) continua sendo criado pelo Spring Boot
 * a partir de spring.datasource. Com defaultCandidate = false, os beans daqui só são usados
 * quando pedidos com @Qualifier, e por isso não é preciso declarar o principal com @Primary.
 */
@Configuration
public class AppDataSourceConfig {

    @Bean(defaultCandidate = false)
    @ConfigurationProperties("app.datasource")
    DataSourceProperties appDataSourceProperties() {
        return new DataSourceProperties();
    }

    // Para injetar este banco: @Qualifier("appDataSource") DataSource dataSource
    @Bean(defaultCandidate = false)
    DataSource appDataSource(@Qualifier("appDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    // Steps que gravam no appDataSource devem usar este transactionManager,
    // senão o rollback do chunk não desfaz o que foi gravado nesse banco.
    @Bean(defaultCandidate = false)
    PlatformTransactionManager appTransactionManager(@Qualifier("appDataSource") DataSource dataSource) {
        return new JdbcTransactionManager(dataSource);
    }

}
