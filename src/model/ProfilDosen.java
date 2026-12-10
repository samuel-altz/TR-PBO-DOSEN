package model;

/** Data profil dosen lengkap dengan nama prodi dan fakultas. */
public record ProfilDosen(
        int id,
        int userId,
        String nidn,
        String nama,
        String prodi,
        String fakultas,
        String jabatan,
        String email,
        String noHp
) {
}
