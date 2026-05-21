package com.dcdoctor.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DB_FOLDER = "database";
    private static final String DB_NAME = "dtdc.db";
    private static final String URL =
            "jdbc:sqlite:database/dtdc.db";

    static {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File dbFile = new File(folder, DB_NAME);
        System.out.println("Using database: " + dbFile.getAbsolutePath());
    }

    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}