package org.jsp.stocktradingplatform.trading.service;


import org.jsp.stocktradingplatform.trading.model.Stock;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Exchange manages the market stocks and provides simple price updates.
 */
public class Exchange {
    private final Map<String, Stock> market;

    public Exchange(List<Stock> initialStocks) {
        market = new HashMap<>();
        if (initialStocks != null) {
            for (Stock s : initialStocks) {
                market.put(s.getSymbol().toUpperCase(), s);
            }
        }
    }

    public Optional<Stock> getStock(String symbol) {
        if (symbol == null) return Optional.empty();
        return Optional.ofNullable(market.get(symbol.toUpperCase()));
    }

    public List<Stock> listAllStocks() {
        return market.values().stream()
                .sorted(Comparator.comparing(Stock::getSymbol))
                .collect(Collectors.toList());
    }

    public double getStockPrice(String symbol) {
        return getStock(symbol).map(Stock::getPrice).orElse(0.0);
    }

    /**
     * Simulate market price movements by small random percentage changes.
     */
    public void simulateMarketTick() {
        market.values().forEach(s -> {
            double changePct = ThreadLocalRandom.current().nextDouble(-0.05, 0.05); // -5% to +5%
            double newPrice = s.getPrice() * (1.0 + changePct);
            if (newPrice < 0.01) newPrice = 0.01;
            s.setPrice(Math.round(newPrice * 100.0) / 100.0);
        });
    }

    public void addStock(Stock s) {
        market.put(s.getSymbol().toUpperCase(), s);
    }
}
