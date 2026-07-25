package task2_stocktrading;

import java.util.ArrayList;
import java.util.List;

public class Stock {
    private String symbol;
    private String name;
    private double currentPrice;
    private double previousClose;
    private double dayHigh;
    private double dayLow;
    private List<Double> priceHistory;

    public Stock(String symbol, String name, double initialPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = initialPrice;
        this.previousClose = initialPrice;
        this.dayHigh = initialPrice;
        this.dayLow = initialPrice;
        this.priceHistory = new ArrayList<>();
        this.priceHistory.add(initialPrice);
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getCurrentPrice() { return currentPrice; }
    public double getPreviousClose() { return previousClose; }
    public double getDayHigh() { return dayHigh; }
    public double getDayLow() { return dayLow; }
    public List<Double> getPriceHistory() { return priceHistory; }

    public double getChangePercent() {
        if (previousClose == 0) return 0.0;
        return ((currentPrice - previousClose) / previousClose) * 100.0;
    }

    public void updatePrice(double newPrice) {
        this.currentPrice = Math.max(1.0, newPrice);
        if (this.currentPrice > dayHigh) dayHigh = this.currentPrice;
        if (this.currentPrice < dayLow) dayLow = this.currentPrice;
        priceHistory.add(this.currentPrice);
        if (priceHistory.size() > 50) {
            priceHistory.remove(0);
        }
    }
}
