package com.energy;

import java.sql.*;
import java.util.Scanner;

public class App {

    // SQLite DB URL (this will create the DB file in the working directory)
    private static final String DB_URL = "jdbc:sqlite:EnergyTradingDB.db";

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Connecting to database...");
            try (Connection conn = DriverManager.getConnection(DB_URL)) {
                if (conn != null) {
                    System.out.println("Connected to EnergyTradingDB");
                }

                int choice = 0;
                do {
                    showMenu();
                    System.out.print("Enter your choice: ");
                    try {
                        choice = Integer.parseInt(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Enter a number between 1 and 6.");
                        continue;
                    }

                    switch (choice) {
                        case 1:
                            addTrade(scanner, conn);
                            break;
                        case 2:
                            viewAllTrades(conn);
                            break;
                        case 3:
                            updateTrade(scanner, conn);
                            break;
                        case 4:
                            deleteTrade(scanner, conn);
                            break;
                        case 5:
                            searchTrades(scanner, conn);
                            break;
                        case 6:
                            System.out.println("Exiting... Goodbye!");
                            break;
                        default:
                            System.out.println("Invalid choice. Try again.");
                    }
                } while (choice != 6);
            } catch (SQLException e) {
                System.out.println("Database connection error: " + e.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n--- Energy Trading App Menu ---");
        System.out.println("1. Add a Trade");
        System.out.println("2. View All Trades");
        System.out.println("3. Update Trade");
        System.out.println("4. Delete Trade");
        System.out.println("5. Search Trades by Counterparty / Commodity");
        System.out.println("6. Exit");
    }

    private static void addTrade(Scanner scanner, Connection conn) {
        try {
            System.out.println("\n--- Add a New Trade ---");
            System.out.print("Enter Trade Date (YYYY-MM-DD): ");
            String tradeDate = scanner.nextLine();

            System.out.print("Enter Counterparty: ");
            String counterparty = scanner.nextLine();

            System.out.print("Enter Commodity (Power, Gas, Oil): ");
            String commodity = scanner.nextLine();

            System.out.print("Enter Volume: ");
            double volume = Double.parseDouble(scanner.nextLine());

            System.out.print("Enter Price: ");
            double price = Double.parseDouble(scanner.nextLine());

            System.out.print("Enter Trade Type (BUY/SELL): ");
            String tradeType = scanner.nextLine().toUpperCase();

            if (!tradeType.equals("BUY") && !tradeType.equals("SELL")) {
                System.out.println("Invalid Trade Type. Must be BUY or SELL.");
                return;
            }

            String sql = "INSERT INTO Trades (TradeDate, Counterparty, Commodity, Volume, Price, TradeType) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, tradeDate);
                pstmt.setString(2, counterparty);
                pstmt.setString(3, commodity);
                pstmt.setDouble(4, volume);
                pstmt.setDouble(5, price);
                pstmt.setString(6, tradeType);

                int rowsInserted = pstmt.executeUpdate();

                if (rowsInserted > 0) {
                    System.out.println("✅ Trade added successfully!");
                } else {
                    System.out.println("⚠️ Failed to add trade.");
                }
            }
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format for Volume or Price.");
        }
    }

    private static void viewAllTrades(Connection conn) {
        String sql = "SELECT * FROM Trades ORDER BY TradeID";

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            printTradesHeader();

            while (rs.next()) {
                printTradeRecord(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving trades: " + e.getMessage());
        }
    }

    private static void updateTrade(Scanner scanner, Connection conn) {
        System.out.println("\n--- Update a Trade ---");
        System.out.print("Enter TradeID to update: ");
        String tradeIdInput = scanner.nextLine();

        int tradeId;
        try {
            tradeId = Integer.parseInt(tradeIdInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid TradeID.");
            return;
        }

        String checkSql = "SELECT * FROM Trades WHERE TradeID = ?";

        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, tradeId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Trade with ID " + tradeId + " not found.");
                return;
            }

            double currentPrice = rs.getDouble("Price");
            double currentVolume = rs.getDouble("Volume");

            System.out.print("New Price (current: " + currentPrice + ", press Enter to keep): ");
            String priceInput = scanner.nextLine();

            System.out.print("New Volume (current: " + currentVolume + ", press Enter to keep): ");
            String volumeInput = scanner.nextLine();

            Double newPrice = priceInput.isEmpty() ? null : Double.parseDouble(priceInput);
            Double newVolume = volumeInput.isEmpty() ? null : Double.parseDouble(volumeInput);

            if (newPrice == null && newVolume == null) {
                System.out.println("No changes made.");
                return;
            }

            StringBuilder updateSql = new StringBuilder("UPDATE Trades SET ");
            if (newPrice != null)
                updateSql.append("Price = ?");
            if (newPrice != null && newVolume != null)
                updateSql.append(", ");
            if (newVolume != null)
                updateSql.append("Volume = ?");
            updateSql.append(" WHERE TradeID = ?");

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql.toString())) {
                int paramIndex = 1;
                if (newPrice != null)
                    updateStmt.setDouble(paramIndex++, newPrice);
                if (newVolume != null)
                    updateStmt.setDouble(paramIndex++, newVolume);
                updateStmt.setInt(paramIndex, tradeId);

                int rowsUpdated = updateStmt.executeUpdate();
                if (rowsUpdated > 0) {
                    System.out.println("✅ Trade updated successfully.");
                } else {
                    System.out.println("⚠️ No update was made.");
                }
            }

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format for price or volume.");
        }
    }

    private static void deleteTrade(Scanner scanner, Connection conn) {
        System.out.println("\n--- Delete a Trade ---");
        System.out.print("Enter TradeID to delete: ");
        String tradeIdInput = scanner.nextLine();

        int tradeId;
        try {
            tradeId = Integer.parseInt(tradeIdInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid TradeID.");
            return;
        }

        String sql = "DELETE FROM Trades WHERE TradeID = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, tradeId);
            int deleted = pstmt.executeUpdate();

            if (deleted > 0) {
                System.out.println("✅ Trade deleted successfully.");
            } else {
                System.out.println("⚠️ TradeID not found. No trade deleted.");
            }

        } catch (SQLException e) {
            System.out.println("Database error while deleting trade: " + e.getMessage());
        }
    }

    private static void searchTrades(Scanner scanner, Connection conn) {
        System.out.println("\n--- Search Trades ---");

        System.out.print("Enter Counterparty (or press Enter to skip): ");
        String counterparty = scanner.nextLine().trim();

        System.out.print("Enter Commodity (or press Enter to skip): ");
        String commodity = scanner.nextLine().trim();

        StringBuilder sql = new StringBuilder("SELECT * FROM Trades WHERE 1=1");

        if (!counterparty.isEmpty()) {
            sql.append(" AND Counterparty LIKE ?");
        }
        if (!commodity.isEmpty()) {
            sql.append(" AND Commodity LIKE ?");
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (!counterparty.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + counterparty + "%");
            }
            if (!commodity.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + commodity + "%");
            }

            ResultSet rs = pstmt.executeQuery();

            printTradesHeader();
            boolean found = false;
            while (rs.next()) {
                found = true;
                printTradeRecord(rs);
            }

            if (!found) {
                System.out.println("No trades found matching the criteria.");
            }

        } catch (SQLException e) {
            System.out.println("Error while searching trades: " + e.getMessage());
        }
    }

    private static void printTradesHeader() {
        System.out.println("\n--- Matching Trades ---");
        System.out.printf("%-8s %-12s %-15s %-10s %-10s %-10s %-8s%n",
                "TradeID", "TradeDate", "Counterparty", "Commodity", "Volume", "Price", "Type");
    }

    private static void printTradeRecord(ResultSet rs) throws SQLException {
        int tradeId = rs.getInt("TradeID");
        String tradeDate = rs.getString("TradeDate");
        String counterparty = rs.getString("Counterparty");
        String commodity = rs.getString("Commodity");
        double volume = rs.getDouble("Volume");
        double price = rs.getDouble("Price");
        String tradeType = rs.getString("TradeType");

        System.out.printf("%-8d %-12s %-15s %-10s %-10.2f %-10.2f %-8s%n",
                tradeId, tradeDate, counterparty, commodity, volume, price, tradeType);
    }
}
