package task2_stocktrading;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class StockTradingGUI extends JFrame {
    private MarketSimulator market;
    private Portfolio portfolio;
    private Timer marketTimer;

    private JLabel lblNetWorth, lblCash, lblInvested, lblProfitLoss;
    private JTable marketTable, portfolioTable, historyTable;
    private DefaultTableModel marketModel, portfolioModel, historyModel;
    private JComboBox<String> comboStockSelect;
    private JTextField txtQuantity;
    private JButton btnBuy, btnSell, btnSimToggle;
    private boolean isSimulating = false;

    public StockTradingGUI() {
        market = new MarketSimulator();
        portfolio = new Portfolio(10000.00); // $10,000 Starting Cash balance

        setTitle("Stock Trading Platform — CodeAlpha Task 2");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        initMarketTimer();
        refreshAllData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(new Color(20, 24, 33));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(mainPanel);

        // Header Summary Bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("📈 Stock Trading Platform");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(240, 242, 250));

        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsBar.setOpaque(false);

        lblNetWorth = createHeaderBadge("Net Worth", "$10,000.00", new Color(41, 98, 255));
        lblCash = createHeaderBadge("Cash Balance", "$10,000.00", new Color(46, 125, 50));
        lblInvested = createHeaderBadge("Invested", "$0.00", new Color(156, 39, 176));
        lblProfitLoss = createHeaderBadge("Profit/Loss", "$0.00 (0.00%)", new Color(66, 66, 66));

        statsBar.add(lblNetWorth);
        statsBar.add(lblCash);
        statsBar.add(lblInvested);
        statsBar.add(lblProfitLoss);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(statsBar, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Content Tabbed View
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(new Color(30, 35, 48));
        tabbedPane.setForeground(Color.WHITE);

        // Tab 1: Live Market & Trading
        JPanel marketTradeTab = new JPanel(new BorderLayout(10, 10));
        marketTradeTab.setOpaque(false);
        marketTradeTab.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Market Watch Table
        String[] marketCols = {"Symbol", "Company Name", "Current Price ($)", "Day High ($)", "Day Low ($)", "24h Change (%)"};
        marketModel = new DefaultTableModel(marketCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        marketTable = new JTable(marketModel);
        styleTable(marketTable);

        JScrollPane marketScroll = new JScrollPane(marketTable);
        marketScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(55, 65, 85)), "Live Market Data",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 210, 230)));
        marketScroll.getViewport().setBackground(new Color(26, 31, 44));

        marketTradeTab.add(marketScroll, BorderLayout.CENTER);

        // Trade Action Control Bar
        JPanel orderBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        orderBox.setBackground(new Color(28, 33, 46));
        orderBox.setBorder(BorderFactory.createLineBorder(new Color(50, 60, 80)));

        JLabel lblSelect = new JLabel("Stock:");
        lblSelect.setForeground(Color.WHITE);
        lblSelect.setFont(new Font("Segoe UI", Font.BOLD, 13));

        comboStockSelect = new JComboBox<>();
        comboStockSelect.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboStockSelect.setPreferredSize(new Dimension(160, 30));

        JLabel lblQty = new JLabel("Shares:");
        lblQty.setForeground(Color.WHITE);
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtQuantity = new JTextField("10", 6);
        txtQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        btnBuy = new JButton("BUY STOCK");
        btnBuy.setBackground(new Color(46, 125, 50));
        btnBuy.setForeground(Color.WHITE);
        btnBuy.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBuy.setFocusPainted(false);
        btnBuy.addActionListener(e -> executeTrade(Transaction.Type.BUY));

        btnSell = new JButton("SELL STOCK");
        btnSell.setBackground(new Color(198, 40, 40));
        btnSell.setForeground(Color.WHITE);
        btnSell.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSell.setFocusPainted(false);
        btnSell.addActionListener(e -> executeTrade(Transaction.Type.SELL));

        btnSimToggle = new JButton("▶ Start Live Simulation");
        btnSimToggle.setBackground(new Color(230, 81, 0));
        btnSimToggle.setForeground(Color.WHITE);
        btnSimToggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSimToggle.setFocusPainted(false);
        btnSimToggle.addActionListener(e -> toggleSimulation());

        orderBox.add(lblSelect);
        orderBox.add(comboStockSelect);
        orderBox.add(lblQty);
        orderBox.add(txtQuantity);
        orderBox.add(btnBuy);
        orderBox.add(btnSell);
        orderBox.add(Box.createHorizontalStrut(20));
        orderBox.add(btnSimToggle);

        marketTradeTab.add(orderBox, BorderLayout.SOUTH);
        tabbedPane.addTab("Market Watch & Trading", marketTradeTab);

        // Tab 2: Portfolio Holdings
        JPanel portfolioTab = new JPanel(new BorderLayout());
        portfolioTab.setOpaque(false);
        portfolioTab.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] portCols = {"Symbol", "Shares Owned", "Avg Cost / Share ($)", "Current Price ($)", "Total Value ($)", "Unrealized P/L ($)"};
        portfolioModel = new DefaultTableModel(portCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        portfolioTable = new JTable(portfolioModel);
        styleTable(portfolioTable);

        JScrollPane portScroll = new JScrollPane(portfolioTable);
        portScroll.getViewport().setBackground(new Color(26, 31, 44));
        portScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(55, 65, 85)), "My Asset Holdings",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 210, 230)));

        portfolioTab.add(portScroll, BorderLayout.CENTER);
        tabbedPane.addTab("My Portfolio", portfolioTab);

        // Tab 3: Transaction History Ledger
        JPanel historyTab = new JPanel(new BorderLayout());
        historyTab.setOpaque(false);
        historyTab.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] histCols = {"Timestamp", "Order Type", "Stock Symbol", "Quantity", "Execution Price ($)", "Total Amount ($)"};
        historyModel = new DefaultTableModel(histCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        historyTable = new JTable(historyModel);
        styleTable(historyTable);

        JScrollPane histScroll = new JScrollPane(historyTable);
        histScroll.getViewport().setBackground(new Color(26, 31, 44));
        histScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(55, 65, 85)), "Audit & Order Execution History",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 210, 230)));

        historyTab.add(histScroll, BorderLayout.CENTER);
        tabbedPane.addTab("Transaction History", historyTab);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
    }

    private JLabel createHeaderBadge(String title, String val, Color bg) {
        JLabel lbl = new JLabel("<html><center><small>" + title + "</small><br><b>" + val + "</b></center></html>");
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setBorder(new EmptyBorder(4, 12, 4, 12));
        return lbl;
    }

    private void styleTable(JTable table) {
        table.setBackground(new Color(30, 36, 50));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(50, 60, 80));
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setBackground(new Color(42, 50, 68));
        table.getTableHeader().setForeground(new Color(220, 230, 245));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void initMarketTimer() {
        marketTimer = new Timer(2000, e -> {
            market.tickMarket();
            refreshAllData();
        });
    }

    private void toggleSimulation() {
        isSimulating = !isSimulating;
        if (isSimulating) {
            marketTimer.start();
            btnSimToggle.setText("⏸ Pause Live Simulation");
            btnSimToggle.setBackground(new Color(198, 40, 40));
        } else {
            marketTimer.stop();
            btnSimToggle.setText("▶ Start Live Simulation");
            btnSimToggle.setBackground(new Color(230, 81, 0));
        }
    }

    private void refreshAllData() {
        // Refresh Market Watch Table & ComboBox
        marketModel.setRowCount(0);
        String selectedSymbol = null;
        int selectedIndex = comboStockSelect.getSelectedIndex();
        if (selectedIndex != -1) {
            String selectedItem = (String) comboStockSelect.getSelectedItem();
            if (selectedItem != null && selectedItem.contains(" - ")) {
                selectedSymbol = selectedItem.split(" - ")[0];
            }
        }

        comboStockSelect.removeAllItems();
        int toSelectIndex = 0;
        int currentIndex = 0;

        for (Stock stock : market.getMarketStocks().values()) {
            comboStockSelect.addItem(stock.getSymbol() + " - " + stock.getName() + " ($" + String.format("%.2f", stock.getCurrentPrice()) + ")");
            if (selectedSymbol != null && stock.getSymbol().equals(selectedSymbol)) {
                toSelectIndex = currentIndex;
            }
            currentIndex++;

            String changeStr = String.format("%+.2f%%", stock.getChangePercent());
            marketModel.addRow(new Object[]{
                    stock.getSymbol(),
                    stock.getName(),
                    String.format("%.2f", stock.getCurrentPrice()),
                    String.format("%.2f", stock.getDayHigh()),
                    String.format("%.2f", stock.getDayLow()),
                    changeStr
            });
        }
        if (comboStockSelect.getItemCount() > 0) {
            comboStockSelect.setSelectedIndex(toSelectIndex);
        }

        // Refresh Portfolio
        portfolioModel.setRowCount(0);
        for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            Stock stock = market.getStock(symbol);
            if (stock != null) {
                double avgCost = portfolio.getAverageCost(symbol);
                double currPrice = stock.getCurrentPrice();
                double totalVal = currPrice * qty;
                double unrealizedPL = totalVal - (avgCost * qty);

                portfolioModel.addRow(new Object[]{
                        symbol,
                        qty,
                        String.format("%.2f", avgCost),
                        String.format("%.2f", currPrice),
                        String.format("%.2f", totalVal),
                        String.format("%+.2f", unrealizedPL)
                });
            }
        }

        // Refresh Transaction History
        historyModel.setRowCount(0);
        for (Transaction t : portfolio.getHistory()) {
            historyModel.addRow(new Object[]{
                    t.getTimestamp(),
                    t.getType().name(),
                    t.getStockSymbol(),
                    t.getQuantity(),
                    String.format("%.2f", t.getPricePerShare()),
                    String.format("%.2f", t.getTotalAmount())
            });
        }

        // Refresh Header Badges
        double netWorth = portfolio.getTotalPortfolioValue(market.getMarketStocks());
        double cash = portfolio.getCashBalance();
        double invested = portfolio.getInvestedValue(market.getMarketStocks());
        double pl = portfolio.getProfitLoss(market.getMarketStocks());
        double plPct = portfolio.getProfitLossPercent(market.getMarketStocks());

        lblNetWorth.setText("<html><center><small>Net Worth</small><br><b>$" + String.format("%.2f", netWorth) + "</b></center></html>");
        lblCash.setText("<html><center><small>Cash Balance</small><br><b>$" + String.format("%.2f", cash) + "</b></center></html>");
        lblInvested.setText("<html><center><small>Invested</small><br><b>$" + String.format("%.2f", invested) + "</b></center></html>");
        lblProfitLoss.setText("<html><center><small>Profit/Loss</small><br><b>" + String.format("%+.2f", pl) + " (" + String.format("%+.2f%%", plPct) + ")</b></center></html>");
    }

    private void executeTrade(Transaction.Type type) {
        int comboIdx = comboStockSelect.getSelectedIndex();
        if (comboIdx == -1) return;

        String selectedItem = (String) comboStockSelect.getItemAt(comboIdx);
        String symbol = selectedItem.split(" - ")[0];
        Stock stock = market.getStock(symbol);

        String qtyStr = txtQuantity.getText().trim();
        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive.", "Invalid Order", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (type == Transaction.Type.BUY) {
                boolean success = portfolio.buyStock(stock, qty);
                if (!success) {
                    JOptionPane.showMessageDialog(this, "Insufficient cash balance to buy " + qty + " shares of " + symbol, "Order Failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                boolean success = portfolio.sellStock(stock, qty);
                if (!success) {
                    JOptionPane.showMessageDialog(this, "You do not own " + qty + " shares of " + symbol + " to sell.", "Order Failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            refreshAllData();
            JOptionPane.showMessageDialog(this, "Successfully executed " + type.name() + " order for " + qty + " shares of " + symbol, "Trade Executed", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric quantity.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StockTradingGUI().setVisible(true);
        });
    }
}
