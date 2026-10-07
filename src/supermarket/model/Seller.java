package supermarket.model;

public final class Seller {
    private String id;
    private String name;
    private String passwordHash;
    private String gender;
    private boolean active;

    public Seller(String id, String name, String passwordHash, String gender, boolean active) {
        this.id = id;
        this.name = name;
        this.passwordHash = passwordHash;
        this.gender = gender;
        this.active = active;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPasswordHash() { return passwordHash; }
    public String getGender() { return gender; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setGender(String gender) { this.gender = gender; }
    public void setActive(boolean active) { this.active = active; }
}
