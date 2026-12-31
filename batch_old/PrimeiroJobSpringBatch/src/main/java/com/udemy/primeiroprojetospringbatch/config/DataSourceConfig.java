package com.udemy.primeiroprojetospringbatch.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Dois bancos de dados:
 *
 * 1. dataSource (principal): tabelas de controle do Spring Batch (BATCH_*)
 * 2. appDataSource: dados da aplicação, usados pelos readers e writers
 */
@Configuration
public class DataSourceConfig {

    // @Primary: é o banco que o Spring Batch usa quando nenhum outro é indicado.
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    @ConfigurationProperties("app.datasource")
    public DataSourceProperties appDataSourceProperties() {
        return new DataSourceProperties();
    }

    // Para injetar este banco: @Qualifier("appDataSource") DataSource dataSource
    @Bean
    public DataSource appDataSource(@Qualifier("appDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    // Steps que gravam no appDataSource devem usar .transactionManager(appTransactionManager),
    // senão o rollback do chunk não desfaz o que foi gravado nesse banco.
    @Bean
    public PlatformTransactionManager appTransactionManager(@Qualifier("appDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

}
