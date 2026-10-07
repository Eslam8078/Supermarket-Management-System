package supermarket.model;

public final class Admin {
    private final String id;
    private String name;
    private String passwordHash;
    private boolean active;

    public Admin(String id, String name, String passwordHash, boolean active) {
        this.id = id;
        this.name = name;
        this.passwordHash = passwordHash;
        this.active = active;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return active; }
}
