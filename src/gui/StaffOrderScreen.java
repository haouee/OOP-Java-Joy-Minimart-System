package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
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

public class StaffOrderScreen extends JPanel {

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
    private static final int POINTS_PER_DOLLAR = 100;

    private MainFrame main;
    private StaffDashboard dashboard;

    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JLabel lblTotalItems;
    private JLabel lblSubtotal;
    private JLabel lblPoints;
    private JLabel lblPointsUsed;
    private JLabel lblDiscount;
    private JLabel lblMember;
    private JLabel lblTotalPayable;
    private JLabel lblStatus;

    private Membership discountMember;
    private int pointsUsed = 0;

    private JTabbedPane tabbedPane;
    private JTextField txtSearch;

    private Vector<String> categories;
    private Vector<JPanel> cardPanels = new Vector<>();

    public StaffOrderScreen(MainFrame main , StaffDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;
        this.categories = main.getController().getAllCategories();

        setLayout(null);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        // ==================== SEARCH ====================

        JLabel lblSearchCap = new JLabel("Search:");
        lblSearchCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblSearchCap.setBounds(607, 611, 60, 25);
        add(lblSearchCap);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 13));
        txtSearch.setBounds(677, 611, 210, 25);
        txtSearch.addActionListener(e -> populateProductCards());
        add(txtSearch);

        // ==================== CART TABLE ====================

        JPanel titleBar = new JPanel();
        titleBar.setLayout(null);
        titleBar.setBackground(new Color(21, 101, 192));
        titleBar.setBounds(10, 20, 420, 30);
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

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        cartTable.getColumnModel().getColumn(3).setCellRenderer(makeCurrencyRenderer(SwingConstants.RIGHT));

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBounds(10, 49, 420, 275);
        add(cartScroll);

        // ==================== MEMBER ====================

        JLabel lblMemberCap = new JLabel("Member:");
        lblMemberCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblMemberCap.setBounds(15, 332, 150, 20);
        add(lblMemberCap);

        lblMember = new JLabel("None");
        lblMember.setHorizontalAlignment(SwingConstants.RIGHT);
        lblMember.setForeground(new Color(110, 122, 138));
        lblMember.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblMember.setBounds(150, 332, 275, 20);
        add(lblMember);

        // ==================== TOTAL ITEMS ====================

        JLabel lblItemsCap = new JLabel("Total Items:");
        lblItemsCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblItemsCap.setBounds(15, 350, 150, 20);
        add(lblItemsCap);

        lblTotalItems = new JLabel("0");
        lblTotalItems.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTotalItems.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblTotalItems.setBounds(275, 350, 150, 20);
        add(lblTotalItems);

        // ==================== SUBTOTAL ====================

        JLabel lblSubCap = new JLabel("Subtotal:");
        lblSubCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblSubCap.setBounds(15, 376, 150, 20);
        add(lblSubCap);

        lblSubtotal = new JLabel("$0.00");
        lblSubtotal.setHorizontalAlignment(SwingConstants.RIGHT);
        lblSubtotal.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblSubtotal.setBounds(280, 376, 150, 20);
        add(lblSubtotal);

        // ==================== POINTS EARNED ====================

        JLabel lblPointsCap = new JLabel("Points Earned:");
        lblPointsCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblPointsCap.setBounds(15, 402, 150, 20);
        add(lblPointsCap);

        lblPoints = new JLabel("0 pts");
        lblPoints.setHorizontalAlignment(SwingConstants.RIGHT);
        lblPoints.setForeground(new Color(15, 157, 88));
        lblPoints.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblPoints.setBounds(280, 402, 150, 20);
        add(lblPoints);

        // ==================== POINTS USED ====================

        JLabel lblPointsUsedCap = new JLabel("Points Used:");
        lblPointsUsedCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblPointsUsedCap.setBounds(15, 428, 150, 20);
        add(lblPointsUsedCap);

        lblPointsUsed = new JLabel("$0.00");
        lblPointsUsed.setHorizontalAlignment(SwingConstants.RIGHT);
        lblPointsUsed.setForeground(new Color(217, 138, 12));
        lblPointsUsed.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblPointsUsed.setBounds(280, 428, 150, 20);
        add(lblPointsUsed);

        // ==================== DISCOUNT ====================

        JLabel lblDiscCap = new JLabel("Discount:");
        lblDiscCap.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblDiscCap.setBounds(15, 454, 150, 20);
        add(lblDiscCap);

        lblDiscount = new JLabel("$0.00");
        lblDiscount.setHorizontalAlignment(SwingConstants.RIGHT);
        lblDiscount.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblDiscount.setBounds(280, 454, 150, 20);
        add(lblDiscount);

        JSeparator separator = new JSeparator();
        separator.setBounds(14, 480, 411, 2);
        add(separator);

        // ==================== TOTAL PAYABLE ====================

        JLabel lblPayCap = new JLabel("Total Payable:");
        lblPayCap.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblPayCap.setBounds(10, 484, 180, 28);
        add(lblPayCap);

        lblTotalPayable = new JLabel("$0.00");
        lblTotalPayable.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTotalPayable.setForeground(new Color(15, 157, 88));
        lblTotalPayable.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblTotalPayable.setBounds(220, 484, 210, 32);
        add(lblTotalPayable);

        // ==================== EDIT QUANTITY ====================

        JButton btnEditQty = new JButton("Edit Qty");
        btnEditQty.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnEditQty.setBounds(15, 522, 95, 30);

        btnEditQty.addActionListener(e -> {

            int row = cartTable.getSelectedRow();

            if(row == -1) {
                showError("Please select a line to edit.");
                return;
            }

            String input = JOptionPane.showInputDialog(this, "Enter new quantity:", cartModel.getValueAt(row, 2));

            if(input == null) {
                return;
            }

            try {
                int quantity = Integer.parseInt(input.trim());

                if(quantity <= 0) {
                    showError("Quantity must be greater than 0.");
                    return;
                }

                String itemName = (String) cartModel.getValueAt(row, 0);
                int stock = main.getController().getStockFor(itemName);

                if(quantity > stock) {
                    showError("There are only " + stock + " " + itemName + " left.");
                    return;
                }

                double price = (Double) cartModel.getValueAt(row, 1);
                double lineTotal = quantity * price;

                cartModel.setValueAt(quantity, row, 2);
                cartModel.setValueAt(lineTotal, row, 3);

                recalcTotal();
                lblStatus.setText("Quantity changed to " + quantity + ".");

            } catch(NumberFormatException ex) {
                showError("Quantity must be a whole number.");
            }
        });

        add(btnEditQty);

        // ==================== DELETE LINE ====================

        JButton btnDeleteLine = new JButton("Delete Line");
        btnDeleteLine.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnDeleteLine.setBounds(107, 522, 100, 30);

        btnDeleteLine.addActionListener(e -> {

            int row = cartTable.getSelectedRow();

            if(row == -1) {
                showError("Please select a line to delete.");
                return;
            }

            String name = (String) cartModel.getValueAt(row, 0);

            cartModel.removeRow(row);

            recalcTotal();

            lblStatus.setText("Removed " + name + " from the current purchase.");
        });

        add(btnDeleteLine);

        // ==================== CLEAR CART ====================

        JButton btnClearCart = new JButton("Clear Cart");
        btnClearCart.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnClearCart.setBounds(205, 522, 95, 30);

        btnClearCart.addActionListener(e -> {

            if(cartModel.getRowCount() == 0) {
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this, "Clear everything from this purchase?", "Clear Cart", JOptionPane.YES_NO_OPTION);

            if(choice == JOptionPane.YES_OPTION) {
                cartModel.setRowCount(0);
                recalcTotal();
                lblStatus.setText("Cart cleared.");
            }
        });

        add(btnClearCart);

        // ==================== BACK ====================

        JButton btnBack = new JButton("Back");
        btnBack.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnBack.setBounds(301, 522, 124, 30);
        btnBack.addActionListener(e -> dashboard.showHomePanel());
        add(btnBack);

        // ==================== SAVE ORDER ====================

        JButton btnSaveOrder = new JButton("Save Order");
        btnSaveOrder.setBackground(new Color(21, 101, 192));
        btnSaveOrder.setForeground(Color.WHITE);
        btnSaveOrder.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnSaveOrder.setBounds(15, 557, 411, 38);
        btnSaveOrder.addActionListener(e -> saveOrder());
        add(btnSaveOrder);

        // ==================== PRODUCT TABS ====================

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setBorder(new LineBorder(Color.BLACK));
        tabbedPane.setFont(new Font("Tahoma", Font.PLAIN, 12));
        tabbedPane.setBounds(440, 20, 690, 575);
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

        // ==================== STATUS ====================

        lblStatus = new JLabel("Ready");
        lblStatus.setForeground(new Color(110, 122, 138));
        lblStatus.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblStatus.setBounds(12, 644, 800, 18);
        add(lblStatus);

        // ==================== MEMBER DISCOUNT ====================

        JButton btnDiscount = new JButton("Discount ");
        btnDiscount.setForeground(new Color(0, 0, 0));
        btnDiscount.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnDiscount.setBackground(Color.RED);
        btnDiscount.setBounds(15, 605, 130, 38);

        btnDiscount.addActionListener(e -> {

            String memberId = JOptionPane.showInputDialog(this, "Please enter the 6 character Member ID (for example A42FG3):", "Member Discount", JOptionPane.QUESTION_MESSAGE);

            if(memberId == null) {
                return;
            }

            memberId = memberId.trim();

            if(memberId.isEmpty()) {
                showError("No Member ID was entered.");
                return;
            }

            Membership member = main.getController().getMember(memberId);

            if(member == null) {
                JOptionPane.showMessageDialog(this, "No member found with ID " + memberId + ".\nPlease check the number and try again.", "Member Not Found", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String email = member.getEmail();
            String dob = member.getDob();
            String address = member.getAddress();
            String store = member.getStore();

            if(email == null || email.trim().isEmpty()) email = "-";
            if(dob == null || dob.trim().isEmpty()) dob = "-";
            if(address == null || address.trim().isEmpty()) address = "-";
            if(store == null || store.trim().isEmpty()) store = "-";

            String details =
                    "Please check these details with the customer:\n\n"
                    + "   Member ID      :  " + member.getMemberId() + "\n"
                    + "   Name           :  " + member.getName() + "\n"
                    + "   Phone Number   :  " + member.getPhone() + "\n"
                    + "   Email          :  " + email + "\n"
                    + "   Date of Birth  :  " + dob + "\n"
                    + "   Address        :  " + address + "\n"
                    + "   Preferred Store:  " + store + "\n"
                    + "   Points Balance :  " + member.getPoints() + " pts\n\n"
                    + "Give this member 5% off the whole purchase?";

            int choice = JOptionPane.showConfirmDialog(this, details, "Verify Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

            if(choice != JOptionPane.OK_OPTION) {
                return;
            }

            discountMember = member;
            pointsUsed = 0;

            recalcTotal();

            lblStatus.setText("5% member discount applied for " + member.getName() + ".");
        });

        add(btnDiscount);

        // ==================== USE POINTS ====================

        JButton btnUsePoints = new JButton("Use Points");
        btnUsePoints.setForeground(new Color(0, 0, 0));
        btnUsePoints.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnUsePoints.setBackground(new Color(217, 138, 12));
        btnUsePoints.setBounds(152, 605, 130, 38);

        btnUsePoints.addActionListener(e -> {

            if(discountMember == null) {
                JOptionPane.showMessageDialog(this, "Points belong to a member, so check the member in first\nwith the Discount button.", "No Member", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if(cartModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Add something to the order first.", "Nothing to Pay For", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int balance = discountMember.getPoints();

            if(balance <= 0) {
                JOptionPane.showMessageDialog(this, discountMember.getName() + " has no points to spend yet.", "No Points", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int max = maxPointsSpendable();

            if(max <= 0) {
                JOptionPane.showMessageDialog(this, "There is nothing left to pay on this order.", "Nothing to Pay For", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String input = JOptionPane.showInputDialog(this,
                    discountMember.getName() + " has " + balance + " pts.\n"
                    + POINTS_PER_DOLLAR + " pts = $1.00 off.\n\n"
                    + "Maximum: " + max + " pts ($"
                    + String.format("%.2f", (double) max / POINTS_PER_DOLLAR)
                    + ").\n\nHow many points should be used?",
                    String.valueOf(max));

            if(input == null) {
                return;
            }

            try {
                int wanted = Integer.parseInt(input.trim());

                if(wanted <= 0) {
                    showError("Please enter more than 0 points.");
                    return;
                }

                if(wanted > max) {
                    showError("Only " + max + " pts can be used on this order.");
                    return;
                }

                pointsUsed = wanted;

                recalcTotal();

                lblStatus.setText(wanted + " pts used - $" + String.format("%.2f", getPointsDiscount()) + " off.");

            } catch(NumberFormatException ex) {
                showError("Please type a whole number of points.");
            }
        });

        add(btnUsePoints);

        // ==================== REMOVE DISCOUNT ====================

        JButton btnRemoveDiscount = new JButton("Remove Discount");
        btnRemoveDiscount.setForeground(new Color(0, 0, 0));
        btnRemoveDiscount.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnRemoveDiscount.setBackground(Color.CYAN);
        btnRemoveDiscount.setBounds(289, 605, 141, 38);

        btnRemoveDiscount.addActionListener(e -> {

            if(discountMember == null) {
                JOptionPane.showMessageDialog(this, "There is no discount on this sale.", "No Discount", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String name = discountMember.getName();

            discountMember = null;
            pointsUsed = 0;

            recalcTotal();

            lblStatus.setText("Member discount removed (was for " + name + ").");
        });

        add(btnRemoveDiscount);

        populateProductCards();
        recalcTotal();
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

                if(!search.isEmpty() && !item.getName().toLowerCase().contains(search)) {
                    continue;
                }

                JPanel card = makeProductCard(item);

                card.setBounds(x, y, CARD_WIDTH, CARD_HEIGHT);

                panel.add(card);

                right = Math.max(right, x + CARD_WIDTH);
                bottom = y + CARD_HEIGHT;

                x = x + CARD_STEP_X;

                if(x + CARD_WIDTH > TAB_WIDTH) {
                    x = 8;
                    y = y + CARD_STEP_Y;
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
        card.setBorder(new LineBorder(Color.BLACK));
        card.setToolTipText(item.getName());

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

        y = y + 18;

        JLabel lblPrice = new JLabel(String.format("$%.2f", item.getPrice()), SwingConstants.CENTER);
        lblPrice.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblPrice.setBounds(5, y, 190, 20);
        card.add(lblPrice);

        y = y + 22;

        boolean outOfStock = item.getStock() <= 0;

        JLabel lblStock = new JLabel("In stock: " + item.getStock(), SwingConstants.CENTER);
        lblStock.setBounds(5, y, 190, 14);

        if(outOfStock) {
            lblStock.setForeground(new Color(200, 40, 40));
            lblStock.setFont(new Font("Tahoma", Font.BOLD, 10));
        } else {
            lblStock.setForeground(new Color(110, 122, 138));
            lblStock.setFont(new Font("Tahoma", Font.PLAIN, 10));
        }

        card.add(lblStock);

        y = y + 18;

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

    // ==================== ADD TO CART ====================

    private void addToCart(Grocery item) {

        int row = -1;

        for(int i = 0; i < cartModel.getRowCount(); i++) {
            if(cartModel.getValueAt(i, 0).equals(item.getName())) {
                row = i;
                break;
            }
        }

        int quantity;

        if(row == -1) {
            quantity = 1;
        } else {
            quantity = (Integer) cartModel.getValueAt(row, 2) + 1;
        }

        int stock = main.getController().getStockFor(item.getName());

        if(quantity > stock) {
            JOptionPane.showMessageDialog(this, "There are only " + stock + " " + item.getName() + " left.", "Not enough stock", JOptionPane.WARNING_MESSAGE);
            lblStatus.setText("Not enough " + item.getName() + " - " + stock + " left.");
            return;
        }

        if(row == -1) {
            cartModel.addRow(new Object[]{item.getName(), item.getPrice(), 1, item.getPrice()});
        } else {
            double total = quantity * item.getPrice();

            cartModel.setValueAt(quantity, row, 2);
            cartModel.setValueAt(total, row, 3);
        }

        recalcTotal();

        lblStatus.setText("Added " + item.getName() + " to the current purchase.");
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
            int quantity = (Integer) cartModel.getValueAt(i, 2);
            double lineTotal = (Double) cartModel.getValueAt(i, 3);

            items.add(new OrderItem(name, quantity, price));

            subtotal = subtotal + lineTotal;
        }

        double discount = getDiscount(subtotal);
        double pointsOff = getPointsDiscount();
        double total = subtotal - discount - pointsOff;

        String discountText = "";

        if(discount > 0) {
            discountText = "\nMember discount: -$" + String.format("%.2f", discount);
        }

        String usedText = "";

        if(pointsUsed > 0) {
            usedText = "\nPoints used: " + pointsUsed + " pts (-$" + String.format("%.2f", pointsOff) + ")";
        }

        String memberId = "";
        String pointsText = "";

        if(discountMember != null) {

            memberId = discountMember.getMemberId();

            if(pointsUsed > 0) {
                main.getController().redeemPoints(memberId, pointsUsed);
            }

            int earned = (int)(total / DOLLARS_PER_POINT);
            int balance = main.getController().addPoints(memberId, earned);

            pointsText = "\nPoints earned: " + earned + " pts\nTheir points balance: " + balance + " pts";
        }

        String orderId = main.getController().saveOrder(main.getCurrentUser(), items, total, memberId);

        JOptionPane.showMessageDialog(this,
                "Order saved!"
                + "\nYour Order ID is: " + orderId
                + discountText
                + usedText
                + "\nTotal paid: $" + String.format("%.2f", total)
                + pointsText,
                "Order Saved",
                JOptionPane.INFORMATION_MESSAGE);

        cartModel.setRowCount(0);
        discountMember = null;
        pointsUsed = 0;

        recalcTotal();
        populateProductCards();

        lblStatus.setText("Order " + orderId + " saved.");
    }

    // ==================== TOTAL ====================

    private void recalcTotal() {

        int totalItems = 0;
        double subtotal = 0;

        for(int i = 0; i < cartModel.getRowCount(); i++) {

            int quantity = (Integer) cartModel.getValueAt(i, 2);
            double lineTotal = (Double) cartModel.getValueAt(i, 3);

            totalItems = totalItems + quantity;
            subtotal = subtotal + lineTotal;
        }

        double discount = getDiscount(subtotal);

        pointsUsed = Math.min(pointsUsed, maxPointsSpendable());

        double pointsOff = getPointsDiscount();
        double payable = subtotal - discount - pointsOff;

        if(discountMember == null) {
            lblMember.setText("None");
            lblMember.setForeground(new Color(110, 122, 138));
        } else {
            lblMember.setText(discountMember.getName() + " (" + discountMember.getMemberId() + ")");
            lblMember.setForeground(new Color(15, 157, 88));
        }

        lblTotalItems.setText(String.valueOf(totalItems));
        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblTotalPayable.setText(String.format("$%.2f", payable));

        if(discountMember == null) {
            lblPoints.setText("0 pts");
        } else {
            lblPoints.setText((int)(payable / DOLLARS_PER_POINT) + " pts");
        }

        if(discount > 0) {
            lblDiscount.setText(String.format("-$%.2f", discount));
        } else {
            lblDiscount.setText("$0.00");
        }

        if(pointsUsed > 0) {
            lblPointsUsed.setText(pointsUsed + " pts  -" + String.format("$%.2f", pointsOff));
        } else {
            lblPointsUsed.setText("$0.00");
        }
    }

    // ==================== POINTS ====================

    private int maxPointsSpendable() {

        if(discountMember == null) {
            return 0;
        }

        double subtotal = 0;

        for(int i = 0; i < cartModel.getRowCount(); i++) {
            subtotal = subtotal + (Double) cartModel.getValueAt(i, 3);
        }

        double discount = getDiscount(subtotal);

        int billPoints = (int)((subtotal - discount) * POINTS_PER_DOLLAR);

        return Math.min(discountMember.getPoints(), billPoints);
    }

    private double getPointsDiscount() {
        return (double) pointsUsed / POINTS_PER_DOLLAR;
    }

    // ==================== DISCOUNT ====================

    private double getDiscount(double subtotal) {

        if(discountMember == null) {
            return 0;
        }

        return subtotal * DISCOUNT_RATE;
    }

    // ==================== IMAGE ====================

    private void loadImage(JLabel label, String fileName, int maxHeight, int maxWidth) {

        if(fileName == null || fileName.isEmpty()) {
            return;
        }

        ImageIcon icon = new ImageIcon("src/Images/" + fileName);

        if(icon.getIconWidth() <= 0) {
            return;
        }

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

    // ==================== ERROR ====================

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}