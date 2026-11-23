package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import controller.MainFrame;
import data.Membership;
import data.OrderItem;
import data.Orders;

public class ViewManagerOrder extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color RED = new Color(206, 45, 45);
    private static final Color GREEN = new Color(22, 128, 60);
    private static final Color PAGE_BG = new Color(244, 247, 251);
    private static final Color CARD_BORDER = new Color(214, 223, 235);
    private static final Color STRIP_BG = new Color(248, 250, 252);
    private static final Color GRID = new Color(230, 236, 243);
    private static final Color ROW_PICKED = new Color(219, 234, 254);
    private static final Color HEADER_BG = new Color(241, 245, 250);

    private MainFrame main;
    private ManagerDashboard dashboard;

    private Vector<Orders> orders;
    private Vector<Orders> filtered = new Vector<>();

    private int selectedRow = -1;

    private JComboBox<String> cmbStaff;
    private JTextField txtSearch;

    private JTable ordersTable;
    private DefaultTableModel ordersModel;
    private DefaultTableModel detailsModel;

    private JLabel lblOrderId;
    private JLabel lblDateTime;
    private JLabel lblStaff;
    private JLabel lblMemberName;
    private JLabel lblPointsUsed;
    private JLabel lblSubtotal;
    private JLabel lblDiscount;
    private JLabel lblTotal;

    public ViewManagerOrder(MainFrame main , ManagerDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;
        this.orders = new Vector<>(main.getController().getAllOrders());

        setBorder(new LineBorder(Color.BLACK));
        setLayout(null);
        setBackground(PAGE_BG);
        setPreferredSize(new Dimension(1140, 670));

        // ==================== TITLE ====================

        JLabel lblTitle = new JLabel("ORDERS MANAGEMENT");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setBounds(16, 12, 500, 28);
        add(lblTitle);

        JLabel lblSub = new JLabel("View, edit or delete customer orders recorded by your staff.");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSub.setBounds(16, 42, 700, 18);
        add(lblSub);

        // ==================== FILTER BAR ====================

        JPanel filterCard = new JPanel();
        filterCard.setLayout(null);
        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(new LineBorder(Color.BLACK));
        filterCard.setBounds(16, 70, 1108, 70);
        add(filterCard);

        JLabel lblStaffCap = new JLabel("Staff");
        lblStaffCap.setForeground(GREY_TEXT);
        lblStaffCap.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblStaffCap.setBounds(16, 10, 200, 16);
        filterCard.add(lblStaffCap);

        cmbStaff = new JComboBox<>();
        cmbStaff.setFont(new Font("Tahoma", Font.PLAIN, 12));
        cmbStaff.setBackground(Color.WHITE);
        cmbStaff.setBounds(16, 30, 110, 30);
        cmbStaff.addItem("All Staff");

        for(Orders order : orders) {

            boolean alreadyAdded = false;

            for(int i = 0; i < cmbStaff.getItemCount(); i++) {
                if(cmbStaff.getItemAt(i).equals(order.getCashier())) {
                    alreadyAdded = true;
                    break;
                }
            }

            if(!alreadyAdded) {
                cmbStaff.addItem(order.getCashier());
            }
        }

        filterCard.add(cmbStaff);

        JLabel lblSearchCap = new JLabel("Search by Order ID / Staff");
        lblSearchCap.setForeground(GREY_TEXT);
        lblSearchCap.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblSearchCap.setBounds(136, 10, 300, 16);
        filterCard.add(lblSearchCap);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtSearch.setBounds(136, 31, 174, 30);
        txtSearch.addActionListener(e -> applyFilters());
        filterCard.add(txtSearch);

        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(BLUE);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnSearch.setFocusPainted(false);
        btnSearch.setBounds(320, 30, 110, 30);
        btnSearch.addActionListener(e -> applyFilters());
        filterCard.add(btnSearch);

        JButton btnReset = new JButton("Reset");
        btnReset.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnReset.setFocusPainted(false);
        btnReset.setBounds(440, 30, 100, 30);

        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbStaff.setSelectedIndex(0);
            applyFilters();
        });

        filterCard.add(btnReset);

        JButton btnEdit = new JButton("Edit Order");
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setBackground(BLUE);
        btnEdit.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnEdit.setFocusPainted(false);
        btnEdit.setBounds(728, 27, 180, 36);

        btnEdit.addActionListener(e -> {

            if(selectedRow == -1) {
                showError("Please select an order to edit.");
                return;
            }

            dashboard.showEditOrder(filtered.get(selectedRow));
        });

        filterCard.add(btnEdit);

        JButton btnDelete = new JButton("Delete Order");
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setBackground(RED);
        btnDelete.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnDelete.setFocusPainted(false);
        btnDelete.setBounds(918, 27, 180, 36);

        btnDelete.addActionListener(e -> {

            if(selectedRow == -1) {
                showError("Please select an order to delete.");
                return;
            }

            Orders order = filtered.get(selectedRow);

            int choice = JOptionPane.showConfirmDialog(this, "Delete order " + order.getOrderId() + "?", "Delete Order", JOptionPane.YES_NO_OPTION);

            if(choice != JOptionPane.YES_OPTION) {
                return;
            }

            main.getController().deleteOrder(order.getOrderId());

            JOptionPane.showMessageDialog(this, "Order " + order.getOrderId() + " deleted!", "Order Deleted", JOptionPane.INFORMATION_MESSAGE);

            orders.remove(order);

            applyFilters();
        });

        filterCard.add(btnDelete);

        cmbStaff.addActionListener(e -> applyFilters());

        // ==================== ORDERS LIST ====================

        JPanel ordersCard = new JPanel();
        ordersCard.setLayout(null);
        ordersCard.setBackground(Color.WHITE);
        ordersCard.setBorder(new LineBorder(Color.BLACK));
        ordersCard.setBounds(16, 152, 700, 504);
        add(ordersCard);

        JLabel lblList = new JLabel("ORDERS LIST");
        lblList.setForeground(BLUE);
        lblList.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblList.setBounds(16, 12, 400, 22);
        ordersCard.add(lblList);

        JSeparator listSep = new JSeparator();
        listSep.setBounds(0, 42, 700, 2);
        ordersCard.add(listSep);

        ordersModel = new DefaultTableModel(new Object[]{"Order ID", "Date & Time", "Staff", "Total (SGD)"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 3) return Double.class;
                return String.class;
            }
        };

        ordersTable = new JTable(ordersModel);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(ordersModel);

        sorter.setComparator(1, (firstText, secondText) -> {

            Date firstDate = readDate((String) firstText);
            Date secondDate = readDate((String) secondText);

            if(firstDate == null || secondDate == null) {
                return String.valueOf(firstText).compareToIgnoreCase(String.valueOf(secondText));
            }

            return firstDate.compareTo(secondDate);
        });

        ordersTable.setRowSorter(sorter);
        ordersTable.setRowHeight(28);
        ordersTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        ordersTable.setShowVerticalLines(false);
        ordersTable.setGridColor(GRID);
        ordersTable.setSelectionBackground(ROW_PICKED);
        ordersTable.setSelectionForeground(Color.BLACK);

        ordersTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        ordersTable.getTableHeader().setBackground(HEADER_BG);
        ordersTable.getTableHeader().setForeground(GREY_TEXT);
        ordersTable.getTableHeader().setReorderingAllowed(false);

        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        ordersTable.getColumnModel().getColumn(3).setCellRenderer(makeCurrencyRenderer(SwingConstants.RIGHT));

        ordersTable.getSelectionModel().addListSelectionListener(e -> {

            if(e.getValueIsAdjusting()) {
                return;
            }

            int row = ordersTable.getSelectedRow();

            if(row == -1) {
                selectedRow = -1;
            } else {
                selectedRow = ordersTable.convertRowIndexToModel(row);
            }

            showDetailsFor(selectedRow);
        });

        JScrollPane ordersScroll = new JScrollPane(ordersTable);
        ordersScroll.setBorder(new LineBorder(Color.BLACK));
        ordersScroll.getViewport().setBackground(Color.WHITE);
        ordersScroll.setBounds(16, 52, 668, 442);
        ordersCard.add(ordersScroll);

        // ==================== ORDER DETAILS ====================

        JPanel detailsCard = new JPanel();
        detailsCard.setLayout(null);
        detailsCard.setBackground(Color.WHITE);
        detailsCard.setBorder(new LineBorder(Color.BLACK));
        detailsCard.setBounds(728, 152, 396, 504);
        add(detailsCard);

        JLabel lblDetails = new JLabel("ORDER DETAILS");
        lblDetails.setForeground(BLUE);
        lblDetails.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblDetails.setBounds(16, 12, 338, 22);
        detailsCard.add(lblDetails);

        JSeparator detailsSep = new JSeparator();
        detailsSep.setBounds(0, 42, 396, 2);
        detailsCard.add(detailsSep);

        JLabel lblOrderIdCap = new JLabel("Order ID");
        lblOrderIdCap.setForeground(GREY_TEXT);
        lblOrderIdCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblOrderIdCap.setBounds(16, 56, 110, 18);
        detailsCard.add(lblOrderIdCap);

        lblOrderId = new JLabel("-");
        lblOrderId.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblOrderId.setBounds(136, 56, 244, 18);
        detailsCard.add(lblOrderId);

        JLabel lblDateTimeCap = new JLabel("Date & Time");
        lblDateTimeCap.setForeground(GREY_TEXT);
        lblDateTimeCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblDateTimeCap.setBounds(16, 82, 110, 18);
        detailsCard.add(lblDateTimeCap);

        lblDateTime = new JLabel("-");
        lblDateTime.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblDateTime.setBounds(136, 82, 244, 18);
        detailsCard.add(lblDateTime);

        JLabel lblStaffDetailsCap = new JLabel("Staff");
        lblStaffDetailsCap.setForeground(GREY_TEXT);
        lblStaffDetailsCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblStaffDetailsCap.setBounds(16, 108, 110, 18);
        detailsCard.add(lblStaffDetailsCap);

        lblStaff = new JLabel("-");
        lblStaff.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblStaff.setBounds(136, 108, 244, 18);
        detailsCard.add(lblStaff);

        JLabel lblMemberCap = new JLabel("Member");
        lblMemberCap.setForeground(GREY_TEXT);
        lblMemberCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblMemberCap.setBounds(16, 134, 110, 18);
        detailsCard.add(lblMemberCap);

        lblMemberName = new JLabel("-");
        lblMemberName.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblMemberName.setBounds(136, 134, 244, 18);
        detailsCard.add(lblMemberName);

        JLabel lblItems = new JLabel("ITEMS ORDERED");
        lblItems.setForeground(BLUE);
        lblItems.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblItems.setBounds(16, 160, 200, 18);
        detailsCard.add(lblItems);

        // ==================== DETAILS TABLE ====================

        detailsModel = new DefaultTableModel(new Object[]{"Item", "Qty", "Unit Price", "Total"}, 0) {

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

        JTable detailsTable = new JTable(detailsModel);
        detailsTable.setAutoCreateRowSorter(true);
        detailsTable.setRowHeight(24);
        detailsTable.setFont(new Font("Tahoma", Font.PLAIN, 11));
        detailsTable.setShowVerticalLines(false);
        detailsTable.setGridColor(GRID);
        detailsTable.setSelectionBackground(ROW_PICKED);
        detailsTable.setSelectionForeground(Color.BLACK);

        detailsTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 11));
        detailsTable.getTableHeader().setBackground(HEADER_BG);
        detailsTable.getTableHeader().setForeground(GREY_TEXT);
        detailsTable.getTableHeader().setReorderingAllowed(false);

        detailsTable.getColumnModel().getColumn(0).setPreferredWidth(164);
        detailsTable.getColumnModel().getColumn(1).setPreferredWidth(42);
        detailsTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        detailsTable.getColumnModel().getColumn(3).setPreferredWidth(70);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        detailsTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        detailsTable.getColumnModel().getColumn(2).setCellRenderer(makeCurrencyRenderer(SwingConstants.CENTER));
        detailsTable.getColumnModel().getColumn(3).setCellRenderer(makeCurrencyRenderer(SwingConstants.RIGHT));

        JScrollPane detailsScroll = new JScrollPane(detailsTable);
        detailsScroll.setBorder(new LineBorder(Color.BLACK));
        detailsScroll.getViewport().setBackground(Color.WHITE);
        detailsScroll.setBounds(16, 182, 364, 160);
        detailsCard.add(detailsScroll);

        // ==================== MONEY STRIP ====================

        JPanel strip = new JPanel();
        strip.setLayout(null);
        strip.setBackground(STRIP_BG);
        strip.setBorder(new LineBorder(CARD_BORDER));
        strip.setBounds(16, 352, 364, 142);
        detailsCard.add(strip);

        JLabel lblSubtotalCap = new JLabel("Subtotal");
        lblSubtotalCap.setForeground(GREY_TEXT);
        lblSubtotalCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSubtotalCap.setBounds(14, 10, 140, 18);
        strip.add(lblSubtotalCap);

        lblSubtotal = new JLabel("$0.00", SwingConstants.RIGHT);
        lblSubtotal.setForeground(Color.BLACK);
        lblSubtotal.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblSubtotal.setBounds(170, 10, 180, 18);
        strip.add(lblSubtotal);

        JLabel lblPointsUsedCap = new JLabel("Points Used");
        lblPointsUsedCap.setForeground(GREY_TEXT);
        lblPointsUsedCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblPointsUsedCap.setBounds(14, 36, 140, 18);
        strip.add(lblPointsUsedCap);

        lblPointsUsed = new JLabel("$0.00", SwingConstants.RIGHT);
        lblPointsUsed.setForeground(new Color(217, 138, 12));
        lblPointsUsed.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblPointsUsed.setBounds(170, 36, 180, 18);
        strip.add(lblPointsUsed);

        JLabel lblDiscountCap = new JLabel("Discount");
        lblDiscountCap.setForeground(GREEN);
        lblDiscountCap.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblDiscountCap.setBounds(14, 62, 140, 18);
        strip.add(lblDiscountCap);

        lblDiscount = new JLabel("$0.00", SwingConstants.RIGHT);
        lblDiscount.setForeground(GREEN);
        lblDiscount.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblDiscount.setBounds(170, 62, 180, 18);
        strip.add(lblDiscount);

        JSeparator moneySep = new JSeparator();
        moneySep.setBounds(14, 90, 336, 2);
        strip.add(moneySep);

        JLabel lblTotalCap = new JLabel("TOTAL (SGD)");
        lblTotalCap.setForeground(BLUE);
        lblTotalCap.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTotalCap.setBounds(14, 102, 140, 28);
        strip.add(lblTotalCap);

        lblTotal = new JLabel("$0.00", SwingConstants.RIGHT);
        lblTotal.setForeground(BLUE);
        lblTotal.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTotal.setBounds(170, 102, 180, 28);
        strip.add(lblTotal);

        applyFilters();
    }

    // ==================== FILTER ORDERS ====================

    private void applyFilters() {

        String search = txtSearch.getText().trim().toLowerCase();
        String staff = (String) cmbStaff.getSelectedItem();

        filtered.clear();

        for(Orders order : orders) {

            boolean matchSearch = search.isEmpty()
                    || order.getOrderId().toLowerCase().contains(search)
                    || order.getCashier().toLowerCase().contains(search);

            boolean matchStaff = staff == null
                    || staff.equals("All Staff")
                    || order.getCashier().equals(staff);

            if(matchSearch && matchStaff) {
                filtered.add(order);
            }
        }

        ordersModel.setRowCount(0);

        for(Orders order : filtered) {
            ordersModel.addRow(new Object[]{order.getOrderId(), order.getTime(), order.getCashier(), order.getTotal()});
        }

        selectedRow = -1;

        showDetailsFor(-1);
    }

    // ==================== SHOW ORDER DETAILS ====================

    private void showDetailsFor(int row) {

        detailsModel.setRowCount(0);

        if(row < 0 || row >= filtered.size()) {
            lblOrderId.setText("-");
            lblDateTime.setText("-");
            lblStaff.setText("-");
            lblMemberName.setText("-");
            lblSubtotal.setText("$0.00");
            lblPointsUsed.setText("$0.00");
            lblDiscount.setText("$0.00");
            lblTotal.setText("$0.00");
            return;
        }

        Orders order = filtered.get(row);

        lblOrderId.setText(order.getOrderId());
        lblDateTime.setText(order.getTime());
        lblStaff.setText(order.getCashier());

        if(order.hasMember()) {

            Membership member = main.getController().getMember(order.getMemberId());

            if(member == null) {
                lblMemberName.setText(order.getMemberId() + " (no longer on file)");
            } else {
                lblMemberName.setText(member.getName() + " (" + member.getMemberId() + ")");
            }

        } else {
            lblMemberName.setText("-");
        }

        double subtotal = 0;

        for(OrderItem item : order.getItems()) {

            detailsModel.addRow(new Object[]{
                    item.getItemName(),
                    item.getQty(),
                    item.getPrice(),
                    item.getSubtotal()
            });

            subtotal = subtotal + item.getSubtotal();
        }

        double discount = subtotal - order.getTotal();

        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblPointsUsed.setText("$0.00");
        lblDiscount.setText(String.format("- $%.2f", discount));
        lblTotal.setText(String.format("$%.2f", order.getTotal()));
    }

    // ==================== DATE ====================

    private Date readDate(String text) {

        if(text == null) {
            return null;
        }

        try {
            return new SimpleDateFormat("d/M/yyyy H:mm").parse(text.trim());
        } catch(Exception e) {
            return null;
        }
    }

    // ==================== CURRENCY FORMAT ====================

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

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {

                super.getTableCellRendererComponent(table, value, selected, focus, row, column);

                setBorder(new EmptyBorder(0, 4, 0, 4));

                return this;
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