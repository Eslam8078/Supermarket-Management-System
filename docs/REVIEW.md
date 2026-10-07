# Code Review & Refactor Notes

## Main problems found in the original project

1. UI classes contained most business logic and direct file operations.
2. The same billing logic existed in multiple places (`Bills.java` and `MAKE_ORDER.java`).
3. Product and seller operations rewrote files manually in several methods, often using `delete()` + `renameTo()` without checking operation results.
4. Several actions modified only the JTable and did not reliably persist the same change.
5. Input parsing depended on integer-only IDs and whitespace tokenization, making normal names with spaces fragile.
6. Stock was changed while adding an item to a bill, making cancelled or edited bills easy to desynchronize from inventory.
7. `DeleteItem` recalculated totals from unit prices rather than quantity-aware line totals.
8. `finish()` copied bill contents into `DataBase.txt` in a way that could overwrite existing records instead of appending a structured transaction.
9. Exceptions were frequently swallowed or reduced to `e.getMessage()` without user-safe error handling.
10. Login parsing threw `NumberFormatException` for invalid input before showing a meaningful validation message.
11. Passwords were stored as plaintext.
12. The NetBeans project referenced an absolute Windows path for `jcalendar-1.1.4.jar`.
13. Generated `.form` files, stale `build/` classes and duplicate source copies made maintenance harder.
14. Naming was inconsistent (`MANAG_SELLER`, `MANAGE_PROUDUCT`, `GetPasswpord`, etc.).

## Refactor direction

The new version separates responsibilities into:

- `model`: application data objects.
- `repository`: CSV persistence, migration and password hashing.
- `service`: authentication, product, seller, order and dashboard rules.
- `ui`: Swing screens and shared theme/components.

The UI calls services rather than editing files directly. Shared validation and persistence behavior now lives in one place.

## Safety/consistency improvements

- Stock is validated again at checkout.
- Product IDs and seller IDs are unique.
- Negative stock and invalid prices are rejected.
- Inactive users cannot sign in.
- Inactive products are hidden from the seller order flow.
- Cart changes do not mutate inventory until the sale is completed.
- Storage writes are performed through atomic file replacement where supported.
- Password hashes use a per-password random salt.
- Existing plaintext credentials are converted during migration.
