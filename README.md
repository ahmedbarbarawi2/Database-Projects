# Database Projects

[Wardan restaurant management](wardan/) is a JavaFX desktop application backed by MySQL. It connects branches, employees, customers, menu items, orders and payments. The **Charts** tab summarizes records across branches.

## Run on Windows or in Eclipse

1. Use JDK 21, JavaFX SDK 21, MySQL 8 and MySQL Connector/J. Run [schema.sql](wardan/sql/schema.sql) in MySQL Workbench. This starter schema was reconstructed from the Java queries. It creates eight empty tables.
2. Create a Java project in Eclipse without a module descriptor and use [wardan/src](wardan/src/) as its source folder. Add the JavaFX SDK jars and Connector/J jar to the build path.
3. In the run configuration for `restaurant.Main`, add VM arguments `--module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls`, adjusting the SDK path. Under **Environment**, set `WARDAN_DB_USER` and `WARDAN_DB_PASSWORD` to a local MySQL account with access to the schema. Set `WARDAN_DB_URL` only for a different host or database.
4. Start with a branch, a menu category and a customer. Add an employee to the branch and an item to the category before creating an order and payment.

The DAO classes contain the SQL. The Tab classes contain the forms. The JDBC connection reads its credentials at runtime.

## Objectives and results

Model a restaurant sale across eight related tables, enter records through JavaFX and reconcile the resulting receipt against payments. A sample sale of two mint teas produces a receipt subtotal of 7.00 and branch collections of 7.00. The [report and ER diagram](docs/lab-report.md) explain the keys, joins and limitations.

## Layout

```text
wardan/
  src/restaurant/      Models, JDBC data access, JavaFX tabs
  sql/
    schema.sql         Tables and foreign keys
    seed.sql           One fictional sale
    queries.sql        Receipt and branch collection reports
tests/check_sql.py     Isolated SQL checks
docs/lab-report.md     Design, experiment and findings
```

## Reproduce the example

From the repository root, open the MySQL client as a local account with schema creation rights (`mysql -u YOUR_USER -p`). On a fresh local schema, run:

```sql
SOURCE wardan/sql/schema.sql
SOURCE wardan/sql/seed.sql
SOURCE wardan/sql/queries.sql
```

Run the fixture once per empty schema. For the desktop app use a local account with read/write access to the Wardan tables. After completing the Eclipse setup above, use **Run As → Java Application** on `restaurant.Main`. Alternatively, from PowerShell with the database environment variables set:

```powershell
$fx = 'C:\javafx-sdk-21\lib'
$jdbc = 'C:\drivers\mysql-connector-j.jar'
New-Item -ItemType Directory -Force build | Out-Null
$files = @(Get-ChildItem wardan/src/restaurant/*.java | ForEach-Object FullName)
javac -encoding UTF-8 --module-path $fx --add-modules javafx.controls -cp $jdbc -d build @files
java --module-path $fx --add-modules javafx.controls -cp "build;$jdbc" restaurant.Main
```

Run `python tests/check_sql.py` for the receipt, branch total and foreign-key tests. The reconstructed schema, environment-based credentials and synthetic seed are repository preparation changes. Interactive MySQL/JavaFX behavior still requires verification on a configured desktop.

## Author and license

Ahmed Barbarawi. Distributed under the [MIT License](LICENSE). See [requirements](requirements.md) for dependencies.

[Initialize and publish this repository](docs/publishing.md).
