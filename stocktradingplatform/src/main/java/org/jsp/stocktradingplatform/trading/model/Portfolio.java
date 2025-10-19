package org.jsp.stocktradingplatform.trading.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.*;
import java.util.function.Function;

/**
 * Portfolio contains holdings map: symbol -> Holding
 * and transaction history.
 */
public class Portfolio {
    private Map<String, Holding> holdings;
    private List<Transaction> transactions;

    public Portfolio() {
        this.holdings = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    @JsonCreator
    public Portfolio(@JsonProperty("holdings") Map<String, Holding> holdings,
                     @JsonProperty("transactions") List<Transaction> transactions) {
        this.holdings = holdings == null ? new HashMap<>() : holdings;
        this.transactions = transactions == null ? new ArrayList<>() : transactions;
    }

    public Map<String, Holding> getHoldings() {
        return holdings;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void addTransaction(Transaction tx) {
        transactions.add(tx);
    }

    public void addBuy(String symbol, int quantity, double price) {
        symbol = symbol.toUpperCase();
        Holding h = holdings.getOrDefault(symbol, new Holding(symbol, 0, 0.0));
        // update average price
        double totalCostBefore = h.getAveragePrice() * h.getQuantity();
        double newTotalCost = totalCostBefore + (price * quantity);
        int newQty = h.getQuantity() + quantity;
        double newAvg = newQty == 0 ? 0.0 : newTotalCost / newQty;
        h.setQuantity(newQty);
        h.setAveragePrice(newAvg);
        holdings.put(symbol, h);
    }

    public boolean removeSell(String symbol, int quantity) {
        symbol = symbol.toUpperCase();
        Holding h = holdings.get(symbol);
        if (h == null || h.getQuantity() < quantity) return false;
        int newQty = h.getQuantity() - quantity;
        if (newQty == 0) {
            holdings.remove(symbol);
        } else {
            h.setQuantity(newQty);
        }
        return true;
    }

    public int getQuantity(String symbol) {
        Holding h = holdings.get(symbol.toUpperCase());
        return h == null ? 0 : h.getQuantity();
    }

    public double totalValue(Function<String, Double> currentPriceFn) {
        return holdings.entrySet().stream()
                .mapToDouble(e -> e.getValue().getQuantity() * (currentPriceFn.apply(e.getKey()) == null ? 0.0 : currentPriceFn.apply(e.getKey())))
                .sum();
    }

    // Inner class for holding positions
    public static class Holding {
        private String symbol;
        private int quantity;
        private double averagePrice;

        public Holding() {
        }

        public Holding(String symbol, int quantity, double averagePrice) {
            this.symbol = symbol;
            this.quantity = quantity;
            this.averagePrice = averagePrice;
        }

        public String getSymbol() {
            return symbol;
        }

        public void setSymbol(String symbol) {
            this.symbol = symbol;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getAveragePrice() {
            return averagePrice;
        }

        public void setAveragePrice(double averagePrice) {
            this.averagePrice = averagePrice;
        }
    }
}
