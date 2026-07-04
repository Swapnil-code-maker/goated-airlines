package com.goatedairlines.repository;

import com.goatedairlines.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseRepository {

    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

}