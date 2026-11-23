package gui;

import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.SwingConstants;

import controller.MainFrame;
import javax.swing.JTextField;
import javax.swing.JCheckBox;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.ImageIcon;

// The very first screen shown when the app launches. Collects a username,
// password, and role (Staff/Manager), checks them against Controller, and
// on success sends the user to either StaffScreen or ManagerScreen.
// Button events use lambda expressions (e -> { ... }) to keep the code shorter
// while preserving exactly the same GUI behaviour.
public class LoginScreen extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField txtUser;
	private MainFrame main;
	private JPasswordField txtPwd;
	private JRadioButton rdbtnStaff, rdbtnManager;
	private char defaultEchoChar; // the character normally used to mask the password (e.g. a dot), remembered so "Show Password" can turn masking back on

	/**
	 * Create the panel.
	 */
	public LoginScreen(MainFrame main) {
		this.main = main;
		setLayout(null);
		setPreferredSize(new Dimension(582, 455));

		JLabel lblJoymark = new JLabel("Minimart");
		lblJoymark.setForeground(new Color(255, 128, 0));
		lblJoymark.setHorizontalAlignment(SwingConstants.CENTER);
		lblJoymark.setFont(new Font("Comic Sans MS", Font.BOLD, 23));
		lblJoymark.setBounds(185, 90, 110, 31);
		add(lblJoymark);

		JLabel lblUsername = new JLabel("Username:");
		lblUsername.setHorizontalAlignment(SwingConstants.LEFT);
		lblUsername.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
		lblUsername.setBounds(113, 148, 119, 31);
		add(lblUsername);

		JLabel lblPass = new JLabel("Password:");
		lblPass.setHorizontalAlignment(SwingConstants.LEFT);
		lblPass.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
		lblPass.setBounds(113, 186, 119, 31);
		add(lblPass);

		JLabel lblRole = new JLabel("Role:");
		lblRole.setHorizontalAlignment(SwingConstants.LEFT);
		lblRole.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
		lblRole.setBounds(113, 250, 119, 31);
		add(lblRole);

		txtUser = new JTextField();
		txtUser.setBounds(247, 157, 222, 19);
		add(txtUser);
		txtUser.setColumns(10);

		txtPwd = new JPasswordField(10);
		txtPwd.setColumns(10);
		txtPwd.setBounds(247, 195, 222, 19);
		add(txtPwd);
		// Remember the field's normal masking character before anything changes it,
		// so "Show Password" can be switched off again later.
		defaultEchoChar = txtPwd.getEchoChar();

		JCheckBox chkbxShowPwd = new JCheckBox("Show Password");
		chkbxShowPwd.addActionListener(e -> {
			if(chkbxShowPwd.isSelected())
				txtPwd.setEchoChar((char) 0); // 0 means "don't mask, show the real characters"
			 else
				txtPwd.setEchoChar(defaultEchoChar);
		});

		chkbxShowPwd.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
		chkbxShowPwd.setBounds(247, 223, 142, 21);
		add(chkbxShowPwd);



		// A ButtonGroup makes the two radio buttons mutually exclusive -
		// selecting one automatically deselects the other.
		ButtonGroup usrTypeGroup = new ButtonGroup();
		this.rdbtnStaff = new JRadioButton("Staff");
		rdbtnStaff.setFont(new Font("Comic Sans MS", Font.PLAIN, 13));
		rdbtnStaff.setBounds(247, 256, 103, 21);
		add(rdbtnStaff);
		usrTypeGroup.add(rdbtnStaff);

		this.rdbtnManager = new JRadioButton("Manager");
		rdbtnManager.setFont(new Font("Comic Sans MS", Font.PLAIN, 13));
		rdbtnManager.setBounds(366, 256, 103, 21);
		add(rdbtnManager);
		usrTypeGroup.add(rdbtnManager);



		JButton btnRegisterUser = new JButton("Register User");
		btnRegisterUser.addActionListener(e -> {
			System.out.println("[LoginScreen] Register User button pressed");
			main.showRegScreen();
		});
		btnRegisterUser.setBackground(new Color(192, 192, 192));
		btnRegisterUser.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
		btnRegisterUser.setBounds(113, 331, 356, 31);
		add(btnRegisterUser);




		JButton btnlogin = new JButton("Login");
		// Keep the button listener short. The login steps are in one named method below.
		btnlogin.addActionListener(e -> login(chkbxShowPwd));
		btnlogin.setBackground(new Color(0, 255, 255));
		btnlogin.setFont(new Font("Comic Sans MS", Font.PLAIN, 17));
		btnlogin.setBounds(113, 290, 356, 31);
		add(btnlogin);
		
		JLabel lblJoymark_1 = new JLabel("Joy");
		lblJoymark_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblJoymark_1.setForeground(Color.RED);
		lblJoymark_1.setFont(new Font("Comic Sans MS", Font.BOLD, 23));
		lblJoymark_1.setBounds(129, 90, 57, 31);
		add(lblJoymark_1);
		
		JLabel lblJoymark_1_1 = new JLabel("System Login");
		lblJoymark_1_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblJoymark_1_1.setForeground(new Color(0, 0, 0));
		lblJoymark_1_1.setFont(new Font("Comic Sans MS", Font.BOLD, 23));
		lblJoymark_1_1.setBounds(294, 90, 162, 31);
		add(lblJoymark_1_1);
	}
	// Checks the form, verifies the account, then opens the correct dashboard.
	private void login(JCheckBox showPasswordCheckBox) {
		System.out.println("[LoginScreen] Login button pressed");

		String username = txtUser.getText();
		String password = new String(txtPwd.getPassword());
		String roleType;

		if (rdbtnStaff.isSelected()) {
			roleType = "Staff";
		} else if (rdbtnManager.isSelected()) {
			roleType = "Manager";
		} else {
			JOptionPane.showMessageDialog(this, "Please select a user Type [Staff or Manager]", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (!main.getController().verifyUser(username, password, roleType)) {
			JOptionPane.showMessageDialog(this, "Login Failed! Invalid Username, Password, Or Role Type", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		JOptionPane.showMessageDialog(this, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
		main.setCurrentUser(username);
		main.setCurrentRole(roleType);

		if ("Manager".equals(roleType)) {
			main.showManagerDashboard();
		} else {
			main.showStaffScreen();
		}

		// Reset the form in case the same screen is shown again later.
		txtUser.setText("");
		txtPwd.setText("");
		showPasswordCheckBox.setSelected(false);
		rdbtnStaff.setSelected(true);
	}
}
