package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JComboBox;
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
import data.Orders;
import data.User;

public class ManageUserScreen extends JPanel {

    private static final long serialVersionUID = 1L;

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

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel model;

    private JLabel lblUsersValue;
    private JLabel lblStaffValue;
    private JLabel lblManagerValue;

    private Vector<Integer> shown = new Vector<>();

    public ManageUserScreen(MainFrame main , ManagerDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;

        setBorder(new LineBorder(Color.BLACK));
        setLayout(null);
        setBackground(PAGE_BG);
        setPreferredSize(new Dimension(1140, 670));

        // ==================== HEADER ====================

        JLabel lblTitle = new JLabel("User Management");
        lblTitle.setForeground(GREEN);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblTitle.setBounds(16, 10, 360, 30);
        add(lblTitle);

        JLabel lblSub = new JLabel("Manage staff and manager accounts");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSub.setBounds(16, 38, 360, 18);
        add(lblSub);

        // ==================== TOTAL USERS CARD ====================

        JPanel usersCard = new JPanel();
        usersCard.setLayout(null);
        usersCard.setBackground(Color.WHITE);
        usersCard.setBorder(new LineBorder(Color.BLACK));
        usersCard.setBounds(16, 74, 354, 100);
        add(usersCard);

        JLabel capUsers = new JLabel("Total Users", SwingConstants.CENTER);
        capUsers.setForeground(GREY_TEXT);
        capUsers.setFont(new Font("Tahoma", Font.BOLD, 12));
        capUsers.setBounds(0, 20, 354, 20);
        usersCard.add(capUsers);

        lblUsersValue = new JLabel("0", SwingConstants.CENTER);
        lblUsersValue.setForeground(BLUE);
        lblUsersValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblUsersValue.setBounds(0, 48, 354, 32);
        usersCard.add(lblUsersValue);

        // ==================== STAFF CARD ====================

        JPanel staffCard = new JPanel();
        staffCard.setLayout(null);
        staffCard.setBackground(Color.WHITE);
        staffCard.setBorder(new LineBorder(Color.BLACK));
        staffCard.setBounds(393, 74, 354, 100);
        add(staffCard);

        JLabel capStaff = new JLabel("Staff", SwingConstants.CENTER);
        capStaff.setForeground(GREY_TEXT);
        capStaff.setFont(new Font("Tahoma", Font.BOLD, 12));
        capStaff.setBounds(0, 20, 354, 20);
        staffCard.add(capStaff);

        lblStaffValue = new JLabel("0", SwingConstants.CENTER);
        lblStaffValue.setForeground(GREEN);
        lblStaffValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblStaffValue.setBounds(0, 48, 354, 32);
        staffCard.add(lblStaffValue);

        // ==================== MANAGER CARD ====================

        JPanel managerCard = new JPanel();
        managerCard.setLayout(null);
        managerCard.setBackground(Color.WHITE);
        managerCard.setBorder(new LineBorder(Color.BLACK));
        managerCard.setBounds(770, 74, 354, 100);
        add(managerCard);

        JLabel capManager = new JLabel("Managers", SwingConstants.CENTER);
        capManager.setForeground(GREY_TEXT);
        capManager.setFont(new Font("Tahoma", Font.BOLD, 12));
        capManager.setBounds(0, 20, 354, 20);
        managerCard.add(capManager);

        lblManagerValue = new JLabel("0", SwingConstants.CENTER);
        lblManagerValue.setForeground(ORANGE);
        lblManagerValue.setFont(new Font("Tahoma", Font.BOLD, 26));
        lblManagerValue.setBounds(0, 48, 354, 32);
        managerCard.add(lblManagerValue);

        // ==================== SEARCH ====================

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSearch.setBounds(16, 184, 55, 26);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setToolTipText("Search user name");
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtSearch.setBounds(63, 184, 400, 26);
        txtSearch.addActionListener(e -> refresh());
        add(txtSearch);

        JLabel lblHint = new JLabel("Search by name. Click a column heading to sort.");
        lblHint.setForeground(GREY_TEXT);
        lblHint.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblHint.setBounds(16, 230, 500, 20);
        add(lblHint);

        // ==================== TABLE ====================

        model = new DefaultTableModel(new Object[]{"Name", "Password", "Role", "Orders", "Total Sales"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 3) return Integer.class;
                if(column == 4) return Double.class;
                return String.class;
            }
        };

        table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setBorder(new LineBorder(Color.BLACK));
        table.setShowVerticalLines(false);
        table.setRowHeight(32);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setGridColor(GRID);
        table.setSelectionBackground(ROW_PICKED);
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(GREY_TEXT);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(300);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);

        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(3).setCellRenderer(centered);

        DefaultTableCellRenderer roleRenderer = new DefaultTableCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {

                super.getTableCellRendererComponent(table, value, selected, focus, row, column);

                if("Manager".equalsIgnoreCase(String.valueOf(value))) {
                    setForeground(ORANGE);
                } else {
                    setForeground(GREEN);
                }

                setFont(new Font("Tahoma", Font.BOLD, 12));

                return this;
            }
        };

        roleRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(roleRenderer);

        DefaultTableCellRenderer moneyRenderer = new DefaultTableCellRenderer() {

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

        moneyRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(moneyRenderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Color.BLACK));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBounds(16, 276, 1108, 300);
        add(scroll);

        // ==================== ADD USER ====================

        JButton btnAdd = new JButton("Add User");
        btnAdd.setBackground(BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnAdd.setFocusPainted(false);
        btnAdd.setBounds(16, 600, 350, 40);
        btnAdd.addActionListener(e -> dashboard.showRegUserScreen());
        add(btnAdd);

        // ==================== EDIT USER ====================

        JButton btnEdit = new JButton("Edit User");
        btnEdit.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnEdit.setFocusPainted(false);
        btnEdit.setBounds(395, 600, 350, 40);

        btnEdit.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if(selectedRow == -1) {
                showError("Please select a user first.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);

            if(modelRow < 0 || modelRow >= shown.size()) {
                return;
            }

            int userIndex = shown.get(modelRow);

            User user = main.getController().getAllUsers().get(userIndex);

            JTextField editName = new JTextField(user.getName());
            JTextField editPassword = new JTextField();
            JComboBox<String> editRole = new JComboBox<>(new String[]{"Staff", "Manager"});

            editRole.setSelectedItem(user.getRole());

            JPanel editPanel = new JPanel(new GridLayout(3, 2, 8, 8));

            editPanel.add(new JLabel("Name:"));
            editPanel.add(editName);

            editPanel.add(new JLabel("New Password:"));
            editPanel.add(editPassword);

            editPanel.add(new JLabel("Role:"));
            editPanel.add(editRole);

            int result = JOptionPane.showConfirmDialog(this, editPanel, "Edit User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if(result != JOptionPane.OK_OPTION) {
                return;
            }

            String newName = editName.getText().trim();
            String newPassword = editPassword.getText().trim();
            String newRole = (String) editRole.getSelectedItem();

            if(newName.isEmpty()) {
                showError("Name cannot be empty.");
                return;
            }

            if(newPassword.isEmpty()) {
                newPassword = user.getPwd();
            }

            main.getController().editUser(userIndex, newName, newPassword, newRole);

            refresh();

            JOptionPane.showMessageDialog(this, "User updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        add(btnEdit);

        // ==================== DELETE USER ====================

        JButton btnDelete = new JButton("Delete User");
        btnDelete.setBackground(RED);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnDelete.setFocusPainted(false);
        btnDelete.setBounds(770, 600, 354, 40);

        btnDelete.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if(selectedRow == -1) {
                showError("Please select a user first.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);

            if(modelRow < 0 || modelRow >= shown.size()) {
                return;
            }

            int userIndex = shown.get(modelRow);

            User user = main.getController().getAllUsers().get(userIndex);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete:\n\n"
                    + user.getName()
                    + " ("
                    + user.getRole()
                    + ")?\n\nThis action cannot be undone.",
                    "Delete User",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if(confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            boolean deleteOwnAccount = user.getName().equalsIgnoreCase(main.getCurrentUser());

            main.getController().deleteUser(userIndex);

            refresh();

            JOptionPane.showMessageDialog(this, "User deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            
            if(deleteOwnAccount) {
            	main.showLogin();
            }
    
        });

        add(btnDelete);

        refresh();
    }

    // ==================== REFRESH ====================

    private void refresh() {

        String search = txtSearch.getText().trim().toLowerCase();

        Vector<User> users = main.getController().getAllUsers();
        Vector<Orders> orders = main.getController().getAllOrders();

        model.setRowCount(0);
        shown.clear();

        int staff = 0;
        int managers = 0;

        for(int i = 0; i < users.size(); i++) {

            User user = users.get(i);

            if("Staff".equalsIgnoreCase(user.getRole())) {
                staff++;
            }

            if("Manager".equalsIgnoreCase(user.getRole())) {
                managers++;
            }

            if(!search.isEmpty() && !user.getName().toLowerCase().contains(search)) {
                continue;
            }

            int orderCount = 0;
            double totalSales = 0;

            for(Orders order : orders) {

                if(user.getName().equalsIgnoreCase(order.getCashier())) {
                    orderCount++;
                    totalSales = totalSales + order.getTotal();
                }
            }

            shown.add(i);

            model.addRow(new Object[]{
                    user.getName(),
                    "********",
                    user.getRole(),
                    orderCount,
                    totalSales
            });
        }

        lblUsersValue.setText(String.valueOf(users.size()));
        lblStaffValue.setText(String.valueOf(staff));
        lblManagerValue.setText(String.valueOf(managers));
    }

    // ==================== ERROR ====================

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}