package viewmodel;

import dao.AuthDao;
import dao.ProfilDao;
import model.ProfilDosen;

/** ViewModel tab Profil: ubah kontak dan ganti password. */
public class ProfilViewModel extends BaseViewModel {

    private final Session session;
    private final ProfilDao profilDao = new ProfilDao();
    private final AuthDao authDao = new AuthDao();
    private ProfilDosen profil;

    public ProfilViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> profil = profilDao.cariBerdasarkanId(session.getDosenId()));
    }

    public void simpanProfil(String email, String noHp) {
        String emailFinal = email == null ? "" : email.trim();
        String hpFinal = noHp == null ? "" : noHp.trim();

        if (!emailFinal.isBlank() && !emailFinal.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            gagal("Format email tidak valid.");
            beritahu();
            return;
        }
        if (!hpFinal.isBlank() && hpFinal.length() > 20) {
            gagal("No HP maksimal 20 karakter.");
            beritahu();
            return;
        }

        jalankan("Profil berhasil diperbarui.", () -> {
            profilDao.perbaruiKontak(session.getDosenId(), emailFinal, hpFinal);
            profil = profilDao.cariBerdasarkanId(session.getDosenId());
        });
    }

    public void gantiPassword(String passwordLama, String passwordBaru, String konfirmasi) {
        if (passwordLama == null || passwordLama.isEmpty()) {
            gagal("Password lama wajib diisi.");
            beritahu();
            return;
        }
        if (passwordBaru == null || passwordBaru.length() < 8) {
            gagal("Password baru minimal 8 karakter.");
            beritahu();
            return;
        }
        if (!passwordBaru.equals(konfirmasi)) {
            gagal("Konfirmasi password tidak cocok.");
            beritahu();
            return;
        }
        if (passwordBaru.equals(passwordLama)) {
            gagal("Password baru tidak boleh sama dengan password lama.");
            beritahu();
            return;
        }

        jalankan("Password berhasil diganti.", () -> {
            if (!authDao.cocokPassword(session.getUserId(), passwordLama)) {
                throw new IllegalArgumentException("Password lama salah.");
            }
            authDao.ubahPassword(session.getUserId(), passwordBaru);
        });
    }

    public ProfilDosen getProfil() {
        return profil;
    }
}
