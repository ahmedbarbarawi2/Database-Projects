"""Exercise the portable schema, seed and reports in an isolated in-memory database."""
import sqlite3
from pathlib import Path

sql = Path(__file__).resolve().parents[1] / "wardan" / "sql"
with sqlite3.connect(":memory:") as db:
    db.execute("PRAGMA foreign_keys = ON")
    ddl = (sql / "schema.sql").read_text()
    db.executescript(ddl[ddl.index("CREATE TABLE"):])
    db.executescript((sql / "seed.sql").read_text().replace("START TRANSACTION;", "BEGIN;"))
    receipt, totals = [db.execute(query).fetchall()
                       for query in (sql / "queries.sql").read_text().split(";") if query.strip()]
    assert receipt == [(1, "Demo Guest", "Mint tea", 2, 7)]
    assert totals == [("Demo Central", 7)]
    try:
        db.execute("INSERT INTO OrderItem VALUES (999, 1, 1, 3.5, 3.5)")
    except sqlite3.IntegrityError:
        pass
    else:
        raise AssertionError("An order line must reference an existing order")
print("Receipt, branch total and foreign-key checks passed.")
