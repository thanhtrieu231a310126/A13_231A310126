package vn.edu.vhu.ltdd.a13crud;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SinhVienTest {

    @Test
    public void sinhVienMoi_chuaCoId() {
        SinhVien sv = new SinhVien("231A310126", "Nguyễn Thị Thanh Triều",
                "CNTT K23", 9.0, null);
        assertTrue(sv.laMoi());
        assertEquals(-1, sv.getId());
    }

    @Test
    public void sinhVienDaLuu_coId() {
        SinhVien sv = new SinhVien(5, "2201234567", "Nguyễn Văn A",
                "CNTT K22", 8.5, "a.nv@vhu.edu.vn");
        assertFalse(sv.laMoi());
        assertEquals("8.5", sv.diemHienThi());
    }

    @Test
    public void diemHienThi_luonMotChuSoThapPhan() {
        SinhVien sv = new SinhVien("2201234569", "Lê Văn C", "CNTT K23", 8.0, null);
        assertEquals("8.0", sv.diemHienThi());
    }
}
