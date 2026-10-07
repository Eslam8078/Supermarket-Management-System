# HyperMarket

A professional desktop hypermarket management system built with **Java 17**, **Java Swing**, and **Maven**. The project was refactored from a multi-window, file-driven legacy application into a cleaner layered architecture with role-based access, centralized business rules, safer persistence, and a modern desktop UI.

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-1F6FEB)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Storage](https://img.shields.io/badge/Storage-CSV-4B5563)
![License](https://img.shields.io/badge/License-MIT-22C55E)

## Overview

HyperMarket is a desktop POS and management application designed around two roles:

- **Admin** — manage products, sellers, sales, and dashboard metrics.
- **Seller** — process sales, manage the cart, review orders, and update profile information.

The application uses local CSV persistence for simplicity and portability. It is intentionally dependency-light and runs without an external database or third-party runtime services.

## Highlights

### Authentication & Security
- Role-based login for Admin and Seller.
- Inactive accounts cannot sign in.
- Passwords use **PBKDF2-HMAC-SHA256** with a random salt.
- Password fields use `char[]` rather than plain `String` values where appropriate.

### Product Management
- Create and update products.
- Validate price, quantity, dates, and duplicate IDs.
- Search products quickly from the management screen.
- Activate/deactivate products without physically deleting records.
- Hide inactive products from the seller POS flow.

### Seller Management
- Create and update seller accounts.
- Validate duplicate IDs and required fields.
- Activate/deactivate sellers.
- Change seller credentials from the profile screen.

### POS & Orders
- Add products to a cart without changing inventory prematurely.
- Validate stock again at checkout.
- Calculate subtotal, discount, and final total centrally.
- Automatic **10% discount** for sales of **10,000 EGP or more**.
- Commit inventory changes only after a successful sale.
- Persist completed orders and generate a receipt under `data/receipts/`.

### Dashboard & UX
- Single-window workspace instead of multiple legacy frames.
- Role-aware sidebar navigation.
- Consistent typography, spacing, colors, tables, buttons, cards, and dialogs.
- Searchable management tables with sorting.
- Clear validation and user-facing error messages.

## Screenshots

### Login
![Login](docs/screenshots/login.png)

### Dashboard
![Dashboard](docs/screenshots/dashboard.png)

### Product Management
![Products](docs/screenshots/products.png)

### POS / Order Screen
![Orders](docs/screenshots/orders.png)

## Architecture

The application follows a lightweight layered architecture:

```text
src/supermarket/
├── App.java
│
├── model/
│   ├── Admin.java
│   ├── CartItem.java
│   ├── OrderSummary.java
│   ├── Product.java
│   ├── Seller.java
│   ├── UserRole.java
│   └── UserSession.java
│
├── repository/
│   ├── Csv.java
│   ├── DataStore.java
│   └── PasswordHasher.java
│
├── service/
│   ├── AuthService.java
│   ├── DashboardService.java
│   ├── OrderService.java
│   ├── ProductService.java
│   └── SellerService.java
│
└── ui/
    ├── AppTheme.java
    ├── DashboardPanel.java
    ├── LoginFrame.java
    ├── MainFrame.java
    ├── OrderPanel.java
    ├── ProductManagementPanel.java
    ├── ProfilePanel.java
    ├── SalesPanel.java
    ├── SellerManagementPanel.java
    ├── UiUtils.java
    └── components/
        ├── AppButton.java
        ├── NavButton.java
        ├── RoundedPanel.java
        └── ...
```

Responsibilities are intentionally separated:

| Layer | Responsibility |
|---|---|
| `model` | Domain objects and application state |
| `repository` | CSV persistence, migration, hashing |
| `service` | Business rules, validation, authentication, orders |
| `ui` | Swing screens, components, theme, user interaction |

More detail is available in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Project Structure

```text
HyperMarket/
├── data/                      # Demo CSV data + runtime order persistence
├── docs/
│   ├── screenshots/           # Project screenshots
│   ├── ARCHITECTURE.md        # Architecture overview
│   └── REVIEW.md              # Legacy review and refactor notes
├── src/supermarket/           # Java source code
├── .editorconfig              # Consistent editor settings
├── .gitattributes             # Git text/binary handling
├── .gitignore                 # Build/runtime/IDE exclusions
├── LICENSE
├── README.md
├── build.bat                 # Windows build without Maven
├── run.bat                   # Windows build + run
├── run.sh                    # Linux/macOS build + run
└── pom.xml                   # Maven build configuration
```

## Requirements

- **Java 17 or newer**
- Maven 3.9+ for Maven builds (optional if using the included shell/batch scripts)
- A desktop environment capable of running Java Swing

## Getting Started

### 1. Clone

```bash
git clone https://github.com/<your-username>/hypermarket-java.git
cd hypermarket-java
```

### 2. Run with Maven

```bash
mvn clean package
java -jar target/hypermarket-2.0.0.jar
```

### 3. Run without Maven

#### Windows

```text
run.bat
```

#### Linux / macOS

```bash
chmod +x run.sh
./run.sh
```

## Demo Accounts

The repository includes synthetic demo accounts for portfolio review:

| Role | ID | Password |
|---|---:|---|
| Admin | `100` | `admin123` |
| Seller | `200` | `seller123` |

These credentials are for local demonstration only. Do not reuse them in a production environment.

## Data & Persistence

The application stores runtime state in `data/` using UTF-8 CSV files:

- `admins.csv`
- `sellers.csv`
- `products.csv`
- `orders.csv`
- `receipts/` — generated at runtime and ignored by Git

All demo CSVs are intentionally tracked so a fresh GitHub clone can run immediately with working sample data.

## Legacy Migration

The refactored application can migrate the original text-file format when legacy files are available. The migration layer is kept inside `DataStore` so UI screens do not need to understand the old storage format.

For the original project review and the main issues that were addressed, see [`docs/REVIEW.md`](docs/REVIEW.md).

## Engineering Improvements

Compared with the legacy implementation, the refactor addresses:

- Business logic duplicated across UI classes.
- Direct file I/O inside event handlers.
- Inventory being mutated before checkout.
- Weak input validation and duplicate IDs.
- Plaintext password storage.
- Fragile file replacement using unverified `delete()` / `renameTo()` flows.
- Hard-coded machine-specific library paths.
- Inconsistent naming and generated NetBeans form artifacts.
- Poor separation of responsibilities between presentation, business rules, and persistence.

## Future Improvements

For a production deployment, the natural next steps would be:

1. Replace CSV storage with PostgreSQL or MySQL.
2. Introduce a REST API and a multi-user backend.
3. Add automated unit and integration tests.
4. Add structured logging and audit history.
5. Add inventory reports, receipt printing, and export features.
6. Package the desktop app with a native installer or `jpackage`.

## License

This project is licensed under the [MIT License](LICENSE).
