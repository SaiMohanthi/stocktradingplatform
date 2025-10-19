package org.jsp.stocktradingplatform.trading.model;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    private String id;
    private String name;
    private double cash;
    private Portfolio portfolio;

    @JsonCreator
    public User(@JsonProperty("id") String id,
                @JsonProperty("name") String name,
                @JsonProperty("cash") double cash) {
        this.id = id;
        this.name = name;
        this.cash = cash;
        this.portfolio = new Portfolio();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getCash() {
        return cash;
    }

    public void setCash(double cash) {
        this.cash = cash;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(Portfolio portfolio) {
        this.portfolio = portfolio;
    }

    @Override
    public String toString() {
        return "User{" + id + ", " + name + ", cash=" + cash + '}';
    }
}
