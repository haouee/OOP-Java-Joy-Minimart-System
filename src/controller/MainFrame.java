package controller;

import java.awt.CardLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import gui.LoginScreen;
import gui.ManagerDashboard;
import gui.RegUserScreen;
import gui.StaffDashboard;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private CardLayout card;
    private Controller cont;

    private String currentUser;
    private String currentRole;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch(Exception e) {
                e.printStackTrace();
            }
        });
    }

    public MainFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);

        card = new CardLayout();
        contentPane.setLayout(card);

        cont = new Controller();

        showLogin();
    }

    // ==================== GETTERS / SETTERS ====================

    public Controller getController() {
        return cont;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(String currentUser) {
        this.currentUser = currentUser;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    public void setCurrentRole(String currentRole) {
        this.currentRole = currentRole;
    }

    // ==================== LOGIN ====================

    public void showLogin() {
        currentUser = null;
        currentRole = null;
        contentPane.removeAll();

        LoginScreen loginScreen = new LoginScreen(this);
        contentPane.add(loginScreen, "LOGIN");
        card.show(contentPane, "LOGIN");

        refreshFrame();
    }

    // ==================== REGISTER USER ====================

    public void showRegScreen() {
        contentPane.removeAll();

        RegUserScreen regScreen = new RegUserScreen(this);
        contentPane.add(regScreen, "REGISTER_USER");
        card.show(contentPane, "REGISTER_USER");

        refreshFrame();
    }

    // ==================== STAFF ====================

    public void showStaffScreen() {
        contentPane.removeAll();

        StaffDashboard dashboard = new StaffDashboard(this);
        contentPane.add(dashboard, "STAFF_DASHBOARD");
        card.show(contentPane, "STAFF_DASHBOARD");

        refreshFrame();
    }

    // ==================== MANAGER ====================

    public void showManagerDashboard() {
        contentPane.removeAll();

        ManagerDashboard dashboard = new ManagerDashboard(this);
        contentPane.add(dashboard, "MANAGER_DASHBOARD");
        card.show(contentPane, "MANAGER_DASHBOARD");

        refreshFrame();
    }

    // ==================== REFRESH ====================

    private void refreshFrame() {
        contentPane.revalidate();
        contentPane.repaint();
        pack();
        setLocationRelativeTo(null);
    }
}