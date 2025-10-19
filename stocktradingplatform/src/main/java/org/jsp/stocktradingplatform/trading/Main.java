package org.jsp.stocktradingplatform.trading;


import org.jsp.stocktradingplatform.trading.model.Portfolio;
import org.jsp.stocktradingplatform.trading.model.Stock;
import org.jsp.stocktradingplatform.trading.model.Transaction;
import org.jsp.stocktradingplatform.trading.model.User;
import org.jsp.stocktradingplatform.trading.service.Exchange;
import org.jsp.stocktradingplatform.trading.service.TradingService;
import org.jsp.stocktradingplatform.trading.util.Persistence;

import java.io.File;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final String PORTFOLIO_FILE = "data/portfolios.json";

    public static void main(String[] args) throws Exception {
        // Ensure data directory exists
        File dataDir = new File("data");
        if (!dataDir.exists()) dataDir.mkdirs();

        // Load market stocks from resources
        List<Stock> stocks = Persistence.loadStocksFromResource("/initial-stocks.json");
        Exchange exchange = new Exchange(stocks);
        TradingService tradingService = new TradingService(exchange);

        // Load existing portfolios (if any)
        Persistence persistence = new Persistence(PORTFOLIO_FILE);
        List<User> users = persistence.loadUsers();

        // For demo: if no users exist create a default user
        User currentUser;
        if (users.isEmpty()) {
            currentUser = new User("u1", "Sharath", 10000.00);
            users.add(currentUser);
        } else {
            currentUser = users.get(0);
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Welcome to the Stock Trading Platform (CLI).");
        System.out.println("Logged in as: " + currentUser.getName() + " (cash: " + String.format("%.2f", currentUser.getCash()) + ")");

        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1. Show market data");
            System.out.println("2. Show stock details");
            System.out.println("3. Buy stock");
            System.out.println("4. Sell stock");
            System.out.println("5. Show portfolio");
            System.out.println("6. Show transaction history");
            System.out.println("7. Simulate market tick (random price movement)");
            System.out.println("8. Save & Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    exchange.listAllStocks().forEach(s ->
                            System.out.printf("%-6s %-25s %10.2f%n", s.getSymbol(), s.getName(), s.getPrice()));
                    break;
                case "2":
                    System.out.print("Enter symbol: ");
                    String sym = scanner.nextLine().trim().toUpperCase();
                    Optional<Stock> opt = exchange.getStock(sym);
                    if (opt.isPresent()) {
                        Stock s = opt.get();
                        System.out.println("Symbol: " + s.getSymbol());
                        System.out.println("Name  : " + s.getName());
                        System.out.println("Price : " + String.format("%.2f", s.getPrice()));
                    } else {
                        System.out.println("Stock not found.");
                    }
                    break;
                case "3":
                    System.out.print("Symbol to buy: ");
                    String buySym = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Quantity: ");
                    int buyQty = parseInt(scanner.nextLine().trim(), 0);
                    if (buyQty <= 0) {
                        System.out.println("Invalid quantity.");
                        break;
                    }
                    tradingService.buy(currentUser, buySym, buyQty)
                            .ifPresentOrElse(tx -> System.out.println("Bought: " + tx),
                                    () -> System.out.println("Buy failed."));
                    break;
                case "4":
                    System.out.print("Symbol to sell: ");
                    String sellSym = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Quantity: ");
                    int sellQty = parseInt(scanner.nextLine().trim(), 0);
                    if (sellQty <= 0) {
                        System.out.println("Invalid quantity.");
                        break;
                    }
                    tradingService.sell(currentUser, sellSym, sellQty)
                            .ifPresentOrElse(tx -> System.out.println("Sold: " + tx),
                                    () -> System.out.println("Sell failed."));
                    break;
                case "5":
                    Portfolio p = currentUser.getPortfolio();
                    System.out.println("Cash: " + String.format("%.2f", currentUser.getCash()));
                    System.out.println("Holdings:");
                    p.getHoldings().forEach((symbol, holding) -> {
                        System.out.printf("%-6s qty=%d avg=%.2f current=%.2f value=%.2f%n",
                                symbol,
                                holding.getQuantity(),
                                holding.getAveragePrice(),
                                exchange.getStock(symbol).map(Stock::getPrice).orElse(0.0),
                                holding.getQuantity() * exchange.getStock(symbol).map(Stock::getPrice).orElse(0.0)
                        );
                    });
                    double netWorth = currentUser.getCash() + p.totalValue(exchange::getStockPrice);
                    System.out.println("Net worth (cash + holdings): " + String.format("%.2f", netWorth));
                    break;
                case "6":
                    List<Transaction> txs = currentUser.getPortfolio().getTransactions();
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    if (txs.isEmpty()) {
                        System.out.println("No transactions yet.");
                    } else {
                        txs.forEach(t ->
                                System.out.printf("%s | %s %s %d @ %.2f (cash after: %.2f)%n",
                                        t.getTimestamp().format(fmt),
                                        t.getType(),
                                        t.getSymbol(),
                                        t.getQuantity(),
                                        t.getPrice(),
                                        t.getCashAfter()
                                )
                        );
                    }
                    break;
                case "7":
                    exchange.simulateMarketTick();
                    System.out.println("Market tick simulated (prices updated).");
                    break;
                case "8":
                    // persist users
                    persistence.saveUsers(users);
                    System.out.println("Saved portfolios to " + PORTFOLIO_FILE);
                    running = false;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }

        scanner.close();
        System.out.println("Bye!");
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
