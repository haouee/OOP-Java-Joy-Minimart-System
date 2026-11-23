package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;

import com.toedter.calendar.JDateChooser;

import controller.MainFrame;

public class RegNewMember extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SCREEN_WIDTH = 940;
    private static final int SCREEN_HEIGHT = 640;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREEN = new Color(15, 157, 88);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color BOX_GREEN = new Color(235, 247, 238);
    private static final Color ICON_BLUE = new Color(226, 236, 252);

    private static final String HINT_NAME = "Enter full name";
    private static final String HINT_PHONE = "Enter phone number";
    private static final String HINT_EMAIL = "Enter email address";
    private static final String HINT_ADDRESS = "Enter address";
    private static final String DATE_FORMAT = "dd/MM/yyyy";

    private MainFrame main;
    private StaffDashboard dashboard;

    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JTextArea txtAddress;
    private JDateChooser dateDob;
    private JComboBox<String> cmbStore;
    private JCheckBox chkAgree;

    public RegNewMember(MainFrame main , StaffDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;

        setBorder(new LineBorder(Color.BLACK));
        setLayout(null);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        // ==================== HEADER ====================

        JPanel header = new JPanel();
        header.setLayout(null);
        header.setBackground(BLUE);
        header.setBounds(0, 0, SCREEN_WIDTH, 56);
        add(header);

        JLabel lblTitle = new JLabel("REGISTER NEW MEMBER");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTitle.setBounds(24, 14, 500, 28);
        header.add(lblTitle);

        JButton btnClose = new JButton("X");
        btnClose.setForeground(Color.WHITE);
        btnClose.setBackground(BLUE);
        btnClose.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnClose.setBounds(886, 13, 34, 30);
        btnClose.addActionListener(e -> dashboard.showStaffOrderScreen());
        header.add(btnClose);

        // ==================== MEMBER INFORMATION ====================

        JLabel lblSection = new JLabel("MEMBER INFORMATION");
        lblSection.setForeground(BLUE);
        lblSection.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblSection.setBounds(24, 76, 300, 22);
        add(lblSection);

        JSeparator sepInfo = new JSeparator();
        sepInfo.setBounds(24, 102, 456, 2);
        add(sepInfo);

        JLabel lblName = new JLabel("Full Name *");
        lblName.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblName.setBounds(24, 120, 172, 24);
        add(lblName);

        txtName = new JTextField();
        txtName.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtName.setBounds(200, 118, 280, 28);
        addHint(txtName, HINT_NAME);
        add(txtName);

        JLabel lblPhone = new JLabel("Phone Number *");
        lblPhone.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblPhone.setBounds(24, 158, 172, 24);
        add(lblPhone);

        txtPhone = new JTextField();
        txtPhone.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtPhone.setBounds(200, 156, 280, 28);
        addHint(txtPhone, HINT_PHONE);
        add(txtPhone);

        JLabel lblEmail = new JLabel("Email (Optional)");
        lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblEmail.setBounds(24, 196, 172, 24);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtEmail.setBounds(200, 194, 280, 28);
        addHint(txtEmail, HINT_EMAIL);
        add(txtEmail);

        JLabel lblDob = new JLabel("Date of Birth (Optional)");
        lblDob.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblDob.setBounds(24, 234, 172, 24);
        add(lblDob);

        dateDob = new JDateChooser();
        dateDob.setDateFormatString(DATE_FORMAT);
        dateDob.setFont(new Font("Tahoma", Font.PLAIN, 12));
        dateDob.setBounds(200, 232, 280, 28);
        add(dateDob);

        JLabel lblAddress = new JLabel("Address (Optional)");
        lblAddress.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblAddress.setBounds(24, 272, 172, 24);
        add(lblAddress);

        txtAddress = new JTextArea();
        txtAddress.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        addHint(txtAddress, HINT_ADDRESS);
        txtAddress.setText("21 Tampines Ave 1, Singapore 529757");

        JScrollPane scrollAddress = new JScrollPane(txtAddress);
        scrollAddress.setBounds(200, 270, 280, 72);
        add(scrollAddress);

        JLabel lblStore = new JLabel("Preferred Store (Optional)");
        lblStore.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblStore.setBounds(24, 354, 172, 24);
        add(lblStore);

        String[] stores = {
                "Select store",
                "Joy Minimart - Tampines",
                "Joy Minimart - Bedok",
                "Joy Minimart - Jurong East",
                "Joy Minimart - Woodlands"
        };

        cmbStore = new JComboBox<>(stores);
        cmbStore.setFont(new Font("Tahoma", Font.PLAIN, 12));
        cmbStore.setBounds(200, 352, 280, 28);
        add(cmbStore);

        chkAgree = new JCheckBox("I agree to the Terms & Conditions and Privacy Policy.");
        chkAgree.setBackground(Color.WHITE);
        chkAgree.setFont(new Font("Tahoma", Font.PLAIN, 12));
        chkAgree.setBounds(21, 396, 460, 24);
        add(chkAgree);

        // ==================== WELCOME BOX ====================

        JPanel box = new JPanel();
        box.setLayout(null);
        box.setBackground(BOX_GREEN);
        box.setBorder(new LineBorder(new Color(200, 230, 210)));
        box.setBounds(505, 76, 410, 122);
        add(box);

        JLabel lblWelcome = new JLabel("WELCOME TO JOY MINIMART");
        lblWelcome.setForeground(GREEN);
        lblWelcome.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblWelcome.setBounds(18, 12, 374, 22);
        box.add(lblWelcome);

        JLabel lblLine1 = new JLabel("Register as a member and enjoy");
        lblLine1.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblLine1.setBounds(18, 36, 374, 18);
        box.add(lblLine1);

        JLabel lblDiscount = new JLabel("5% DISCOUNT");
        lblDiscount.setForeground(GREEN);
        lblDiscount.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblDiscount.setBounds(18, 56, 374, 30);
        box.add(lblDiscount);

        JLabel lblLine2 = new JLabel("on your total purchase!");
        lblLine2.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblLine2.setBounds(18, 88, 374, 18);
        box.add(lblLine2);

        // ==================== BENEFITS ====================

        JLabel lblBenefits = new JLabel("MEMBERSHIP BENEFITS");
        lblBenefits.setForeground(BLUE);
        lblBenefits.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblBenefits.setBounds(505, 216, 300, 22);
        add(lblBenefits);

        JSeparator sepBenefits = new JSeparator();
        sepBenefits.setBounds(505, 242, 410, 2);
        add(sepBenefits);

        String[] symbols = {"%", "*", "+", "!"};
        String[] titles = {"5% Discount", "Earn Points", "Redeem Rewards", "Exclusive Promotions"};
        String[] details = {
                "Enjoy 5% off on every purchase.",
                "Earn 1 point for every $1 spent.",
                "Redeem points for exciting rewards.",
                "Member-only promotions and special offers."
        };

        int[] yValues = {256, 322, 388, 454};

        for(int i = 0; i < titles.length; i++) {

            JPanel icon = new JPanel();
            icon.setLayout(null);
            icon.setBackground(ICON_BLUE);
            icon.setBounds(505, yValues[i], 40, 40);
            add(icon);

            JLabel lblSymbol = new JLabel(symbols[i], SwingConstants.CENTER);
            lblSymbol.setForeground(BLUE);
            lblSymbol.setFont(new Font("Tahoma", Font.BOLD, 16));
            lblSymbol.setBounds(0, 0, 40, 40);
            icon.add(lblSymbol);

            JLabel benefitTitle = new JLabel(titles[i]);
            benefitTitle.setFont(new Font("Tahoma", Font.BOLD, 12));
            benefitTitle.setBounds(556, yValues[i] + 2, 360, 18);
            add(benefitTitle);

            JLabel benefitDetail = new JLabel(details[i]);
            benefitDetail.setForeground(GREY_TEXT);
            benefitDetail.setFont(new Font("Tahoma", Font.PLAIN, 11));
            benefitDetail.setBounds(556, yValues[i] + 21, 360, 16);
            add(benefitDetail);
        }

        // ==================== BOTTOM BUTTONS ====================

        JSeparator sepBottom = new JSeparator();
        sepBottom.setBounds(24, 556, 891, 2);
        add(sepBottom);

        JButton btnCancel = new JButton("CANCEL");
        btnCancel.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnCancel.setBounds(556, 576, 170, 42);
        btnCancel.addActionListener(e -> dashboard.showStaffOrderScreen());
        add(btnCancel);

        JButton btnRegister = new JButton("REGISTER MEMBER");
        btnRegister.setBackground(BLUE);
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnRegister.setBounds(740, 576, 176, 42);

        btnRegister.addActionListener(e -> {

            String name = readField(txtName, HINT_NAME);
            String phone = readField(txtPhone, HINT_PHONE);

            if(name.isEmpty()) {
                showError("Please enter the member's full name.");
                return;
            }

            if(phone.isEmpty()) {
                showError("Please enter the member's phone number.");
                return;
            }

            if(!chkAgree.isSelected()) {
                showError("The member must agree to the Terms & Conditions before registering.");
                return;
            }

            String email = readField(txtEmail, HINT_EMAIL);
            String address = readField(txtAddress, HINT_ADDRESS);

            Date pickedDate = dateDob.getDate();
            String dob = "";

            if(pickedDate != null) {
                dob = new SimpleDateFormat(DATE_FORMAT).format(pickedDate);
            }

            String store = "";

            if(cmbStore.getSelectedIndex() > 0) {
                store = (String) cmbStore.getSelectedItem();
            }

            String memberId = main.getController().regMember(name, phone, email, dob, address, store);

            JOptionPane.showMessageDialog(
                    this,
                    name + " has been registered as a member!"
                    + "\n\nMembership ID: " + memberId
                    + "\n\nThey now get 5% off every purchase.",
                    "Member Registered",
                    JOptionPane.INFORMATION_MESSAGE
            );

            resetHint(txtName, HINT_NAME);
            resetHint(txtPhone, HINT_PHONE);
            resetHint(txtEmail, HINT_EMAIL);
            resetHint(txtAddress, HINT_ADDRESS);

            dateDob.setDate(null);
            cmbStore.setSelectedIndex(0);
            chkAgree.setSelected(false);
        });

        add(btnRegister);
    }

    // ==================== HINT ====================

    private void addHint(JTextComponent field, String hint) {

        field.setText(hint);
        field.setForeground(Color.GRAY);

        field.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                if(field.getText().equals(hint)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if(field.getText().trim().isEmpty()) {
                    field.setText(hint);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    // ==================== READ FIELD ====================

    private String readField(JTextComponent field, String hint) {

        String text = field.getText().trim();

        if(text.equals(hint)) {
            return "";
        }

        return text;
    }

    // ==================== RESET HINT ====================

    private void resetHint(JTextComponent field, String hint) {
        field.setText(hint);
        field.setForeground(Color.GRAY);
    }

    // ==================== ERROR ====================

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}