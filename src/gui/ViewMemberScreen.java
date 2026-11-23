package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controller.MainFrame;
import data.Membership;

public class ViewMemberScreen extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SCREEN_WIDTH = 1140;
    private static final int SCREEN_HEIGHT = 670;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREEN = new Color(15, 157, 88);
    private static final Color ORANGE = new Color(217, 138, 12);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color LINE = new Color(205, 218, 235);
    private static final Color PAGE_BG = new Color(244, 247, 251);

    private MainFrame main;

    private JTextField txtSearch;
    private DefaultTableModel tableModel;

    private JLabel lblMembersValue;
    private JLabel lblPointsValue;
    private JLabel lblAverageValue;
    private JLabel lblCount;

    private Vector<Integer> shown = new Vector<>();

    public ViewMemberScreen(MainFrame main) {

        this.main = main;

        setLayout(null);
        setBackground(PAGE_BG);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        // ==================== TITLE ====================

        JLabel lblTitle = new JLabel("MEMBERSHIP DIRECTORY");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTitle.setBounds(20, 12, 500, 26);
        add(lblTitle);

        JLabel lblSub = new JLabel("Look a member up by name, ID, phone or email. New members are registered from the till screen.");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblSub.setBounds(20, 38, 700, 16);
        add(lblSub);

        // ==================== TOTAL MEMBERS ====================

        JPanel membersCard = new JPanel();
        membersCard.setLayout(null);
        membersCard.setBackground(Color.WHITE);
        membersCard.setBorder(new LineBorder(LINE));
        membersCard.setBounds(20, 66, 354, 76);
        add(membersCard);

        JLabel lblMembersCap = new JLabel("TOTAL MEMBERS");
        lblMembersCap.setForeground(GREY_TEXT);
        lblMembersCap.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblMembersCap.setBounds(14, 10, 300, 16);
        membersCard.add(lblMembersCap);

        lblMembersValue = new JLabel("0");
        lblMembersValue.setForeground(BLUE);
        lblMembersValue.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblMembersValue.setBounds(14, 30, 320, 32);
        membersCard.add(lblMembersValue);

        // ==================== POINTS ISSUED ====================

        JPanel pointsCard = new JPanel();
        pointsCard.setLayout(null);
        pointsCard.setBackground(Color.WHITE);
        pointsCard.setBorder(new LineBorder(LINE));
        pointsCard.setBounds(393, 66, 354, 76);
        add(pointsCard);

        JLabel lblPointsCap = new JLabel("POINTS ISSUED");
        lblPointsCap.setForeground(GREY_TEXT);
        lblPointsCap.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblPointsCap.setBounds(14, 10, 300, 16);
        pointsCard.add(lblPointsCap);

        lblPointsValue = new JLabel("0");
        lblPointsValue.setForeground(GREEN);
        lblPointsValue.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblPointsValue.setBounds(14, 30, 320, 32);
        pointsCard.add(lblPointsValue);

        // ==================== AVERAGE POINTS ====================

        JPanel averageCard = new JPanel();
        averageCard.setLayout(null);
        averageCard.setBackground(Color.WHITE);
        averageCard.setBorder(new LineBorder(LINE));
        averageCard.setBounds(766, 66, 354, 76);
        add(averageCard);

        JLabel lblAverageCap = new JLabel("AVERAGE POINTS");
        lblAverageCap.setForeground(GREY_TEXT);
        lblAverageCap.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblAverageCap.setBounds(14, 10, 300, 16);
        averageCard.add(lblAverageCap);

        lblAverageValue = new JLabel("0");
        lblAverageValue.setForeground(ORANGE);
        lblAverageValue.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblAverageValue.setBounds(14, 30, 320, 32);
        averageCard.add(lblAverageValue);

        // ==================== SEARCH ====================

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSearch.setBounds(20, 158, 60, 26);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtSearch.setToolTipText("Name, member ID, phone number or email");
        txtSearch.setBounds(74, 158, 300, 26);
        txtSearch.addActionListener(e -> refresh());
        add(txtSearch);

        JButton btnSearch = new JButton("Search");
        btnSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnSearch.setFocusPainted(false);
        btnSearch.setBounds(382, 158, 90, 26);
        btnSearch.addActionListener(e -> refresh());
        add(btnSearch);

        lblCount = new JLabel("", SwingConstants.RIGHT);
        lblCount.setForeground(GREY_TEXT);
        lblCount.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblCount.setBounds(700, 158, 420, 26);
        add(lblCount);

        // ==================== TABLE ====================

        tableModel = new DefaultTableModel(new Object[]{"Member ID", "Name", "Phone", "Email", "Store", "Points"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 5) return Integer.class;
                return String.class;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(280);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 196, 1100, 315);
        add(scroll);

        refresh();
    }

    // ==================== REFRESH ====================

    private void refresh() {

        String search = txtSearch.getText().trim().toLowerCase();
        Vector<Membership> members = main.getController().getAllMembers();

        tableModel.setRowCount(0);
        shown.clear();

        int totalPoints = 0;

        for(int i = 0; i < members.size(); i++) {

            Membership member = members.get(i);

            totalPoints = totalPoints + member.getPoints();

            boolean match = search.isEmpty()
                    || member.getMemberId().toLowerCase().contains(search)
                    || member.getName().toLowerCase().contains(search)
                    || member.getPhone().toLowerCase().contains(search)
                    || member.getEmail().toLowerCase().contains(search);

            if(!match) {
                continue;
            }

            shown.add(i);

            tableModel.addRow(new Object[]{
                    member.getMemberId(),
                    member.getName(),
                    member.getPhone(),
                    member.getEmail(),
                    member.getStore(),
                    member.getPoints()
            });
        }

        lblMembersValue.setText(String.valueOf(members.size()));
        lblPointsValue.setText(String.valueOf(totalPoints));

        if(members.isEmpty()) {
            lblAverageValue.setText("0");
        } else {
            lblAverageValue.setText(String.valueOf(totalPoints / members.size()));
        }

        if(search.isEmpty()) {
            lblCount.setText(members.size() + " member(s)");
        } else {
            lblCount.setText("Showing " + shown.size() + " of " + members.size() + " member(s) matching \"" + txtSearch.getText().trim() + "\"");
        }
    }
}