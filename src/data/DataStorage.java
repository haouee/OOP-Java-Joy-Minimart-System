package data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Vector;

public class DataStorage {
    private static final String USERS_FILE = "src/data/users.csv";
    private static final String ORDERS_FILE = "src/data/order.csv";
    private static final String MEMBERS_FILE = "src/data/Membership.csv";
    private static final String GROCERIES_FILE = "src/data/groceries.csv";

    private final Vector<User> users = new Vector<>();
    private final Vector<Grocery> groceries = new Vector<>();
    private final Vector<Orders> orders = new Vector<>();
    private final Vector<Membership> members = new Vector<>();

    public Vector<User> getAllUsers() { return users; }
    public Vector<Grocery> getAllGroceries() { return groceries; }
    public Vector<Orders> getAllOrders() { return orders; }
    public Vector<Membership> getAllMembers() { return members; }

    public void storeUser(User user) { users.add(user); }
    public void storeGrocery(Grocery grocery) { groceries.add(grocery); }
    public void storeOrder(Orders order) { orders.add(order); }
    public void storeMember(Membership member) { members.add(member); }

    public User getUser(String username) {
        for (User user : users) {
            if (user.getName().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public Orders getOrder(String orderId) {
        for (Orders order : orders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    public Membership getMember(String memberId) {
        for (Membership member : members) {
            if (member.getMemberId().equals(memberId)) {
                return member;
            }
        }
        return null;
    }

    public void updateOrder(String orderId, Vector<OrderItem> items, double total) {
        Orders order = getOrder(orderId);
        if (order != null) {
            order.setItems(items);
            order.setTotal(total);
        }
    }

    public void updateOrder(String orderId, Vector<OrderItem> items, double total, String memberId) {
        Orders order = getOrder(orderId);
        if (order != null) {
            order.setItems(items);
            order.setTotal(total);
            order.setMemberId(memberId);
        }
    }

    public void deleteOrder(String orderId) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equals(orderId)) {
                orders.remove(i);
                return;
            }
        }
    }

    public void editGrocery(int index, Grocery grocery) {
        if (isValidIndex(index, groceries.size())) {
            groceries.set(index, grocery);
        }
    }

    public void deleteGrocery(int index) {
        if (isValidIndex(index, groceries.size())) {
            groceries.remove(index);
        }
    }

    public void deleteUser(int index) {
        if (isValidIndex(index, users.size())) {
            users.remove(index);
        }
    }

    private boolean isValidIndex(int index, int size) {
        return index >= 0 && index < size;
    }

    public void saveUsersToFile() {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(USERS_FILE))) {
            out.write("name,password,role");
            out.newLine();

            for (User user : users) {
                out.write(safe(user.getName()) + "," + safe(user.getPwd()) + "," + safe(user.getRole()));
                out.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save users.csv: " + e.getMessage());
        }
    }

    public void saveOrdersToFile() {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(ORDERS_FILE))) {
            out.write("orderId,cashier,time,item,qty,price,total,memberId");
            out.newLine();

            for (Orders order : orders) {
                for (OrderItem item : order.getItems()) {
                    out.write(order.getOrderId() + "," + safe(order.getCashier()) + "," + safe(order.getTime()) + "," + safe(item.getItemName()) + "," + item.getQty() + "," + item.getPrice() + "," + order.getTotal() + "," + safe(order.getMemberId()));
                    out.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save order.csv: " + e.getMessage());
        }
    }

    public void saveMembersToFile() {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(MEMBERS_FILE))) {
            out.write("memberId,name,phone,email,dob,address,store,points");
            out.newLine();

            for (Membership member : members) {
                out.write(member.getMemberId() + "," + safe(member.getName()) + "," + safe(member.getPhone()) + "," + safe(member.getEmail()) + "," + safe(member.getDob()) + "," + safe(member.getAddress()) + "," + safe(member.getStore()) + "," + member.getPoints());
                out.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save Membership.csv: " + e.getMessage());
        }
    }

    public void saveGroceriesToFile() {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(GROCERIES_FILE))) {
            out.write("name,price,category,stock,image");
            out.newLine();

            for (Grocery grocery : groceries) {
                out.write(safe(grocery.getName()) + "," + grocery.getPrice() + "," + safe(grocery.getCategory()) + "," + grocery.getStock() + "," + safe(grocery.getImage()));
                out.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save groceries.csv: " + e.getMessage());
        }
    }

    public void loadUsersFromFile() {
        users.clear();
        try (BufferedReader in = new BufferedReader(new FileReader(USERS_FILE))) {
            in.readLine(); // header
            String line;

            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length == 3) {
                    users.add(new User(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read users.csv: " + e.getMessage());
        }
    }

    public void loadOrdersFromFile() {
        orders.clear();
        try (BufferedReader in = new BufferedReader(new FileReader(ORDERS_FILE))) {
            String header = in.readLine();
            if (header == null) {
                return;
            }

            boolean hasTotal = header.contains(",total");
            boolean hasMember = header.contains(",memberId");
            int expectedColumns = 6 + (hasTotal ? 1 : 0) + (hasMember ? 1 : 0);
            int totalIndex = hasTotal ? 6 : -1;
            int memberIndex = hasMember ? (hasTotal ? 7 : 6) : -1;

            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length != expectedColumns) {
                    continue;
                }

                String orderId = parts[0];
                String cashier = parts[1];
                String time = parts[2];
                String itemName = parts[3];
                int qty = Integer.parseInt(parts[4]);
                double price = Double.parseDouble(parts[5]);

                Orders order = getOrder(orderId);
                if (order == null) {
                    order = new Orders(orderId, cashier, time, new Vector<>(), 0);
                    orders.add(order);
                }

                order.getItems().add(new OrderItem(itemName, qty, price));
                if (hasTotal) {
                    order.setTotal(Double.parseDouble(parts[totalIndex]));
                } else {
                    order.setTotal(order.getTotal() + qty * price);
                }
                if (hasMember) {
                    order.setMemberId(parts[memberIndex]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read order.csv: " + e.getMessage());
        }
    }

    public void loadMembersFromFile() {
        members.clear();
        try (BufferedReader in = new BufferedReader(new FileReader(MEMBERS_FILE))) {
            in.readLine(); // header
            String line;

            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length == 8) {
                    members.add(new Membership(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], Integer.parseInt(parts[7])));
                } else if (parts.length == 7) {
                    members.add(new Membership(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read Membership.csv: " + e.getMessage());
        }
    }

    public void loadGroceriesFromFile() {
        groceries.clear();
        try (BufferedReader in = new BufferedReader(new FileReader(GROCERIES_FILE))) {
            in.readLine(); // header
            String line;

            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length == 5) {
                    groceries.add(new Grocery(parts[0], Double.parseDouble(parts[1]), parts[2], Integer.parseInt(parts[3]), parts[4]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read groceries.csv: " + e.getMessage());
        }
    }

    private String safe(String text) {
        return text == null ? "" : text.replace(",", " ");
    }
}
