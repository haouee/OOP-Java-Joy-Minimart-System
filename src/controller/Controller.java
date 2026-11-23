package controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

import data.DataStorage;
import data.Grocery;
import data.Membership;
import data.OrderItem;
import data.Orders;
import data.User;

public class Controller {
    private static final String ID_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int ID_LENGTH = 6;

    private final DataStorage storage = new DataStorage();
    private int nextOrderNumber = 1;

    public Controller() {
        storage.loadUsersFromFile();
        storage.loadOrdersFromFile();
        storage.loadMembersFromFile();
        storage.loadGroceriesFromFile();

        if (storage.getAllUsers().isEmpty()) {
            regUser("hao", "1111", "Staff");
            regUser("haohao", "2222", "Manager");
        }

        setNextOrderNumber();
    }

    private void setNextOrderNumber() {
        for (Orders order : storage.getAllOrders()) {
            String id = order.getOrderId();
            if (id != null && id.startsWith("ORD")) {
                try {
                    int number = Integer.parseInt(id.substring(3));
                    nextOrderNumber = Math.max(nextOrderNumber, number + 1);
                } catch (NumberFormatException ignored) {
                    // Ignore invalid old order IDs.
                }
            }
        }
    }

    // Users
    public boolean verifyUser(String username, String password, String roletype) {
        User user = storage.getUser(username);
        return user != null && password.equals(user.getPwd()) && roletype.equals(user.getRole());
    }

    public boolean regUser(String username, String password, String roletype) {
        if (storage.getUser(username) != null) {
            return false;
        }

        storage.storeUser(new User(username, password, roletype));
        storage.saveUsersToFile();
        return true;
    }

    public Vector<User> getAllUsers() {
        return storage.getAllUsers();
    }

    public void editUser(int index, String username, String password, String roletype) {
        Vector<User> users = storage.getAllUsers();
        if (index < 0 || index >= users.size()) {
            return;
        }

        User user = users.get(index);
        user.setName(username);
        user.setPwd(password);
        user.setRole(roletype);
        storage.saveUsersToFile();
    }

    public void deleteUser(int index) {
        storage.deleteUser(index);
        storage.saveUsersToFile();
    }

    public boolean changePassword(String username, String currentPassword, String newPassword) {
        User user = storage.getUser(username);
        if (user == null || !user.getPwd().equals(currentPassword)) {
            return false;
        }

        user.setPwd(newPassword);
        storage.saveUsersToFile();
        return true;
    }

    // Groceries
    public void regGrocery(String name, double price, String category, int stock, String image) {
        storage.storeGrocery(new Grocery(name, price, category, stock, image));
        storage.saveGroceriesToFile();
    }

    public void editGrocery(int index, Grocery grocery) {
        storage.editGrocery(index, grocery);
        storage.saveGroceriesToFile();
    }

    public void deleteGrocery(int index) {
        storage.deleteGrocery(index);
        storage.saveGroceriesToFile();
    }

    public Vector<Grocery> getAllGroceries() {
        return storage.getAllGroceries();
    }

    public Vector<String> getAllCategories() {
        Vector<String> categories = new Vector<>();
        for (Grocery grocery : storage.getAllGroceries()) {
            if (!categories.contains(grocery.getCategory())) {
                categories.add(grocery.getCategory());
            }
        }
        return categories;
    }

    public Vector<Grocery> getGroceriesByCategory(String category) {
        Vector<Grocery> found = new Vector<>();
        for (Grocery grocery : storage.getAllGroceries()) {
            if (grocery.getCategory().equals(category)) {
                found.add(grocery);
            }
        }
        return found;
    }

    // Orders
    public String saveOrder(String cashier, Vector<OrderItem> items, double total) {
        return saveOrder(cashier, items, total, "");
    }

    public String saveOrder(String cashier, Vector<OrderItem> items, double total, String memberId) {
        String orderId = String.format("ORD%03d", nextOrderNumber++);
        String time = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());

        storage.storeOrder(new Orders(orderId, cashier, time, items, total, memberId));
        storage.saveOrdersToFile();
        moveStock(items, -1);
        return orderId;
    }

    public Vector<Orders> getAllOrders() {
        return storage.getAllOrders();
    }

    public void updateOrder(String orderId, Vector<OrderItem> items, double total) {
        Orders oldOrder = storage.getOrder(orderId);
        String memberId = oldOrder == null ? "" : oldOrder.getMemberId();
        updateOrder(orderId, items, total, memberId);
    }

    public void updateOrder(String orderId, Vector<OrderItem> items, double total, String memberId) {
        Orders oldOrder = storage.getOrder(orderId);
        if (oldOrder == null) {
            return;
        }

        moveStock(oldOrder.getItems(), 1);
        storage.updateOrder(orderId, items, total, memberId);
        storage.saveOrdersToFile();
        moveStock(items, -1);
    }

    public void deleteOrder(String orderId) {
        Orders order = storage.getOrder(orderId);
        if (order == null) {
            return;
        }

        moveStock(order.getItems(), 1);
        storage.deleteOrder(orderId);
        storage.saveOrdersToFile();
    }

    // Stock
    private void moveStock(Vector<OrderItem> items, int direction) {
        boolean changed = false;

        for (OrderItem item : items) {
            Grocery grocery = findGrocery(item.getItemName());
            if (grocery != null) {
                int newStock = grocery.getStock() + direction * item.getQty();
                grocery.setStock(Math.max(0, newStock));
                changed = true;
            }
        }

        if (changed) {
            storage.saveGroceriesToFile();
        }
    }

    public int getStockFor(String itemName) {
        Grocery grocery = findGrocery(itemName);
        return grocery == null ? 0 : grocery.getStock();
    }

    private Grocery findGrocery(String itemName) {
        for (Grocery grocery : storage.getAllGroceries()) {
            if (grocery.getName().equalsIgnoreCase(itemName)) {
                return grocery;
            }
        }
        return null;
    }

    // Members
    private String generateMemberId() {
        String memberId;
        do {
            StringBuilder id = new StringBuilder(ID_LENGTH);
            for (int i = 0; i < ID_LENGTH; i++) {
                int index = (int) (Math.random() * ID_CHARS.length());
                id.append(ID_CHARS.charAt(index));
            }
            memberId = id.toString();
        } while (storage.getMember(memberId) != null);

        return memberId;
    }

    public String regMember(String name, String phone, String email, String dob, String address, String store) {
        String memberId = generateMemberId();
        storage.storeMember(new Membership(memberId, name, phone, email, dob, address, store));
        storage.saveMembersToFile();
        return memberId;
    }

    public Vector<Membership> getAllMembers() {
        return storage.getAllMembers();
    }

    public Membership getMember(String memberId) {
        return storage.getMember(memberId);
    }

    public int addPoints(String memberId, int pointsEarned) {
        Membership member = storage.getMember(memberId);
        if (member == null) {
            return -1;
        }

        member.setPoints(member.getPoints() + pointsEarned);
        storage.saveMembersToFile();
        return member.getPoints();
    }

    public int redeemPoints(String memberId, int pointsSpent) {
        Membership member = storage.getMember(memberId);
        if (member == null || pointsSpent < 0 || pointsSpent > member.getPoints()) {
            return -1;
        }

        member.setPoints(member.getPoints() - pointsSpent);
        storage.saveMembersToFile();
        return member.getPoints();
    }
}
