package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import controller.MainFrame;

public class RegUserScreen extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextField txtNewUser;
    private JPasswordField txtNewPwd;
    private JComboBox<String> roleselect;

    private String roleselected = null;
    private char defaultEchoChar;

    private MainFrame main;
    private ManagerDashboard dashboard;
    
    public RegUserScreen(MainFrame main) {
        this(main, null);
    }

    public RegUserScreen(MainFrame main ,  ManagerDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;

        setLayout(null);
        setPreferredSize(new Dimension(582, 455));

        // ==================== TITLE ====================

        JLabel lblCreateAcc = new JLabel("Create New Account");
        lblCreateAcc.setFont(new Font("Comic Sans MS", Font.BOLD, 23));
        lblCreateAcc.setHorizontalAlignment(SwingConstants.CENTER);
        lblCreateAcc.setBounds(137, 89, 309, 44);
        add(lblCreateAcc);

        // ==================== USERNAME ====================

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setHorizontalAlignment(SwingConstants.LEFT);
        lblUsername.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
        lblUsername.setBounds(128, 143, 119, 31);
        add(lblUsername);

        txtNewUser = new JTextField();
        txtNewUser.setColumns(10);
        txtNewUser.setBounds(262, 152, 192, 19);
        add(txtNewUser);

        // ==================== PASSWORD ====================

        JLabel lblPass = new JLabel("Password:");
        lblPass.setHorizontalAlignment(SwingConstants.LEFT);
        lblPass.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
        lblPass.setBounds(128, 175, 119, 31);
        add(lblPass);

        txtNewPwd = new JPasswordField();
        txtNewPwd.setColumns(10);
        txtNewPwd.setBounds(262, 184, 192, 19);
        add(txtNewPwd);

        defaultEchoChar = txtNewPwd.getEchoChar();

        JCheckBox chkbxShowPwd = new JCheckBox("Show Password");
        chkbxShowPwd.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        chkbxShowPwd.setBounds(262, 212, 142, 21);

        chkbxShowPwd.addActionListener(e -> {
            if(chkbxShowPwd.isSelected()) {
                txtNewPwd.setEchoChar((char) 0);
            } else {
                txtNewPwd.setEchoChar(defaultEchoChar);
            }
        });

        add(chkbxShowPwd);

        // ==================== ROLE ====================

        JLabel lblRole = new JLabel("Role:");
        lblRole.setHorizontalAlignment(SwingConstants.LEFT);
        lblRole.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
        lblRole.setBounds(128, 254, 119, 31);
        add(lblRole);

        roleselect = new JComboBox<>(new String[]{" ", "STAFF", "MANAGER"});
        roleselect.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        roleselect.setBounds(262, 254, 192, 31);

        roleselect.addActionListener(e -> {

            String selectedRole = roleselect.getSelectedItem().toString();

            if("STAFF".equals(selectedRole)) {
                roleselected = "Staff";
                return;
            }

            if(!"MANAGER".equals(selectedRole)) {
                roleselected = null;
                return;
            }

            String managerCode = JOptionPane.showInputDialog(this, "Enter Manager ID:");

            if("6767".equals(managerCode)) {
                JOptionPane.showMessageDialog(this, "Access Granted", "Success", JOptionPane.INFORMATION_MESSAGE);
                roleselected = "Manager";

            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID. Access Denied", "Error", JOptionPane.ERROR_MESSAGE);
                roleselect.setSelectedItem("STAFF");
            }
        });

        add(roleselect);

        // ==================== REGISTER ====================

        JButton btnRegister = new JButton("Register");
        btnRegister.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
        btnRegister.setBackground(new Color(128, 255, 255));
        btnRegister.setBounds(128, 295, 326, 31);

        btnRegister.addActionListener(e -> {

            String username = txtNewUser.getText().trim();
            String password = new String(txtNewPwd.getPassword());

            if(username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and Password cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if(roleselected == null) {
                JOptionPane.showMessageDialog(this, "Please select a role!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean registered = main.getController().regUser(username, password, roleselected);

            if(!registered) {
                JOptionPane.showMessageDialog(this, "The username \"" + username + "\" has been used.\nPlease choose a different one.", "Username Taken", JOptionPane.INFORMATION_MESSAGE);

                txtNewUser.setText("");
                txtNewUser.requestFocus();

                return;
            }

            JOptionPane.showMessageDialog(this, roleselected + " account " + username + " registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            txtNewUser.setText("");
            txtNewPwd.setText("");
            roleselected = null;

            main.showLogin();
        });

        add(btnRegister);

        // ==================== BACK ====================

        JButton btnBackToLogin = new JButton("Back to Login");
        btnBackToLogin.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
        btnBackToLogin.setBackground(new Color(192, 192, 192));
        btnBackToLogin.setBounds(128, 336, 326, 31);

        btnBackToLogin.addActionListener(e -> {
            goBack();
        });

        add(btnBackToLogin);
    }
    
    // ==================== BACK ====================

    private void goBack() {
        if(dashboard != null) {
            dashboard.showManageUserScreen();
        } else {
            main.showLogin();
        }
    }
}