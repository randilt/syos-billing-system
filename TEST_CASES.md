# SYOS Billing System – Manual Test Cases (CLI)

This document provides a **complete, step-by-step manual test plan** for validating the SYOS Billing System via the CLI. It is written so a non-developer can follow it.

---

## 1) Prerequisites

- MySQL is running and reachable on `localhost:3306`.
- Database `syos_billing` exists.
- Migrations are applied automatically on app start.
- Environment variables are set (if credentials differ from defaults):

```bash
export SYOS_DB_URL="jdbc:mysql://localhost:3306/syos_billing?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export SYOS_DB_USER="root"
export SYOS_DB_PASSWORD="root"
```

---

## 2) Starting the CLI

Run the application (from IDE or Maven). You should see a menu:

```
=== MAIN MENU ===
1. In-Store Sale
2. Online Sale
3. Reports
4. Register User
5. Exit
```

---

## 3) Seed Data Reference

These items are seeded in the database (from migrations):

| Item Code | Name         | Price |
| --------- | ------------ | ----- |
| APPLE001  | Red Apples   | 2.50  |
| BREAD001  | White Bread  | 3.00  |
| MILK001   | Fresh Milk   | 4.50  |
| EGG001    | Chicken Eggs | 5.00  |
| RICE001   | Basmati Rice | 8.00  |

---

## 4) Manual Test Cases

Each test case includes steps and expected results.

### ✅ Registration

**TC-REG-01 – Register user (valid)**

- **Steps**:
  1. Select `4` (Register User)
  2. Enter `john_doe`
  3. Enter `john@example.com`
- **Expected**: A new user ID appears like `USER-000001`.

**TC-REG-02 – Register user (blank username)**

- **Steps**:
  1. Select `4`
  2. Leave username empty
  3. Enter any email
- **Expected**: Error “Username cannot be null or empty”.

**TC-REG-03 – Register user (blank email)**

- **Steps**:
  1. Select `4`
  2. Enter any username
  3. Leave email empty
- **Expected**: Error “Email cannot be null or empty”.

---

### ✅ In‑Store Sales

**TC-IS-01 – In-store sale (single item)**

- **Steps**:
  1. Select `1`
  2. Enter `APPLE001`
  3. Quantity `2`
  4. Type `done`
  5. Cash `10`
- **Expected**: Bill printed, change shown, transaction type is IN_STORE.

**TC-IS-02 – In-store sale (multiple items)**

- **Steps**:
  1. Select `1`
  2. Enter `APPLE001` qty `2`
  3. Enter `BREAD001` qty `1`
  4. Type `done`
  5. Cash `20`
- **Expected**: Bill printed with 2 items, totals correct.

**TC-IS-03 – Insufficient cash**

- **Steps**:
  1. Select `1`
  2. Enter `APPLE001` qty `2`
  3. Type `done`
  4. Cash `1`
- **Expected**: Error “Insufficient cash”.

**TC-IS-04 – Invalid item code**

- **Steps**:
  1. Select `1`
  2. Enter `INVALID001` qty `1`
  3. Type `done`
  4. Cash `10`
- **Expected**: Error “Item not found”.

**TC-IS-05 – No items**

- **Steps**:
  1. Select `1`
  2. Type `done`
- **Expected**: Error “No items provided”.

---

### ✅ Online Sales

**TC-ON-01 – Online sale (valid)**

- **Precondition**: User exists from registration.
- **Steps**:
  1. Select `2`
  2. Enter valid `USER-00000X`
  3. Enter `MILK001` qty `1`
  4. Type `done`
- **Expected**: Bill printed, transaction type is ONLINE.

**TC-ON-02 – Invalid user**

- **Steps**:
  1. Select `2`
  2. Enter `INVALID_USER`
  3. Enter `MILK001` qty `1`
  4. Type `done`
- **Expected**: Error “User not found”.

**TC-ON-03 – Invalid item**

- **Steps**:
  1. Select `2`
  2. Enter valid user
  3. Enter `INVALID001` qty `1`
  4. Type `done`
- **Expected**: Error “Item not found”.

---

### ✅ Reports

**TC-RPT-01 – Daily Sales (All)**

- **Steps**:
  1. Select `3`
  2. Choose `1`
- **Expected**: Daily sales report printed (All).

**TC-RPT-02 – Daily Sales (In‑Store)**

- **Steps**:
  1. Select `3`
  2. Choose `2`
- **Expected**: In‑store only report.

**TC-RPT-03 – Daily Sales (Online)**

- **Steps**:
  1. Select `3`
  2. Choose `3`
- **Expected**: Online only report.

**TC-RPT-04 – Reshelving Report**

- **Steps**:
  1. Select `3`
  2. Choose `4`
- **Expected**: Reshelving quantities shown.

**TC-RPT-05 – Reorder Report**

- **Steps**:
  1. Select `3`
  2. Choose `5`
- **Expected**: Reorder suggestions shown.

**TC-RPT-06 – Stock Reports**

- **Steps**:
  1. Select `3`
  2. Choose `6`, `7`, `8`
- **Expected**: Store/Shelf/Online stock reports printed.

**TC-RPT-07 – Bill Report**

- **Steps**:
  1. Select `3`
  2. Choose `9`
- **Expected**: Bill report printed.

---

### ✅ General CLI Behavior

**TC-CLI-01 – Invalid main menu choice**

- **Steps**: Enter `99` in main menu
- **Expected**: “Invalid choice. Please try again.”

**TC-CLI-02 – Exit**

- **Steps**: Enter `5`
- **Expected**: App exits cleanly.

---

## 5) Optional Concurrency Check (Manual)

If you want to stress concurrency manually:

1. Open two terminals.
2. Run the app in both.
3. Use the same item with very low stock (e.g., 1 unit).
4. Submit online sales simultaneously.

**Expected:** Only one succeeds; stock never becomes negative.

---

## ✅ Completion Criteria

You can consider the system fully verified if:

- All test cases above pass.
- No crashes occur.
- Errors are handled cleanly with user-friendly messages.
- Reports produce valid results after sales.
