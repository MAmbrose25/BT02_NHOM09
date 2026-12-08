package BT02;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Quet cong TCP bang Socket.connect co timeout. Phan loai MO / DONG / BI LOC
 * va do thoi gian bat tay (ms). Co hai che do: tuan tu va song song.
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class PortScanner {

    /** Ket qua quet cua mot cong. */
    public static class KetQua {
        public final int cong;
        public final String trangThai;   // "MO", "DONG" hoac "BI LOC"
        public final double msBatTay;

        public KetQua(int cong, String trangThai, double msBatTay) {
            this.cong = cong;
            this.trangThai = trangThai;
            this.msBatTay = msBatTay;
        }
    }

    private static double msTu(long t0) {
        return (System.nanoTime() - t0) / 1_000_000.0;
    }

    /**
     * Quet mot cong:
     * - connect thanh cong            -> MO (da bat tay 3 buoc xong)
     * - bi tu choi (RST)              -> DONG
     * - het thoi gian, khong ai tra loi -> BI LOC (thuong do tuong lua bo goi)
     */
    public static KetQua quetMotCong(InetAddress diaChi, int cong, int timeoutMs) {
        long t0 = System.nanoTime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(diaChi, cong), timeoutMs);
            return new KetQua(cong, "MO", msTu(t0));
        } catch (SocketTimeoutException e) {
            return new KetQua(cong, "BI LOC", msTu(t0));
        } catch (ConnectException e) {
            return new KetQua(cong, "DONG", msTu(t0));
        } catch (IOException e) {
            // Cac loi khac (khong co duong di, mang bi ngat...) coi nhu khong toi duoc
            return new KetQua(cong, "BI LOC", msTu(t0));
        }
    }

    /** Quet lan luot tung cong, xong cong nay moi sang cong khac. */
    public static List<KetQua> quetTuanTu(InetAddress diaChi, int tu, int den, int timeoutMs) {
        List<KetQua> ds = new ArrayList<>();
        for (int cong = tu; cong <= den; cong++) {
            ds.add(quetMotCong(diaChi, cong, timeoutMs));
        }
        return ds;
    }

    /** Quet song song bang ExecutorService, moi cong la mot tac vu. */
    public static List<KetQua> quetSongSong(InetAddress diaChi, int tu, int den,
            int timeoutMs, int soLuong) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(soLuong);
        try {
            List<Future<KetQua>> dsTuongLai = new ArrayList<>();
            for (int p = tu; p <= den; p++) {
                final int cong = p;   // bien dung trong lambda phai la final
                dsTuongLai.add(pool.submit(() -> quetMotCong(diaChi, cong, timeoutMs)));
            }
            // Lay ket qua theo dung thu tu da nop nen danh sach van sap xep theo cong
            List<KetQua> ds = new ArrayList<>();
            for (Future<KetQua> f : dsTuongLai) {
                ds.add(f.get());
            }
            return ds;
        } finally {
            pool.shutdown();
        }
    }

    private static void inKetQua(List<KetQua> ds) {
        int mo = 0, dong = 0, loc = 0;
        for (KetQua k : ds) {
            if (k.trangThai.equals("MO")) {
                mo++;
                System.out.printf("  Cong %d: MO (bat tay %.2f ms)%n", k.cong, k.msBatTay);
            } else if (k.trangThai.equals("DONG")) {
                dong++;
            } else {
                loc++;
            }
        }
        System.out.println("  Tong: " + mo + " mo, " + dong + " dong, " + loc + " bi loc");
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        Scanner sc = new Scanner(System.in);
        System.out.print("May can quet (IP hoac ten): ");
        InetAddress diaChi = InetAddress.getByName(sc.nextLine().trim());
        System.out.print("Cong bat dau: ");
        int tu = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Cong ket thuc: ");
        int den = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Timeout moi cong (ms): ");
        int timeout = Integer.parseInt(sc.nextLine().trim());
        System.out.print("So luong tuyen khi quet song song: ");
        int soLuong = Integer.parseInt(sc.nextLine().trim());

        System.out.println("\n--- Quet tuan tu ---");
        long t0 = System.nanoTime();
        List<KetQua> kq1 = quetTuanTu(diaChi, tu, den, timeout);
        double msTuanTu = msTu(t0);
        inKetQua(kq1);
        System.out.printf("  Thoi gian: %.1f ms%n", msTuanTu);

        System.out.println("\n--- Quet song song (" + soLuong + " tuyen) ---");
        t0 = System.nanoTime();
        List<KetQua> kq2 = quetSongSong(diaChi, tu, den, timeout, soLuong);
        double msSongSong = msTu(t0);
        inKetQua(kq2);
        System.out.printf("  Thoi gian: %.1f ms%n", msSongSong);

        System.out.printf("%nSong song nhanh gap %.1f lan so voi tuan tu%n", msTuanTu / msSongSong);
    }
}