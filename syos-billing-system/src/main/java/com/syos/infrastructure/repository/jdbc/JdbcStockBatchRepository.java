package com.syos.infrastructure.repository.jdbc;

import com.syos.domain.model.ItemCode;
import com.syos.domain.model.StockBatch;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.infrastructure.config.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcStockBatchRepository implements StockBatchRepository {
    private final DatabaseManager databaseManager;
    private final String stockType;

    public JdbcStockBatchRepository(DatabaseManager databaseManager, String stockType) {
        if (databaseManager == null) throw new IllegalArgumentException("Database manager cannot be null");
        if (stockType == null || stockType.isBlank()) throw new IllegalArgumentException("Stock type cannot be null or empty");
        this.databaseManager = databaseManager;
        this.stockType = stockType.trim().toUpperCase();
    }

    @Override
    public void save(StockBatch batch) {
        if (batch == null) throw new IllegalArgumentException("Batch cannot be null");
        String sql = "INSERT INTO stock_batches (batch_id, item_code, purchase_date, expiry_date, quantity, stock_type) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE item_code = VALUES(item_code), purchase_date = VALUES(purchase_date), " +
                "expiry_date = VALUES(expiry_date), quantity = VALUES(quantity), stock_type = VALUES(stock_type)";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, batch.getBatchId());
            statement.setString(2, batch.getItemCode().getValue());
            statement.setDate(3, java.sql.Date.valueOf(batch.getPurchaseDate()));
            statement.setDate(4, java.sql.Date.valueOf(batch.getExpiryDate()));
            statement.setInt(5, batch.getQuantity());
            statement.setString(6, stockType);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to save stock batch", ex);
        }
    }

    @Override
    public List<StockBatch> findByItemCode(ItemCode itemCode) {
        if (itemCode == null) throw new IllegalArgumentException("Item code cannot be null");
        String sql = "SELECT batch_id, item_code, purchase_date, expiry_date, quantity FROM stock_batches " +
                "WHERE item_code = ? AND stock_type = ?";
        return queryBatches(sql, statement -> {
            statement.setString(1, itemCode.getValue());
            statement.setString(2, stockType);
        });
    }

    @Override
    public List<StockBatch> findAll() {
        String sql = "SELECT batch_id, item_code, purchase_date, expiry_date, quantity FROM stock_batches WHERE stock_type = ?";
        return queryBatches(sql, statement -> statement.setString(1, stockType));
    }

    @Override
    public int getTotalStock(ItemCode itemCode) {
        if (itemCode == null) throw new IllegalArgumentException("Item code cannot be null");
        String sql = "SELECT COALESCE(SUM(quantity), 0) AS total_quantity FROM stock_batches " +
                "WHERE item_code = ? AND stock_type = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemCode.getValue());
            statement.setString(2, stockType);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("total_quantity");
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to get total stock", ex);
        }
        return 0;
    }

    @Override
    public synchronized String nextBatchId() {
        String sql = "SELECT batch_id FROM stock_batches WHERE batch_id LIKE 'BATCH-%' " +
                "ORDER BY batch_id DESC LIMIT 1";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                String lastId = resultSet.getString("batch_id");
                int nextValue = parseNextIdValue(lastId);
                return String.format("BATCH-%06d", nextValue);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to generate next batch id", ex);
        }
        return "BATCH-000001";
    }

    private List<StockBatch> queryBatches(String sql, StatementConfigurer configurer) {
        List<StockBatch> batches = new ArrayList<>();
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            configurer.configure(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    batches.add(mapBatch(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load stock batches", ex);
        }
        return batches;
    }

    private StockBatch mapBatch(ResultSet resultSet) throws SQLException {
        String batchId = resultSet.getString("batch_id");
        ItemCode itemCode = ItemCode.of(resultSet.getString("item_code"));
        LocalDate purchaseDate = resultSet.getDate("purchase_date").toLocalDate();
        LocalDate expiryDate = resultSet.getDate("expiry_date").toLocalDate();
        int quantity = resultSet.getInt("quantity");
        return new ManagedStockBatch(batchId, itemCode, purchaseDate, expiryDate, quantity, this);
    }

    private int parseNextIdValue(String batchId) {
        if (batchId == null || !batchId.startsWith("BATCH-")) {
            return 1;
        }
        try {
            int current = Integer.parseInt(batchId.substring("BATCH-".length()));
            return current + 1;
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    private void updateQuantity(String batchId, int quantity) {
        String sql = "UPDATE stock_batches SET quantity = ? WHERE batch_id = ? AND stock_type = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setString(2, batchId);
            statement.setString(3, stockType);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to update stock quantity", ex);
        }
    }

    private static final class ManagedStockBatch extends StockBatch {
        private final JdbcStockBatchRepository repository;

        private ManagedStockBatch(String batchId, ItemCode itemCode, LocalDate purchaseDate,
                                  LocalDate expiryDate, int quantity, JdbcStockBatchRepository repository) {
            super(batchId, itemCode, purchaseDate, expiryDate, quantity);
            this.repository = repository;
        }

        @Override
        public int reduceQuantity(int amount) {
            int newQuantity = super.reduceQuantity(amount);
            repository.updateQuantity(getBatchId(), newQuantity);
            return newQuantity;
        }

        @Override
        public int addQuantity(int amount) {
            int newQuantity = super.addQuantity(amount);
            repository.updateQuantity(getBatchId(), newQuantity);
            return newQuantity;
        }
    }

    @FunctionalInterface
    private interface StatementConfigurer {
        void configure(PreparedStatement statement) throws SQLException;
    }
}
