package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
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
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import com.toedter.calendar.JDateChooser;

import controller.MainFrame;
import data.OrderItem;
import data.Orders;

public class ViewMyProfile extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SCREEN_WIDTH = 1140;
    private static final int SCREEN_HEIGHT = 670;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREEN = new Color(15, 157, 88);
    private static final Color ORANGE = new Color(217, 138, 12);
    private static final Color PURPLE = new Color(124, 77, 196);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color LINE = new Color(205, 218, 235);
    private static final Color GRID = new Color(230, 236, 243);
    private static final Color PAGE_BG = new Color(244, 247, 251);

    private MainFrame main;

    private JDateChooser dateFrom;
    private JDateChooser dateTo;

    private JLabel lblSalesValue;
    private JLabel lblOrdersValue;
    private JLabel lblItemsValue;
    private JLabel lblAvgValue;

    private DefaultTableModel recentModel;
    private DefaultTableModel itemsModel;

    private JTable recentTable;
    private JLabel lblItemsHeading;

    private JPanel chartHolder;

    private Vector<Orders> filtered = new Vector<>();
    private Vector<Orders> shownOrders = new Vector<>();

    private Map<String, Double> salesByDate = new LinkedHashMap<>();

    public ViewMyProfile(MainFrame main) {

        this.main = main;

        setLayout(null);
        setBackground(PAGE_BG);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        // ==================== TITLE ====================

        JLabel lblTitle = new JLabel("Welcome back, " + main.getCurrentUser() + "!");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setBounds(20, 14, 700, 28);
        add(lblTitle);

        JLabel lblSub = new JLabel("Your own sales performance. Pick a date range to narrow it down.");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSub.setBounds(20, 44, 700, 18);
        add(lblSub);

        // ==================== DATE FILTER ====================

        JPanel filterCard = new JPanel();
        filterCard.setLayout(null);
        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(new LineBorder(LINE));
        filterCard.setBounds(20, 66, 1100, 58);
        add(filterCard);

        JLabel lblRange = new JLabel("Date Range:");
        lblRange.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblRange.setBounds(14, 20, 85, 18);
        filterCard.add(lblRange);

        JLabel lblFrom = new JLabel("From:");
        lblFrom.setForeground(GREY_TEXT);
        lblFrom.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblFrom.setBounds(104, 20, 40, 18);
        filterCard.add(lblFrom);

        dateFrom = new JDateChooser();
        dateFrom.setDateFormatString("dd/MM/yyyy");
        dateFrom.setBounds(146, 16, 150, 26);
        filterCard.add(dateFrom);

        JLabel lblTo = new JLabel("To:");
        lblTo.setForeground(GREY_TEXT);
        lblTo.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblTo.setBounds(310, 20, 26, 18);
        filterCard.add(lblTo);

        dateTo = new JDateChooser();
        dateTo.setDateFormatString("dd/MM/yyyy");
        dateTo.setBounds(340, 16, 150, 26);
        filterCard.add(dateTo);

        JButton btnReset = new JButton("Reset");
        btnReset.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnReset.setFocusPainted(false);
        btnReset.setBounds(506, 16, 100, 26);

        btnReset.addActionListener(e -> {
            dateFrom.setDate(null);
            dateTo.setDate(null);
            applyFilter();
        });

        filterCard.add(btnReset);

        JLabel lblHint = new JLabel("Leave both dates empty to include everything.");
        lblHint.setForeground(GREY_TEXT);
        lblHint.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblHint.setBounds(624, 20, 330, 18);
        filterCard.add(lblHint);

        JButton btnExport = new JButton("Export CSV");
        btnExport.setBackground(BLUE);
        btnExport.setForeground(Color.WHITE);
        btnExport.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnExport.setFocusPainted(false);
        btnExport.setBounds(956, 16, 130, 26);
        btnExport.addActionListener(e -> exportCsv());
        filterCard.add(btnExport);

        dateFrom.addPropertyChangeListener(e -> {
            if("date".equals(e.getPropertyName())) {
                applyFilter();
            }
        });

        dateTo.addPropertyChangeListener(e -> {
            if("date".equals(e.getPropertyName())) {
                applyFilter();
            }
        });

        // ==================== TOTAL SALES ====================

        JPanel salesCard = new JPanel();
        salesCard.setLayout(null);
        salesCard.setBackground(Color.WHITE);
        salesCard.setBorder(new LineBorder(LINE));
        salesCard.setBounds(20, 132, 260, 76);
        add(salesCard);

        JLabel lblSalesCap = new JLabel("TOTAL SALES (SGD)");
        lblSalesCap.setForeground(GREY_TEXT);
        lblSalesCap.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblSalesCap.setBounds(14, 12, 232, 14);
        salesCard.add(lblSalesCap);

        lblSalesValue = new JLabel("0");
        lblSalesValue.setForeground(GREEN);
        lblSalesValue.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblSalesValue.setBounds(14, 32, 232, 30);
        salesCard.add(lblSalesValue);

        // ==================== ORDERS ====================

        JPanel ordersValueCard = new JPanel();
        ordersValueCard.setLayout(null);
        ordersValueCard.setBackground(Color.WHITE);
        ordersValueCard.setBorder(new LineBorder(LINE));
        ordersValueCard.setBounds(300, 132, 260, 76);
        add(ordersValueCard);

        JLabel lblOrdersCap = new JLabel("ORDERS");
        lblOrdersCap.setForeground(GREY_TEXT);
        lblOrdersCap.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblOrdersCap.setBounds(14, 12, 232, 14);
        ordersValueCard.add(lblOrdersCap);

        lblOrdersValue = new JLabel("0");
        lblOrdersValue.setForeground(BLUE);
        lblOrdersValue.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblOrdersValue.setBounds(14, 32, 232, 30);
        ordersValueCard.add(lblOrdersValue);

        // ==================== ITEMS SOLD ====================

        JPanel itemsCard = new JPanel();
        itemsCard.setLayout(null);
        itemsCard.setBackground(Color.WHITE);
        itemsCard.setBorder(new LineBorder(LINE));
        itemsCard.setBounds(580, 132, 260, 76);
        add(itemsCard);

        JLabel lblItemsCap = new JLabel("ITEMS SOLD");
        lblItemsCap.setForeground(GREY_TEXT);
        lblItemsCap.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblItemsCap.setBounds(14, 12, 232, 14);
        itemsCard.add(lblItemsCap);

        lblItemsValue = new JLabel("0");
        lblItemsValue.setForeground(ORANGE);
        lblItemsValue.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblItemsValue.setBounds(14, 32, 232, 30);
        itemsCard.add(lblItemsValue);

        // ==================== AVERAGE ORDER ====================

        JPanel averageCard = new JPanel();
        averageCard.setLayout(null);
        averageCard.setBackground(Color.WHITE);
        averageCard.setBorder(new LineBorder(LINE));
        averageCard.setBounds(860, 132, 260, 76);
        add(averageCard);

        JLabel lblAvgCap = new JLabel("AVG. ORDER VALUE");
        lblAvgCap.setForeground(GREY_TEXT);
        lblAvgCap.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblAvgCap.setBounds(14, 12, 232, 14);
        averageCard.add(lblAvgCap);

        lblAvgValue = new JLabel("0");
        lblAvgValue.setForeground(PURPLE);
        lblAvgValue.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblAvgValue.setBounds(14, 32, 232, 30);
        averageCard.add(lblAvgValue);

        // ==================== MY ORDERS ====================

        JPanel ordersCard = new JPanel();
        ordersCard.setLayout(null);
        ordersCard.setBackground(Color.WHITE);
        ordersCard.setBorder(new LineBorder(LINE));
        ordersCard.setBounds(20, 220, 540, 440);
        add(ordersCard);

        JLabel lblHeading = new JLabel("MY ORDERS");
        lblHeading.setForeground(BLUE);
        lblHeading.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblHeading.setBounds(12, 8, 300, 16);
        ordersCard.add(lblHeading);

        recentModel = new DefaultTableModel(new Object[]{"Order ID", "Date", "Items", "Amount (SGD)"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 2) return Integer.class;
                if(column == 3) return Double.class;
                return String.class;
            }
        };

        recentTable = new JTable(recentModel);
        recentTable.setRowHeight(22);
        recentTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        recentTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        recentTable.getTableHeader().setReorderingAllowed(false);
        recentTable.setAutoCreateRowSorter(true);

        recentTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(3).setCellRenderer(makeMoneyRenderer());

        recentTable.getSelectionModel().addListSelectionListener(e -> {

            if(e.getValueIsAdjusting()) {
                return;
            }

            int row = recentTable.getSelectedRow();

            if(row == -1) {
                itemsModel.setRowCount(0);
                lblItemsHeading.setText("ITEMS - click an order above");
                return;
            }

            int modelRow = recentTable.convertRowIndexToModel(row);

            Orders order = shownOrders.get(modelRow);

            itemsModel.setRowCount(0);

            for(OrderItem item : order.getItems()) {
                itemsModel.addRow(new Object[]{item.getItemName(), item.getQty(), item.getPrice(), item.getSubtotal()});
            }

            int lines = order.getItems().size();

            if(lines == 1) {
                lblItemsHeading.setText("ITEMS ON " + order.getOrderId() + " (" + lines + " line)");
            } else {
                lblItemsHeading.setText("ITEMS ON " + order.getOrderId() + " (" + lines + " lines)");
            }
        });

        JScrollPane recentScroll = new JScrollPane(recentTable);
        recentScroll.setBounds(12, 30, 516, 212);
        ordersCard.add(recentScroll);

        // ==================== ITEMS TABLE ====================

        lblItemsHeading = new JLabel("ITEMS - click an order above");
        lblItemsHeading.setForeground(GREY_TEXT);
        lblItemsHeading.setFont(new Font("Tahoma", Font.BOLD, 11));
        lblItemsHeading.setBounds(12, 252, 400, 14);
        ordersCard.add(lblItemsHeading);

        itemsModel = new DefaultTableModel(new Object[]{"Item", "Qty", "Price (SGD)", "Subtotal (SGD)"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 1) return Integer.class;
                if(column == 2 || column == 3) return Double.class;
                return String.class;
            }
        };

        JTable itemsTable = new JTable(itemsModel);
        itemsTable.setRowHeight(20);
        itemsTable.setFont(new Font("Tahoma", Font.PLAIN, 11));
        itemsTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 11));
        itemsTable.getTableHeader().setReorderingAllowed(false);

        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(120);

        itemsTable.getColumnModel().getColumn(2).setCellRenderer(makeMoneyRenderer());
        itemsTable.getColumnModel().getColumn(3).setCellRenderer(makeMoneyRenderer());

        JScrollPane itemsScroll = new JScrollPane(itemsTable);
        itemsScroll.setBounds(12, 272, 516, 156);
        ordersCard.add(itemsScroll);

        // ==================== SALES CHART ====================

        JPanel chartCard = new JPanel();
        chartCard.setLayout(null);
        chartCard.setBackground(Color.WHITE);
        chartCard.setBorder(new LineBorder(LINE));
        chartCard.setBounds(580, 220, 540, 440);
        add(chartCard);

        JLabel lblChartHeading = new JLabel("MY SALES PER DAY (SGD)");
        lblChartHeading.setForeground(BLUE);
        lblChartHeading.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblChartHeading.setBounds(12, 8, 300, 16);
        chartCard.add(lblChartHeading);

        JSeparator sep = new JSeparator();
        sep.setBounds(0, 32, 540, 2);
        chartCard.add(sep);

        chartHolder = new JPanel();
        chartHolder.setLayout(null);
        chartHolder.setBackground(Color.WHITE);
        chartHolder.setBounds(12, 40, 516, 388);
        chartCard.add(chartHolder);

        applyFilter();
    }

    // ==================== APPLY FILTER ====================

    private void applyFilter() {

        Date from = dateFrom.getDate();
        Date to = dateTo.getDate();

        filtered.clear();

        String username = main.getCurrentUser();

        for(Orders order : main.getController().getAllOrders()) {

            if(username == null || !username.equalsIgnoreCase(order.getCashier())) {
                continue;
            }

            Date orderDate = parseOrderDate(order.getTime());

            boolean inRange = true;

            if(orderDate != null) {

                if(from != null) {
                    Calendar start = Calendar.getInstance();
                    start.setTime(from);
                    start.set(Calendar.HOUR_OF_DAY, 0);
                    start.set(Calendar.MINUTE, 0);
                    start.set(Calendar.SECOND, 0);

                    if(orderDate.before(start.getTime())) {
                        inRange = false;
                    }
                }

                if(to != null) {
                    Calendar end = Calendar.getInstance();
                    end.setTime(to);
                    end.set(Calendar.HOUR_OF_DAY, 23);
                    end.set(Calendar.MINUTE, 59);
                    end.set(Calendar.SECOND, 59);

                    if(orderDate.after(end.getTime())) {
                        inRange = false;
                    }
                }
            }

            if(inRange) {
                filtered.add(order);
            }
        }

        refresh();
    }

    // ==================== REFRESH ====================

    private void refresh() {

        double totalSales = 0;
        int itemsSold = 0;

        salesByDate.clear();

        for(Orders order : filtered) {

            totalSales = totalSales + order.getTotal();

            for(OrderItem item : order.getItems()) {
                itemsSold = itemsSold + item.getQty();
            }

            String date = dateOnly(order.getTime());

            if(salesByDate.containsKey(date)) {
                salesByDate.put(date, salesByDate.get(date) + order.getTotal());
            } else {
                salesByDate.put(date, order.getTotal());
            }
        }

        int totalOrders = filtered.size();

        double average = 0;

        if(totalOrders > 0) {
            average = totalSales / totalOrders;
        }

        lblSalesValue.setText(String.format("SGD %.2f", totalSales));
        lblOrdersValue.setText(String.valueOf(totalOrders));
        lblItemsValue.setText(String.valueOf(itemsSold));
        lblAvgValue.setText(String.format("SGD %.2f", average));

        // ==================== FILL ORDER TABLE ====================

        recentModel.setRowCount(0);
        shownOrders.clear();

        for(int i = filtered.size() - 1; i >= 0; i--) {

            Orders order = filtered.get(i);

            int items = 0;

            for(OrderItem item : order.getItems()) {
                items = items + item.getQty();
            }

            shownOrders.add(order);

            recentModel.addRow(new Object[]{
                    order.getOrderId(),
                    order.getTime(),
                    items,
                    order.getTotal()
            });
        }

        itemsModel.setRowCount(0);
        lblItemsHeading.setText("ITEMS - click an order above");

        // ==================== DRAW CHART ====================

        DefaultCategoryDataset data = new DefaultCategoryDataset();

        for(String day : salesByDate.keySet()) {
            data.addValue(salesByDate.get(day), "Sales", day);
        }

        JFreeChart chart = ChartFactory.createLineChart(null, null, null, data, PlotOrientation.VERTICAL, false, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(GRID);
        plot.setOutlinePaint(GRID);
        plot.getRenderer().setSeriesPaint(0, GREEN);
        plot.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);

        ChartPanel panel = new ChartPanel(chart);
        panel.setBounds(0, 0, 516, 388);
        panel.setPopupMenu(null);
        panel.setMouseWheelEnabled(false);

        chartHolder.removeAll();
        chartHolder.add(panel);
        chartHolder.revalidate();
        chartHolder.repaint();
    }

    // ==================== DATE ====================

    private Date parseOrderDate(String text) {

        if(text == null) {
            return null;
        }

        try {
            return new SimpleDateFormat("d/M/yyyy H:mm").parse(text.trim());
        } catch(Exception e) {
            return null;
        }
    }

    private String dateOnly(String dateTime) {

        if(dateTime == null || dateTime.trim().isEmpty()) {
            return "Unknown";
        }

        return dateTime.trim().split(" ")[0];
    }

    // ==================== MONEY FORMAT ====================

    private DefaultTableCellRenderer makeMoneyRenderer() {

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object value) {

                if(value == null) {
                    setText("");
                } else {
                    setText(String.format("%.2f", ((Number) value).doubleValue()));
                }
            }
        };

        renderer.setHorizontalAlignment(SwingConstants.RIGHT);

        return renderer;
    }

    // ==================== EXPORT CSV ====================

    private void exportCsv() {

        String path = System.getProperty("user.home") + File.separator + "Downloads" + File.separator + "my_profile.csv";

        try(BufferedWriter out = new BufferedWriter(new FileWriter(path))) {

            SimpleDateFormat stamp = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
            SimpleDateFormat dayFormat = new SimpleDateFormat("dd/MM/yyyy");

            Date from = dateFrom.getDate();
            Date to = dateTo.getDate();

            Date first = null;
            Date last = null;

            for(Orders order : filtered) {

                Date date = parseOrderDate(order.getTime());

                if(date == null) {
                    continue;
                }

                if(first == null || date.before(first)) {
                    first = date;
                }

                if(last == null || date.after(last)) {
                    last = date;
                }
            }

            if(from == null) {
                from = first;
            }

            if(to == null) {
                to = last;
            }

            out.write("MY SALES SUMMARY");
            out.newLine();

            out.write("Staff," + main.getCurrentUser());
            out.newLine();

            out.write("Exported On," + stamp.format(new Date()));
            out.newLine();

            out.write("From," + (from == null ? "-" : dayFormat.format(from)));
            out.newLine();

            out.write("To," + (to == null ? "-" : dayFormat.format(to)));
            out.newLine();

            out.newLine();

            out.write("Total Sales," + lblSalesValue.getText());
            out.newLine();

            out.write("Total Orders," + lblOrdersValue.getText());
            out.newLine();

            out.write("Items Sold," + lblItemsValue.getText());
            out.newLine();

            out.write("Average Order," + lblAvgValue.getText());
            out.newLine();

            out.newLine();

            out.write("MY SALES PER DAY");
            out.newLine();

            out.write("Date,Sales");
            out.newLine();

            for(String day : salesByDate.keySet()) {
                out.write(day + "," + String.format("%.2f", salesByDate.get(day)));
                out.newLine();
            }

            out.newLine();

            out.write("MY ORDERS");
            out.newLine();

            out.write("Order ID,Date,Items,Amount");
            out.newLine();

            for(int i = 0; i < recentModel.getRowCount(); i++) {

                out.write(
                        recentModel.getValueAt(i, 0) + ","
                        + recentModel.getValueAt(i, 1) + ","
                        + recentModel.getValueAt(i, 2) + ","
                        + String.format("%.2f", (Double) recentModel.getValueAt(i, 3))
                );

                out.newLine();
            }

            JOptionPane.showMessageDialog(this, "Saved to\n" + path, "Export CSV", JOptionPane.INFORMATION_MESSAGE);

        } catch(IOException e) {
            JOptionPane.showMessageDialog(this, "Could not write the file.\n" + e.getMessage(), "Export CSV", JOptionPane.ERROR_MESSAGE);
        }
    }
}