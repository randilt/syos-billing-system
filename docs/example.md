Table of Contents
Table of Figures 4

1. Introduction 5
   1.1 Background 5
   1.2 Problem Statement 5
   1.3 Objectives 5
   1.4 Scope and Limitations 6
2. Critical Scenario Analysis 7
   2.1 Existing System Analysis 7
   2.2 Proposed System Overview 7
3. Core Components 9
   3.1 User Management 9
   3.2 Product Catalog 9
   3.3 Inventory Management 9
   3.4 Billing Module 9
   3.5 Shopping Cart 9
   3.6 Payment Processing 9
   3.7 Report Generation 9
   3.8 Security Module 10
4. Non-Functional Requirements 11
   4.1 Performance 11
   4.2 Reliability 11
   4.3 Scalability 11
   4.4 Security 11
   4.5 Usability 11
   4.6 Maintainability 11
5. System Architecture & Design 12
   5.1 ER Diagram 12
   5.2 Class Diagram 13
   5.3 Use Case Diagram 14
   5.4 Activity Diagram 15
   5.4.1 Counter Checkout 15
   5.4.2 Online Checkout 16
   5.4.3 SYOS Inventory Deduction (FEFO / FIFO Strategy) 17
   5.5 Sequence Diagram 18
6. Design Pattern Implementation 19
   6.1 Repository Pattern 19
   6.1.1 Purpose 19
   6.1.2 Implementation Context 19
   6.1.3 Justification 20
   6.1.4 Benefits Gained 20
   6.2 Dependency Injection (Manual) 21
   6.2.1 Purpose 21
   6.2.2 Implementation Context 21
   6.2.3 Justification 22
   6.2.4 Benefits Gained 22
   6.3 Use Case Pattern 23
   6.3.1 Purpose 23
   6.3.2 Implementation Context 23
   6.3.3 Justification 24
   6.3.4 Benefits Gained 24
   6.4 Strategy Pattern 25
   6.4.1 Purpose 25
   6.4.2 Implementation Context 25
   6.4.3 Justification 26
   6.4.4 Benefits Gained 26
   6.5 Value Objects Pattern 26
   6.5.1 Purpose 26
   6.5.2 Implementation Context 26
   6.5.3 Justification 28
   6.5.4 Benefits Gained 29
   6.6 Factory Pattern 29
   6.6.1 Purpose 29
   6.6.2 Implementation Context 29
   6.6.3 Justification 30
   6.6.4 Benefits Gained 30
   6.7 Command Pattern 31
   6.7.1 Purpose 31
   6.7.2 Implementation Context 31
   6.7.3 Justification 31
   6.7.4 Benefits Gained 32
   6.8 Service Layer Pattern 32
   6.8.1 Purpose 32
   6.8.2 Implementation Context 32
   6.8.3 Justification 34
   6.8.4 Benefits Gained 34
   6.9 State Pattern (future implementation) 35
   6.9.1 Purpose 35
   6.9.2 Justification 35
   6.9.3 Benefits Gained 35
   6.10 State Pattern (future implementation) 35
   6.10.1 Purpose 35
   6.10.2 Justification 35
   6.10.3 Benefits Gained 36
7. Adherence to SOLID Principles 37
   7.1 Single Responsibility Principle (SRP) 37
   7.2 Open/Closed Principle (OCP) 37
   7.3 Liskov Substitution Principle (LSP) 38
   7.4 Interface Segregation Principle (ISP) 38
   7.5 Dependency Inversion Principle (DIP) 39
8. Adherence to Clean Architecture 40
   8.1 Layer Breakdown Based on Project Structure 40
   8.1.1 Entities (Enterprise Business Rules) 40
   8.1.2 Use Cases (Application Business Rules) 41
   8.1.3 Interface Adapters 41
   8.1.4 Frameworks & Drivers 42
   8.2 Dependency Rule Enforcement 42
   8.3 Clean Code Practices 42
9. Architectural Decisions 44
   9.1.1 Transaction & Data-Access Design 44
   9.2 Structured Product Code (SKU) Scheme 45
   9.3 Payment Strategy & Validation 46
   9.4 Inventory Model, Locations & Audit Trail 47
   9.5 Bill Number Generation 48
   9.6 Validation via Value Objects 49
   9.7 Discount & Batch Policies via Strategy 49
10. Testing Strategy 50
    10.1 Test Coverage 51
    10.1.1 Test Coverage Report 51
    10.1.2 Test Pass / Fail 52
    10.1.3 Sample Test Cases 53
11. GitHub Link 55
12. Conclusion 55
13. Appendix 55

Table of Figures
Figure 1- ER Diagram 12
Figure 2 - Class Diagram 13
Figure 3 - Use Case Diagram 14
Figure 4 - Activity Diagram (Counter Checkout) 15
Figure 5 - Activity Diagram (Online Checkout) 16
Figure 6 - Activity Diagram (Inventory Deduction (FEFO / FIFO Strategy)) 17
Figure 7 - Sequence Diagram 18
Figure 8 - ProductRepository (Repository Pattern) 19
Figure 9 - JdbcProductRepository (Repository Pattern) 20
Figure 10 - CategoryRepository (Dependency Injection) 21
Figure 11 - JdbcCategoryRepository (Dependency Injection) 22
Figure 12 - CheckoutUseCase (Use Case Pattern) 23
Figure 13 - CheckoutUseCase (Use Case Pattern) 24
Figure 14 - AbstractBatchStrategy (Strategy Pattern) 25
Figure 15 - CheckoutUseCase (Strategy Pattern) 26
Figure 16 - Money (Value Objects Pattern) 27
Figure 17 - Quantity (Value Objects Pattern) 27
Figure 18 - Code (Value Objects Patterns) 28
Figure 19 - Currency (Value Objects Pattern) 28
Figure 20 - App (Factory Pattern) 30
Figure 21 - App (Command Pattern) 31
Figure 22 - CashierMenu (Command Pattern) 31
Figure 23 - AvailabilityService (Service Layer Pattern) 33
Figure 24 - AvailabilityService (Service Layer Pattern) 34
Figure 25 - CheckoutUseCase 45
Figure 26 – ProductManagmentUseCase 46
Figure 27 – CardDetails 47
Figure 28 - BillNumberService 48
Figure 29 - Test Coverage 52
Figure 30 - Test Pass/Fail 52
Figure 31 - CheckoutUsecaseTest 53
Figure 32 - JdbcProductRepositoryTest 53
Figure 33 - AvailabilityServiceTest 54
Figure 34 - Manager Menu 55
Figure 35 - Cashier Menu 55
Figure 36 - Online Customer Menu 56
Figure 37 - Final Bill Preview 56
Figure 38 - Stock Transfer (Manager) 57
Figure 39 - JUnit/Mockito + Java 24 incompatibility 57

    1. Introduction
        1.1 Background

SYOS POS is a compact point-of-sale and household inventory management system. It maintains a single inventory divided among three locations: MAIN_STORE (warehouse), SHELF (counter), and WEB (online). It also enables cashier to bill consumers at the counter (cash) and supports an online purchase flow (card). FEFO (earliest expiry first) and FIFO are used to deduct stock, which is tracked by batches. Reports on low stock and daily sales are visible to managers.

        1.2 Problem Statement

The way sales and inventory are currently handled is manual and unreliable. When updating inventory or charging consumers, cashiers and management encounter errors and delays. The lack of an automated system to choose products from the right batch may result in the sale or disposal of expired goods. Customers may order things that aren't genuinely available because the main store's stock, shelves, and online aren't connected correctly. Important reports including sales summaries, low-stock alerts, and reshelving requirements are also not readily available to managers. Daily operations are sluggish, prone to mistakes, and challenging to expand for upcoming internet sales because of these issues.

        1.3 Objectives

Designing and implementing a clean, extendable, and maintainable enterprise-grade solution that tackles SYOS's operational bottlenecks is the aim of this project.

    • Create and put into use a POS system that accurately represents SYOS's daily operations while maintaining clean architecture and concern separation.
    • Use SOLID design techniques and object-oriented principles to improve code readability, decrease coupling, and boost maintainability among system components.
    • Make use of suitable design patterns to encourage system behavior that is flexible, reusable, and scalable.
    • Create a thorough set of clean tests to guarantee reliability, check functionality, and permit safe refactoring.
    • Provide a codebase that is clear, well-documented, and demonstrates how clean coding practices are used in real-world scenarios.
    • Unit testing (JUnit5/Mockito) for policies, availability, and use cases, repositories, services.

        1.4 Scope and Limitations

Development of a CLI-based Point of Sale (POS) and Inventory Management System utilizing standard design patterns and clean architecture is the aim of this project.

The system will support:
• Provide a unified stock system with three locations: MAIN_STORE, SHELF, WEB.
• Support two checkout channels:
◦ Counter checkout (cash, change calculation, printed/saved bill).
◦ Online purchase (card validation: 16-digit number, 3-digit CVV, future expiry; no gateway).
• Track stock by batches and deduct using FEFO → FIFO automatically.
• Enable stock transfers from MAIN_STORE to SHELF/WEB and keep an audit trail.
• Generate bill serial numbers, save every bill, and keep totals, discounts, cash, and change.

Currently, features like GUI interfaces, external frameworks, third-party integrations, and distributed multi-user capabilities are not included in this scope.

    2. Critical Scenario Analysis

        2.1 Existing System Analysis
    • Manual Billing Method: At checkout, SYOS staff members manually enter item codes and quantities, compute totals, and produce handwritten invoices.

    • Inventory Tracking Gaps: Occur when stock levels in the MAIN_STROE, WEB, and SHELVES are not in sync, leading to confusion.

    • Out-of-Stock Problems: Customers occasionally make requests for items that aren't available at all.

    • Managerial Challenges: Manual report preparation by managers takes a lot of time and is prone to errors.

    • No Web Support: Clients are unable to browse products, log in, or make purchases online.

    • Error-Prone Operations: Efficiency is decreased by human error in stock changes and billing.

        2.2 Proposed System Overview

    • Computerized Point of Sale System: Implement an online and cashier digital system.

    • Centralized Inventory: After being added to the MAIN STORE, all incoming inventory is dispersed to the SHELVES and WEB.

    • Automated Stock Check: The system alerts management to shortages and confirms item availability across locations.

    • Web User Access: To safely shop online, customers can register or log in.

    • Product Search: Users can search items by category or name.

    • Shopping cart Feature: Prior to checking out, customers can add, view, or remove items from their shopping cart.

    • Automated Reports: Daily sales, low stock, reshelving, and reorder requirements are all tracked in real time for managers.

























    3. Core Components

        3.1 User Management
    • Enables managers and cashiers to safely log in.
    • Offers web user login and registration.
    • Preserves positions (manager, customer, and cashier).
        3.2 Product Catalog
    • Keeps track of product information (name, price, category, and code).
    • Facilitates product searches by category or name.
    • Updates product details as necessary.
        3.3 Inventory Management
    • Monitors inventory on the web, shelves, and main store.
    • Uses FEFO and FIFO techniques to manage batches.
    • Manages location transfers (Main → Shelf/Web).
        3.4 Billing Module
    • Facilitates the cashier checkout process.
    • Offers a card-paying online checkout.
    • Creates both the pre-bill and the final bill for clients.
        3.5 Shopping Cart
    • After logging in, it allows users to add products.
    • Permits products to be seen or removed prior to checkout.
    • Assures that the goods in the cart accurately reflect the current stock level.
        3.6 Payment Processing
    • Verifies the card's information (16-digit number, CVV, expiration date).
    • Oversees cash payments at the register.
    • Guarantees safe transaction processing.
        3.7 Report Generation
    • Gives management access to sales reports.
    • Produces reorder < 50 reports and low-stock notifications.
    • Provides bill summary reports and reshelving services.
        3.8 Security Module
    • Passwords and private information are encrypted.
    • Verifies user input during checkout and during login.
















































    4. Non-Functional Requirements

        4.1 Performance
    • The system should respond quickly to user actions.
    • Checkout and search operations must complete within seconds.
        4.2 Reliability
    • The system should work without crashes during daily operations.
    • Data (sales, stock, users) must not be lost during failures.
        4.3 Scalability
    • The system should support more products, users, and locations in the future.
    • Can handle both in-store and online operations as demand grows.
        4.4 Security
    • User passwords must be stored in encrypted form.
    • Card payment details must be validated securely.
    • Only authorized staff (cashier, manager) can access sensitive features.
        4.5 Usability
    • CLI menus should be simple and easy to navigate for staff.
    • Web users should find product search and checkout straightforward.
        4.6 Maintainability
    • The code should follow clean architecture for easy updates.
    • Bugs should be easy to identify and fix.











    5. System Architecture & Design

A collection of organized design diagrams that provide a thorough visual overview of the system's behavior, structure, and data flow are offered to complement the technical breakdown of the system.
5.1 ER Diagram

Figure 1- ER Diagram

Link for ER Diagram - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/EWcdsQphJcpHryKHXtBoVrcBaXgAsHFsXiEk7tISn9Vvvg?e=9UUhUT
5.2 Class Diagram

Figure 2 - Class Diagram
Link for Class Diagram - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/ET91E5GLkh1LgsVMv4ph7wcBp7xBGoOU4eoPqyUXW39pJg?e=75Tgzd
5.3 Use Case Diagram

Figure 3 - Use Case Diagram

Link for Use Case Diagram - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/EeVnp-Nek5xDmkMeuvngyU0BvnA_n7cmEKov2ilyRr61QQ?e=RCTLwo
5.4 Activity Diagram
5.4.1 Counter Checkout

Figure 4 - Activity Diagram (Counter Checkout)
Link for Counter Checkout - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/EYPjY3AJ6FNDv1r4nAJUIlkBGZh47m7rneEhLz2NUIj2mQ?e=RiBqkc
5.4.2 Online Checkout

Figure 5 - Activity Diagram (Online Checkout)
Link for Online Checkout - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/EX0XOso2WkpNqU8Rx9qT9WsBwWiT8NJMd6YBhleO_xCMHw?e=O6ywnt
5.4.3 SYOS Inventory Deduction (FEFO / FIFO Strategy)

Figure 6 - Activity Diagram (Inventory Deduction (FEFO / FIFO Strategy))

Link for Inventory Deduction - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/EbaucBX0KVtCrYP32J1eYRABGEBO6cFmxoUcL2_fB833sw?e=09xcQl
5.5 Sequence Diagram (Counter Checkout)

Figure 7 - Sequence Diagram

Link for Sequence Diagram - https://apiitlk-my.sharepoint.com/:i:/g/personal/cb011374_students_apiit_lk/ESlysAd9VyxFoIAoxus4U5wBkxQk70gJP8cppwAVi_NWDA?e=4FrUf8

    6. Design Pattern Implementation

Design patterns have been used to make sure the system's architecture is modular, expandable, and maintained. These patterns, which adhere to SOLID principles and clean design, were selected in light of the particular difficulties presented by the domain. A different architectural or behavioral goal is served by each design pattern covered in this chapter, such as encouraging concern separation, minimizing tight coupling, or making object creation and interaction simpler. Through adherence to industry best practices, these implementations help create a system that is simpler to test, grow, and manage.

        6.1 Repository Pattern
            6.1.1 Purpose

The repository design hides all database information (SQL, JDBC, connections, transactions, mappings) while providing the application with a single, standard interface for data access. Use cases in SYOS don't know anything about data storage; instead, they work with repository interfaces in domains or repositories (e.g., ProductRepository, BillRepository). Infrastructure/persistence contains actual JDBC implementations (like JdbcProductRepository). This allows storage technology to evolve without affecting the core and maintains the integrity of business logic.

            6.1.2 Implementation Context

Figure 8 - ProductRepository (Repository Pattern)

Figure 9 - JdbcProductRepository (Repository Pattern)
6.1.3 Justification
• Clean Architecture boundary: repositories act as “ports,” so the domain depends on abstractions, not JDBC details.
• Change-friendly: persistence changes more often than business rules; isolating SQL limits blast radius.
• Testability: use cases can be unit-tested with Mockito by mocking repository interfaces; integration tests can swap in H2.
• Performance & safety: tuning SQL, adding indexes, and handling transactions/locking happen in one place, not scattered.
• Future options: switch JDBC → JPA, MySQL → another DB, or add a caching decorator without changing business code.
6.1.4 Benefits Gained
• Easier maintenance: schema/mapping fixes are localized to repositories; fewer regressions.
• Scalability & extensibility: simple to add new queries, repositories, or cross-cutting behaviors (logging, metrics, caching) at the boundary.
• Database independence: core code stays the same whether it’s MySQL in prod or H2 in tests.
• Separation of concerns: business rules remain readable; persistence concerns are encapsulated.

        6.2 Dependency Injection (Manual)
            6.2.1 Purpose

Manual dependency injection is the process of passing a class's requirements through its constructor rather than allowing the class to generate them on its own. Each class in SYOS is given the precise collaborators it requires (e.g., CategoryManagementUseCase(CategoryRepository repo), JdbcCategoryRepository(DataSource ds)), and the entire object graph is constructed in a single location (App.java). Because creation and use are kept apart, classes concentrate on their tasks and are unaware of—or indifferent to—how dependencies are constructed.
6.2.2 Implementation Context

Figure 10 - CategoryRepository (Dependency Injection)

Figure 11 - JdbcCategoryRepository (Dependency Injection)
6.2.3 Justification

This project follows Clean/Hexagonal Architecture, so core code should depend on abstractions (ports), not concrete tools (adapters). Manual DI fits well:
• Lightweight: no Spring container needed
• Explicit: all wiring in one place
• Flexible: swap a JDBC repo for a mock/H2 repo in tests without editing business code
It also keeps lifecycle control (e.g., a single DataSource/pool) and avoids framework overhead or reflection-ideal for a CLI app that may later grow into a web app.
6.2.4 Benefits Gained
• Loose coupling: Classes don’t new their collaborators; they depend on interfaces (DIP).
• Predictable lifecycle & performance: Decide when to create/close shared resources (e.g., DataSource) without heavy containers.
• Single composition root: All construction/config lives in App.java-clear, auditable, and environment-aware.
• Cleaner classes (SRP): Classes focus on behavior, not on locating/building dependencies.

        6.3 Use Case Pattern
            6.3.1 Purpose

Use case classes, such as "Checkout (cash)," "Manage Products," and "Authenticate User," each represent a single business action from the perspective of the user. While remaining separate from the CLI and database specifics, each use case coordinates domain objects and repositories to accomplish that task. After processing basic inputs and applying business rules (discounts, batch strategy, bill numbering, validation, transactions), it either returns an error or a result (e.g., a bill).
6.3.2 Implementation Context

Figure 12 - CheckoutUseCase (Use Case Pattern)

Figure 13 - CheckoutUseCase (Use Case Pattern)
6.3.3 Justification
The system's supported explicit operations are exposed by the application layer. Infrastructure adapters (JDBC, events) are injected behind interfaces, while CLI adapters call those actions without being aware of the internals. By making use cases first-class objects, the system can easily adapt to new CLIs, databases, and strategies without having to rewrite its basic logic. It also creates clear boundaries and maintains rules cohesive.
6.3.4 Benefits Gained
• Single Responsibility (SRP): Every class has a single responsibility (SRP) - for example, CheckoutUseCase just manages checkout.
• Reusability across UIs: no business logic is duplicated; the same use cases are called by the CLI.
• Transaction safety: A use case (such as save bill + deduct inventory) can begin, commit, and rollback as a single atomic unit.
• Extensibility: It's simple to add new use cases or rules (like a batch strategy or discount) without affecting existing ones.

        6.4 Strategy Pattern
            6.4.1 Purpose

Switching algorithms behind a stable interface is possible using the Strategy pattern. That's why SYOS uses a checkout code that doesn't care how a discount is calculated (no discount vs. percentage) or how stock is subtracted (FEFO vs. FIFO). The use case simply makes an interface call, and each rule is a member of its own class. This eliminates large if/else blocks and maintains a straightforward checkout process even when rules change.
6.4.2 Implementation Context

Figure 14 - AbstractBatchStrategy (Strategy Pattern)

Figure 15 - CheckoutUseCase (Strategy Pattern)
6.4.3 Justification
Variable business rules are present in SYOS: promotions can switch from "no discount" to "5% off" without affecting the fundamental checkout logic, and the retailer may deduct from SHELF using one policy and from WEB using another. The CheckoutUseCase is kept closed for alteration but open for extension by describing these rules as strategies (BatchSelectionStrategy with FefoStrategy / FifoStrategy, and DiscountPolicy with NoDiscount / PercentDiscount). New policies can be added without running the risk of payment, billing, or inventory code regressions, and each algorithm becomes independently testable and deployable.

            6.4.4 Benefits Gained
    • Open–Closed compliance: Add a new policy (e.g., FixedAmountDiscount, “Least-Cost Batch”) by creating a class; no edits to checkout flow.
    • Reusability: Strategies are shared by cash and web checkout, preventing duplication.
    • Lower risk of bugs: Changing or tuning one algorithm does not affect unrelated parts of the system.



        6.5 Value Objects Pattern
            6.5.1 Purpose

Small domain concepts are modelled by Value Objects based on their worth rather than their identity. They compare using their contained value or values, are unchangeable, and validate themselves upon construction. Money, Quantity, Code, and Currency in SYOS make the domain language precise and clear while safeguarding important business data against unintentional misuse (such as combining cents and rupees or passing a random string in place of a product code).
6.5.2 Implementation Context
• Location: domain/shared/
◦ Money – encapsulates amounts (in cents/BigDecimal) and arithmetic (plus, minus, times) with 2-dp rounding.
◦ Quantity – encapsulates non-negative counts with guarded operations.
◦ Code – uppercases/normalizes and validates product/category codes.
◦ Currency – utilities for formatting amounts in the system currency.
• Used by: domain entities (Product, BillLine, etc.), repositories (signatures like findByCode(Code code)), and pricing/policies.

Figure 16 - Money (Value Objects Pattern)

Figure 17 - Quantity (Value Objects Pattern)

Figure 18 - Code (Value Objects Patterns)

Figure 19 - Currency (Value Objects Pattern)

            6.5.3 Justification
    • Avoids the primitive obsession anti-pattern (sprinkling String, int, BigDecimal everywhere).
    • Centralizes validation/business rules (e.g., quantity cannot be negative; code cannot be blank), so rules are enforced consistently across the system.
    • Immutability reduces accidental state changes and makes code safer in concurrent flows.
            6.5.4 Benefits Gained
    • Type safety: compile-time protection-methods expecting Code cannot receive an arbitrary String.
    • Thread-safety: immutability makes sharing across threads safe with no extra locking.
    • Readability & intent: domain methods read like business language (Money discount = policy.discountFor(lines); Quantity.plus(...)).

        6.6 Factory Pattern
            6.6.1 Purpose

Centralising the creation and wiring of items is the aim. The entire object graph (repositories → services/use-cases → CLI) is built in one location rather than each class "newing" its own dependencies. This keeps lifecycles, creation rules, and configuration (DB, strategies, and policies) in one convenient location.
6.6.2 Implementation Context
The “factory” is not a separate class. The App.main method acts as the composition root

    • creates the shared DataSource and transaction helper,
    • builds JDBC repositories (JdbcProductRepository, JdbcBillRepository, …),
    • builds services and use cases (AvailabilityService, CheckoutUseCase, …),
    • selects strategies/policies (FEFO/FIFO, discounts),
    • and finally builds the CLI menus that use those use cases.

Figure 20 - App (Factory Pattern)
6.6.3 Justification
This method works well for CLI, Maven, and vanilla Java applications where don't want to deal with the burden of a DI framework. Everything that is instantiated, in what order, and with what configuration (such as changing a repository implementation or FEFO → FIFO) is fully controlled and visible. Additionally, it adheres to Clean Architecture, which removes framework code from inner layers while allowing creation at the outermost layer.
6.6.4 Benefits Gained
• Single source of truth for wiring: whole system by reading one place.
• Loose coupling: classes do not construct their own collaborators; they accept them (constructor injection).
• Easy configuration switches: swap strategies/policies or replace a repository implementation in one line.

        6.7 Command Pattern
            6.7.1 Purpose

A user action (such as "Checkout," "Add product," or "List categories") is wrapped into a single callable unit by the command pattern. Each menu selection has a command that knows how to carry out the operation, rather than menus carrying out business logic directly. As a result, actions become first-class objects that can be later executed, passed around, stored, or logged. In CLI, callables (such as checkoutCLI::run) that are triggered by the menus serve as commands.
6.7.2 Implementation Context

Figure 21 - App (Command Pattern)

Figure 22 - CashierMenu (Command Pattern)
6.7.3 Justification
SYOS offers a variety of actions and menus, including Cashier, Manager, and Web Shop. The UI layer is kept thin and separate from use cases by mapping menu selections to command objects. When the user selects an option in CashierMenu, you just need to invoke the given command. In App.java, wire commands are used once (for example, new CashierMenu(checkoutCLI::run, ds)). This simplifies the process of adding new choices, funnelling all commands through common cross-cutting behaviour (logging, permissions, error handling), reusing the same command from different menus, and even batching or scheduling them if necessary.
6.7.4 Benefits Gained
• Extensibility: Add a new menu option by creating a new command and registering it no need to modify existing menu logic.
• Decoupling: Menus don’t know how a feature works; they only trigger a command. Business logic stays inside use cases.

        6.8 Service Layer Pattern
            6.8.1 Purpose

Business operations that span several domain objects and repositories are grouped and coordinated by the service layer. Services expose explicit methods (such as "get availability across locations," "generate next bill number," and "publish low-stock event") that other layers can call, rather than enclosing orchestration logic inside CLI classes or individual entities. This maintains the CLI small and the domain model rule-focused.
6.8.2 Implementation Context
• AvailabilityService: checks stock at a location, across locations, and performs transfers.
• BillNumberService: issues sequential, unique bill numbers (with transaction safety).
• DiscountService: central place to pick/apply a discount policy.
• MainStoreService: operations tied to MAIN_STORE (receive, allocate, move).
• OrderIdService: generates unique order IDs for web orders.
• ReportService: orchestrates report queries/aggregation for manager views.

These services are constructed in App and injected into use cases like CheckoutUseCase, web/cart flows, and CLI menus.

Figure 23 - AvailabilityService (Service Layer Pattern)

Figure 24 - AvailabilityService (Service Layer Pattern)
6.8.3 Justification
Without a service layer, orchestration logic would seep into CLI code and use cases, creating difficult testing, inconsistent behaviour, and duplication (such as repeated availability checks and numbering rules). By centralising this coordination within services, single-responsibility boundaries are enforced, cross-cutting rules (transactions, retries, numbering, and eventing) can be developed in one location, and Clean Architecture is maintained: use cases establish what needs to be done, and services know how to coordinate it in a safe and reliable manner.
6.8.4 Benefits Gained
• Reusability & consistency: One implementation of availability checks, transfers, discounts, numbering, and events used across cashier and web flows.
• Easier evolution: New policies (e.g., different numbering scope, discount type, or event sink) change in one place.

        6.9 State Pattern (future implementation)
            6.9.1 Purpose

Model processes whose actions vary as they pass through different states (e.g., a web order going from Cart → PendingPayment → Paid → Cancelled). Placing the rules inside the state eliminates large if/else blocks, stops illegal activity in the wrong stage, and facilitates lifecycle extension.
6.9.2 Justification
Web checkout, cancellations, and inventory transfers are examples of SYOS flows that currently display lifecycle-driven rules. Use cases' conditionals will become more brittle when further refunds, partial payments, approvals, or transfer reconciliation are added. The State design makes it safer to incorporate future features without disrupting current pathways by maintaining the coherence, discoverability, and testability of each phase's rules.
6.9.3 Benefits Gained
• Correctness by design: Illegal operations are impossible in the wrong phase.
• Fits Clean Architecture: Domain rules live in the domain; use cases orchestrate, not decide.

        6.10 State Pattern (future implementation)
            6.10.1 Purpose

Keep the specifics of external systems (such as payment gateways, email/SMS, thermal printers, barcode scanners, ERP/CSV imports, OAuth, etc.) hidden behind straightforward, project-specific interfaces called "ports." This enables the primary use cases (charging cards, sending receipts, and printing bills) to communicate in user language, while interchangeable adapters translate to the SDK/API of each vendor.
6.10.2 Justification
Currently, SYOS keeps persistence and core logic apart; external integrations (email receipts, thermal printing, stock imports, online card payments, SSO) will expand. Without an adapter, those specifics compound conditionals and seep into use cases. Define ports and adapters to maintain the architecture's hexagonal shape, with the domain or application at its core and replaceable edges for every integration. This reduces the risk of changes in vendors, protocols, or environments.
6.10.3 Benefits Gained
• Swap vendors without rewriting business logic (Stripe → PayPal; SMTP → SendGrid).
• Isolated failures & clear error mapping from SDK/network exceptions to domain results.
• Futureproofing for web UI, mobile app, or microservice just add new adapters to the same ports.

    7. Adherence to SOLID Principles

        7.1 Single Responsibility Principle (SRP)

Every module and class in the system is made to have a single, obvious justification for changing:

    • Use cases: each class owns one workflow (CheckoutUseCase, ProductManagementUseCase, AuthenticationUseCase).
    • Services: one concern each (BillNumberService = numbering only, AvailabilityService = stock checks/transfers only).
    • Domain objects: Bill handles billing math; Product holds product data; no JDBC or CLI in domain.
    • UI: CashierMenu, ManagerConsole, WebShopMenu focus on menus/IO only (they call use cases; they don’t “do the work”).

Example:
• Printing a bill is not in CheckoutUseCase; it lives in a CLI helper (e.g., BillPrinter). This keeps the use case testable and UI-agnostic.
7.2 Open/Closed Principle (OCP)
The system is closed for changes but open for extensions:

    • Strategies: BatchSelectionStrategy → FefoStrategy, FifoStrategy;
       DiscountPolicy → PercentDiscount, NoDiscount.

Use cases stay the same when you add FixedAmountDiscount.
• Repositories: Can add JpaProductRepository later without changing use cases.

Example:
• New promotion? Create WeekendDiscount implements DiscountPolicy. Wire it in App.java. No edits to CheckoutUseCase.
7.3 Liskov Substitution Principle (LSP)
• Any DiscountPolicy can replace another (e.g., return zero for “no discount,” never null).
• Any BatchSelectionStrategy must deduct accurately and enforce the same invariants (no negative stock, respect location/batches).
• Any Repository obeys the same contracts (e.g., findByCode returns empty when missing, not exceptions).
7.4 Interface Segregation Principle (ISP)
SYOS have different clients (CLI cashier, manager, web flow, services, tests). Each needs a narrow slice of behavior. Segregated interfaces keep code easier to implement, mock, test, and evolve.

    • Repository ports are split by aggregate
        ◦ ProductRepository, CategoryRepository, InventoryRepository, BatchRepository, BillRepository, CartRepository, OrderRepository, UserRepository.
        ◦ Each interface exposes only the methods needed for that aggregate (e.g., findByCode, save, findAll)
    • Focused domain/service interfaces
        ◦ Pricing: DiscountPolicy (only discountFor(lines)).
        ◦ Inventory deduction: BatchSelectionStrategy (only deduct logic).
        ◦ Security: PasswordEncoder (hash/verify only), not mixed with user queries.
    • Reports are separated
        ◦ Individual report faces (e.g., DailySalesReportPort, LowStockReportPort) instead of one “ReportsService” with dozens of methods.
    • CLI command boundaries
        ◦ Cashier vs Manager vs Web menu components call specific use cases (e.g., CheckoutUseCase, ProductManagementUseCase) rather than one giant “ApplicationService”.
    • Future adapters
        ◦ Payments: PaymentPort (charge only).
        ◦ Notifications: ReceiptPort / SmsPort
        ◦ Printing: PrinterPort (print bill).
        7.5 Dependency Inversion Principle (DIP)
    • Use cases (checkout, product management) are the “high-level” policy. They should not know how data is stored or which vendor library is used.
    • Swapping implementations (JDBC → JPA, MySQL → H2, FakePayment → RealPayment) should not force changes to business code.
    • Testing becomes easy: inject mocks/fakes instead of spinning real DBs or networks.

Dependency direction:
CLI

application / usecase depends on domain (entities + interfaces)

infrastructure (JDBC, security, events…) implements

external tech (DB, SDKs)

    8. Adherence to Clean Architecture

Clean Architecture maintains the independence of SYOS's fundamental business principles from user interfaces, databases, and frameworks. The system is divided into layers with stringent dependence restrictions (code only points inward) to achieve this. As a result, the code is simpler to test, modify, and expand, allowing you to subsequently add a web user interface or switch databases without having to redo the business logic.
SYOS follows Clean Architecture by taking the most valuable business rules in domain/, orchestrating activities at application/usecases/, abstracting I/O at cli/ and application/services/, and putting everything else under lock and key behind infrastructure/ and config. Dependencies are only going inward, and manual constructor injection in App. java wires all at the edge. Together with SOLID, and other ‘clean code’ practices (value objects, small interfaces, strategies), such a construct makes the system a breeze to test and easy to extend without destroying business logic.
8.1 Layer Breakdown Based on Project Structure
The system is organized into well-defined layers:

            8.1.1 Entities (Enterprise Business Rules)

Keep the business rules and principles pure. Products, money, batches, and bills are the problem domain that these classes model. They also enforce invariants, such as accurate currency and non-negative values. They have no knowledge of CLI, SQL, or frameworks.

Implementation:
• Folder: domain/
• Core entities: Product, Category, Batch, Bill, BillLine, User, StockLocation
• Value objects: Money, Quantity, Code, Currency (immutable, validated)
• Policies/Interfaces: DiscountPolicy, BatchSelectionStrategy
• Domain events: DomainEvent, LowStockEvent
• Characteristics: No JDBC/CLI imports; business rules only

            8.1.2 Use Cases (Application Business Rules)

Manage a single application action (such as checkout or product management) from the perspective of the user. The workflow is completed by a use case that coordinates entities, policies, and repositories. It has no idea what the CLI looks like or how data is stored.

Implementation:
• Folder: application/usecase/
• Examples:
◦ CheckoutUseCase
◦ ProductManagementUseCase
◦ BatchManagementUseCase
◦ AuthenticationUseCase
• Behavior: Accept input DTOs, apply business rules (e.g., FEFO/FIFO, discounts), call repositories, return results/errors
8.1.3 Interface Adapters
Translate between the outside world and the use cases/entities. Adapters map CLI input to use case requests and map domain results to printable output. Repository interfaces also live at the boundary to keep data access abstract.
Implementation:
• UI adapters: cli/ (e.g., CashierMenu, ManagerMenu, WebShopMenu, CheckoutCLI)
• Repository ports: domain/repository/ (e.g., ProductRepository, BillRepository, InventoryRepository)
• Application services: application/services/ (e.g., AvailabilityService, BillNumberService, ReportService) for reusable orchestration logic.
• Role: Convert input/output formats and call use cases; keep UI/persistence concerns out of the core

            8.1.4 Frameworks & Drivers

Include all external technologies and information, such as the launch/main program, security tools, JDBC code, database driver, and configuration. These "outer ring" components put the interfaces specified in the inner layers into practice.

Implementation:
• DB implementations: infrastructure/persistence/ (e.g., JdbcProductRepository, JdbcBillRepository)
• Security: infrastructure/security/ (e.g., PasswordEncoder implementation)
• Config: config/Db.java, src/main/resources/application.properties, App.java (composition root)
• Characteristic: Tech-specific code lives here; inner layers never import these classes

        8.2 Dependency Rule Enforcement

A solid business code should be the goal of all dependencies. Inner layers are always dependent upon outer layers. This keeps testability intact and ensures that database or framework changes are safe.

    • Inward dependencies only: cli → application → domain
    • Repository rule: Interfaces in domain/repository/; concrete JDBC classes in infrastructure/persistence/
    • Policies injected: BatchSelectionStrategy, DiscountPolicy passed into use cases via constructors
    • Wiring at the edge: App.java creates DataSource, repositories, services, strategies, and injects them (manual DI)
    • No leaks: Use cases/entities do not import JDBC/SDK/CLI types
        8.3 Clean Code Practices

The following practices were consistently applied to keep the codebase maintainable and readable:

    • Single Responsibility: One class, one reason to change (e.g., BillNumberService only numbers; AvailabilityService only checks stock)
    • Error Handling Best Practices: Try-catch blocks are used where necessary without cluttering core business logic.
    • Dependency Inversion: Use cases depend on interfaces; infrastructure implements them; wiring in App.java
    • Immutability: Money, Quantity, Code are value objects to prevent accidental mutations
    • Testability: JUnit/Mockito unit tests at the use-case level (mock repos), integration tests at the adapter level























    9. Architectural Decisions

All of SYOS was formed by a small number of decisions needed in order to make the essential business logic not dependant on databases, CLIs or frameworks. Here’s a short list of the choices that made the biggest impact on how we structure, test and evolve our system in the future.

            9.1.1 Transaction & Data-Access Design

All the transactions in control SYOS is centrilized in one specific Tx helper class. Repositories (for example ProductRepository, BillRepository, Inventory‌​Repository) as such are all stateless mappers - they do not start or commit or cancel a transaction. Instead, only a Connection passed in from the outside is being used by repositories to execute queries.

This design enforces the Clean Architecture boundary between the application layer (use cases) and the infrastructure layer (persistence).

    • Repositories should not control business flow. If a repository decides to start or commit a transaction on its own, it mixes infrastructure concerns (DB connections) with application concerns (when a business action starts/ends).
    • Use cases own business rules. Only the use case knows when multiple repository calls together form a single atomic unit of work. For example:
        ◦ Deduct stock from inventory
        ◦ Create a bill
        ◦ Save bill lines

Implementation:
• If deductStock fails (e.g., not enough quantity), the exception bubbles out, tx.inTx rolls back, and no bill is saved.
• If everything succeeds, the commit happens once, and the DB is left in a consistent state.

Figure 25 - CheckoutUseCase

        9.2 Structured Product Code (SKU) Scheme

All the items in the system are recognized by a SKU (Stock Keeping Unit) structure defined by the Category module.
• A prefix is associated with each category (e.g., BEV for beverages, SNK for snacks).
• The module maintains the next available sequence number withing that category.
• When make a new product, it automatically gets a code like CATPREFIX-####.
◦ Example: BEV-0010 = the 10th beverage entered.

Structured SKU gives precision and focus to product naming. Instead of using a nondescript ID or an auto-increment field in the database, it is:
• Readable: Cashiers and/or manager can easily read categories at a glance.
• Predictable: the codes follow a regular pattern therefore manual entries are more error-free.
• Standard: Provides standardization across all product data for better data cleanliness.
• Report friendly: Reports can be easily sorted by the prefix of category (i.e., all BEV products).

Implementation:
Category module manages sequence:
• Each category entity has fields like:
◦ prefix (e.g., “BEV”)
◦ nextSequence (e.g., 13 → meaning the next product will be BEV-0013).
Product creation uses prefix + sequence:

Figure 26 – ProductManagmentUseCase

Stored centrally:
• Both the product and category tables record the generated SKU.
• Sequence updates are transactionally safe, so no two products share the same code.
9.3 Payment Strategy & Validation
Payment processing is not hardcoded into checkout logic; rather, it is isolated behind a service and strategy border.  
 • Currently, the cashier's CLI checkout process only accepts cash as a payment method.
• The domain model (CardDetails.java) includes card validation with the following fundamental rules:
◦ 16-digit number
◦ 3-digit CVV
◦ expiry check.
Future improvements will include Payment Gateway Integration (such as PayPal, Stripe) to provide flexible and safe online transaction processing.
Implementation:
• Validation is encapsulated in CardDetails.java:
◦ isValidNumber() → ensures card number has 16 digits.
◦ isValidCvv() → ensures CVV has exactly 3 digits.
◦ isValidExpiry() → ensures expiry month/year is valid and in the future.

Figure 27 – CardDetails

        9.4 Inventory Model, Locations & Audit Trail

Batches and locations are modelled in the inventory system to guarantee precise stock management and traceability.
• Batches include the quantity, date of receipt, and expiration date.
• The locations indicate the actual locations of the stock:
◦ MAIN_STORE (bulk storage)
◦ SHELF (retail shelf for immediate sale)
◦ WEB (stock set aside for internet orders)
• A specific STOCK_TRANSFER table, which keeps track of the source location, target location, batch, and quantity transported, logs every movement.

        9.5 Bill Number Generation

The BillNumberService, which creates sequential, scope-aware identifiers (e.g., C-000001 for counter bills, W-000001 for online orders), is where bill numbering is centralised. Atomicity and consistency are ensured by the service's whole operation inside an ongoing transaction.

The service keeps two concurrent transactions from issuing the same number by locking the row with SELECT … FOR UPDATE. Numbering logic is never explicitly managed by repository classes, which stay stateless.

    • Channel consistency: Avoids conflicting or duplicate bill numbers when several checkout processes (counter, web, and future integrations) run concurrently.
    • The sequence increment is never maintained if the transaction rolls back; numbers are only reserved when the transaction commits. This ensures transactional safety.
    • Separation of concerns: generating duty is limited to a particular service, but billing logic consumes numbers.

Figure 28 - BillNumberService
9.6 Validation via Value Objects
Domain invariants are enforced at the time of creation by Value Objects (VOs) like Money, Quantity, and Code, which are the focal point of validation. The system makes sure that improper data—such as negative numbers, distorted codes, or impossible quantities cannot spread past the borders where input initially enters by embedding rules into these objects.

    • Edge correctness: After a Value Object is correctly created, it doesn't need to be checked again because the rest of the system can presume it is legitimate.
    • Cleaner code: Validation is done just once, in the constructor of the VO, rather than all over repositories and services using regex or if (amount 0) checks.
    • Expressive domain model: Ideas such as Quantity and Money represent actual business things rather than merely base types (int, double, string).
        9.7 Discount & Batch Policies via Strategy

The system uses the Strategy Pattern for batch selection and discount rules. Depending on context or settings, the checkout flow selects the best course of action at runtime:
• Discounts: NoDiscount (default), PercentDiscount, and BatchDiscountPolicy.
• Batch selection: FEFO (First-Expire-First-Out, default) or FIFO (First-In-First-Out) when configured.

The rules of business regarding stock rotation and pricing change with time. It delegated to replaceable techniques rather than hardcoding discount formulas or batch deduction algorithms. While additional rules can be implemented separately, this guarantees that the checkout process stays the same.
• DiscountPolicy Interface: Defines a consistent contract (e.g., discountFor(List<BillLine> lines)).
• Concrete Implementations:
◦ NoDiscount → Always returns zero (acts as a null object).
◦ PercentDiscount → Applies a percentage reduction to the total.
◦ BatchDiscountPolicy → Applies discounts tied to specific product batches or promotions.
• BatchSelectionStrategy Interface: Defines how stock is deducted.
◦ FefoStrategy → Deducts from the batch closest to expiry.
◦ FifoStrategy → Deducts from the oldest batch first. 10. Testing Strategy

    1. Scope of Unit Testing

The main focus was on service-layer classes' essential business logic. The testing strategy gave edge cases precedence over common "happy paths" in order to find any defects early and increase resilience.
• Domain Layer: Entities (e.g., Bill, Batch, Money) are tested for business invariants and validation rules.

    • Application Layer: Services (e.g., AvailabilityService, DiscountService, BillNumberService) are verified for orchestration logic.

    • Infrastructure Layer: JDBC repositories and transaction manager are tested with connection handling and persistence scenarios.

    • CLI Layer: Command classes (e.g., CashierMenu, ManagerConsole) are tested to ensure user flows behave correctly in the CLI environment.

    2. Mocking and Isolation

Mockito is used to separate tests from external dependencies.
• While testing services, repositories are mocked.
• Domain-level tests simulate external services and event publishers. Lightweight mocks or stubs are used in JDBC related tests to mimic database behaviour.

This guarantees that unit tests only address business logic and not extraneous issues.

    3. Test-Driven Development (TDD) Approach
    • Validation tests guarantee that invalid states, such as a negative quantity or an invalid card number, are prevented.
    • Concurrency-related tests are incorporated into services such as BillNumberService and CheckoutUseCase to confirm idempotency and stop the creation of duplicate bills.

    4. Assertions, Validation, and Verification
    • Domain Tests: Assert correctness of business rules (DiscountPolicy, BatchSelectionStrategy).
    • Repository Tests: Verify persistence consistency (JdbcBillRepositoryTest).
    • Service Tests: Assert correct orchestration and transactional behavior (AvailabilityServiceTest).
    • Event Tests: Confirm event publishing and handling (ShortageNotifierTest).

    5. Cyclomatic Complexity and Test Granularity
    • The goal of the test design was to encourage more focused, smaller procedures and well-defined roles in order to decrease cyclomatic complexity.
    • By thoroughly testing every branch and decision path, the code stayed modular, made maintenance simpler, and was naturally more testable.

        10.1 Test Coverage
            10.1.1 Test Coverage Report

Coverage analysis gives significant findings:
• Domain Layer: ~95% class/method coverage with high rule validation.
• Infrastructure Layer: ~80% coverage, focused on JDBC mappings and transaction handling.
• Application Layer: ~86% coverage, ensuring orchestration logic is well tested.
• CLI Layer: ~70% coverage, reflecting manual user-flow components.

Figure 29 - Test Coverage

            10.1.2 Test Pass / Fail

Figure 30 - Test Pass/Fail

There were a few test failures during execution, however these were brought on by Mockito and JUnit5 versions not being compatible with Java 24.

            10.1.3 Sample Test Cases

Figure 31 - CheckoutUsecaseTest

Figure 32 - JdbcProductRepositoryTest

Figure 33 - AvailabilityServiceTest

    11. GitHub Link

Link: https://github.com/Alexchamara/SYOS-CLI.git

    12. Conclusion

The creation of the SYOS point-of-sale system serves as an example of how a rational backend may accommodate realistic retail processes while still adhering to long-term engineering objectives.

Maintainable architecture and practical use don't have to conflict because SYOS is a solid platform for growing from CLI-based usage to possible online or cloud extensions.

    13. Appendix

Figure 34 - Manager Menu

Figure 35 - Cashier Menu

Figure 36 - Online Customer Menu

Figure 37 - Final Bill Preview

Figure 38 - Stock Transfer (Manager)

Figure 39 - JUnit/Mockito + Java 24 incompatibility
