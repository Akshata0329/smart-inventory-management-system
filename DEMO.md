# Smart Inventory Management System - Hackathon Demonstration Script

This is a step-by-step guide for presenting a **3-minute live demonstration** of the application. It highlights the core design, business features, and technical details to impress judges.

---

## Preparation
1. Compile the application and ensure `config.properties` has correct local MySQL coordinates.
2. Launch the application:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1 com.inventory.ui.MainFrame
   ```
3. Ensure the `qrcodes/` folder is visible next to the application window.

---

## Demo Script (3-Minute Run)

### **Step 1: Introduction & Dashboard (45 seconds)**
* **Speaker Script**:
  > "Hello judges! We present the Smart Inventory Management System with Express Billing. Our goal is to solve standard retail stock problems with practical business features. Let's look at the main Dashboard.
  > The system automatically bootstrapped our database with 10 sample products, 5 customers, and 3 invoices. Here you see our Total Products, Customers, Today's Sales, and Low Stock Alerts. 
  > At the bottom of our screen, we have a Status Bar that provides non-intrusive runtime feedback, keeping the UI clean.
  > Let's look at this Low Stock card indicating 3 items are warning/critical. If I click this card, the system navigates me to the Products screen and filters it to show only those items requiring immediate restocking."

### **Step 2: Product & Customer Management (45 seconds)**
* **Action**:
  1. Click **Clear** on the Search bar in the Products panel to show all products again. Show the columns, highlighting the "Health Status" column (Healthy, Warning, Critical).
  2. Go to the **Customers** panel.
  3. Click **Add Customer**, enter name `Bruce Wayne` and phone `9999911111`, then click **Save**.
* **Speaker Script**:
  > "In our Products inventory list, we've implemented an Inventory Health metric that flags items as Healthy, Warning, or Critical based on thresholds.
  > In our Customer directory, we manage loyalty points and invoice history. Let's register a new customer: Bruce Wayne.
  > As soon as the customer is registered, our service layer does two things: it inserts the profile into MySQL, and it calls the ZXing QR utility to generate a unique, scannable QR Code PNG in our local directory. 
  > Let's check our local folder... and there it is: `cust_6.png` has been created."

### **Step 3: Express Billing via QR Scan (45 seconds)**
* **Action**:
  1. Go to the **Billing** panel.
  2. Click **Express Bill (Scan QR)**.
  3. Navigate to the `qrcodes/` directory in the file dialog and select `cust_6.png` (or any bootstrapped customer, e.g. `cust_1.png` for Alice Johnson). Click Open.
  4. The UI automatically populates Phone, Name (Bruce Wayne), and Loyalty Points (0).
  5. In Product ID, enter `1` (Wireless Keyboard) and click **Find**.
  6. Set Quantity to `2` and click **Add to Cart**.
  7. In Product ID, enter `4` (USB-C Hub) and click **Find**.
  8. Set Quantity to `1` and click **Add to Cart**.
  9. Click **Complete Checkout**. Dismiss the invoice popup.
* **Speaker Script**:
  > "Now, Bruce Wayne comes to checkout. Instead of typing his phone number, we use our Express Billing feature. We click 'Express Bill', select his generated QR code image, and his details are decoded and loaded instantly.
  > Next, we add products to the cart. We find Product ID 1 (Wireless Keyboard), add 2 units, and add 1 unit of Product ID 4.
  > The system validates stock levels, computes the subtotal, adds 18% GST, and prepares the checkout.
  > We click 'Complete Checkout'. The sale commits in a single operation: it deducts the stock, increments Bruce's loyalty points by 9 points (1 point per $10 spent), and registers the transaction."

### **Step 4: Real-time Propagation & Reports (45 seconds)**
* **Action**:
  1. Go to **Dashboard** panel. Show that Today's Sales has increased and stock values adjusted.
  2. Go to **Reports** panel. Show the **Inventory Timeline Log** tab. You'll see the entry: `SALE (Bill #4)` with previous and new quantities.
  3. Open the **Dead Stock Analysis** tab. Set threshold to `30` days, and click **Analyze Dead Stock**. Show results.
* **Speaker Script**:
  > "Immediately after checkout, the views update without restarting. The Dashboard shows the adjusted sales total.
  > In our Reports panel, we have a complete Inventory Timeline that records stock additions and sales. Under the Dead Stock Analysis tab, managers can identify items with zero sales in the last 30 days to optimize cache/shelf space.
  > Our code is structured cleanly under standard OOP principles, using the DAO pattern to separate data operations from business logic. Thank you, and we'd love to take your questions!"

---

## Key Highlights for Judges
- **OOP Decoupling**: Service layer handles validations and alerts; DAO layer handles raw statements; UI handles widgets.
- **Fail-Safe Robustness**: UI panels catch database communications link failures gracefully, setting warning messages in the status bar instead of crashing.
- **Zero Configuration**: Database creation and demo data bootstrapping are completely automated on startup.
- **Seamless Express Flow**: Registration triggers image generation; Checkout triggers image lookup.
