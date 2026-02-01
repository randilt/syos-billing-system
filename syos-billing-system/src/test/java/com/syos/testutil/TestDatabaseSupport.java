package com.syos.testutil;

import com.syos.domain.factory.TransactionFactory;
import com.syos.infrastructure.config.DatabaseManager;
import org.flywaydb.core.Flyway;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class TestDatabaseSupport {
    private static DatabaseManager databaseManager;
    private static Flyway flyway;

    private TestDatabaseSupport() {
    }

    public static synchronized DatabaseManager databaseManager() {
        if (databaseManager == null) {
            try {
                databaseManager = DatabaseManager.getInstance();
                flyway = Flyway.configure()
                        .dataSource(databaseManager.getDataSource())
                        .locations("classpath:db/migration")
                        .load();
            } catch (Exception ex) {
                throw new IllegalStateException("MySQL not available for integration tests", ex);
            }
        }
        return databaseManager;
    }

    public static void migrate() {
        DatabaseManager manager = databaseManager();
        if (flyway == null) {
            try {
                flyway = Flyway.configure()
                        .dataSource(manager.getDataSource())
                        .locations("classpath:db/migration")
                        .load();
            } catch (Exception ex) {
                throw new IllegalStateException("MySQL not available for integration tests", ex);
            }
        }
        flyway.migrate();
    }

    public static void resetDatabase() {
        try (Connection connection = databaseManager().getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            statement.execute("TRUNCATE TABLE bill_items");
            statement.execute("TRUNCATE TABLE transactions");
            statement.execute("TRUNCATE TABLE bills");
            statement.execute("TRUNCATE TABLE stock_batches");
            statement.execute("TRUNCATE TABLE users");
            statement.execute("TRUNCATE TABLE items");
            statement.execute("SET FOREIGN_KEY_CHECKS = 1");
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to reset database", ex);
        }
        TransactionFactory.reset();
    }
}
