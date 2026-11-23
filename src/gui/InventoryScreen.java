package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controller.MainFrame;
import data.Grocery;

public class InventoryScreen extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int LOW_STOCK_LEVEL = 5;

    private static final Color GREEN = new Color(15, 157, 88);
    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color ORANGE = new Color(217, 138, 12);
    private static final Color RED = new Color(206, 45, 45);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color PAGE_BG = new Color(244, 247, 251);
    private static final Color GRID = new Color(230, 236, 243);
    private static final Color HEADER_BG = new Color(241, 245, 250);
    private static final Color ROW_PICKED = new Color(219, 234, 254);

    private MainFrame main;
    private ManagerDashboard dashboard;

    private Vector<Integer> shown = new Vector<Integer>();

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel model;

    private JLabel lblTypesValue;
    private JLabel lblStockValue;
    private JLabel lblLowValue;
    private JLabel lblOutValue;

    public InventoryScreen(MainFrame main , ManagerDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;

        setBorder(new LineBorder(Color.BLACK));
        setLayout(null);
        setBackground(PAGE_BG);
        setPreferredSize(new Dimension(1140, 670));

        // ==================== HEADER ====================

        JLabel lblTitle = new JLabel("Inventory Overview");
        lblTitle.setHorizontalAlignment(SwingConstants.LEFT);
        lblTitle.setForeground(GREEN);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblTitle.setBounds(16, 10, 360, 30);
        add(lblTitle);

        JLabel lblSub = new JLabel("Overview of grocery item stock");
        lblSub.setHorizontalAlignment(SwingConstants.LEFT);
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSub.setBounds(16, 38, 360, 18);
        add(lblSub);

        // ==================== TOTAL ITEM TYPES ====================

        JPanel typesCard = new JPanel();
        typesCard.setLayout(null);
        typesCard.setBackground(Color.WHITE);
        typesCard.setBorder(new LineBorder(Color.BLACK));
        typesCard.setBounds(16, 74, 268, 100);
        add(typesCard);

        JLabel capTypes = new JLabel("Total Item Types");
        capTypes.setForeground(GREY_TEXT);
        capTypes.setFont(new Font("Tahoma", Font.BOLD, 12));
        capTypes.setBounds(80, 26, 170, 18);
        typesCard.add(capTypes);

        lblTypesValue = new JLabel("0");
        lblTypesValue.setHorizontalAlignment(SwingConstants.CENTER);
        lblTypesValue.setForeground(BLUE);
        lblTypesValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblTypesValue.setBounds(50, 43, 160, 32);
        typesCard.add(lblTypesValue);

        // ==================== TOTAL STOCK ====================

        JPanel stockCard = new JPanel();
        stockCard.setLayout(null);
        stockCard.setBackground(Color.WHITE);
        stockCard.setBorder(new LineBorder(Color.BLACK));
        stockCard.setBounds(296, 74, 268, 100);
        add(stockCard);

        JLabel capStock = new JLabel("Total Stock");
        capStock.setHorizontalAlignment(SwingConstants.CENTER);
        capStock.setForeground(GREY_TEXT);
        capStock.setFont(new Font("Tahoma", Font.BOLD, 12));
        capStock.setBounds(80, 26, 106, 18);
        stockCard.add(capStock);

        lblStockValue = new JLabel("0");
        lblStockValue.setHorizontalAlignment(SwingConstants.CENTER);
        lblStockValue.setForeground(GREEN);
        lblStockValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblStockValue.setBounds(53, 43, 164, 32);
        stockCard.add(lblStockValue);

        // ==================== LOW STOCK ====================

        JPanel lowCard = new JPanel();
        lowCard.setLayout(null);
        lowCard.setBackground(Color.WHITE);
        lowCard.setBorder(new LineBorder(Color.BLACK));
        lowCard.setBounds(576, 74, 268, 100);
        add(lowCard);

        JLabel capLow = new JLabel("Low Stock");
        capLow.setForeground(GREY_TEXT);
        capLow.setFont(new Font("Tahoma", Font.BOLD, 12));
        capLow.setBounds(101, 26, 75, 18);
        lowCard.add(capLow);

        lblLowValue = new JLabel("0");
        lblLowValue.setHorizontalAlignment(SwingConstants.CENTER);
        lblLowValue.setForeground(ORANGE);
        lblLowValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblLowValue.setBounds(116, 44, 34, 32);
        lowCard.add(lblLowValue);

        // ==================== OUT OF STOCK ====================

        JPanel outCard = new JPanel();
        outCard.setLayout(null);
        outCard.setBackground(Color.WHITE);
        outCard.setBorder(new LineBorder(Color.BLACK));
        outCard.setBounds(856, 74, 268, 100);
        add(outCard);

        JLabel capOut = new JLabel("Out of Stock");
        capOut.setForeground(GREY_TEXT);
        capOut.setFont(new Font("Tahoma", Font.BOLD, 12));
        capOut.setBounds(87, 26, 86, 18);
        outCard.add(capOut);

        lblOutValue = new JLabel("0");
        lblOutValue.setHorizontalAlignment(SwingConstants.CENTER);
        lblOutValue.setForeground(RED);
        lblOutValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblOutValue.setBounds(116, 44, 34, 32);
        outCard.add(lblOutValue);

        // ==================== SEARCH ====================

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSearch.setBounds(16, 184, 55, 26);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setToolTipText("Search item name");
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtSearch.setBounds(63, 184, 340, 26);
        txtSearch.addActionListener(e -> refresh());
        add(txtSearch);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBounds(415, 184, 112, 26);
        btnRefresh.addActionListener(e -> refresh());
        add(btnRefresh);

        // ==================== ADD ITEM ====================

        JButton btnAdd = new JButton("Add Item");
        btnAdd.setBackground(BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnAdd.setFocusPainted(false);
        btnAdd.setBounds(634, 221, 240, 40);

        btnAdd.addActionListener(e -> {
        	 dashboard.showGroceryAdder();
        });

        add(btnAdd);

        // ==================== RESTOCK ITEM ====================

        JButton btnRestock = new JButton("Restock Item");
        btnRestock.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnRestock.setFocusPainted(false);
        btnRestock.setBounds(884, 221, 240, 40);

        btnRestock.addActionListener(e -> {

            int row = table.getSelectedRow();

            if(row == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int modelRow = table.convertRowIndexToModel(row);

            if(modelRow < 0 || modelRow >= shown.size()) {
                return;
            }

            int index = shown.get(modelRow);

            Grocery grocery = main.getController().getAllGroceries().get(index);

            String input = JOptionPane.showInputDialog(this,
                    "How many " + grocery.getName()
                    + " are you adding?\nThere are "
                    + grocery.getStock() + " now.");

            if(input == null) {
                return;
            }

            try {
                int amount = Integer.parseInt(input.trim());

                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter more than 0.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int newStock = grocery.getStock() + amount;

                Grocery updated = new Grocery(
                        grocery.getName(),
                        grocery.getPrice(),
                        grocery.getCategory(),
                        newStock,
                        grocery.getImage()
                );

                main.getController().editGrocery(index, updated);

                refresh();

                JOptionPane.showMessageDialog(this,
                        grocery.getName() + " restocked to " + newStock + ".",
                        "Restocked",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch(NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "That has to be a whole number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(btnRestock);

        // ==================== TABLE ====================

        model = new DefaultTableModel(new Object[]{"Item Name", "Category", "Quantity", "Status"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 2) return Integer.class;
                return String.class;
            }
        };

        table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setBorder(new LineBorder(Color.BLACK));
        table.setShowVerticalLines(false);
        table.setRowHeight(30);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setGridColor(GRID);
        table.setSelectionBackground(ROW_PICKED);
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(GREY_TEXT);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(470);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(center);

        table.getColumnModel().getColumn(3).setCellRenderer(makeStatusRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(Color.BLACK));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBounds(16, 276, 1108, 384);
        add(scrollPane);

        refresh();
    }

    // ==================== REFRESH ====================

    private void refresh() {

        String search = txtSearch.getText().trim().toLowerCase();

        Vector<Grocery> groceries = main.getController().getAllGroceries();

        shown.clear();
        model.setRowCount(0);

        for(int i = 0; i < groceries.size(); i++) {

            Grocery grocery = groceries.get(i);

            if(search.isEmpty() || grocery.getName().toLowerCase().contains(search)) {

                shown.add(i);

                String status;

                if(grocery.getStock() == 0) {
                    status = "Out of Stock";
                } else if(grocery.getStock() <= LOW_STOCK_LEVEL) {
                    status = "Low Stock";
                } else {
                    status = "In Stock";
                }

                model.addRow(new Object[]{
                        grocery.getName(),
                        grocery.getCategory(),
                        grocery.getStock(),
                        status
                });
            }
        }

        int totalStock = 0;
        int lowStock = 0;
        int outOfStock = 0;

        for(Grocery grocery : groceries) {

            int stock = grocery.getStock();

            totalStock = totalStock + stock;

            if(stock == 0) {
                outOfStock++;
            } else if(stock <= LOW_STOCK_LEVEL) {
                lowStock++;
            }
        }

        lblTypesValue.setText(String.valueOf(groceries.size()));
        lblStockValue.setText(String.valueOf(totalStock));
        lblLowValue.setText(String.valueOf(lowStock));
        lblOutValue.setText(String.valueOf(outOfStock));
    }

    // ==================== STATUS COLOUR ====================

    private DefaultTableCellRenderer makeStatusRenderer() {

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if("Out of Stock".equals(value)) {
                    setForeground(RED);
                } else if("Low Stock".equals(value)) {
                    setForeground(ORANGE);
                } else {
                    setForeground(GREEN);
                }

                setFont(new Font("Tahoma", Font.BOLD, 12));

                return this;
            }
        };

        renderer.setHorizontalAlignment(SwingConstants.CENTER);

        return renderer;
    }
}