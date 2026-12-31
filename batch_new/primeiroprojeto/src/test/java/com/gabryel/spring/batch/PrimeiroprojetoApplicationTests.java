package com.gabryel.spring.batch;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class PrimeiroprojetoApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Autowired
    @Qualifier("appDataSource")
    private DataSource appDataSource;

    @Value("${DB_NAME:spring_batch}")
    private String dbName;

    @Value("${APP_DB_NAME:spring_batch_app}")
    private String appDbName;

    @Test
    void contextLoads() {
    }

    @Test
    void cadaDataSourceUsaSeuBanco() throws SQLException {
        assertEquals(dbName, bancoDe(dataSource));
        assertEquals(appDbName, bancoDe(appDataSource));
    }

    private String bancoDe(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return connection.getCatalog();
        }
    }

}
