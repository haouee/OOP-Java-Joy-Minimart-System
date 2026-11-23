package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Vector;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controller.MainFrame;
import data.Grocery;
import data.Membership;
import data.OrderItem;
import data.Orders;

public class EditOrder extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SCREEN_WIDTH = 1140;
    private static final int SCREEN_HEIGHT = 670;

    private static final int IMAGE_HEIGHT = 110;
    private static final int CARD_WIDTH = 200;
    private static final int CARD_HEIGHT = IMAGE_HEIGHT + 102;
    private static final int CARD_STEP_X = 210;
    private static final int CARD_STEP_Y = CARD_HEIGHT + 10;
    private static final int TAB_WIDTH = 668;

    private static final double DISCOUNT_RATE = 0.05;
    private static final double DOLLARS_PER_POINT = 1.0;

    private MainFrame main;
    private ManagerDashboard managerDashboard;
    private StaffDashboard staffDashboard;

    private Orders editing;
    private Membership discountMember;

    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JLabel lblTotalItems;
    private JLabel lblSubtotal;
    private JLabel lblPoints;
    private JLabel lblDiscount;
    private JLabel lblMember;
    private JLabel lblTotalPayable;

    private JTabbedPane tabbedPane;
    private JTextField txtSearch;

    private Vector<String> categories;
    private Vector<JPanel> cardPanels = new Vector<>();

    // ==================== MANAGER ====================

    public EditOrder(MainFrame main, Orders order, ManagerDashboard dashboard) {
        this.main = main;
        this.editing = order;
        this.managerDashboard = dashboard;
        this.staffDashboard = null;
        setupScreen();
    }

    // ==================== STAFF ====================

    public EditOrder(MainFrame main, Orders order, StaffDashboard dashboard) {
        this.main = main;
        this.editing = order;
        this.managerDashboard = null;
        this.staffDashboard = dashboard;
        setupScreen();
    }

    // ==================== SETUP ====================

    private void setupScreen() {
        categories = main.getController().getAllCategories();

        setLayout(null);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        buildTopPanel();
        buildCartTable();
        buildTotalsAndButtons();
        buildProductTabs();

        populateProductCards();
        loadOrderIntoCart();
        recalcTotal();
    }

    // ==================== LOAD ORDER ====================

    private void loadOrderIntoCart() {
        if(editing == null) return;

        for(OrderItem item : editing.getItems()) {
            cartModel.addRow(new Object[]{
                    item.getItemName(),
                    item.getPrice(),
                    item.getQty(),
                    item.getSubtotal()
            });
        }

        if(editing.hasMember()) {
            discountMember = main.getController().getMember(editing.getMemberId());

            if(discountMember == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Member " + editing.getMemberId() + " no longer exists.\nSaving will use the full price.",
                        "Member not found",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }

    // ==================== BACK ====================

    private void goBack() {
        if(managerDashboard != null) {
            managerDashboard.showViewManagerOrders();
        } else if(staffDashboard != null) {
            staffDashboard.showViewStaffOrders();
        }
    }

    private String roleName() {
        if(managerDashboard != null) return "Manager";
        return "Staff";
    }

    // ==================== TOP ====================

    private void buildTopPanel() {
        JLabel lblReturn = new JLabel();
        lblReturn.setHorizontalAlignment(SwingConstants.CENTER);
        lblReturn.setBounds(1050, 0, 70, 56);
        lblReturn.setToolTipText("Back to the orders list");
        lblReturn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loadImage(lblReturn, "return.png", 36, 36);

        lblReturn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                goBack();
            }
        });

        add(lblReturn);

        JLabel lblSearchCap = new JLabel("Search:");
        lblSearchCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblSearchCap.setBounds(641, 625, 60, 25);
        add(lblSearchCap);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 13));
        txtSearch.setBounds(711, 625, 187, 25);
        txtSearch.addActionListener(e -> populateProductCards());
        add(txtSearch);
    }

    // ==================== CART TABLE ====================

    private void buildCartTable() {
        JPanel titleBar = new JPanel();
        titleBar.setLayout(null);
        titleBar.setBackground(new Color(21, 101, 192));
        titleBar.setBounds(10, 15, 420, 30);
        add(titleBar);

        JLabel lblTitle = new JLabel("Current Purchase");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblTitle.setBounds(12, 4, 300, 22);
        titleBar.add(lblTitle);

        cartModel = new DefaultTableModel(new Object[]{"Item", "Price (SGD)", "Qty", "Total (SGD)"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(26);
        cartTable.setFont(new Font("Tahoma", Font.PLAIN, 12));

        cartTable.getColumnModel().getColumn(1).setCellRenderer(makeCurrencyRenderer(SwingConstants.CENTER));
        cartTable.getColumnModel().getColumn(2).setCellRenderer(makeCenterRenderer());
        cartTable.getColumnModel().getColumn(3).setCellRenderer(makeCurrencyRenderer(SwingConstants.RIGHT));

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBounds(10, 45, 420, 345);
        add(scrollPane);
    }

    // ==================== TOTALS ====================

    private void buildTotalsAndButtons() {
        JLabel lblMemberCap = new JLabel("Member:");
        lblMemberCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblMemberCap.setBounds(15, 398, 150, 20);
        add(lblMemberCap);

        lblMember = new JLabel("None");
        lblMember.setHorizontalAlignment(SwingConstants.RIGHT);
        lblMember.setForeground(new Color(110, 122, 138));
        lblMember.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblMember.setBounds(150, 398, 275, 20);
        add(lblMember);

        JLabel lblItemsCap = new JLabel("Total Items:");
        lblItemsCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblItemsCap.setBounds(15, 430, 150, 20);
        add(lblItemsCap);

        lblTotalItems = new JLabel("0");
        lblTotalItems.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTotalItems.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblTotalItems.setBounds(280, 430, 150, 20);
        add(lblTotalItems);

        JLabel lblSubCap = new JLabel("Subtotal:");
        lblSubCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblSubCap.setBounds(15, 460, 150, 20);
        add(lblSubCap);

        lblSubtotal = new JLabel("$0.00");
        lblSubtotal.setHorizontalAlignment(SwingConstants.RIGHT);
        lblSubtotal.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblSubtotal.setBounds(280, 460, 150, 20);
        add(lblSubtotal);

        JLabel lblPointsCap = new JLabel("Points Used:");
        lblPointsCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblPointsCap.setBounds(15, 490, 150, 20);
        add(lblPointsCap);

        lblPoints = new JLabel("0 pts");
        lblPoints.setHorizontalAlignment(SwingConstants.RIGHT);
        lblPoints.setForeground(new Color(15, 157, 88));
        lblPoints.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblPoints.setBounds(280, 490, 150, 20);
        add(lblPoints);

        JLabel lblDiscCap = new JLabel("Discount:");
        lblDiscCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblDiscCap.setBounds(15, 520, 150, 20);
        add(lblDiscCap);

        lblDiscount = new JLabel("$0.00");
        lblDiscount.setHorizontalAlignment(SwingConstants.RIGHT);
        lblDiscount.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblDiscount.setBounds(280, 520, 150, 20);
        add(lblDiscount);

        JSeparator separator = new JSeparator();
        separator.setBounds(14, 550, 411, 2);
        add(separator);

        JLabel lblPayCap = new JLabel("Total Payable:");
        lblPayCap.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblPayCap.setBounds(15, 552, 180, 28);
        add(lblPayCap);

        lblTotalPayable = new JLabel("$0.00");
        lblTotalPayable.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTotalPayable.setForeground(new Color(15, 157, 88));
        lblTotalPayable.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblTotalPayable.setBounds(220, 552, 210, 32);
        add(lblTotalPayable);

        JButton btnEditQty = new JButton("Edit Qty");
        btnEditQty.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnEditQty.setBounds(15, 590, 95, 30);
        btnEditQty.addActionListener(e -> editSelectedLine());
        add(btnEditQty);

        JButton btnDeleteLine = new JButton("Delete Line");
        btnDeleteLine.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnDeleteLine.setBounds(109, 590, 100, 30);
        btnDeleteLine.addActionListener(e -> deleteSelectedLine());
        add(btnDeleteLine);

        JButton btnClearCart = new JButton("Clear Cart");
        btnClearCart.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnClearCart.setBounds(211, 590, 95, 30);
        btnClearCart.addActionListener(e -> clearCart());
        add(btnClearCart);

        JButton btnBack = new JButton("Back");
        btnBack.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnBack.setBounds(306, 590, 124, 30);
        btnBack.addActionListener(e -> goBack());
        add(btnBack);

        JButton btnUpdate = new JButton("Save Order");
        btnUpdate.setBackground(new Color(21, 101, 192));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnUpdate.setBounds(15, 630, 411, 30);
        btnUpdate.addActionListener(e -> saveOrder());
        add(btnUpdate);
    }

    // ==================== PRODUCT TABS ====================

    private void buildProductTabs() {
        JLabel lblEditedBy = new JLabel(roleName() + ": " + main.getCurrentUser());
        lblEditedBy.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblEditedBy.setBounds(440, 15, 250, 20);
        add(lblEditedBy);

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setBorder(new LineBorder(Color.BLACK));
        tabbedPane.setFont(new Font("Tahoma", Font.PLAIN, 12));
        tabbedPane.setBounds(440, 60, 680, 550);
        add(tabbedPane);

        for(String category : categories) {
            JPanel panel = new JPanel();
            panel.setLayout(null);
            panel.setBackground(Color.WHITE);

            JScrollPane scrollPane = new JScrollPane(panel);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);

            tabbedPane.addTab(category, scrollPane);
            cardPanels.add(panel);
        }
    }

    // ==================== PRODUCT CARDS ====================

    private void populateProductCards() {
        String search = txtSearch.getText().trim().toLowerCase();

        for(int i = 0; i < categories.size(); i++) {
            JPanel panel = cardPanels.get(i);
            panel.removeAll();

            int x = 8;
            int y = 12;
            int right = 0;
            int bottom = 0;

            for(Grocery item : main.getController().getGroceriesByCategory(categories.get(i))) {
                if(!search.isEmpty() && !item.getName().toLowerCase().contains(search)) continue;

                JPanel card = makeProductCard(item);
                card.setBounds(x, y, CARD_WIDTH, CARD_HEIGHT);
                panel.add(card);

                right = Math.max(right, x + CARD_WIDTH);
                bottom = y + CARD_HEIGHT;

                x += CARD_STEP_X;

                if(x + CARD_WIDTH > TAB_WIDTH) {
                    x = 8;
                    y += CARD_STEP_Y;
                }
            }

            panel.setPreferredSize(new Dimension(right + 8, bottom + 12));
            panel.revalidate();
            panel.repaint();
        }
    }

    private JPanel makeProductCard(Grocery item) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(new Color(205, 218, 235)));

        JLabel lblImage = new JLabel();
        lblImage.setHorizontalAlignment(SwingConstants.CENTER);
        lblImage.setBounds(5, 5, 190, IMAGE_HEIGHT);
        loadImage(lblImage, item.getImage(), IMAGE_HEIGHT, 190);
        card.add(lblImage);

        int y = IMAGE_HEIGHT + 10;

        JLabel lblName = new JLabel(item.getName(), SwingConstants.CENTER);
        lblName.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblName.setBounds(5, y, 190, 16);
        card.add(lblName);

        y += 18;

        JLabel lblPrice = new JLabel(String.format("$%.2f", item.getPrice()), SwingConstants.CENTER);
        lblPrice.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblPrice.setBounds(5, y, 190, 20);
        card.add(lblPrice);

        y += 22;

        boolean outOfStock = item.getStock() <= 0;

        JLabel lblStock = new JLabel("In stock: " + item.getStock(), SwingConstants.CENTER);
        lblStock.setForeground(outOfStock ? new Color(200, 40, 40) : new Color(110, 122, 138));
        lblStock.setFont(new Font("Tahoma", outOfStock ? Font.BOLD : Font.PLAIN, 10));
        lblStock.setBounds(5, y, 190, 14);
        card.add(lblStock);

        y += 18;

        if(outOfStock) {
            JLabel lblSoldOut = new JLabel("Out of Stock", SwingConstants.CENTER);
            lblSoldOut.setOpaque(true);
            lblSoldOut.setBackground(new Color(250, 232, 232));
            lblSoldOut.setForeground(new Color(200, 40, 40));
            lblSoldOut.setFont(new Font("Tahoma", Font.BOLD, 11));
            lblSoldOut.setBorder(new LineBorder(new Color(230, 190, 190)));
            lblSoldOut.setBounds(55, y, 90, 26);
            card.add(lblSoldOut);
        } else {
            JButton btnAdd = new JButton("Add");
            btnAdd.setForeground(new Color(21, 101, 192));
            btnAdd.setFont(new Font("Tahoma", Font.PLAIN, 11));
            btnAdd.setBounds(55, y, 90, 26);
            btnAdd.addActionListener(e -> addToCart(item));
            card.add(btnAdd);
        }

        return card;
    }

    // ==================== IMAGE ====================

    private void loadImage(JLabel label, String fileName, int maxHeight, int maxWidth) {
        if(fileName == null || fileName.isEmpty()) return;

        ImageIcon icon = new ImageIcon("src/Images/" + fileName);

        if(icon.getIconWidth() <= 0) return;

        int width = icon.getIconWidth();
        int height = icon.getIconHeight();

        int newHeight = maxHeight;
        int newWidth = width * newHeight / height;

        if(newWidth > maxWidth) {
            newWidth = maxWidth;
            newHeight = height * newWidth / width;
        }

        Image scaled = icon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaled));
    }

    // ==================== ADD TO CART ====================

    private void addToCart(Grocery item) {
        int row = findRowForItem(item.getName());
        int qty = 1;

        if(row != -1) {
            qty = (Integer) cartModel.getValueAt(row, 2) + 1;
        }

        if(qty > available(item.getName())) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are only " + available(item.getName()) + " " + item.getName() + " available for this order.",
                    "Not enough stock",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if(row == -1) {
            cartModel.addRow(new Object[]{item.getName(), item.getPrice(), 1, item.getPrice()});
        } else {
            cartModel.setValueAt(qty, row, 2);
            cartModel.setValueAt(qty * item.getPrice(), row, 3);
        }

        recalcTotal();
    }

    // ==================== STOCK ====================

    private int available(String itemName) {
        int stock = main.getController().getStockFor(itemName);

        if(editing == null) return stock;

        for(OrderItem item : editing.getItems()) {
            if(item.getItemName().equalsIgnoreCase(itemName)) {
                return stock + item.getQty();
            }
        }

        return stock;
    }

    private int findRowForItem(String itemName) {
        for(int i = 0; i < cartModel.getRowCount(); i++) {
            if(cartModel.getValueAt(i, 0).equals(itemName)) {
                return i;
            }
        }

        return -1;
    }

    // ==================== EDIT QUANTITY ====================

    private void editSelectedLine() {
        int row = cartTable.getSelectedRow();

        if(row == -1) {
            showError("Please select a line to edit.");
            return;
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Enter new quantity:",
                cartModel.getValueAt(row, 2)
        );

        if(input == null) return;

        try {
            int qty = Integer.parseInt(input.trim());

            if(qty <= 0) {
                showError("Quantity must be greater than 0.");
                return;
            }

            double price = (Double) cartModel.getValueAt(row, 1);

            cartModel.setValueAt(qty, row, 2);
            cartModel.setValueAt(qty * price, row, 3);

            recalcTotal();

        } catch(NumberFormatException e) {
            showError("Quantity must be a whole number.");
        }
    }

    // ==================== DELETE LINE ====================

    private void deleteSelectedLine() {
        int row = cartTable.getSelectedRow();

        if(row == -1) {
            showError("Please select a line to delete.");
            return;
        }

        cartModel.removeRow(row);
        recalcTotal();
    }

    // ==================== CLEAR CART ====================

    private void clearCart() {
        if(cartModel.getRowCount() == 0) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Clear everything from this purchase?",
                "Clear Cart",
                JOptionPane.YES_NO_OPTION
        );

        if(choice != JOptionPane.YES_OPTION) return;

        cartModel.setRowCount(0);
        recalcTotal();
    }

    // ==================== SAVE ORDER ====================

    private void saveOrder() {
        if(cartModel.getRowCount() == 0) {
            showError("Add at least one item before saving the order.");
            return;
        }

        Vector<OrderItem> items = new Vector<>();
        double subtotal = 0;

        for(int i = 0; i < cartModel.getRowCount(); i++) {
            String name = (String) cartModel.getValueAt(i, 0);
            double price = (Double) cartModel.getValueAt(i, 1);
            int qty = (Integer) cartModel.getValueAt(i, 2);

            items.add(new OrderItem(name, qty, price));
            subtotal = subtotal + (Double) cartModel.getValueAt(i, 3);
        }

        double discount = getDiscount(subtotal);
        double total = subtotal - discount;

        String discountText = "";

        if(discount > 0) {
            discountText = "\nMember discount: -$" + String.format("%.2f", discount);
        }

        main.getController().updateOrder(
                editing.getOrderId(),
                items,
                total,
                memberIdOnSale()
        );

        JOptionPane.showMessageDialog(
                this,
                "Order " + editing.getOrderId()
                + " updated!"
                + discountText
                + "\nNew total: $"
                + String.format("%.2f", total),
                "Order Updated",
                JOptionPane.INFORMATION_MESSAGE
        );

        goBack();
    }

    // ==================== TOTAL ====================

    private void recalcTotal() {
        int totalItems = 0;
        double subtotal = 0;

        for(int i = 0; i < cartModel.getRowCount(); i++) {
            totalItems = totalItems + (Integer) cartModel.getValueAt(i, 2);
            subtotal = subtotal + (Double) cartModel.getValueAt(i, 3);
        }

        double discount = getDiscount(subtotal);
        double total = subtotal - discount;

        if(discountMember == null) {
            lblMember.setText("None");
            lblMember.setForeground(new Color(110, 122, 138));
        } else {
            lblMember.setText(discountMember.getName() + " (" + discountMember.getMemberId() + ")");
            lblMember.setForeground(new Color(15, 157, 88));
        }

        lblTotalItems.setText(String.valueOf(totalItems));
        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblPoints.setText("0 pts");

        if(discount > 0) {
            lblDiscount.setText(String.format("-$%.2f", discount));
        } else {
            lblDiscount.setText("$0.00");
        }

        lblTotalPayable.setText(String.format("$%.2f", total));
    }

    // ==================== MEMBER ====================

    private String memberIdOnSale() {
        if(discountMember == null) {
            return "";
        }

        return discountMember.getMemberId();
    }

    private double getDiscount(double subtotal) {
        if(discountMember == null) {
            return 0;
        }

        return subtotal * DISCOUNT_RATE;
    }

    // ==================== ERROR ====================

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==================== TABLE FORMAT ====================

    private DefaultTableCellRenderer makeCurrencyRenderer(int alignment) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object value) {
                if(value instanceof Number) {
                    setText(String.format("%.2f", ((Number) value).doubleValue()));
                } else {
                    setText("");
                }
            }
        };

        renderer.setHorizontalAlignment(alignment);

        return renderer;
    }

    private DefaultTableCellRenderer makeCenterRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        return renderer;
    }
}