package com.syos;

import com.syos.application.usecase.*;
import com.syos.application.usecase.report.*;
import com.syos.domain.model.*;
import com.syos.domain.event.EventPublisher;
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
import com.syos.infrastructure.event.StockUpdateListener;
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
    EventPublisher eventPublisher = new EventPublisher();
    eventPublisher.register(new StockUpdateListener(stockManager));

    ProcessInStoreSale processInStoreSale = new ProcessInStoreSale(
        itemRepository, billRepository, transactionRepository, discountCalculator, eventPublisher);
        ProcessOnlineSale processOnlineSale = new ProcessOnlineSale(
                itemRepository, billRepository, transactionRepository, onlineStockRepository,
                userRepository, discountCalculator);

    System.out.println("=== INITIALIZATION COMPLETE ===\n");

        BillPrinter billPrinter = new BillPrinter();
        ReportPrinter reportPrinter = new ReportPrinter();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== SYOS BILLING SYSTEM ===");
            System.out.println("1. POS Terminal (In-Store Sale)");
            System.out.println("2. Online Store Interface");
            System.out.println("3. Stock Management (Restock/Reshelve)");
            System.out.println("4. Reports Dashboard");
            System.out.println("5. User Registration");
            System.out.println("6. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        processInStore(scanner, processInStoreSale, billPrinter, today);
                        break;
                    case "2":
                        processOnline(scanner, processOnlineSale, billPrinter, today);
                        break;
                    case "3":
                        manageStock(scanner, stockManager, storeStockRepository, onlineStockRepository, today);
                        break;
                    case "4":
                        showReports(scanner, reportPrinter, billRepository, itemRepository,
                                storeStockRepository, shelfStockRepository, onlineStockRepository, stockManager, today);
                        break;
                    case "5":
                        registerUser(scanner, registerUser);
                        break;
                    case "6":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }

        System.out.println("\n=== APPLICATION EXITED ===");
    }

    private static void processInStore(Scanner scanner, ProcessInStoreSale useCase, BillPrinter billPrinter, LocalDate today) {
        Map<ItemCode, Integer> items = readItems(scanner);
        System.out.print("Enter cash tendered: ");
        Money cash = Money.of(readDouble(scanner, "Enter cash tendered: "));
        Bill bill = useCase.execute(items, cash, today);
        billPrinter.print(bill);
    }

    private static void processOnline(Scanner scanner, ProcessOnlineSale useCase, BillPrinter billPrinter, LocalDate today) {
        System.out.print("Enter user ID: ");
        String userId = scanner.nextLine().trim();
        Map<ItemCode, Integer> items = readItems(scanner);
        Bill bill = useCase.execute(userId, items, today);
        billPrinter.print(bill);
    }

    private static Map<ItemCode, Integer> readItems(Scanner scanner) {
        Map<ItemCode, Integer> items = new HashMap<>();
        while (true) {
            System.out.print("Enter item code (or 'done'): ");
            String codeInput = scanner.nextLine().trim();
            if (codeInput.equalsIgnoreCase("done")) {
                break;
            }
            int quantity = readInt(scanner, "Enter quantity: ");
            items.put(ItemCode.of(codeInput), quantity);
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("No items provided");
        }
        return items;
    }

    private static void manageStock(Scanner scanner, StockManager stockManager,
                                    StockBatchRepository storeStockRepository,
                                    StockBatchRepository onlineStockRepository, LocalDate today) {
        System.out.println("\n=== STOCK MANAGEMENT ===");
        System.out.println("1. Receive New Stock");
        System.out.println("2. Restock Shelf");
        System.out.print("Select an option: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                receiveStock(scanner, storeStockRepository, onlineStockRepository, today);
                break;
            case "2":
                restockShelf(scanner, stockManager, today);
                break;
            default:
                System.out.println("Invalid stock management option.");
        }
    }

    private static void receiveStock(Scanner scanner,
                                     StockBatchRepository storeStockRepository,
                                     StockBatchRepository onlineStockRepository,
                                     LocalDate today) {
        System.out.print("Enter item code: ");
        ItemCode itemCode = ItemCode.of(scanner.nextLine().trim());
        int quantity = readInt(scanner, "Enter quantity: ");
        LocalDate purchaseDate = readDate(scanner, "Enter purchase date (YYYY-MM-DD): ", today);
        LocalDate expiryDate = readDate(scanner, "Enter expiry date (YYYY-MM-DD): ", today);
        String target = readStockTarget(scanner);

        StockBatchRepository repository = target.equals("STORE") ? storeStockRepository : onlineStockRepository;
        AddStock addStock = new AddStock(repository);
        addStock.execute(itemCode, purchaseDate, expiryDate, quantity);
        System.out.println("Stock received successfully for " + target + ".");
    }

    private static void restockShelf(Scanner scanner, StockManager stockManager, LocalDate today) {
        System.out.print("Enter item code: ");
        ItemCode itemCode = ItemCode.of(scanner.nextLine().trim());
        int quantity = readInt(scanner, "Enter quantity to move to shelf: ");
        stockManager.moveToShelf(itemCode, quantity, today);
        System.out.println("Shelf restocked successfully.");
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid amount. Please try again.");
            }
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt, LocalDate defaultDate) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultDate;
            }
            try {
                return LocalDate.parse(input);
            } catch (Exception ex) {
                System.out.println("Invalid date. Use format YYYY-MM-DD.");
            }
        }
    }

    private static String readStockTarget(Scanner scanner) {
        while (true) {
            System.out.print("Enter target (STORE/ONLINE): ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("STORE") || input.equals("ONLINE")) {
                return input;
            }
            System.out.println("Invalid target. Enter STORE or ONLINE.");
        }
    }

    private static void showReports(Scanner scanner, ReportPrinter reportPrinter,
                                    BillRepository billRepository, ItemRepository itemRepository,
                                    StockBatchRepository storeStockRepository, StockBatchRepository shelfStockRepository,
                                    StockBatchRepository onlineStockRepository, StockManager stockManager, LocalDate today) {
        System.out.println("\n=== REPORTS ===");
        System.out.println("1. Daily Sales (All)");
        System.out.println("2. Daily Sales (In-Store)");
        System.out.println("3. Daily Sales (Online)");
        System.out.println("4. Reshelving Report");
        System.out.println("5. Reorder Report");
        System.out.println("6. Stock Report (Store)");
        System.out.println("7. Stock Report (Shelf)");
        System.out.println("8. Stock Report (Online)");
        System.out.println("9. Bill Report (All)");
        System.out.print("Select report: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                DailySalesReport dailySalesAll = new DailySalesReport(billRepository, itemRepository, today, null);
                dailySalesAll.generate();
                reportPrinter.print(dailySalesAll);
                break;
            case "2":
                DailySalesReport dailySalesInStore = new DailySalesReport(billRepository, itemRepository, today, TransactionType.IN_STORE);
                dailySalesInStore.generate();
                reportPrinter.print(dailySalesInStore);
                break;
            case "3":
                DailySalesReport dailySalesOnline = new DailySalesReport(billRepository, itemRepository, today, TransactionType.ONLINE);
                dailySalesOnline.generate();
                reportPrinter.print(dailySalesOnline);
                break;
            case "4":
                ReshelvingReport reshelvingReport = new ReshelvingReport(stockManager, itemRepository, today);
                reshelvingReport.generate();
                reportPrinter.print(reshelvingReport);
                break;
            case "5":
                ReorderReport reorderReport = new ReorderReport(storeStockRepository, itemRepository, 50);
                reorderReport.generate();
                reportPrinter.print(reorderReport);
                break;
            case "6":
                StockReport stockReport = new StockReport(storeStockRepository, itemRepository, today);
                stockReport.generate();
                reportPrinter.print(stockReport);
                break;
            case "7":
                StockReport shelfStockReport = new StockReport(shelfStockRepository, itemRepository, today);
                shelfStockReport.generate();
                reportPrinter.print(shelfStockReport);
                break;
            case "8":
                StockReport onlineStockReport = new StockReport(onlineStockRepository, itemRepository, today);
                onlineStockReport.generate();
                reportPrinter.print(onlineStockReport);
                break;
            case "9":
                BillReport billReportAll = new BillReport(billRepository, null);
                billReportAll.generate();
                reportPrinter.print(billReportAll);
                break;
            default:
                System.out.println("Invalid report choice.");
        }
    }

    private static void registerUser(Scanner scanner, RegisterUser registerUser) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();
        User user = registerUser.execute(username, email);
        System.out.println("Registered user: " + user.getUserId() + " - " + user.getUsername());
    }
}
