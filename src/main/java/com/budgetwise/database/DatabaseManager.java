package com.budgetwise.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DEFAULT_DB_DIR = System.getProperty("user.home") + "/.budgetwise";
    private static final String DEFAULT_DB_FILE = DEFAULT_DB_DIR + "/budgetwise.db";

    static {
        initializeDatabase();
    }

    private static Path resolveDbPath() {
        String customPath = System.getProperty("budgetwise.db.path");
        if (customPath != null && !customPath.isBlank()) {
            return Paths.get(customPath);
        }
        return Paths.get(DEFAULT_DB_FILE);
    }

    private static String resolveJdbcUrl() {
        return "jdbc:sqlite:" + resolveDbPath().toAbsolutePath();
    }

    /**
     * Returns a new connection to the SQLite database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(resolveJdbcUrl());
    }

    /**
     * Ensures the storage directory exists and initializes the database schema.
     */
    public static void initializeDatabase() {
        try {
            Path dbFile = resolveDbPath();
            Path dirPath = dbFile.getParent();
            if (dirPath != null && !Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {

                String createExpensesTable = "CREATE TABLE IF NOT EXISTS expenses (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "amount TEXT NOT NULL, " +
                        "category TEXT NOT NULL, " +
                        "date TEXT NOT NULL, " +
                        "description TEXT" +
                        ");";

                String createBudgetsTable = "CREATE TABLE IF NOT EXISTS budgets (" +
                        "month TEXT PRIMARY KEY, " +
                        "monthly_limit TEXT NOT NULL" +
                        ");";

                stmt.execute(createExpensesTable);
                stmt.execute(createBudgetsTable);
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}