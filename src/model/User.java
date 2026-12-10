package model;

public class User {
    private int id;
    private String username;
    private String password; // hash bcrypt
    private String role;     // admin / dosen / mahasiswa
    private boolean aktif;

    public User(int id, String username, String password, String role, boolean aktif) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }
}