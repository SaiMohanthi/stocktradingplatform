package org.jsp.stocktradingplatform.trading.service;

import org.jsp.stocktradingplatform.trading.model.Portfolio;
import org.jsp.stocktradingplatform.trading.model.Transaction;
import org.jsp.stocktradingplatform.trading.model.User;
import org.jsp.stocktradingplatform.trading.model.Stock;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * TradingService implements buy/sell operations with the Exchange.
 */
public class TradingService {
    private final Exchange exchange;

    public TradingService(Exchange exchange) {
        this.exchange = exchange;
    }

    /**
     * Attempt to buy; returns optional transaction on success.
     */
    public Optional<Transaction> buy(User user, String symbol, int quantity) {
        Optional<Stock> opt = exchange.getStock(symbol);
        if (opt.isEmpty()) return Optional.empty();
        Stock stock = opt.get();
        double total = stock.getPrice() * quantity;
        if (total <= 0) return Optional.empty();
        synchronized (user) {
            if (user.getCash() < total) return Optional.empty();
            user.setCash(user.getCash() - total);
            Portfolio portfolio = user.getPortfolio();
            portfolio.addBuy(stock.getSymbol(), quantity, stock.getPrice());
            Transaction tx = new Transaction(Transaction.Type.BUY, stock.getSymbol(), quantity, stock.getPrice(), user.getCash());
            portfolio.addTransaction(tx);
            return Optional.of(tx);
        }
    }

    /**
     * Attempt to sell; returns optional transaction on success.
     */
    public Optional<Transaction> sell(User user, String symbol, int quantity) {
        Optional<Stock> opt = exchange.getStock(symbol);
        if (opt.isEmpty()) return Optional.empty();
        Stock stock = opt.get();
        synchronized (user) {
            Portfolio portfolio = user.getPortfolio();
            int held = portfolio.getQuantity(stock.getSymbol());
            if (held < quantity) return Optional.empty();
            double proceeds = stock.getPrice() * quantity;
            boolean removed = portfolio.removeSell(stock.getSymbol(), quantity);
            if (!removed) return Optional.empty();
            user.setCash(user.getCash() + proceeds);
            Transaction tx = new Transaction(Transaction.Type.SELL, stock.getSymbol(), quantity, stock.getPrice(), user.getCash());
            portfolio.addTransaction(tx);
            return Optional.of(tx);
        }
    }
}
