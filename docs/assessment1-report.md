# Assessment 1 Report: SYOS Billing System

**Student:** Randil T.  
**Module:** COMP63038 – Clean Coding and Concurrent Programming  
**Date:** February 2026

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Critical Scenario Analysis](#2-critical-scenario-analysis)
3. [Core Components & System Overview](#3-core-components--system-overview)
4. [Non-Functional Requirements](#4-non-functional-requirements)
5. [System Architecture & Design](#5-system-architecture--design)
6. [Design Patterns Implementation](#6-design-patterns-implementation)
7. [Adherence to SOLID Principles](#7-adherence-to-solid-principles)
8. [Clean Architecture Implementation](#8-clean-architecture-implementation)
9. [Architectural Decisions](#9-architectural-decisions)
10. [Testing Strategy](#10-testing-strategy)
11. [Conclusion](#11-conclusion)

---

## 1. Introduction

### 1.1 Background

The Synex Outlet Store (SYOS) represents a typical retail operation facing the challenges of manual point-of-sale processes, error-prone inventory management, and the need to support both physical and online sales channels. The scenario requires a system that can automate billing, track perishable inventory using batch management, and ensure correctness under concurrent access during peak hours.

### 1.2 Problem Statement

The existing manual system suffers from several critical weaknesses:

- **Manual Billing:** Counter staff calculate totals, discounts, and change by hand, leading to arithmetic errors and queue delays.
- **Inventory Visibility Gaps:** Stock is stored across multiple locations (main store, shelf, online warehouse) without real-time reconciliation, causing overselling and expired product sales.
- **Concurrency Risks:** Multiple cashiers and online customers can attempt simultaneous purchases, creating race conditions that compromise stock accuracy.
- **Audit Trail Deficiencies:** Manual records do not provide reliable transaction history or stock movement logs.
- **Expiry Management:** Perishable goods require batch-level tracking with First-Expire-First-Out (FEFO) logic to minimize waste.

### 1.3 Objectives

The primary objective is to deliver a clean, concurrent, and maintainable automation solution that:

- Implements a point-of-sale system supporting both in-store and online sales workflows.
- Models inventory at the batch level with expiry-aware deduction strategies.
- Enforces transactional correctness using database-level locking and ACID guarantees.
- Applies Clean Architecture principles to separate business logic from infrastructure concerns.
- Demonstrates SOLID compliance and leverages design patterns to solve concrete SYOS problems.
- Provides a comprehensive test suite with explicit concurrency validation.

### 1.4 Scope and Limitations

The solution implements:

- **Dual checkout channels:** In-store sales with cash handling and change calculation; online sales with user authentication.
- **Batch-level inventory:** Stock tracked by purchase date and expiry date, deducted using hybrid FEFO/FIFO logic.
- **Stock locations:** Separate repositories for `STORE`, `SHELF`, and `ONLINE` inventory.
- **Reporting:** Daily sales, stock levels, and reshelving requirements.
- **Concurrency safety:** Transaction-scoped operations with row-level locking.

The system does not include:

- Graphical user interfaces (CLI-based implementation).
- External payment gateway integration (card validation is domain-level only).
- Multi-tenant or distributed deployment models.

## 2. Critical Analysis of the Scenario

### Problem Analysis

The scenario brief implicitly exposes a set of concrete technical risks that would surface in any real retail system. The most immediate risk is a race condition during peak sales periods: online orders and in‑store sales can occur simultaneously, and without a consistent locking strategy, multiple transactions can oversell the same inventory. This is a non‑trivial concurrency problem, because stock is stored as batches with purchase and expiry dates, and reductions should be performed against specific batches rather than a single counter.

A second risk is tight coupling between billing and stock logic. In a manual system, sales and stock movement are performed by the same staff and are therefore intertwined; in software, the same coupling would produce fragile “god” services, making it difficult to change stock policies (e.g., expiry‑aware selection) without rewriting billing. The scenario’s requirement for expiry‑aware handling (the FIFO/FEFO hybrid rule) intensifies this coupling risk because it introduces non‑trivial batch selection logic (`HybridStockSelectionStrategy`) that should remain separate from billing.

A third risk is manual calculation and reconciliation. Calculating full price, discounts, and change at the counter is error‑prone and difficult to audit. The system must therefore model money precisely (`Money` value object), centralize discount logic (`DiscountCalculator`), and produce immutable, traceable bills (`Bill` and `Bill.Builder`).

A fourth risk is poor stock visibility. The system needs to distinguish between stock in the store room, stock already on the shelf, and stock reserved for online sales. The codebase explicitly models these concerns with separate repositories and batch records (`JdbcStockBatchRepository` instantiated with `STORE`, `SHELF`, and `ONLINE` types) and moves stock between them via `StockManager`.

Finally, the scenario requires different transaction paths for in‑store and online sales. Conflating them would obscure differences in validation, payment handling, and stock movement. The solution therefore separates responsibilities into `ProcessInStoreSale` and `ProcessOnlineSale`, which share consistent validation and pricing logic but differ in payment details and in their integration with the event system that reduces shelf stock (`StockUpdateListener`).

### Design Solution

The architecture addresses the concurrency risk by placing stock queries and updates inside database transactions, and by relying on row‑level locking in `JdbcStockBatchRepository.findByItemCode`, which appends `FOR UPDATE` when a transaction is active. In `ProcessOnlineSale`, availability checks are performed using the locked batch list, and stock reduction is applied to those batches within the same transaction boundary. This design preserves correctness under concurrent access while avoiding an application‑wide lock.

Separation of store vs. online inventory is modeled through distinct `StockBatchRepository` instances, allowing `StockManager` to move quantities between store and shelf batches while `ProcessOnlineSale` operates on online batches only. Use cases act as the application boundary and delegate domain behavior to entities (`Item`, `Bill`, `StockBatch`) and domain services (`ReshelvingCalculator`, `HybridStockSelectionStrategy`), enforcing a clear dependency direction.

Domain modeling is explicit: `StockBatch` captures purchase date, expiry date, and quantity; `Bill` encapsulates immutable sale outcomes; `Item` encapsulates unit price and line‑total calculation; `Money` enforces non‑negative, scaled currency operations. This model allows both reporting and operational workflows to reuse consistent logic.

[INSERT CLASS DIAGRAM HERE]

```mermaid
classDiagram
  direction LR

  class ProcessInStoreSale
  class ProcessOnlineSale
  class AddStock
  class RegisterUser
  class StockManager
  class ReshelvingCalculator

  class ItemRepository <<interface>>
  class BillRepository <<interface>>
  class TransactionRepository <<interface>>
  class StockBatchRepository <<interface>>
  class UserRepository <<interface>>

  class JdbcItemRepository
  class JdbcBillRepository
  class JdbcTransactionRepository
  class JdbcStockBatchRepository
  class JdbcUserRepository

  class Bill
  class BillBuilder
  class Item
  class StockBatch
  class Money
  class ItemCode

  class StockSelectionStrategy <<interface>>
  class HybridStockSelectionStrategy

  class EventPublisher
  class SaleEvent
  class SaleEventListener <<interface>>
  class StockUpdateListener

  class AbstractReport
  class DailySalesReport
  class StockReport
  class ReshelvingReport
  class ReportFactory

  class BillPrinter <<interface>>
  class StandardBillPrinter
  class BillPrinterDecorator
  class SeasonalHeaderDecorator

  class TransactionManager <<interface>>
  class JdbcTransactionManager
  class DatabaseManager

  ProcessInStoreSale --> ItemRepository
  ProcessInStoreSale --> BillRepository
  ProcessInStoreSale --> TransactionRepository
  ProcessInStoreSale --> StockBatchRepository
  ProcessInStoreSale --> EventPublisher
  ProcessInStoreSale --> TransactionManager

  ProcessOnlineSale --> ItemRepository
  ProcessOnlineSale --> BillRepository
  ProcessOnlineSale --> TransactionRepository
  ProcessOnlineSale --> StockBatchRepository
  ProcessOnlineSale --> UserRepository
  ProcessOnlineSale --> TransactionManager

  AddStock --> StockBatchRepository
  RegisterUser --> UserRepository
  StockManager --> StockBatchRepository
  StockManager --> StockSelectionStrategy
  ReshelvingCalculator --> BillRepository
  ReshelvingCalculator --> StockBatchRepository

  ItemRepository <|.. JdbcItemRepository
  BillRepository <|.. JdbcBillRepository
  TransactionRepository <|.. JdbcTransactionRepository
  StockBatchRepository <|.. JdbcStockBatchRepository
  UserRepository <|.. JdbcUserRepository

  StockSelectionStrategy <|.. HybridStockSelectionStrategy

  SaleEventListener <|.. StockUpdateListener
  EventPublisher --> SaleEventListener
  StockUpdateListener --> StockManager

  AbstractReport <|-- DailySalesReport
  AbstractReport <|-- StockReport
  AbstractReport <|-- ReshelvingReport
  ReportFactory --> AbstractReport

  BillPrinter <|.. StandardBillPrinter
  BillPrinter <|.. BillPrinterDecorator
  BillPrinterDecorator <|-- SeasonalHeaderDecorator

  TransactionManager <|.. JdbcTransactionManager
  JdbcTransactionManager --> DatabaseManager

  Bill --> BillBuilder
```

## 3. Clean Architecture & SOLID Principles

### Architecture Overview

The solution follows a “Screaming Architecture” where the primary packages announce the business intent rather than the technology. The `application/usecase` package exposes the core operations such as `ProcessInStoreSale`, `ProcessOnlineSale`, and `AddStock`, which mirror the scenario’s business verbs. The `domain` layer holds entities (`Bill`, `Item`, `StockBatch`), value objects (`Money`, `ItemCode`), and repository abstractions that define the system’s core invariants. The `infrastructure` layer provides JDBC implementations, event handling, and data access (`JdbcItemRepository`, `JdbcStockBatchRepository`, `JdbcTransactionManager`), while the `presentation` layer defines the CLI, commands, and printing responsibilities (`InStoreSaleCommand`, `BillPrinter`).

Dependency inversion is enforced by keeping repositories as interfaces in the domain and injecting their JDBC implementations from the application’s composition root (`ApplicationContext`). For example, `ProcessOnlineSale` depends on `ItemRepository`, `BillRepository`, and `StockBatchRepository` interfaces, while `ApplicationContext` provides `JdbcItemRepository`, `JdbcBillRepository`, and `JdbcStockBatchRepository` instances. This allows the use cases and domain model to remain stable regardless of persistence technology and enables the test suite to replace dependencies with in‑memory or mock implementations without modifying core logic.

### Single Responsibility Principle (SRP)

SRP is evident in the separation between billing, stock movement, and reporting. `ProcessInStoreSale` focuses solely on validating an in‑store transaction, calculating totals, and persisting the bill and transaction record. It does not perform shelf stock reduction directly; that responsibility is delegated to `StockUpdateListener` via a `SaleEvent`. Similarly, `StockManager` only handles stock movement between store and shelf batches, and does not understand billing concerns. Reporting responsibilities are isolated in report classes such as `DailySalesReport` and `ReshelvingReport`, each of which only collects and formats one report type. This separation reduces the scope of each class and makes test failures more localized.

### Open/Closed Principle (OCP)

The reporting subsystem demonstrates OCP through `ReportFactory`, which uses a `Map<String, Supplier<Report>>` to register report creators. New reports (e.g., a new stock or sales report) can be introduced by adding a supplier without modifying existing report classes. Similarly, the stock selection policy is open for extension via `StockSelectionStrategy`: `HybridStockSelectionStrategy` embodies the FIFO/expiry hybrid rule, while `ExpiryFirstStockSelectionStrategy` can substitute it without modifying `StockManager`. This modular design allows behavioral extension without editing established logic.

### Liskov Substitution Principle (LSP)

The system preserves substitutability in strategy and repository abstractions. `HybridStockSelectionStrategy` implements `StockSelectionStrategy` and can be used anywhere that interface is expected, as seen in `StockManager` and its tests. `ExpiryFirstStockSelectionStrategy` extends the hybrid strategy and therefore remains behaviorally compatible. Similarly, JDBC repositories implement their interfaces (`JdbcItemRepository` implements `ItemRepository`, `JdbcBillRepository` implements `BillRepository`), enabling the use cases to operate independently of the concrete persistence mechanism.

### Interface Segregation Principle (ISP)

Repositories are segmented by concern rather than consolidated into a large “data access” interface. `ItemRepository` focuses on item queries, `BillRepository` focuses on bills and serial numbers, and `StockBatchRepository` focuses on batch retrieval and stock totals. This ensures each use case depends only on the operations it actually needs; for example, `RegisterUser` only requires `UserRepository`, while reporting classes use combinations of `BillRepository`, `ItemRepository`, and `StockBatchRepository`. This reduces the need for fat interfaces and limits the impact of changes.

### Dependency Inversion Principle (DIP)

High‑level policies in the use cases depend on abstractions rather than concrete classes. `ProcessOnlineSale` is defined in terms of `ItemRepository`, `BillRepository`, `StockBatchRepository`, `UserRepository`, `DiscountCalculator`, and `TransactionManager` interfaces. The concrete JDBC and calculation implementations (`JdbcTransactionManager`, `PercentageDiscountCalculator`) are wired in `ApplicationContext`. This design enables the use cases to be tested with mocks (`ProcessInStoreSaleUnitTest`) and supports substitution of persistence or transaction strategies without altering the core workflow.

## 4. Design Patterns Justification

**Repository Pattern.** The domain defines repository interfaces such as `ItemRepository` and `BillRepository` to isolate business logic from persistence. `ProcessOnlineSale` and `DailySalesReport` depend on these interfaces, while JDBC classes (`JdbcItemRepository`, `JdbcBillRepository`) encapsulate SQL. This pattern solves the SYOS requirement to support both operational use cases and reports without hard‑coding SQL inside the domain layer.

**Builder Pattern.** `Bill.Builder` constructs immutable `Bill` instances with a fluent API and validation in `build()`. This avoids telescoping constructors and ensures that bills are only created when all mandatory fields (e.g., date, type, items, payment details) are present. For SYOS, this provides a safe, auditable representation of sales.

**Strategy Pattern.** `StockSelectionStrategy` and `HybridStockSelectionStrategy` encapsulate the expiry‑aware batch selection rule. `StockManager` uses the strategy to decide which batch to move or reduce. This isolates complex FEFO/FIFO selection logic from stock movement, which is essential given the scenario’s expiry‑sensitive inventory.

**Observer Pattern.** `EventPublisher`, `SaleEvent`, and `StockUpdateListener` implement an event‑driven update from billing to shelf stock reduction. When `ProcessInStoreSale` completes a bill, it publishes a `SaleEvent`. `StockUpdateListener` reacts by reducing shelf stock via `StockManager`. This decouples sales from stock update mechanics and allows new listeners without modifying the sale use case.

**Decorator Pattern.** `SeasonalHeaderDecorator` extends `BillPrinterDecorator` to add contextual headers and footers around the standard bill. It wraps any `BillPrinter` (such as `StandardBillPrinter`) and augments its output without changing the core formatting logic. This suits SYOS’s requirement for flexible presentation without duplicating printing code.

**Command Pattern.** The CLI is built around `Command` implementations (`InStoreSaleCommand`, `ReportsCommand`, `OnlineSaleCommand`, `StockManagementCommand`) registered in a map by key in `ApplicationContext`. The `CliApplication` invokes commands based on user input, which decouples the menu from command logic and allows new POS operations to be added without altering the CLI loop.

**Template Method Pattern.** `AbstractReport` defines the template for report generation (`generate()` clears data and calls `collectData()`), while subclasses (`DailySalesReport`, `StockReport`, `ReshelvingReport`) implement the data collection. This enforces consistent report behavior while allowing each report to define its own query logic.

**Factory Pattern.** `ReportFactory` centralizes creation of report instances based on a report type string. It wires concrete dependencies (repositories, reshelving calculator, thresholds) and returns the correct report implementation. This simplifies `ReportsCommand` by moving report instantiation logic into a single, maintainable component.

**Singleton Pattern.** `DatabaseManager` ensures a single shared connection pool (`HikariDataSource`) via a thread‑safe double‑checked locking implementation. This pattern guarantees consistent database configuration and avoids resource contention across the application.

**DTO / Value Object Pattern.** `Money` and `ItemCode` encapsulate domain values with validation and immutability. `Money` prevents negative amounts and ensures currency scaling; `ItemCode` standardizes identifiers by trimming and upper‑casing input. These value objects reduce primitive obsession and make billing calculations consistent across the system.

## 5. Clean Testing Strategy

### Testing Philosophy

The test suite is written to be readable and intention‑revealing. Test names express business outcomes (e.g., `shouldProcessInStoreSaleSuccessfully`, `shouldThrowException_When_StockDepleted_Concurrently`), and each test follows a clear Arrange–Act–Assert structure. Integration tests use `TestDatabaseSupport` to reset the database and keep test state deterministic, while unit tests (e.g., `ProcessInStoreSaleUnitTest`) isolate behavior with mocks and controlled expectations. Domain‑level validation is emphasized: tests assert on `Bill` properties, stock totals, and report content rather than on internal SQL or private fields.

### Concurrency Testing

The `ConcurrencyIntegrationTest` provides explicit evidence of thread safety under concurrent load. In `shouldThrowException_When_StockDepleted_Concurrently`, fifty threads are created using `ExecutorService`, and a `CountDownLatch` synchronizes their start so that all threads contend for the same online stock at once. This simulates a rush‑hour burst of online sales. Success and failure counts are recorded with atomic counters, and the test asserts that only five sales succeed when five units are available.

In `shouldKeepStockConsistent_When_MixedTrafficOccurs`, the test creates two concurrent pools of activity: in‑store sales and online sales for the same item. The dual `CountDownLatch` mechanism ensures the operations overlap, forcing simultaneous access to shelf and online stock. The test then asserts exact success and failure counts and validates that shelf, online, and store stock totals align with expected outcomes. These tests are critical for the SYOS scenario because they verify that inventory is protected under contention and that stock levels remain consistent despite concurrent sales.

[INSERT SCREENSHOT OF INITIAL TEST RESULTS HERE]

[INSERT SCREENSHOT OF FINAL TEST RESULTS HERE]

## 6. Conclusion

The SYOS Billing System delivers a clean, concurrent, and maintainable solution to the scenario’s operational problems. Core functional requirements—automated billing, expiry‑aware stock handling, separation of online and in‑store inventory, and comprehensive reporting—are implemented directly through use‑case classes and a rich domain model. Clean Architecture is evident in the separation of domain, application, infrastructure, and presentation responsibilities, with dependency inversion consistently enforced through repository and service interfaces.

SOLID principles are applied with deliberate intent: classes focus on single responsibilities, extension points are introduced via strategies and factories, and high‑level policies remain decoupled from concrete persistence. Design patterns are used judiciously to solve concrete SYOS problems rather than to demonstrate theory. Finally, the test suite validates correctness at both functional and concurrent levels, providing evidence that the system can operate safely during peak usage without sacrificing clarity or maintainability.

Overall, the implementation aligns with academic clean‑code expectations and demonstrates that the SYOS system was designed as an architecture‑first solution rather than a set of ad‑hoc features.
