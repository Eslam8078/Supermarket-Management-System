package supermarket.model;

public final class UserSession {
    private final String id;
    private final String name;
    private final UserRole role;
    private final String gender;

    public UserSession(String id, String name, UserRole role, String gender) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.gender = gender;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public UserRole getRole() { return role; }
    public String getGender() { return gender; }
    public boolean isAdmin() { return role == UserRole.ADMIN; }
}
