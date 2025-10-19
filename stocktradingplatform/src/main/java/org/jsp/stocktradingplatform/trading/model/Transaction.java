package org.jsp.stocktradingplatform.trading.model;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Transaction {
    public enum Type { BUY, SELL }

    private Type type;
    private String symbol;
    private int quantity;
    private double price;
    private LocalDateTime timestamp;
    private double cashAfter;

    @JsonCreator
    public Transaction(@JsonProperty("type") Type type,
                       @JsonProperty("symbol") String symbol,
                       @JsonProperty("quantity") int quantity,
                       @JsonProperty("price") double price,
                       @JsonProperty("timestamp") LocalDateTime timestamp,
                       @JsonProperty("cashAfter") double cashAfter) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp == null ? LocalDateTime.now() : timestamp;
        this.cashAfter = cashAfter;
    }

    public Transaction(Type type, String symbol, int quantity, double price, double cashAfter) {
        this(type, symbol, quantity, price, LocalDateTime.now(), cashAfter);
    }

    public Type getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public double getCashAfter() {
        return cashAfter;
    }

    @Override
    public String toString() {
        return String.format("%s %s x%d @ %.2f", type, symbol, quantity, price);
    }
}
