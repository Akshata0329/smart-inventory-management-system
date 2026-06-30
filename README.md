# Smart Inventory Management System with Express Billing

A clean, professional, and modular Desktop Java Swing application designed for retail inventory management and billing. The system provides real-time stock updates, automated transaction logs, custom low-stock indicators, customer loyalty point tracking, and express customer check-in using QR code image decoding.

This project was built for a hackathon context, emphasizing clean Object-Oriented Programming (OOP) design, the Data Access Object (DAO) pattern, decoupled business logic, and standard Swing UI controls.

---

## Features

1. **Dashboard Interface**
   - Summary statistics for Total Products, Total Customers, Today's Sales, and Low Stock Alerts.
   - Interactive Low Stock card: Clicking it immediately navigates to the Products list, filtered to show only products at or below warning levels.
   - Real-time aggregation of Top Selling Products based on invoice histories.
   
2. **Product Inventory Management (CRUD)**
   - Add, View, Update, and Delete products with fields: Name, Category, Price, Quantity, and Minimum Stock.
   - Search bar filtering by Name or Category.
   - **Low Stock Indicator**: Displays a clear "Health Status" (Healthy, Warning, Critical) for each product based on current quantities.

3. **Customer Management**
   - Register and update customer profiles with phone numbers and loyalty points.
   - Lookup and view a complete customer purchase history in a pop-up window showing previous bills.
   - **Automated QR Code Generation**: Automatically generates a unique QR code PNG image under the `qrcodes/` folder when a customer is registered.

4. **Express Billing & Checkout**
   - Add products by ID with automatic stock validation (checks quantity thresholds and raises warnings/errors).
   - Compute subtotal, apply **GST (18%)**, and compute the grand total automatically.
   - **Express Billing**: Returning customers can check in by uploading/selecting their QR code PNG image. The system decodes the token, verifies the customer, and loads their name and loyalty points instantly.
   - Automatically decrements stock, records transaction log logs, and awards loyalty points (1 point per $10 spent) upon checkout.
   - Instantly refreshes Dashboard, Products list, and Reports without requiring a restart.

5. **Reports Tab**
   - **Inventory Timeline Log**: Chronological logs of all stock additions, sales, and updates.
   - **Dead Stock Analysis**: Identifies products with no sales within a configurable number of days.
   - **Low Stock Alerts**: Displays a comprehensive report listing all warning/critical items needing restock.

---

## Technologies Used
- **Language**: Java 17 or higher
- **UI Toolkit**: Java Swing (standard Look & Feel, no external themes or custom controls)
- **Database**: MySQL Server
- **Database Connectivity**: JDBC (standard `DriverManager.getConnection()`)
- **Libraries**: Google ZXing (Core & JavaSE) for QR code generation and decoding

---

## Folder Structure
```
smart-inventory-system/
├── lib/                             # External library jars (MySQL JDBC Connector, ZXing)
├── src/
│   └── com/
│       └── inventory/
│           ├── model/               # Entity POJOs (Product, Customer, Bill, etc.)
│           ├── dao/                 # Data Access Object Interfaces & JDBC Implementations
│           ├── database/            # Connection manager and schema initializer
│           ├── service/             # Decoupled business logic services
│           ├── ui/                  # JFrame and JPanels (MainFrame, DashboardPanel, etc.)
│           └── utils/               # QR Code utility class
├── db/
│   └── schema.sql                   # MySQL database creation script
├── build/                           # Compiled .class output directory
├── qrcodes/                         # Automatically generated customer QR code PNG files
├── config.properties                # Auto-generated database credentials file
├── download_jars.ps1                # Script to download external JAR dependencies
├── compile.ps1                      # PowerShell script to compile all source files
└── run.ps1                          # PowerShell script to execute the application
```

---

## Database Setup

1. Make sure a local instance of **MySQL Server** is running.
2. The application will attempt to connect using details from the `config.properties` file in the root folder.
3. **Configuration setup**:
   - Copy or rename `config.properties.example` to `config.properties` in the project root directory.
   - Open `config.properties` and edit the credentials with your MySQL Server details:
     ```properties
     db.url=jdbc:mysql://localhost:3306/smart_inventory
     db.user=your_username
     db.password=your_password
     ```
4. **Automation**: When you run the application, the `DatabaseInitializer` will automatically create the `smart_inventory` database (if it doesn't exist), build the 5 tables, and bootstrap **10 Products, 5 Customers, 3 Bills, and corresponding logs** to prepare the system for demonstration immediately!

---

## How to Run

Compile and run the project using PowerShell:

1. **Compile**:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\compile.ps1
   ```
2. **Execute Desktop App**:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1 com.inventory.ui.MainFrame
   ```
3. **Execute Integration Test Suite** (optional CLI check):
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1
   ```

---

## Demo Workflow

1. **Setup**: Adjust credentials in `config.properties`, compile and launch `MainFrame`.
2. **Review Dashboard**: See initial values (Total products, Today's sales, and Low stock count). Note the Top-Selling list.
3. **Check Interactive low stock**: Click the "LOW STOCK PRODUCTS" card on the dashboard. The app will jump to the Products panel displaying only low stock items.
4. **Register Customer**: Go to Customers panel, click **Add Customer** to register a new profile. Note the status bar notification: "Customer registered".
5. **View QR Code file**: Look inside the `qrcodes/` folder in the root directory. You will see a newly generated PNG file for the registered customer.
6. **Express Billing**:
   - Navigate to **Billing** tab.
   - Click **Express Bill (Scan QR)**.
   - Choose the QR code image for your customer from the file dialog.
   - The customer name and loyalty points load instantly!
7. **Conduct Sale**:
   - In Billing panel, search for Product ID `1` ("Wireless Keyboard") and click **Find**.
   - Set Quantity to `2` and click **Add to Cart**. Note the subtotal and GST.
   - Click **Complete Checkout**. Note the popup invoice confirmation and status bar output.
8. **Verify Propagation**:
   - Click the **Dashboard** panel. Values for Total Sales and Stock levels have updated automatically.
   - Click the **Reports** panel and examine the **Inventory Timeline Log** tab. You will see the checkout reduction logged.
   - Search the customer history in the **Customers** panel. The invoice shows up under their record.
