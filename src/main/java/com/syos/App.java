package com.syos;

import com.syos.application.usecase.*;
import com.syos.application.usecase.report.*;
import com.syos.domain.model.*;
import com.syos.domain.repository.*;
import com.syos.domain.service.DiscountCalculator;
import com.syos.domain.service.PercentageDiscountCalculator;
import com.syos.domain.service.StockSelectionStrategy;
import com.syos.infrastructure.config.DatabaseManager;
import com.syos.infrastructure.repository.jdbc.JdbcBillRepository;
import com.syos.infrastructure.repository.jdbc.JdbcItemRepository;
import com.syos.infrastructure.repository.jdbc.JdbcStockBatchRepository;
import com.syos.infrastructure.repository.jdbc.JdbcTransactionRepository;
import com.syos.infrastructure.repository.jdbc.JdbcUserRepository;
import com.syos.infrastructure.service.ExpiryFirstStockSelectionStrategy;
import com.syos.infrastructure.service.StockManager;
import com.syos.presentation.BillPrinter;
import com.syos.presentation.ReportPrinter;
import org.flywaydb.core.Flyway;

import java.time.LocalDate;
import java.util.*;

public class App {
    public static void main(String[] args) {
        System.out.println("SYOS Billing and Stock Management System");
        System.out.println("========================================\n");

        LocalDate today = LocalDate.now();
        DatabaseManager databaseManager = DatabaseManager.getInstance();
        Flyway.configure()
                .dataSource(databaseManager.getDataSource())
                .locations("classpath:db/migration")
                .load()
                .migrate();

        ItemRepository itemRepository = new JdbcItemRepository(databaseManager);
        BillRepository billRepository = new JdbcBillRepository(databaseManager);
        TransactionRepository transactionRepository = new JdbcTransactionRepository(databaseManager);
        UserRepository userRepository = new JdbcUserRepository(databaseManager);
        StockBatchRepository storeStockRepository = new JdbcStockBatchRepository(databaseManager, "STORE");
        StockBatchRepository shelfStockRepository = new JdbcStockBatchRepository(databaseManager, "SHELF");
        StockBatchRepository onlineStockRepository = new JdbcStockBatchRepository(databaseManager, "ONLINE");

        StockSelectionStrategy stockStrategy = new ExpiryFirstStockSelectionStrategy();
        StockManager stockManager = new StockManager(storeStockRepository, shelfStockRepository, stockStrategy);
        DiscountCalculator discountCalculator = new PercentageDiscountCalculator(5.0);

        RegisterUser registerUser = new RegisterUser(userRepository);
        ProcessInStoreSale processInStoreSale = new ProcessInStoreSale(
                itemRepository, billRepository, transactionRepository, stockManager, discountCalculator);
    ProcessOnlineSale processOnlineSale = new ProcessOnlineSale(
        itemRepository, billRepository, transactionRepository, onlineStockRepository,
        userRepository, discountCalculator);

    ensureInitialShelfStock(stockManager, shelfStockRepository, today);

        System.out.println("=== INITIALIZATION COMPLETE ===\n");

        User user1 = registerUser.execute("john_doe", "john@example.com");
        System.out.println("Registered user: " + user1.getUserId() + " - " + user1.getUsername());

        System.out.println("\n=== PROCESSING IN-STORE SALE ===");
        Map<ItemCode, Integer> inStoreItems = new HashMap<>();
        inStoreItems.put(ItemCode.of("APPLE001"), 5);
        inStoreItems.put(ItemCode.of("BREAD001"), 2);
        
        Bill inStoreBill = processInStoreSale.execute(inStoreItems, Money.of(50.00), today);
        BillPrinter billPrinter = new BillPrinter();
        billPrinter.print(inStoreBill);

        System.out.println("\n=== PROCESSING ONLINE SALE ===");
        Map<ItemCode, Integer> onlineItems = new HashMap<>();
        onlineItems.put(ItemCode.of("MILK001"), 3);
        onlineItems.put(ItemCode.of("EGG001"), 2);
        
        Bill onlineBill = processOnlineSale.execute(user1.getUserId(), onlineItems, today);
        billPrinter.print(onlineBill);

        System.out.println("\n=== GENERATING REPORTS ===");
        ReportPrinter reportPrinter = new ReportPrinter();

        DailySalesReport dailySalesAll = new DailySalesReport(billRepository, itemRepository, today, null);
        dailySalesAll.generate();
        reportPrinter.print(dailySalesAll);

        DailySalesReport dailySalesInStore = new DailySalesReport(billRepository, itemRepository, today, TransactionType.IN_STORE);
        dailySalesInStore.generate();
        reportPrinter.print(dailySalesInStore);

        DailySalesReport dailySalesOnline = new DailySalesReport(billRepository, itemRepository, today, TransactionType.ONLINE);
        dailySalesOnline.generate();
        reportPrinter.print(dailySalesOnline);

        ReshelvingReport reshelvingReport = new ReshelvingReport(stockManager, itemRepository, today);
        reshelvingReport.generate();
        reportPrinter.print(reshelvingReport);

        ReorderReport reorderReport = new ReorderReport(storeStockRepository, itemRepository, 50);
        reorderReport.generate();
        reportPrinter.print(reorderReport);

        StockReport stockReport = new StockReport(storeStockRepository, itemRepository, today);
        stockReport.generate();
        reportPrinter.print(stockReport);

        StockReport shelfStockReport = new StockReport(shelfStockRepository, itemRepository, today);
        shelfStockReport.generate();
        reportPrinter.print(shelfStockReport);

        StockReport onlineStockReport = new StockReport(onlineStockRepository, itemRepository, today);
        onlineStockReport.generate();
        reportPrinter.print(onlineStockReport);

        BillReport billReportAll = new BillReport(billRepository, null);
        billReportAll.generate();
        reportPrinter.print(billReportAll);

        System.out.println("\n=== DEMONSTRATION COMPLETE ===");
    }

    private static void ensureInitialShelfStock(StockManager stockManager,
                                                StockBatchRepository shelfStockRepository,
                                                LocalDate today) {
        if (shelfStockRepository.getTotalStock(ItemCode.of("APPLE001")) == 0) {
            stockManager.moveToShelf(ItemCode.of("APPLE001"), 50, today);
        }
        if (shelfStockRepository.getTotalStock(ItemCode.of("BREAD001")) == 0) {
            stockManager.moveToShelf(ItemCode.of("BREAD001"), 40, today);
        }
        if (shelfStockRepository.getTotalStock(ItemCode.of("MILK001")) == 0) {
            stockManager.moveToShelf(ItemCode.of("MILK001"), 30, today);
        }
        if (shelfStockRepository.getTotalStock(ItemCode.of("EGG001")) == 0) {
            stockManager.moveToShelf(ItemCode.of("EGG001"), 60, today);
        }
    }
}
