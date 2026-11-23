package data;

import java.util.Vector;

public class Orders {
    private String orderId;
    private String cashier;
    private String time;
    private Vector<OrderItem> items;
    private double total;
    private String memberId;

    public Orders() {
        this(null, null, null, new Vector<>(), 0, "");
    }

    public Orders(String orderId, String cashier, String time, Vector<OrderItem> items, double total) {
        this(orderId, cashier, time, items, total, "");
    }

    public Orders(String orderId, String cashier, String time, Vector<OrderItem> items, double total, String memberId) {
        this.orderId = orderId;
        this.cashier = cashier;
        this.time = time;
        this.items = items;
        this.total = total;
        setMemberId(memberId);
    }

    public String getOrderId() { return orderId; }
    public String getCashier() { return cashier; }
    public String getTime() { return time; }
    public Vector<OrderItem> getItems() { return items; }
    public double getTotal() { return total; }
    public String getMemberId() { return memberId; }

    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setCashier(String cashier) { this.cashier = cashier; }
    public void setTime(String time) { this.time = time; }
    public void setItems(Vector<OrderItem> items) { this.items = items; }
    public void setTotal(double total) { this.total = total; }
    public void setMemberId(String memberId) { this.memberId = memberId == null ? "" : memberId; }

    public boolean hasMember() {
        return !memberId.isEmpty();
    }
}
