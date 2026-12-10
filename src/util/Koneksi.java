package util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Utilitas akses database untuk fitur Dosen.
 *
 * <p>Memakai {@link DBConnection} yang sama dengan fitur Admin supaya
 * konfigurasi database hanya ada di satu tempat.</p>
 */
public final class Koneksi {

    private Koneksi() {
    }

    /** Membuka koneksi baru. Koneksi wajib ditutup oleh pemanggil / try-with-resources. */
    public static Connection buka() throws SQLException {
        return DBConnection.getConnection();
    }

    /** Menjalankan blok query read-only dengan satu koneksi. */
    public static <T> T baca(Kerja<T> kerja) {
        try (Connection koneksi = buka()) {
            return kerja.lakukan(koneksi);
        } catch (SQLException e) {
            throw new DataAccessException(pesanDatabase(e), e);
        }
    }

    /** Menjalankan blok update dengan satu koneksi (auto-commit). */
    public static void tulis(Kerja<Void> kerja) {
        try (Connection koneksi = buka()) {
            kerja.lakukan(koneksi);
        } catch (SQLException e) {
            throw new DataAccessException(pesanDatabase(e), e);
        }
    }

    /** Menjalankan beberapa update dalam satu transaksi (commit / rollback otomatis). */
    public static <T> T transaksi(Kerja<T> kerja) {
        try (Connection koneksi = buka()) {
            boolean autoCommitAwal = koneksi.getAutoCommit();
            koneksi.setAutoCommit(false);
            try {
                T hasil = kerja.lakukan(koneksi);
                koneksi.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                koneksi.rollback();
                throw e;
            } finally {
                koneksi.setAutoCommit(autoCommitAwal);
            }
        } catch (SQLException e) {
            throw new DataAccessException(pesanDatabase(e), e);
        }
    }

    private static String pesanDatabase(SQLException e) {
        String pesan = e.getMessage();
        if (pesan == null || pesan.isBlank()) {
            return "Gagal mengakses database siasat.";
        }
        return "Gagal mengakses database: " + pesan;
    }

    /** Lambda yang boleh melempar SQLException. */
    @FunctionalInterface
    public interface Kerja<T> {
        T lakukan(Connection koneksi) throws SQLException;
    }
}
