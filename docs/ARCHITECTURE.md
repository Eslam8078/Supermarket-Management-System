# Architecture

HyperMarket uses a small layered architecture intended to stay easy to understand while keeping UI code free from persistence and business-rule responsibilities.

## Dependency Direction

```text
UI  →  Services  →  Repository  →  Filesystem
         ↓
       Models
```

### Model

Plain domain classes represent application data: products, sellers, admins, cart items, order summaries, and sessions.

### Repository

`DataStore` owns CSV persistence and migration. `Csv` centralizes safe CSV serialization/parsing. `PasswordHasher` encapsulates password hashing and verification.

### Service

Services contain business rules:

- `AuthService` handles role-aware authentication and credential updates.
- `ProductService` validates and persists product changes.
- `SellerService` validates and persists seller changes.
- `OrderService` owns cart totals, discount rules, stock checks, stock updates, order persistence, and receipts.
- `DashboardService` exposes reporting-oriented data for the dashboard.

### UI

Swing panels render state and delegate actions to services. Shared styling lives in `AppTheme`, while reusable controls live under `ui/components`.

## Persistence Rules

1. Runtime CSV files live under `data/`.
2. Writes use temporary files and atomic replacement when the filesystem supports it.
3. Inventory changes happen only after checkout validation succeeds.
4. Generated receipts live under `data/receipts/` and are ignored by Git.
5. Legacy files can be migrated without coupling the UI to the old format.

## Why This Structure?

The goal is not to introduce a large enterprise framework. The application remains a simple desktop program, but its responsibilities are separated enough that a future database repository or REST-backed service can replace the current CSV implementation without rewriting every screen.
