package com.syos;

import com.syos.application.usecase.*;
import com.syos.application.usecase.report.*;
import com.syos.domain.factory.ItemFactory;
import com.syos.domain.model.*;
import com.syos.domain.repository.*;
import com.syos.domain.service.DiscountCalculator;
import com.syos.domain.service.PercentageDiscountCalculator;
import com.syos.domain.service.StockSelectionStrategy;
import com.syos.infrastructure.repository.*;
import com.syos.infrastructure.service.ExpiryFirstStockSelectionStrategy;
import com.syos.infrastructure.service.StockManager;
import com.syos.presentation.BillPrinter;
import com.syos.presentation.ReportPrinter;

import java.time.LocalDate;
import java.util.*;

public class App {
    public static void main(String[] args) {
        System.out.println("SYOS Billing and Stock Management System");
        System.out.println("========================================\n");

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate nextWeek = today.plusDays(7);
        LocalDate nextMonth = today.plusMonths(1);

        ItemRepository itemRepository = new InMemoryItemRepository();
        BillRepository billRepository = new InMemoryBillRepository();
        TransactionRepository transactionRepository = new InMemoryTransactionRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        StockBatchRepository storeStockRepository = new InMemoryStockBatchRepository();
        StockBatchRepository shelfStockRepository = new InMemoryStockBatchRepository();
        StockBatchRepository onlineStockRepository = new InMemoryStockBatchRepository();

        StockSelectionStrategy stockStrategy = new ExpiryFirstStockSelectionStrategy();
        StockManager stockManager = new StockManager(storeStockRepository, shelfStockRepository, stockStrategy);
        DiscountCalculator discountCalculator = new PercentageDiscountCalculator(5.0);

        AddStock addStoreStock = new AddStock(storeStockRepository);
        AddStock addOnlineStock = new AddStock(onlineStockRepository);
        RegisterUser registerUser = new RegisterUser(userRepository);
        ProcessInStoreSale processInStoreSale = new ProcessInStoreSale(
                itemRepository, billRepository, transactionRepository, stockManager, discountCalculator);
        ProcessOnlineSale processOnlineSale = new ProcessOnlineSale(
                itemRepository, billRepository, transactionRepository, onlineStockRepository, 
                userRepository, discountCalculator);

        initializeItems(itemRepository);
        initializeStock(addStoreStock, addOnlineStock, today, nextWeek, nextMonth);
        moveInitialStockToShelf(stockManager, today);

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

    private static void initializeItems(ItemRepository itemRepository) {
        itemRepository.save(ItemFactory.create(ItemCode.of("APPLE001"), "Red Apples", 2.50));
        itemRepository.save(ItemFactory.create(ItemCode.of("BREAD001"), "White Bread", 3.00));
        itemRepository.save(ItemFactory.create(ItemCode.of("MILK001"), "Fresh Milk", 4.50));
        itemRepository.save(ItemFactory.create(ItemCode.of("EGG001"), "Chicken Eggs", 5.00));
        itemRepository.save(ItemFactory.create(ItemCode.of("RICE001"), "Basmati Rice", 8.00));
    }

    private static void initializeStock(AddStock addStoreStock, AddStock addOnlineStock, 
                                       LocalDate today, LocalDate nextWeek, LocalDate nextMonth) {
        addStoreStock.execute(ItemCode.of("APPLE001"), today, nextWeek, 100);
        addStoreStock.execute(ItemCode.of("BREAD001"), today, nextWeek, 80);
        addStoreStock.execute(ItemCode.of("MILK001"), today, nextWeek, 60);
        addStoreStock.execute(ItemCode.of("EGG001"), today, nextMonth, 120);
        addStoreStock.execute(ItemCode.of("RICE001"), today, nextMonth, 200);

        addOnlineStock.execute(ItemCode.of("MILK001"), today, nextWeek, 50);
        addOnlineStock.execute(ItemCode.of("EGG001"), today, nextMonth, 100);
        addOnlineStock.execute(ItemCode.of("RICE001"), today, nextMonth, 150);
    }

    private static void moveInitialStockToShelf(StockManager stockManager, LocalDate today) {
        stockManager.moveToShelf(ItemCode.of("APPLE001"), 50, today);
        stockManager.moveToShelf(ItemCode.of("BREAD001"), 40, today);
        stockManager.moveToShelf(ItemCode.of("MILK001"), 30, today);
        stockManager.moveToShelf(ItemCode.of("EGG001"), 60, today);
    }
}
