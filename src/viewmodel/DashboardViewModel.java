package viewmodel;

import dao.DashboardDAO;
import java.util.List;

public class DashboardViewModel {
    private final DashboardDAO dao = new DashboardDAO();

    public int getTotalMahasiswa() throws Exception { return dao.getTotalMahasiswa(); }
    public int getTotalDosen() throws Exception { return dao.getTotalDosen(); }
    public int getTotalKelasDibuka() throws Exception { return dao.getTotalKelasDibuka(); }
    public String getPeriodeAktif() throws Exception { return dao.getPeriodeAktif(); }

    public List<Object[]> getBelumRegistrasiUlang() throws Exception { return dao.getBelumRegistrasiUlang(); }
    public List<Object[]> getSudahRegBelumRmk() throws Exception { return dao.getSudahRegBelumRmk(); }
    public List<Object[]> getKelasPenuh() throws Exception { return dao.getKelasPenuh(); }
}