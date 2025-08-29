-- Create Trades table for SQLite
CREATE TABLE IF NOT EXISTS Trades (
    TradeID INTEGER PRIMARY KEY AUTOINCREMENT,
    TradeDate TEXT NOT NULL,
    Counterparty TEXT NOT NULL,
    Commodity TEXT NOT NULL,  -- e.g., Power, Gas, Oil
    Volume REAL NOT NULL,     -- e.g., MWh, MMBtu
    Price REAL NOT NULL,      -- Price per unit
    TradeType TEXT CHECK(TradeType IN ('BUY','SELL'))
);

INSERT INTO Trades (TradeDate, Counterparty, Commodity, Volume, Price, TradeType)
VALUES 
('2025-08-29', 'Company A', 'Gas', 1000.00, 75.50, 'BUY'),
('2025-08-28', 'Company B', 'Power', 500.00, 60.00, 'SELL');
