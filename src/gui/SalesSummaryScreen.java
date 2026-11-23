package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.toedter.calendar.JDateChooser;

import controller.MainFrame;
import data.Grocery;
import data.OrderItem;
import data.Orders;

public class SalesSummaryScreen extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color GREEN = new Color(22, 128, 60);
    private static final Color ORANGE = new Color(217, 138, 12);
    private static final Color PURPLE = new Color(124, 77, 196);
    private static final Color PAGE_BG = new Color(244, 247, 251);
    private static final Color CARD_BORDER = new Color(214, 223, 235);
    private static final Color GRID = new Color(230, 236, 243);
    private static final Color HEADER_BG = new Color(241, 245, 250);

    private MainFrame main;

    private Vector<Orders> orders;
    private Vector<Orders> filtered = new Vector<>();

    private JDateChooser dateFrom;
    private JDateChooser dateTo;

    private JLabel lblSalesValue;
    private JLabel lblOrdersValue;
    private JLabel lblItemsValue;
    private JLabel lblAvgValue;

    private DefaultCategoryDataset trendData;
    private DefaultPieDataset<String> categoryData;

    private DefaultTableModel topModel;
    private DefaultTableModel staffModel;

    public SalesSummaryScreen(MainFrame main) {
        this.main = main;
        orders = new Vector<>(main.getController().getAllOrders());

        setBorder(new LineBorder(Color.BLACK));
        setLayout(null);
        setBackground(PAGE_BG);
        setPreferredSize(new Dimension(1140, 670));

        buildTitle();
        buildFilterBar();
        buildFigureCards();
        buildTrendCard();
        buildCategoryCard();
        buildTopProductsCard();
        buildStaffCard();
        buildBottomButtons();

        applyFilter();
    }

    // ---------------- TITLE ----------------

    private void buildTitle() {
        JLabel lblTitle = new JLabel("SALES SUMMARY");
        lblTitle.setForeground(BLUE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setBounds(16, 12, 500, 28);
        add(lblTitle);

        JLabel lblSub = new JLabel("View overall sales performance and important insights.");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSub.setBounds(16, 42, 700, 18);
        add(lblSub);
    }

    // ---------------- DATE FILTER ----------------

    private void buildFilterBar() {
        JPanel card = makeCard(16, 66, 1108, 58, CARD_BORDER);

        addLabel(card, "Date Range:", 14, 20, 85, 18, Color.BLACK, Font.BOLD, 12);
        addLabel(card, "From:", 104, 20, 40, 18, GREY_TEXT, Font.PLAIN, 12);

        dateFrom = new JDateChooser();
        dateFrom.setDateFormatString("dd/MM/yyyy");
        dateFrom.setBounds(146, 16, 150, 26);
        card.add(dateFrom);

        addLabel(card, "To:", 310, 20, 26, 18, GREY_TEXT, Font.PLAIN, 12);

        dateTo = new JDateChooser();
        dateTo.setDateFormatString("dd/MM/yyyy");
        dateTo.setBounds(340, 16, 150, 26);
        card.add(dateTo);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(506, 16, 100, 26);
        btnReset.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnReset.setFocusPainted(false);
        btnReset.addActionListener(e -> resetDates());
        card.add(btnReset);

        addLabel(card, "Leave both dates empty to include every order.", 624, 20, 400, 18, GREY_TEXT, Font.PLAIN, 12);

        PropertyChangeListener listener = e -> {
            if("date".equals(e.getPropertyName())) applyFilter();
        };

        dateFrom.addPropertyChangeListener(listener);
        dateTo.addPropertyChangeListener(listener);
    }

    private void resetDates() {
        dateFrom.setDate(null);
        dateTo.setDate(null);
        applyFilter();
    }

    // ---------------- FIGURE CARDS ----------------

    private void buildFigureCards() {
        lblSalesValue = makeFigureCard("TOTAL SALES (SGD)", "$0.00", GREEN, 16);
        lblOrdersValue = makeFigureCard("TOTAL ORDERS", "0", BLUE, 296);
        lblItemsValue = makeFigureCard("ITEMS SOLD", "0", ORANGE, 576);
        lblAvgValue = makeFigureCard("AVG. ORDER VALUE", "$0.00", PURPLE, 856);
    }

    private JLabel makeFigureCard(String title, String value, Color color, int x) {
        JPanel card = makeCard(x, 132, 268, 80, Color.BLACK);

        addLabel(card, title, 14, 14, 240, 14, GREY_TEXT, Font.BOLD, 10);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(color);
        valueLabel.setFont(new Font("Tahoma", Font.BOLD, 26));
        valueLabel.setBounds(14, 36, 240, 34);
        card.add(valueLabel);

        return valueLabel;
    }

    // ---------------- TREND CHART ----------------

    private void buildTrendCard() {
        JPanel card = makeCard(16, 220, 560, 230, Color.BLACK);

        addLabel(card, "SALES TREND (SGD)", 14, 8, 300, 20, BLUE, Font.BOLD, 13);

        JSeparator separator = new JSeparator();
        separator.setBounds(0, 32, 560, 2);
        card.add(separator);

        trendData = new DefaultCategoryDataset();

        JFreeChart chart = ChartFactory.createLineChart(null, null, null, trendData, PlotOrientation.VERTICAL, false, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(GRID);
        plot.setOutlinePaint(GRID);
        plot.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);

        ChartPanel panel = new ChartPanel(chart);
        panel.setBounds(10, 38, 540, 182);
        panel.setPopupMenu(null);
        panel.setMouseWheelEnabled(false);
        card.add(panel);
    }

    // ---------------- CATEGORY CHART ----------------

    private void buildCategoryCard() {
        JPanel card = makeCard(588, 220, 536, 230, Color.BLACK);

        addLabel(card, "SALES BY CATEGORY", 14, 8, 300, 20, BLUE, Font.BOLD, 13);

        JSeparator separator = new JSeparator();
        separator.setBounds(0, 32, 536, 2);
        card.add(separator);

        categoryData = new DefaultPieDataset<>();

        JFreeChart chart = ChartFactory.createRingChart(null, categoryData, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(Color.WHITE);
        plot.setLabelGenerator(null);

        ChartPanel panel = new ChartPanel(chart);
        panel.setBounds(10, 38, 516, 182);
        panel.setPopupMenu(null);
        panel.setMouseWheelEnabled(false);
        card.add(panel);
    }

    // ---------------- TOP PRODUCTS ----------------

    private void buildTopProductsCard() {
        JPanel card = makeCard(16, 458, 560, 202, Color.BLACK);

        addLabel(card, "TOP 10 BEST SELLING PRODUCTS", 14, 8, 300, 20, BLUE, Font.BOLD, 13);

        JSeparator separator = new JSeparator();
        separator.setBounds(0, 32, 560, 2);
        card.add(separator);

        topModel = makeTableModel(new Object[]{"Rank", "Product", "Qty Sold", "Revenue (SGD)"}, 0, 2);

        JTable table = makeTable(topModel);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(topModel);
        sorter.setComparator(3, moneyText());
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);

        addScroll(card, table, 10, 38, 540, 154);
    }

    // ---------------- STAFF TABLE ----------------

    private void buildStaffCard() {
        JPanel card = makeCard(588, 458, 536, 202, Color.BLACK);

        addLabel(card, "STAFF SALES PERFORMANCE", 14, 8, 300, 20, BLUE, Font.BOLD, 13);

        JSeparator separator = new JSeparator();
        separator.setBounds(0, 32, 536, 2);
        card.add(separator);

        staffModel = makeTableModel(new Object[]{"Staff Name", "Orders", "Sales (SGD)"}, 1);

        JTable table = makeTable(staffModel);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(staffModel);
        sorter.setComparator(2, moneyText());
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);

        addScroll(card, table, 10, 38, 516, 154);
    }

    // ---------------- BUTTONS ----------------

    private void buildBottomButtons() {
        JButton btnExport = new JButton("Export CSV");
        btnExport.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnExport.setFocusPainted(false);
        btnExport.setBounds(892, 20, 116, 32);
        btnExport.addActionListener(e -> exportCsv());
        add(btnExport);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setBackground(BLUE);
        btnRefresh.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBounds(1021, 20, 98, 32);
        btnRefresh.addActionListener(e -> reloadOrders());
        add(btnRefresh);
    }

    private void reloadOrders() {
        orders = new Vector<>(main.getController().getAllOrders());
        applyFilter();
    }

    // ---------------- FILTER ----------------

    private void applyFilter() {
        Date from = dateFrom.getDate();
        Date to = dateTo.getDate();

        filtered.clear();

        for(Orders order : orders) {
            if(inRange(order, from, to)) filtered.add(order);
        }

        refresh();
    }

    private boolean inRange(Orders order, Date from, Date to) {
        if(from == null && to == null) return true;

        Date date = parseOrderDate(order.getTime());

        if(date == null) return true;
        if(from != null && date.before(dayTime(from, false))) return false;
        if(to != null && date.after(dayTime(to, true))) return false;

        return true;
    }

    private Date parseOrderDate(String text) {
        if(text == null) return null;

        try {
            return new SimpleDateFormat("d/M/yyyy H:mm").parse(text.trim());
        } catch(Exception e) {
            return null;
        }
    }

    private Date dayTime(Date date, boolean end) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, end ? 23 : 0);
        calendar.set(Calendar.MINUTE, end ? 59 : 0);
        calendar.set(Calendar.SECOND, end ? 59 : 0);

        return calendar.getTime();
    }

    // ---------------- CALCULATE SALES ----------------

    private void refresh() {
        double totalSales = 0;
        int itemsSold = 0;

        Map<String, Double> salesByDate = new LinkedHashMap<>();
        Map<String, Double> salesByCategory = new LinkedHashMap<>();
        Map<String, Integer> qtyByProduct = new LinkedHashMap<>();
        Map<String, Double> revenueByProduct = new LinkedHashMap<>();
        Map<String, Integer> ordersByStaff = new LinkedHashMap<>();
        Map<String, Double> salesByStaff = new LinkedHashMap<>();

        Map<String, String> categories = buildCategoryLookup();

        for(Orders order : filtered) {
            totalSales += order.getTotal();

            salesByDate.merge(dateOnly(order.getTime()), order.getTotal(), Double::sum);
            ordersByStaff.merge(order.getCashier(), 1, Integer::sum);
            salesByStaff.merge(order.getCashier(), order.getTotal(), Double::sum);

            for(OrderItem item : order.getItems()) {
                itemsSold += item.getQty();

                String name = item.getItemName();
                String category = categories.getOrDefault(name, "Other");

                salesByCategory.merge(category, item.getSubtotal(), Double::sum);
                qtyByProduct.merge(name, item.getQty(), Integer::sum);
                revenueByProduct.merge(name, item.getSubtotal(), Double::sum);
            }
        }

        int totalOrders = filtered.size();
        double averageOrder = totalOrders == 0 ? 0 : totalSales / totalOrders;

        lblSalesValue.setText(String.format("$%.2f", totalSales));
        lblOrdersValue.setText(String.valueOf(totalOrders));
        lblItemsValue.setText(String.valueOf(itemsSold));
        lblAvgValue.setText(String.format("$%.2f", averageOrder));

        fillTrendChart(salesByDate);
        fillCategoryChart(salesByCategory);
        fillTopProducts(qtyByProduct, revenueByProduct);
        fillStaffTable(ordersByStaff, salesByStaff);
    }

    private Map<String, String> buildCategoryLookup() {
        Map<String, String> categories = new LinkedHashMap<>();

        for(Grocery grocery : main.getController().getAllGroceries()) categories.put(grocery.getName(), grocery.getCategory());

        return categories;
    }

    private String dateOnly(String dateTime) {
        if(dateTime == null || dateTime.trim().isEmpty()) return "Unknown";

        return dateTime.trim().split(" ")[0];
    }

    // ---------------- CHART DATA ----------------

    private void fillTrendChart(Map<String, Double> sales) {
        trendData.clear();

        for(String date : sales.keySet()) trendData.addValue(sales.get(date), "Sales", date);
    }

    private void fillCategoryChart(Map<String, Double> sales) {
        categoryData.clear();

        double total = 0;

        for(double amount : sales.values()) total += amount;

        for(String category : sales.keySet()) {
            double amount = sales.get(category);
            double percentage = total == 0 ? 0 : amount / total * 100;

            categoryData.setValue(String.format("%s  $%.2f (%.1f%%)", category, amount, percentage), amount);
        }
    }

    // ---------------- TOP PRODUCTS ----------------

    private void fillTopProducts(Map<String, Integer> quantities, Map<String, Double> revenue) {
        topModel.setRowCount(0);

        Vector<String> names = new Vector<>(quantities.keySet());
        names.sort((a, b) -> Integer.compare(quantities.get(b), quantities.get(a)));

        for(int i = 0; i < Math.min(10, names.size()); i++) {
            String name = names.get(i);
            topModel.addRow(new Object[]{i + 1, name, quantities.get(name), String.format("%.2f", revenue.get(name))});
        }
    }

    // ---------------- STAFF ----------------

    private void fillStaffTable(Map<String, Integer> orders, Map<String, Double> sales) {
        staffModel.setRowCount(0);

        Vector<String> names = new Vector<>(sales.keySet());
        names.sort((a, b) -> Double.compare(sales.get(b), sales.get(a)));

        for(String name : names) staffModel.addRow(new Object[]{name, orders.get(name), String.format("%.2f", sales.get(name))});
    }

    // ---------------- CSV EXPORT ----------------

    private void exportCsv() {
        String path = System.getProperty("user.home") + File.separator + "Downloads" + File.separator + "sales_summary.csv";

        try(BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
            SimpleDateFormat stamp = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
            SimpleDateFormat day = new SimpleDateFormat("dd/MM/yyyy");

            Date[] range = getExportRange();

            writeLine(out, "SALES SUMMARY");
            writeLine(out, "Exported On," + stamp.format(new Date()));
            writeLine(out, "From," + (range[0] == null ? "-" : day.format(range[0])));
            writeLine(out, "To," + (range[1] == null ? "-" : day.format(range[1])));
            writeLine(out, "");

            writeLine(out, "Total Sales," + lblSalesValue.getText());
            writeLine(out, "Total Orders," + lblOrdersValue.getText());
            writeLine(out, "Items Sold," + lblItemsValue.getText());
            writeLine(out, "Average Order," + lblAvgValue.getText());
            writeLine(out, "");

            writeLine(out, "TOP 10 BEST SELLING PRODUCTS");
            writeLine(out, "Rank,Product,Qty Sold,Revenue");

            for(int i = 0; i < topModel.getRowCount(); i++) writeLine(out, topModel.getValueAt(i, 0) + "," + topModel.getValueAt(i, 1) + "," + topModel.getValueAt(i, 2) + "," + topModel.getValueAt(i, 3));

            writeLine(out, "");
            writeLine(out, "STAFF SALES PERFORMANCE");
            writeLine(out, "Staff Name,Orders,Sales");

            for(int i = 0; i < staffModel.getRowCount(); i++) writeLine(out, staffModel.getValueAt(i, 0) + "," + staffModel.getValueAt(i, 1) + "," + staffModel.getValueAt(i, 2));

            JOptionPane.showMessageDialog(this, "Saved to\n" + path, "Export CSV", JOptionPane.INFORMATION_MESSAGE);

        } catch(IOException e) {
            JOptionPane.showMessageDialog(this, "Could not write the file.\n" + e.getMessage(), "Export CSV", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Date[] getExportRange() {
        Date from = dateFrom.getDate();
        Date to = dateTo.getDate();

        Date first = null;
        Date last = null;

        for(Orders order : filtered) {
            Date date = parseOrderDate(order.getTime());

            if(date == null) continue;
            if(first == null || date.before(first)) first = date;
            if(last == null || date.after(last)) last = date;
        }

        if(from == null) from = first;
        if(to == null) to = last;

        return new Date[]{from, to};
    }

    private void writeLine(BufferedWriter out, String text) throws IOException {
        out.write(text);
        out.newLine();
    }

    // ---------------- SORT MONEY ----------------

    private Comparator<String> moneyText() {
        return (a, b) -> {
            try {
                return Double.compare(Double.parseDouble(a), Double.parseDouble(b));
            } catch(NumberFormatException e) {
                return a.compareToIgnoreCase(b);
            }
        };
    }

    // ---------------- GUI HELPERS ----------------

    private JPanel makeCard(int x, int y, int width, int height, Color borderColor) {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);
        panel.setBorder(new LineBorder(borderColor));
        panel.setBounds(x, y, width, height);
        add(panel);

        return panel;
    }

    private void addLabel(JPanel panel, String text, int x, int y, int width, int height, Color color, int style, int size) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Tahoma", style, size));
        label.setBounds(x, y, width, height);
        panel.add(label);
    }

    private DefaultTableModel makeTableModel(Object[] columns, int... numberColumns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                for(int numberColumn : numberColumns) {
                    if(column == numberColumn) return Integer.class;
                }

                return String.class;
            }
        };
    }

    private JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setShowVerticalLines(false);
        table.setGridColor(GRID);
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(GREY_TEXT);
        table.getTableHeader().setReorderingAllowed(false);

        return table;
    }

    private void addScroll(JPanel panel, JTable table, int x, int y, int width, int height) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Color.BLACK));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBounds(x, y, width, height);
        panel.add(scroll);
    }
}