package viewmodel;

import model.ProfilDosen;
import model.User;

/** Sesi login aktif untuk role dosen (user + profil dosen). */
public class Session {

    private final User user;
    private final ProfilDosen dosen;

    public Session(User user, ProfilDosen dosen) {
        if (user == null || dosen == null) {
            throw new IllegalArgumentException("Sesi membutuhkan user dan profil dosen.");
        }
        this.user = user;
        this.dosen = dosen;
    }

    public User getUser() {
        return user;
    }

    public ProfilDosen getDosen() {
        return dosen;
    }

    public int getUserId() {
        return user.getId();
    }

    public int getDosenId() {
        return dosen.id();
    }

    public String getNama() {
        return dosen.nama();
    }

    public String getNidn() {
        return dosen.nidn();
    }
}
