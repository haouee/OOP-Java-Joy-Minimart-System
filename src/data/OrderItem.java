package data;

public class OrderItem {
    private String itemName;
    private int qty;
    private double price;

    public OrderItem() {
        this(null, 0, 0);
    }

    public OrderItem(String itemName, int qty, double price) {
        this.itemName = itemName;
        this.qty = qty;
        this.price = price;
    }

    public String getItemName() { return itemName; }
    public int getQty() { return qty; }
    public double getPrice() { return price; }
    public double getSubtotal() { return qty * price; }

    public void setItemName(String itemName) { this.itemName = itemName; }
    public void setQty(int qty) { this.qty = qty; }
    public void setPrice(double price) { this.price = price; }
}
