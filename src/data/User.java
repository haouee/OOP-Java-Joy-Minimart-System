package data;

public class User {
    private String name;
    private String pwd;
    private String role;

    public User() {
        this(null, null, null);
    }

    public User(String name, String pwd, String role) {
        this.name = name;
        this.pwd = pwd;
        this.role = role;
    }

    public String getName() { return name; }
    public String getPwd() { return pwd; }
    public String getRole() { return role; }

    public void setName(String name) { this.name = name; }
    public void setPwd(String pwd) { this.pwd = pwd; }
    public void setRole(String role) { this.role = role; }
}
