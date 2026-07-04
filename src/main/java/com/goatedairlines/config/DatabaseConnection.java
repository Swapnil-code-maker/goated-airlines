package com.goatedairlines.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(DatabaseConnection.class);

    private static final Properties PROPERTIES = new Properties();

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;
    private static final String DRIVER;

    static {

        try (InputStream inputStream =
                     DatabaseConnection.class
                             .getClassLoader()
                             .getResourceAsStream("database.properties")) {

            if (inputStream == null) {
                throw new RuntimeException("database.properties file not found.");
            }

            PROPERTIES.load(inputStream);

            URL = PROPERTIES.getProperty("db.url");
            USERNAME = PROPERTIES.getProperty("db.username");
            PASSWORD = PROPERTIES.getProperty("db.password");
            DRIVER = PROPERTIES.getProperty("db.driver");

            Class.forName(DRIVER);

            LOGGER.info("MySQL JDBC Driver loaded successfully.");

        } catch (IOException e) {

            LOGGER.error("Unable to read database.properties", e);
            throw new RuntimeException(e);

        } catch (ClassNotFoundException e) {

            LOGGER.error("MySQL JDBC Driver not found.", e);
            throw new RuntimeException(e);

        }

    }

    private DatabaseConnection() {

    }

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );

    }

}