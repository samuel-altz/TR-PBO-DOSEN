package viewmodel;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Dasar semua ViewModel: menyimpan pesan status dan memberi tahu View
 * ketika state berubah (observer sederhana).
 */
public abstract class BaseViewModel {

    private final List<Runnable> pendengar = new CopyOnWriteArrayList<>();
    private String pesan = "";
    private boolean error;

    public void tambahPendengar(Runnable pendengarBaru) {
        if (pendengarBaru != null) {
            pendengar.add(pendengarBaru);
        }
    }

    public void hapusPendengar(Runnable pendengarLama) {
        pendengar.remove(pendengarLama);
    }

    /** Memanggil semua listener (dipakai View untuk refresh komponen). */
    protected void beritahu() {
        for (Runnable r : pendengar) {
            r.run();
        }
    }

    protected void sukses(String pesan) {
        this.pesan = pesan == null ? "" : pesan;
        this.error = false;
    }

    protected void gagal(String pesan) {
        this.pesan = pesan == null || pesan.isBlank() ? "Terjadi kesalahan." : pesan;
        this.error = true;
    }

    protected void bersihkanPesan() {
        this.pesan = "";
        this.error = false;
    }

    public String getPesan() {
        return pesan;
    }

    public boolean isError() {
        return error;
    }

    /** Menjalankan aksi tanpa pesan sukses otomatis. */
    protected void jalankan(Runnable kerja) {
        try {
            kerja.run();
        } catch (Exception e) {
            gagal(pesanRamah(e));
        } finally {
            beritahu();
        }
    }

    /** Menjalankan aksi dan menampilkan pesan sukses bila berhasil. */
    protected void jalankan(String pesanSukses, Runnable kerja) {
        try {
            kerja.run();
            sukses(pesanSukses);
        } catch (Exception e) {
            gagal(pesanRamah(e));
        } finally {
            beritahu();
        }
    }

    protected static String pesanRamah(Throwable t) {
        if (t == null) {
            return "Terjadi kesalahan.";
        }
        String pesan = t.getMessage();
        if (pesan == null || pesan.isBlank()) {
            pesan = t.getClass().getSimpleName();
        }
        return pesan;
    }
}
