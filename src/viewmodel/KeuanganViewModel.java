package viewmodel;

import dao.KeuanganDAO;
import model.Tagihan;
import java.math.BigDecimal;
import java.util.List;

public class KeuanganViewModel {
    private final KeuanganDAO dao = new KeuanganDAO();

    public List<Tagihan> cariTagihan(String status, Integer periodeId, String cari) throws Exception {
        return dao.findTagihan(status, periodeId, cari);
    }

    public void validasi(int tagihanId, String jumlahBayarTeks, String metode, String referensi) throws Exception {
    if (jumlahBayarTeks == null || jumlahBayarTeks.trim().isEmpty()) {
        throw new IllegalArgumentException("Jumlah bayar wajib diisi.");
    }
    if (referensi == null || referensi.trim().isEmpty()) {
        throw new IllegalArgumentException("Referensi wajib diisi.");
    }

    BigDecimal jumlah;
    try {
        String bersih = jumlahBayarTeks.trim().replace(",", ".");
        jumlah = new BigDecimal(bersih);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Format jumlah bayar tidak valid.");
    }

    dao.validasiPembayaran(tagihanId, jumlah, metode, referensi);
}
    
    public List<Object[]> riwayatPembayaran() throws Exception {
    return dao.findRiwayatPembayaran();
}
    
}