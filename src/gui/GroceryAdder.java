package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Vector;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controller.MainFrame;
import data.Grocery;

public class GroceryAdder extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SCREEN_WIDTH = 1140;
    private static final int SCREEN_HEIGHT = 670;

    private static final String IMAGE_FOLDER = "src/Images/";
    private static final int PREVIEW_WIDTH = 500;
    private static final int PREVIEW_HEIGHT = 150;

    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREEN = new Color(15, 157, 88);
    private static final Color GREY_TEXT = new Color(110, 122, 138);
    private static final Color LINE = new Color(205, 218, 235);
    private static final Color RED = new Color(200, 40, 40);

    private MainFrame main;
    private ManagerDashboard dashboard;

    private JTextField txtName;
    private JComboBox<String> cmbCategory;
    private JTextField txtPrice;
    private JSpinner spnStock;

    private JLabel lblPreview;
    private JLabel lblFileName;
    private String imageFile = "";

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    private Vector<Integer> shown = new Vector<>();
    private Vector<String> newCategories = new Vector<>();

    private int index = -1;

    public GroceryAdder(MainFrame main , ManagerDashboard dashboard) {

        this.main = main;
        this.dashboard = dashboard;

        setBorder(new LineBorder(Color.BLACK));
        setLayout(null);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        // ==================== TITLE ====================

        JLabel lblTitle = new JLabel("MANAGE GROCERY ITEMS");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTitle.setBounds(20, 12, 500, 26);
        add(lblTitle);

        JLabel lblSub = new JLabel("Fill in the details to add an item, or click a row below to edit it.");
        lblSub.setForeground(GREY_TEXT);
        lblSub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblSub.setBounds(20, 38, 600, 16);
        add(lblSub);

        JLabel lblReturn = new JLabel();
        lblReturn.setHorizontalAlignment(SwingConstants.CENTER);
        lblReturn.setBounds(1076, 10, 44, 44);
        lblReturn.setToolTipText("Back to the inventory");
        lblReturn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loadImage(lblReturn, "return.png", 30, 30);

        lblReturn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
            	dashboard.showInventoryScreen();
            }
        });

        add(lblReturn);

        // ==================== PRODUCT INFORMATION ====================

        JLabel lblSection = new JLabel("PRODUCT INFORMATION");
        lblSection.setForeground(BLUE);
        lblSection.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblSection.setBounds(20, 66, 300, 20);
        add(lblSection);

        JSeparator sepInfo = new JSeparator();
        sepInfo.setBounds(20, 88, 540, 2);
        add(sepInfo);

        JLabel lblName = new JLabel("Product Name *");
        lblName.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblName.setBounds(20, 100, 140, 24);
        add(lblName);

        txtName = new JTextField();
        txtName.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtName.setBounds(170, 100, 390, 26);
        add(txtName);

        // ==================== CATEGORY ====================

        JLabel lblCategory = new JLabel("Category *");
        lblCategory.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblCategory.setBounds(20, 134, 140, 24);
        add(lblCategory);

        cmbCategory = new JComboBox<>();
        cmbCategory.setFont(new Font("Tahoma", Font.PLAIN, 12));
        cmbCategory.setBounds(170, 134, 188, 26);
        add(cmbCategory);

        refreshCategories();

        JButton btnNewCategory = new JButton("New");
        btnNewCategory.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnNewCategory.setFocusPainted(false);
        btnNewCategory.setToolTipText("Add a category that is not in the list yet");
        btnNewCategory.setBounds(364, 134, 90, 26);

        btnNewCategory.addActionListener(e -> {

            String name = JOptionPane.showInputDialog(this, "Name of the new category:", "New Category", JOptionPane.QUESTION_MESSAGE);

            if(name == null) {
                return;
            }

            name = name.trim();

            if(name.isEmpty()) {
                showError("The category needs a name.");
                return;
            }

            for(int i = 0; i < cmbCategory.getItemCount(); i++) {

                if(cmbCategory.getItemAt(i).equalsIgnoreCase(name)) {
                    cmbCategory.setSelectedIndex(i);
                    showInfo(name + " is already in the list.", "New Category");
                    return;
                }
            }

            newCategories.add(name);
            cmbCategory.addItem(name);
            cmbCategory.setSelectedItem(name);

            showInfo(name + " added to the list.", "New Category");
        });

        add(btnNewCategory);

        JButton btnRemoveCategory = new JButton("Remove");
        btnRemoveCategory.setForeground(RED);
        btnRemoveCategory.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnRemoveCategory.setFocusPainted(false);
        btnRemoveCategory.setToolTipText("Remove the selected category");
        btnRemoveCategory.setBounds(460, 134, 100, 26);

        btnRemoveCategory.addActionListener(e -> {

            String category = (String) cmbCategory.getSelectedItem();

            if(category == null) {
                showError("Please select a category first.");
                return;
            }

            for(Grocery grocery : main.getController().getAllGroceries()) {

                if(grocery.getCategory().equalsIgnoreCase(category)) {
                    showError("Cannot remove this category because grocery items are using it.");
                    return;
                }
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Remove category \"" + category + "\"?",
                    "Remove Category",
                    JOptionPane.YES_NO_OPTION
            );

            if(choice != JOptionPane.YES_OPTION) {
                return;
            }

            for(int i = 0; i < newCategories.size(); i++) {

                if(newCategories.get(i).equalsIgnoreCase(category)) {
                    newCategories.remove(i);
                    break;
                }
            }

            cmbCategory.removeItem(category);

            showInfo(category + " has been removed.", "Category Removed");
        });

        add(btnRemoveCategory);

        // ==================== PRICE ====================

        JLabel lblPrice = new JLabel("Price (SGD) *");
        lblPrice.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblPrice.setBounds(20, 168, 140, 24);
        add(lblPrice);

        txtPrice = new JTextField();
        txtPrice.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtPrice.setBounds(170, 168, 390, 26);
        add(txtPrice);

        // ==================== STOCK ====================

        JLabel lblStock = new JLabel("Stock Quantity *");
        lblStock.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblStock.setBounds(20, 202, 140, 24);
        add(lblStock);

        spnStock = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
        spnStock.setFont(new Font("Tahoma", Font.PLAIN, 12));
        spnStock.setBounds(170, 202, 390, 26);
        add(spnStock);

        // ==================== PRODUCT IMAGE ====================

        JLabel lblImageSection = new JLabel("PRODUCT IMAGE");
        lblImageSection.setForeground(BLUE);
        lblImageSection.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblImageSection.setBounds(600, 66, 300, 20);
        add(lblImageSection);

        JSeparator sepImage = new JSeparator();
        sepImage.setBounds(600, 88, 520, 2);
        add(sepImage);

        lblPreview = new JLabel("No image");
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);
        lblPreview.setForeground(GREY_TEXT);
        lblPreview.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblPreview.setBorder(new LineBorder(LINE));
        lblPreview.setBounds(600, 98, PREVIEW_WIDTH + 20, PREVIEW_HEIGHT + 20);
        add(lblPreview);

        lblFileName = new JLabel("");
        lblFileName.setHorizontalAlignment(SwingConstants.CENTER);
        lblFileName.setForeground(GREY_TEXT);
        lblFileName.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblFileName.setBounds(600, 274, 520, 16);
        add(lblFileName);

        JButton btnChoose = new JButton("Choose Image");
        btnChoose.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnChoose.setFocusPainted(false);
        btnChoose.setBounds(600, 296, 250, 28);

        btnChoose.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle("Choose a product picture");
            chooser.setFileFilter(new FileNameExtensionFilter("Pictures (png, jpg)", "png", "jpg", "jpeg"));

            if(chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File source = chooser.getSelectedFile();

            try {
                Files.copy(
                        source.toPath(),
                        new File(IMAGE_FOLDER + source.getName()).toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                );

                setImage(source.getName());

            } catch(IOException ex) {
                showError("That picture could not be copied into the Images folder.");
            }
        });

        add(btnChoose);

        JButton btnRemove = new JButton("Remove Image");
        btnRemove.setForeground(RED);
        btnRemove.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnRemove.setFocusPainted(false);
        btnRemove.setBounds(870, 296, 250, 28);
        btnRemove.addActionListener(e -> setImage(""));
        add(btnRemove);

        // ==================== ITEM BUTTONS ====================

        JButton btnAdd = new JButton("Add Item");
        btnAdd.setBackground(BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnAdd.setFocusPainted(false);
        btnAdd.setBounds(20, 246, 120, 32);

        btnAdd.addActionListener(e -> {

            Grocery grocery = readForm();

            if(grocery == null) {
                return;
            }

            main.getController().regGrocery(
                    grocery.getName(),
                    grocery.getPrice(),
                    grocery.getCategory(),
                    grocery.getStock(),
                    grocery.getImage()
            );

            refreshAll();

            showInfo(grocery.getName() + " has been added.", "Item Added");
        });

        add(btnAdd);

        JButton btnUpdate = new JButton("Update Item");
        btnUpdate.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnUpdate.setFocusPainted(false);
        btnUpdate.setBounds(150, 246, 140, 32);

        btnUpdate.addActionListener(e -> {

            if(index == -1) {
                showError("Please click an item in the list first.");
                return;
            }

            Grocery grocery = readForm();

            if(grocery == null) {
                return;
            }

            main.getController().editGrocery(index, grocery);

            refreshAll();

            showInfo(grocery.getName() + " has been updated.", "Item Updated");
        });

        add(btnUpdate);

        JButton btnDelete = new JButton("Delete Item");
        btnDelete.setForeground(RED);
        btnDelete.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnDelete.setFocusPainted(false);
        btnDelete.setBounds(300, 246, 140, 32);

        btnDelete.addActionListener(e -> {

            if(index == -1) {
                showError("Please click an item in the list first.");
                return;
            }

            String name = main.getController().getAllGroceries().get(index).getName();

            int choice = JOptionPane.showConfirmDialog(this, "Delete " + name + "?", "Delete Item", JOptionPane.YES_NO_OPTION);

            if(choice != JOptionPane.YES_OPTION) {
                return;
            }

            main.getController().deleteGrocery(index);

            refreshAll();

            showInfo(name + " has been deleted.", "Item Deleted");
        });

        add(btnDelete);

        JButton btnClear = new JButton("Clear");
        btnClear.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnClear.setFocusPainted(false);
        btnClear.setBounds(456, 246, 120, 32);

        btnClear.addActionListener(e -> {

            txtName.setText("");
            txtPrice.setText("");
            spnStock.setValue(0);

            if(cmbCategory.getItemCount() > 0) {
                cmbCategory.setSelectedIndex(0);
            }

            setImage("");

            index = -1;

            table.clearSelection();
        });

        add(btnClear);

        JLabel lblRequired = new JLabel("* Required fields");
        lblRequired.setForeground(RED);
        lblRequired.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblRequired.setBounds(20, 296, 200, 18);
        add(lblRequired);

        // ==================== SEARCH ====================

        JLabel lblList = new JLabel("GROCERY ITEM LIST");
        lblList.setForeground(BLUE);
        lblList.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblList.setBounds(20, 344, 300, 20);
        add(lblList);

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblSearch.setBounds(20, 374, 55, 26);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setToolTipText("Search by item name or category");
        txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtSearch.setBounds(78, 374, 300, 26);
        txtSearch.addActionListener(e -> refreshTable());
        add(txtSearch);

        JButton btnImport = new JButton("Import from CSV");
        btnImport.setBackground(GREEN);
        btnImport.setForeground(Color.WHITE);
        btnImport.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnImport.setFocusPainted(false);
        btnImport.setToolTipText("Add many items at once from a spreadsheet file");
        btnImport.setBounds(950, 374, 170, 26);

        btnImport.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle("Choose a csv file of items");
            chooser.setFileFilter(new FileNameExtensionFilter("Spreadsheet files (csv)", "csv"));

            if(chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File file = chooser.getSelectedFile();

            int added = 0;
            int skipped = 0;

            try(BufferedReader in = new BufferedReader(new FileReader(file))) {

                String line;

                while((line = in.readLine()) != null) {

                    if(line.trim().isEmpty() || line.toLowerCase().startsWith("name,")) {
                        continue;
                    }

                    String[] parts = line.split(",");

                    if(parts.length < 4) {
                        skipped++;
                        continue;
                    }

                    try {
                        String name = parts[0].trim();
                        double price = Double.parseDouble(parts[1].trim());
                        String category = parts[2].trim();
                        int stock = Integer.parseInt(parts[3].trim());
                        String image = "";

                        if(parts.length >= 5) {
                            image = parts[4].trim();
                        }

                        boolean duplicate = false;

                        for(Grocery grocery : main.getController().getAllGroceries()) {

                            if(grocery.getName().equalsIgnoreCase(name)) {
                                duplicate = true;
                                break;
                            }
                        }

                        if(name.isEmpty() || category.isEmpty() || price <= 0 || stock < 0 || duplicate) {
                            skipped++;
                            continue;
                        }

                        main.getController().regGrocery(name, price, category, stock, image);

                        added++;

                    } catch(NumberFormatException ex) {
                        skipped++;
                    }
                }

            } catch(IOException ex) {
                showError("That file could not be read.");
                return;
            }

            refreshAll();

            showInfo(added + " item(s) added.\n" + skipped + " line(s) skipped.", "Import from CSV");
        });

        add(btnImport);

        // ==================== TABLE ====================

        tableModel = new DefaultTableModel(new Object[]{"Item Name", "Category", "Price (SGD)", "Stock"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if(column == 2) return Double.class;
                if(column == 3) return Integer.class;
                return String.class;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);

        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer() {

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

        priceRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        table.getColumnModel().getColumn(2).setCellRenderer(priceRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(460);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);

        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int row = table.getSelectedRow();

                if(row == -1) {
                    return;
                }

                int modelRow = table.convertRowIndexToModel(row);

                index = shown.get(modelRow);

                Grocery grocery = main.getController().getAllGroceries().get(index);

                txtName.setText(grocery.getName());
                cmbCategory.setSelectedItem(grocery.getCategory());
                txtPrice.setText(String.valueOf(grocery.getPrice()));
                spnStock.setValue(grocery.getStock());

                setImage(grocery.getImage());
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 410, 1100, 236);
        add(scrollPane);

        refreshTable();
    }

    // ==================== READ FORM ====================

    private Grocery readForm() {

        String name = txtName.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();

        if(name.isEmpty()) {
            showError("Please enter the product name.");
            return null;
        }

        if(category == null || category.isEmpty()) {
            showError("Please pick a category.");
            return null;
        }

        try {
            double price = Double.parseDouble(txtPrice.getText().trim());

            if(price <= 0) {
                showError("The price must be more than 0.");
                return null;
            }

            int stock = (Integer) spnStock.getValue();

            return new Grocery(name, price, category, stock, imageFile);

        } catch(NumberFormatException e) {
            showError("The price must be a number, for example 2.40");
            return null;
        }
    }

    // ==================== REFRESH TABLE ====================

    private void refreshTable() {

        String search = txtSearch.getText().trim().toLowerCase();

        Vector<Grocery> groceries = main.getController().getAllGroceries();

        shown.clear();
        tableModel.setRowCount(0);

        for(int i = 0; i < groceries.size(); i++) {

            Grocery grocery = groceries.get(i);

            boolean match = search.isEmpty()
                    || grocery.getName().toLowerCase().contains(search)
                    || grocery.getCategory().toLowerCase().contains(search);

            if(match) {
                shown.add(i);
                tableModel.addRow(new Object[]{grocery.getName(), grocery.getCategory(), grocery.getPrice(), grocery.getStock()});
            }
        }
    }

    // ==================== REFRESH CATEGORIES ====================

    private void refreshCategories() {

        String selected = (String) cmbCategory.getSelectedItem();

        cmbCategory.removeAllItems();

        Vector<String> categories = main.getController().getAllCategories();

        for(String category : categories) {
            cmbCategory.addItem(category);
        }

        for(String category : newCategories) {

            boolean exists = false;

            for(String storedCategory : categories) {

                if(storedCategory.equalsIgnoreCase(category)) {
                    exists = true;
                    break;
                }
            }

            if(!exists) {
                cmbCategory.addItem(category);
            }
        }

        if(selected != null) {
            cmbCategory.setSelectedItem(selected);
        }
    }

    // ==================== REFRESH ALL ====================

    private void refreshAll() {

        refreshCategories();
        refreshTable();

        txtName.setText("");
        txtPrice.setText("");
        spnStock.setValue(0);

        if(cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }

        setImage("");

        index = -1;

        table.clearSelection();
    }

    // ==================== IMAGE ====================

    private void setImage(String fileName) {

        imageFile = fileName;

        lblFileName.setText(fileName);
        lblPreview.setIcon(null);

        if(fileName == null || fileName.isEmpty()) {
            imageFile = "";
            lblPreview.setText("No image");
            return;
        }

        lblPreview.setText("");

        loadImage(lblPreview, fileName, PREVIEW_HEIGHT, PREVIEW_WIDTH);

        if(lblPreview.getIcon() == null) {
            lblPreview.setText("Picture not found");
        }
    }

    private void loadImage(JLabel label, String fileName, int maxHeight, int maxWidth) {

        if(fileName == null || fileName.isEmpty()) {
            return;
        }

        ImageIcon icon = new ImageIcon(IMAGE_FOLDER + fileName);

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

    // ==================== MESSAGE ====================

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}