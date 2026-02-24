package com.projeto.crypto.infrastructure.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {


    private static final String URL = "${DB_URL}";
    private static final String USER = "${DB_USER}";
    private static final String PASS = "${DB_PASS}";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
