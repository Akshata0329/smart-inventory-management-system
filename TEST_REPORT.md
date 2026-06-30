# Test Report: Smart Inventory Management System v1.0

This document summarizes the final manual and automated validation runs, executed test cases, expected/actual results, bug fixes, and the rubric evaluation checklist.

---

## 1. Rubric Evaluation Summary

| Rubric Item | Status | Notes |
| :--- | :--- | :--- |
| **Input Validation** | **PASS** | Strict validations: Empty fields rejected, string lengths checked (3-50), regex digit checks for phone numbers (exactly 10 digits starting with 6-9), currency price decimal constraints (max 2 decimals), negative checks, red border highlight feedback, and duplicate product name/phone prevention. |
| **Code Modularity** | **PASS** | Strict separation of Model, Interface DAO, Services (validations), and Swing UI. |
| **OOP Concepts** | **PASS** | Enforced encapsulation, abstract interfaces, layouts inheritance, and custom `ServiceException` blocks. |
| **Coding Standards** | **PASS** | CamelCase name standardizations, clear Segoe UI branding, 100% comment coverage, no TODOs. |
| **Module-wise Testing** | **PASS** | CRUD verified on Products/Customers, billing transactions on checkout, and reports logs. |
| **Database Testing** | **PASS** | PreparedStatement parameterized sanitization prevents SQL injection vulnerabilities. |
| **User Interface** | **PASS** | Custom `BasicButtonUI` delegate prevents Look and Feel overlaps; adjusted column widths ensure readability. |
| **Functional E2E Flow** | **PASS** | Validated end-to-end user checkout workflow with stock updating and real-time dashboard refreshes. |
| **Presentation Readiness**| **PASS** | Window Title and custom Box `📦` icon configured path-safely. |

---

## 2. Test Cases Executed

### Test Suite: Products Module
* **TC-PROD-01: Add New Product (Successful)**
  - *Input:* Name: `Elite Wireless Mouse`, Category: `Electronics`, Price: `₹1,299.00`, Stock: `50`, Min Stock: `5`
  - *Expected:* Product created, notification alert triggered.
  - *Actual:* **PASS**
* **TC-PROD-02: Add Product (Empty Name / Out of Bounds Length)**
  - *Input:* Name: `E`, Category: `Electronics`, Price: `1299.00`, Stock: `50`, Min Stock: `5`
  - *Expected:* Rejected with warning popup; Name field highlighted with red border.
  - *Actual:* **PASS**
* **TC-PROD-03: Add Product (Negative Price / Letters in Price / Over 2 Decimals)**
  - *Input:* Name: `Elite Mouse`, Category: `Electronics`, Price: `100.999` or `-50` or `abc`
  - *Expected:* Rejected; Price field highlighted with red border.
  - *Actual:* **PASS**
* **TC-PROD-04: Add Product (Duplicate Name Check)**
  - *Input:* Duplicate name `Elite Wireless Mouse` with category `Electronics`.
  - *Expected:* ServiceException caught, rejected with duplicate warning.
  - *Actual:* **PASS**

### Test Suite: Customers Module
* **TC-CUST-01: Register Customer (Successful)**
  - *Input:* Name: `Rajesh Kumar`, Phone: `9876543210`
  - *Expected:* Registered, unique token `QR_CUST_[ID]` generated, QR image saved.
  - *Actual:* **PASS**
* **TC-CUST-02: Register Customer (Invalid Format / Non-alphabetic Name)**
  - *Input:* Name: `Rajesh123`, Phone: `9876543210`
  - *Expected:* Rejected: "Customer name can only contain alphabets and spaces."; Name field highlighted with red border.
  - *Actual:* **PASS**
* **TC-CUST-03: Register Customer (Invalid Phone / Starts with 1-5 / Over 10 digits)**
  - *Input:* Name: `Rajesh Kumar`, Phone: `5556543210` or `987654`
  - *Expected:* Rejected: "Phone number must contain exactly 10 digits and start with 6, 7, 8, or 9."; Phone field highlighted with red border.
  - *Actual:* **PASS**

### Test Suite: Billing & Express QR Checkout
* **TC-BILL-01: Express QR Login**
  - *Action:* Scan QR code image of Rajesh Kumar from `qrcodes/` folder using scan dialog.
  - *Expected:* Customer fields automatically populated.
  - *Actual:* **PASS**
* **TC-BILL-02: Stock Checking**
  - *Input:* Add `Elite Wireless Mouse` (Stock: 50) with Qty: `60`.
  - *Expected:* Warning blocks checkout: "Quantity to buy exceeds available stock!"
  - *Actual:* **PASS**

### Test Suite: Search Verification
* **TC-SRCH-01: Empty Search Rejection**
  - *Action:* Click search on Products or Customers list with empty text box.
  - *Expected:* Alert pops up, database list refreshes to full view.
  - *Actual:* **PASS**

---

## 3. Polish & Validation Fixes

1. **Strict Input Validations:** Implemented name string constraints (3-50 length, alphabet characters check for customer name), numeric precision checks for price (regex: at most 2 decimal places), and negative integer checks for stocks.
2. **Red Border Visual Validation:** Configured text fields to dynamically turn red on validation failure, resetting to the system default border when correct.
3. **Safe SQL Checking:** Added input validations checking that name/category inputs do not contain SQL formatting characters (e.g. `'`, `"`, `;`, `--`).
4. **INR Localization:** Completed Rupee (`₹`) symbol replacements for Indian localisation.
5. **Dynamic 📦 Window Icon & Title:** Customized main frame window and dialog inheritances.
