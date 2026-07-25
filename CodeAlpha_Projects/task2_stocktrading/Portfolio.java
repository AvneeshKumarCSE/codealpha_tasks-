package task2_stocktrading;

import java.util.*;

public class Portfolio {
    private double cashBalance;
    private double initialCapital;
    private Map<String, Integer> holdings; // Symbol -> Quantity
    private Map<String, Double> totalCostBasis; // Symbol -> Cumulative Cost
    private List<Transaction> history;

    public Portfolio(double initialCapital) {
        this.initialCapital = initialCapital;
        this.cashBalance = initialCapital;
        this.holdings = new HashMap<>();
        this.totalCostBasis = new HashMap<>();
        this.history = new ArrayList<>();
    }

    public double getCashBalance() { return cashBalance; }
    public double getInitialCapital() { return initialCapital; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public List<Transaction> getHistory() { return history; }

    public int getSharesOwned(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public boolean buyStock(Stock stock, int quantity) {
        if (quantity <= 0) return false;
        double cost = stock.getCurrentPrice() * quantity;
        if (cashBalance < cost) return false;

        cashBalance -= cost;
        holdings.put(stock.getSymbol(), getSharesOwned(stock.getSymbol()) + quantity);
        totalCostBasis.put(stock.getSymbol(), totalCostBasis.getOrDefault(stock.getSymbol(), 0.0) + cost);

        history.add(new Transaction(Transaction.Type.BUY, stock.getSymbol(), quantity, stock.getCurrentPrice()));
        return true;
    }

    public boolean sellStock(Stock stock, int quantity) {
        if (quantity <= 0) return false;
        int owned = getSharesOwned(stock.getSymbol());
        if (owned < quantity) return false;

        double revenue = stock.getCurrentPrice() * quantity;
        cashBalance += revenue;

        int remaining = owned - quantity;
        if (remaining == 0) {
            holdings.remove(stock.getSymbol());
            totalCostBasis.remove(stock.getSymbol());
        } else {
            holdings.put(stock.getSymbol(), remaining);
            double avgCostPerShare = totalCostBasis.get(stock.getSymbol()) / owned;
            totalCostBasis.put(stock.getSymbol(), avgCostPerShare * remaining);
        }

        history.add(new Transaction(Transaction.Type.SELL, stock.getSymbol(), quantity, stock.getCurrentPrice()));
        return true;
    }

    public double getInvestedValue(Map<String, Stock> market) {
        double value = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.get(entry.getKey());
            if (stock != null) {
                value += stock.getCurrentPrice() * entry.getValue();
            }
        }
        return value;
    }

    public double getTotalPortfolioValue(Map<String, Stock> market) {
        return cashBalance + getInvestedValue(market);
    }

    public double getProfitLoss(Map<String, Stock> market) {
        return getTotalPortfolioValue(market) - initialCapital;
    }

    public double getProfitLossPercent(Map<String, Stock> market) {
        if (initialCapital == 0) return 0.0;
        return (getProfitLoss(market) / initialCapital) * 100.0;
    }

    public double getAverageCost(String symbol) {
        int owned = getSharesOwned(symbol);
        if (owned == 0) return 0.0;
        return totalCostBasis.getOrDefault(symbol, 0.0) / owned;
    }
}
