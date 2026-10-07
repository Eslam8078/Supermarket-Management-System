# Contributing

Thanks for taking an interest in HyperMarket.

## Development Guidelines

- Keep business rules inside service classes rather than Swing event handlers.
- Keep file/database access inside repository classes.
- Avoid committing generated build output such as `target/` or `out/`.
- Keep user-facing validation messages clear and actionable.
- Preserve the existing layered dependency direction.
- Use Java 17 language and API features only unless the project target is intentionally raised.

## Pull Requests

Please describe the problem, summarize the implementation, and mention how the changes were verified.
