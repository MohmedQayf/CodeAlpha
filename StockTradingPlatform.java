import java.io.*;
import java.util.*;

public class StockTradingPlatform {


    static class Stock {
        String symbol;
        double price;

        Stock(String symbol, double price) {
            this.symbol = symbol.toUpperCase();
            this.price = price;
        }
    }


    static class Portfolio {
        double balance = 10000.0; 
        Map<String, Integer> holdings = new HashMap<>();

        void buyStock(Stock s, int qty) {
            double cost = s.price * qty;
            if (cost > balance) {
                System.out.println("Not enough balance.");
                return;
            }
            balance -= cost;
            holdings.put(s.symbol, holdings.getOrDefault(s.symbol, 0) + qty);
            System.out.println("Bought " + qty + " of " + s.symbol + " at " + s.price);
        }

        void sellStock(Stock s, int qty) {
            int owned = holdings.getOrDefault(s.symbol, 0);
            if (qty > owned) {
                System.out.println("Not enough shares to sell.");
                return;
            }
            double revenue = s.price * qty;
            balance += revenue;
            if (qty == owned) holdings.remove(s.symbol);
            else holdings.put(s.symbol, owned - qty);
            System.out.println("Sold " + qty + " of " + s.symbol + " at " + s.price);
        }

        void viewPortfolio(Map<String, Stock> market) {
            System.out.println("\n--- Portfolio ---");
            System.out.println("Balance: " + balance);
            if (holdings.isEmpty()) {
                System.out.println("No holdings yet.");
                return;
            }
            double totalValue = balance;
            for (String sym : holdings.keySet()) {
                int qty = holdings.get(sym);
                double price = market.containsKey(sym) ? market.get(sym).price : 0;
                double val = qty * price;
                totalValue += val;
                System.out.printf("%s: %d shares, Market Price %.2f, Value %.2f\n", sym, qty, price, val);
            }
            System.out.println("Total Portfolio Value: " + totalValue);
        }

        void save(String filename) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
                pw.println(balance);
                for (String sym : holdings.keySet()) {
                    pw.println(sym + "," + holdings.get(sym));
                }
                System.out.println("Portfolio saved to " + filename);
            } catch (IOException e) {
                System.out.println("Save error: " + e.getMessage());
            }
        }

        void load(String filename) {
            File f = new File(filename);
            if (!f.exists()) {
                System.out.println("No saved portfolio file.");
                return;
            }
            holdings.clear();
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                balance = Double.parseDouble(br.readLine().trim());
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        String sym = parts[0];
                        int qty = Integer.parseInt(parts[1]);
                        holdings.put(sym, qty);
                    }
                }
                System.out.println("Portfolio loaded from " + filename);
            } catch (Exception e) {
                System.out.println("Load error: " + e.getMessage());
            }
        }
    }

    static Map<String, Stock> market = new HashMap<>();
    static Portfolio user = new Portfolio();
    static Scanner sc = new Scanner(System.in);
    static final String FILE = "portfolio.csv";

    public static void main(String[] args) {
        initMarket();
        user.load(FILE); // auto-load if exists
        while (true) {
            showMenu();
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": viewStocks(); break;
                case "2": buyStock(); break;
                case "3": sellStock(); break;
                case "4": user.viewPortfolio(market); break;
                case "5": user.save(FILE); break;
                case "6": user.load(FILE); break;
                case "7": System.out.println("Exiting..."); return;
                default: System.out.println("Invalid choice."); break;
            }
        }
    }

    static void showMenu() {
        System.out.println("\n--- Stock Trading Platform ---");
        System.out.println("1. View available stocks");
        System.out.println("2. Buy stock");
        System.out.println("3. Sell stock");
        System.out.println("4. View portfolio");
        System.out.println("5. Save portfolio");
        System.out.println("6. Load portfolio");
        System.out.println("7. Exit");
        System.out.print("Choose: ");
    }

    static void initMarket() {
        market.put("AAPL", new Stock("AAPL", 150.0));
        market.put("GOOG", new Stock("GOOG", 2800.0));
        market.put("TSLA", new Stock("TSLA", 700.0));
        market.put("AMZN", new Stock("AMZN", 3300.0));
        market.put("INFY", new Stock("INFY", 1500.0));
    }

    static void viewStocks() {
        System.out.println("\n--- Market Stocks ---");
        for (Stock s : market.values()) {
            System.out.printf("%s : Price %.2f\n", s.symbol, s.price);
        }
    }

    static void buyStock() {
        viewStocks();
        System.out.print("Enter stock symbol to buy: ");
        String sym = sc.nextLine().trim().toUpperCase();
        if (!market.containsKey(sym)) { System.out.println("Invalid stock."); return; }
        System.out.print("Enter quantity: ");
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty <= 0) { System.out.println("Invalid quantity."); return; }
            user.buyStock(market.get(sym), qty);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    static void sellStock() {
        user.viewPortfolio(market);
        System.out.print("Enter stock symbol to sell: ");
        String sym = sc.nextLine().trim().toUpperCase();
        if (!market.containsKey(sym)) { System.out.println("Invalid stock."); return; }
        System.out.print("Enter quantity: ");
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty <= 0) { System.out.println("Invalid quantity."); return; }
            user.sellStock(market.get(sym), qty);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }
}
