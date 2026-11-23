package data;

public class Membership {
    private String memberId;
    private String name;
    private String phone;
    private String email;
    private String dob;
    private String address;
    private String store;
    private int points;

    public Membership() {
        this(null, null, null, null, null, null, null, 0);
    }

    public Membership(String memberId, String name, String phone, String email, String dob, String address, String store) {
        this(memberId, name, phone, email, dob, address, store, 0);
    }

    public Membership(String memberId, String name, String phone, String email, String dob, String address, String store, int points) {
        this.memberId = memberId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.dob = dob;
        this.address = address;
        this.store = store;
        this.points = points;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getDob() { return dob; }
    public String getAddress() { return address; }
    public String getStore() { return store; }
    public int getPoints() { return points; }

    public void setMemberId(String memberId) { this.memberId = memberId; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setDob(String dob) { this.dob = dob; }
    public void setAddress(String address) { this.address = address; }
    public void setStore(String store) { this.store = store; }
    public void setPoints(int points) { this.points = points; }
}
