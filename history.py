"""SQLite-backed local history."""
import sqlite3
from pathlib import Path

DB_PATH = Path(__file__).with_name("py_calculator.db")


class History:
    def __init__(self, path=DB_PATH):
        self.connection = sqlite3.connect(str(path))
        self.connection.execute(
            "CREATE TABLE IF NOT EXISTS history ("
            "id INTEGER PRIMARY KEY AUTOINCREMENT, expression TEXT NOT NULL, "
            "result TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)"
        )
        self.connection.commit()

    def add(self, expression, result):
        self.connection.execute(
            "INSERT INTO history(expression, result) VALUES (?, ?)",
            (str(expression), str(result)),
        )
        self.connection.commit()

    def latest(self, limit=30):
        return self.connection.execute(
            "SELECT expression, result, created_at FROM history "
            "ORDER BY id DESC LIMIT ?", (int(limit),)
        ).fetchall()

    def close(self):
        self.connection.close()
