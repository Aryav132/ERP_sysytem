package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseFactory {

    private static HikariDataSource authDataSource;
    private static HikariDataSource erpDataSource;

    static {
        initAuthDB();
        initErpDB();
    }

    private static void initAuthDB() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/auth_db");
        config.setUsername("root");
        config.setPassword("Aryav2005@"); 
        config.setMaximumPoolSize(5);
        authDataSource = new HikariDataSource(config);
    }

    private static void initErpDB() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/erp_db");
        config.setUsername("root");
        config.setPassword("Aryav2005@"); 
        config.setMaximumPoolSize(10);
        erpDataSource = new HikariDataSource(config);
    }

    public static Connection getAuthConnection() throws SQLException {
        return authDataSource.getConnection();
    }

    public static Connection getErpConnection() throws SQLException {
        return erpDataSource.getConnection();
    }
}