package viewmodel;

import dao.UserDAO;
import model.User;
import util.PasswordUtil;

public class LoginViewModel {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws Exception {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }
        User u = userDAO.findByUsername(username.trim());
        if (u == null || !u.isAktif() || !PasswordUtil.verify(password, u.getPassword())) {
            throw new IllegalArgumentException("Username atau password salah.");
        }
        return u;
    }
}