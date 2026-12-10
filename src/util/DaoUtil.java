package util;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Helper pemetaan kolom JDBC ke tipe java.time / BigDecimal. */
public final class DaoUtil {

    private DaoUtil() {
    }

    public static LocalDate tanggal(ResultSet rs, String kolom) throws SQLException {
        Date nilai = rs.getDate(kolom);
        return nilai == null ? null : nilai.toLocalDate();
    }

    public static LocalDateTime waktu(ResultSet rs, String kolom) throws SQLException {
        Timestamp nilai = rs.getTimestamp(kolom);
        return nilai == null ? null : nilai.toLocalDateTime();
    }

    public static LocalTime jam(ResultSet rs, String kolom) throws SQLException {
        Time nilai = rs.getTime(kolom);
        return nilai == null ? null : nilai.toLocalTime();
    }

    public static Integer integerAtauNull(ResultSet rs, String kolom) throws SQLException {
        int nilai = rs.getInt(kolom);
        return rs.wasNull() ? null : nilai;
    }

    public static BigDecimal desimal(ResultSet rs, String kolom) throws SQLException {
        return rs.getBigDecimal(kolom);
    }

    public static String teksAtauKosong(ResultSet rs, String kolom) throws SQLException {
        String nilai = rs.getString(kolom);
        return nilai == null ? "" : nilai;
    }

    public static String tanggalKeTeks(LocalDate tanggal) {
        return tanggal == null ? "" : tanggal.toString();
    }

    public static String waktuKeTeks(LocalDateTime waktu) {
        return waktu == null ? "" : waktu.toString().replace('T', ' ');
    }

    public static String jamKeTeks(LocalTime jam) {
        return jam == null ? "" : jam.toString();
    }
}
