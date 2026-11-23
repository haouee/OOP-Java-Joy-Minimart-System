package gui;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import controller.MainFrame;
import data.Orders;

public class StaffDashboard extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SCREEN_WIDTH = 1360;
    private static final int SCREEN_HEIGHT = 740;
    private static final int HEADER_HEIGHT = 70;
    private static final int MENU_WIDTH = 220;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color ORANGE = new Color(232, 130, 20);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color MENU_BG = new Color(235, 245, 255);
    private static final Color RED = new Color(200, 40, 40);

    private MainFrame main;
    private CardLayout card;
    private JPanel contentPanel;

    public StaffDashboard(MainFrame main) {
        this.main = main;

        setLayout(null);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.WHITE);

        // ==================== HEADER ====================

        JPanel header = new JPanel();
        header.setLayout(null);
        header.setBackground(Color.WHITE);
        header.setBorder(new LineBorder(Color.BLACK));
        header.setBounds(0, 0, SCREEN_WIDTH, HEADER_HEIGHT);
        add(header);

        JLabel lblJoy = new JLabel("Joy");
        lblJoy.setForeground(Color.RED);
        lblJoy.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblJoy.setBounds(20, 12, 55, 30);
        header.add(lblJoy);

        JLabel lblMinimart = new JLabel("Minimart");
        lblMinimart.setForeground(ORANGE);
        lblMinimart.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblMinimart.setBounds(66, 12, 109, 30);
        header.add(lblMinimart);

        JLabel lblSub = new JLabel("Staff Dashboard");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblSub.setBounds(21, 40, 220, 16);
        header.add(lblSub);

        Date now = new Date();

        JLabel lblUser = new JLabel("Staff: " + main.getCurrentUser());
        lblUser.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblUser.setBounds(960, 25, 180, 20);
        header.add(lblUser);

        JLabel lblDate = new JLabel(new SimpleDateFormat("dd MMM yyyy").format(now));
        lblDate.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblDate.setBounds(1150, 25, 105, 20);
        header.add(lblDate);

        JLabel lblTime = new JLabel(new SimpleDateFormat("hh:mm a").format(now));
        lblTime.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblTime.setBounds(1260, 25, 90, 20);
        header.add(lblTime);

        // ==================== SIDE MENU ====================

        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(null);
        sidePanel.setBackground(MENU_BG);
        sidePanel.setBorder(new LineBorder(Color.BLACK));
        sidePanel.setBounds(0, HEADER_HEIGHT, MENU_WIDTH, SCREEN_HEIGHT - HEADER_HEIGHT);
        add(sidePanel);

        JLabel lblMenu = new JLabel("STAFF MENU", SwingConstants.CENTER);
        lblMenu.setOpaque(true);
        lblMenu.setBackground(new Color(255, 128, 0));
        lblMenu.setForeground(Color.WHITE);
        lblMenu.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblMenu.setBounds(0, 0, MENU_WIDTH, 44);
        sidePanel.add(lblMenu);

        JButton btnDashboard = new JButton("Dashboard");
        btnDashboard.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnDashboard.setBounds(20, 110, 180, 40);
        btnDashboard.addActionListener(e -> showHomePanel());
        sidePanel.add(btnDashboard);

        JButton btnNewOrders = new JButton("New Orders");
        btnNewOrders.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnNewOrders.setBounds(20, 167, 180, 40);
        btnNewOrders.addActionListener(e -> showStaffOrderScreen());
        sidePanel.add(btnNewOrders);

        JButton btnViewOrders = new JButton("View Orders");
        btnViewOrders.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnViewOrders.setBounds(20, 224, 180, 40);
        btnViewOrders.addActionListener(e -> showViewStaffOrders());
        sidePanel.add(btnViewOrders);

        JButton btnProfile = new JButton("View Profile");
        btnProfile.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnProfile.setBounds(20, 281, 180, 40);
        btnProfile.addActionListener(e -> showViewProfileScreen());
        sidePanel.add(btnProfile);

        JButton btnRegMember = new JButton("Register New Member");
        btnRegMember.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnRegMember.setBounds(20, 338, 180, 40);
        btnRegMember.addActionListener(e -> showRegNewMember());
        sidePanel.add(btnRegMember);

        JButton btnViewMembers = new JButton("View Members");
        btnViewMembers.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnViewMembers.setBounds(20, 395, 180, 40);
        btnViewMembers.addActionListener(e -> showViewMembersScreen());
        sidePanel.add(btnViewMembers);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setForeground(RED);
        btnLogout.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnLogout.setBounds(20, 452, 180, 40);
        btnLogout.addActionListener(e -> main.showLogin());
        sidePanel.add(btnLogout);

        // ==================== CONTENT ====================

        card = new CardLayout();

        contentPanel = new JPanel(card);
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBounds(MENU_WIDTH, HEADER_HEIGHT, SCREEN_WIDTH - MENU_WIDTH, SCREEN_HEIGHT - HEADER_HEIGHT);
        add(contentPanel);

        JPanel homePanel = new JPanel();
        homePanel.setLayout(null);
        homePanel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Welcome, " + main.getCurrentUser());
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblTitle.setBounds(40, 40, 500, 34);
        homePanel.add(lblTitle);

        JLabel lblMessage = new JLabel("Pick something from the menu on the left to get started.");
        lblMessage.setForeground(GREY_TEXT);
        lblMessage.setFont(new Font("Tahoma", Font.PLAIN, 14));
        lblMessage.setBounds(40, 80, 600, 24);
        homePanel.add(lblMessage);

        contentPanel.add(homePanel, "HOME");

        showHomePanel();
    }

    // ==================== SHOW SCREEN ====================

    private void showScreen(JPanel screen, String name) {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(screen);

        contentPanel.add(centerPanel, name);
        card.show(contentPanel, name);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ==================== NAVIGATION ====================

    public void showHomePanel() {
        card.show(contentPanel, "HOME");
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showStaffOrderScreen() {
        showScreen(new StaffOrderScreen(main, this), "NEW_ORDERS");
    }

    public void showViewStaffOrders() {
        showScreen(new ViewStaffOrder(main, this), "VIEW_ORDERS");
    }

    public void showEditOrder(Orders order) {
        showScreen(new EditOrder(main, order, this), "EDIT_ORDER");
    }

    public void showViewProfileScreen() {
        showScreen(new ViewMyProfile(main), "VIEW_PROFILE");
    }

    public void showRegNewMember() {
        showScreen(new RegNewMember(main, this), "REGISTER_MEMBER");
    }

    public void showViewMembersScreen() {
        showScreen(new ViewMemberScreen(main), "VIEW_MEMBERS");
    }
}