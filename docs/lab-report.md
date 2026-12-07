# Wardan restaurant database

## Objective and method

Trace one sale from menu selection to payment. JavaFX tabs collect input, DAO classes execute JDBC queries, and MySQL stores the records. The starter schema was inferred from column names, relationships and operations in the submitted Java source. The seed recreates a minimal sale that can also be entered through the forms.

## Entity relationships

```mermaid
erDiagram
    Branch ||--o{ Employee : employs
    Branch ||--o{ Order : receives
    Customer ||--o{ Order : places
    Category ||--o{ MenuItem : groups
    Order ||--o{ OrderItem : contains
    MenuItem ||--o{ OrderItem : appears_in
    Employee ||--o{ Payment : records
    Order ||--o{ Payment : receives
```

A branch can have many employees. Each employee belongs to one branch. The same one-to-many pattern applies to the remaining arrows. OrderItem resolves the many-to-many relationship between orders and products. Its composite primary key permits one line per menu item per order. Quantity represents repeat purchases.

## Experiment and results

Load the schema and fictional seed. The first report joins the order, customer, line and menu tables. It returns two mint teas at 3.50 each, subtotal 7.00. The second report follows payments and returns 7.00 collected by Demo Central. A left join keeps branches visible even before their first sale. Aggregating payments after joining line items could count the same payment more than once.

## Design conclusions and limitations

Branch and category details live in their own tables so edits need only one update. The order line stores the price charged at purchase time. Historical receipts can therefore retain that price if the menu changes. Subtotals and order totals are stored values and require consistency checks when lines change. The supplied test exercises the relational logic in SQLite. MySQL-specific initialization, the JDBC driver and interactive forms require a separate live run.
