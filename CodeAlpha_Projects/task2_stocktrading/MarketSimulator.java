package task2_stocktrading;

import java.util.*;

public class MarketSimulator {
    private Map<String, Stock> marketStocks;
    private Random random;

    public MarketSimulator() {
        this.marketStocks = new LinkedHashMap<>();
        this.random = new Random();
        initializeDefaultStocks();
    }

    private void initializeDefaultStocks() {
        addStock(new Stock("AAPL", "Apple Inc.", 185.50));
        addStock(new Stock("MSFT", "Microsoft Corp.", 420.25));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 175.80));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 182.10));
        addStock(new Stock("NVDA", "NVIDIA Corp.", 125.40));
        addStock(new Stock("TSLA", "Tesla Inc.", 245.00));
        addStock(new Stock("META", "Meta Platforms", 495.60));
    }

    public void addStock(Stock stock) {
        marketStocks.put(stock.getSymbol(), stock);
    }

    public Stock getStock(String symbol) {
        return marketStocks.get(symbol);
    }

    public Map<String, Stock> getMarketStocks() {
        return marketStocks;
    }

    public void tickMarket() {
        for (Stock stock : marketStocks.values()) {
            double changePercent = (random.nextDouble() - 0.48) * 0.04; // Slightly positive bias
            double newPrice = stock.getCurrentPrice() * (1 + changePercent);
            stock.updatePrice(Math.round(newPrice * 100.0) / 100.0);
        }
    }
}
