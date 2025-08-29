# EnergyTradingApp

## 📘 Overview
A console-based Java application to manage energy trade records using JDBC and SQLite.

This app supports:
- Adding trades
- Viewing all trades
- Updating existing trades
- Deleting trades
- Searching trades by counterparty or commodity

---

## 🛠️ Technologies Used

- Java (JDK 8 or above)
- JDBC (SQLite)
- SQLite (file-based DB)
- VS Code

## 📂 Project Structure

EnergyTradingApp/
├── README.md
├── create_energy_trading.sql
├── screenshots/
│ ├── add_trade.png
│ ├── view_all.png
│ ├── update_trade.png
│ ├── delete_trade.png
│ └── search_trade.png
└── src/
└── main/
└── java/
└── com/
└── energy/
└── App.java


## ▶️ How to Run

1. **Download SQLite JDBC Driver**

   - [Download Link](https://github.com/xerial/sqlite-jdbc/releases)
   - Place the `.jar` in a `lib/` folder (create it if not there)

2. **Compile the Java App**
   javac -cp ".;lib/sqlite-jdbc-<version>.jar" -d bin src/main/java/com/energy/App.java
Run the App

java -cp ".;lib/sqlite-jdbc-<version>.jar;bin" com.energy.App
Database File

The SQLite DB file EnergyTradingDB.db will be created automatically in the root directory.
You don’t need to install or run a DB server.

📦 Features
Add Trade: Insert a new trade into the database.
View All Trades: Display all trade records.
Update Trade: Modify trade volume or price.
Delete Trade: Remove a trade by ID.
Search Trades: Filter by counterparty or commodity.

Sample Screenshots
See the screenshots/ folder for test run output:
Add Trade
View All Trades
Update Trade
Delete Trade
Search Trades

📄 License
Free to use for educational purposes.