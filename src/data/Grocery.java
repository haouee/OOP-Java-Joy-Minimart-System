package data;

public class Grocery {
    private String name;
    private double price;
    private String category;
    private int stock;
    private String image;

    public Grocery() {
        this(null, 0, "Others", 0, "");
    }

    public Grocery(String name, double price) {
        this(name, price, "Others", 0, "");
    }

    public Grocery(String name, double price, String category, int stock) {
        this(name, price, category, stock, "");
    }

    public Grocery(String name, double price, String category, int stock, String image) {
        this.name = name;
        this.price = price;
        this.category = category;
        this.stock = stock;
        this.image = image;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public int getStock() { return stock; }
    public String getImage() { return image; }

    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setCategory(String category) { this.category = category; }
    public void setStock(int stock) { this.stock = stock; }
    public void setImage(String image) { this.image = image; }

    @Override
    public String toString() {
        return String.format("%s ($%.2f)", name, price);
    }
}
