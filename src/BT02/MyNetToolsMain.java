package BT02;

import java.net.InetAddress;
import java.util.List;
import java.util.Scanner;

/**
 * Menu chinh cua MyNetTools: gom cac chuc nang phan giai ten, quet cong,
 * UDP ping, lay dia chi public va do bat tay TCP.
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class MyNetToolsMain {

    public static void main(String[] args) throws Exception {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        System.out.println("MyNetTools - nhom 09 (TCP " + Protocol.CONG_TCP
                + ", UDP " + Protocol.CONG_UDP + ", dinh danh " + Protocol.MA_NHOM + ")");

        Scanner sc = new Scanner(System.in);   // dung chung mot Scanner cho toan chuong trinh
        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Phan giai ten mien (IPv4/IPv6)");
            System.out.println("2. Phan giai nguoc IP -> ten");
            System.out.println("3. Quet cong TCP (tuan tu va song song)");
            System.out.println("4. UDP ping");
            System.out.println("5. Lay dia chi public (STUN)");
            System.out.println("6. Do bat tay TCP va RTT");
            System.out.println("0. Thoat");
            System.out.print("Chon: ");
            String chon = sc.nextLine().trim();

            try {
                switch (chon) {
                    case "1":
                        System.out.print("Ten mien: ");
                        DnsTool.phanGiai(sc.nextLine().trim());
                        break;
                    case "2":
                        System.out.print("Dia chi IP: ");
                        DnsTool.phanGiaiNguoc(sc.nextLine().trim());
                        break;
                    case "3":
                        quetCong(sc);
                        break;
                    case "4":
                        System.out.print("Server UDP (IP hoac ten): ");
                        String hostUdp = sc.nextLine().trim();
                        System.out.print("So goi: ");
                        int n = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Ten tep CSV: ");
                        UdpPing.ping(hostUdp, n, 1000, sc.nextLine().trim());
                        break;
                    case "5":
                        System.out.print("Server UDP (IP hoac ten): ");
                        String kq = UdpPing.layDiaChiPublic(sc.nextLine().trim(), 1000);
                        System.out.println(kq == null
                                ? "Khong nhan duoc phan hoi tu server"
                                : "Server nhin thay dia chi cua ban la: " + kq);
                        break;
                    case "6":
                        System.out.print("Server TCP (IP hoac ten): ");
                        String hostTcp = sc.nextLine().trim();
                        System.out.print("So lan do: ");
                        int lan = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Ten tep CSV: ");
                        TcpHandshakeClient.do_(hostTcp, lan, sc.nextLine().trim());
                        break;
                    case "0":
                        System.out.println("Tam biet!");
                        return;
                    default:
                        System.out.println("Lua chon khong hop le");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ban phai nhap so");
            } catch (Exception e) {
                System.out.println("Loi: " + e.getMessage());
            }
        }
    }

    private static void quetCong(Scanner sc) throws Exception {
        System.out.print("May can quet (IP hoac ten): ");
        InetAddress diaChi = InetAddress.getByName(sc.nextLine().trim());
        System.out.print("Cong bat dau: ");
        int tu = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Cong ket thuc: ");
        int den = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Timeout moi cong (ms): ");
        int timeout = Integer.parseInt(sc.nextLine().trim());
        System.out.print("So tuyen khi quet song song: ");
        int soTuyen = Integer.parseInt(sc.nextLine().trim());

        long t0 = System.nanoTime();
        List<PortScanner.KetQua> kq1 = PortScanner.quetTuanTu(diaChi, tu, den, timeout);
        double msTuanTu = (System.nanoTime() - t0) / 1_000_000.0;

        t0 = System.nanoTime();
        List<PortScanner.KetQua> kq2 = PortScanner.quetSongSong(diaChi, tu, den, timeout, soTuyen);
        double msSongSong = (System.nanoTime() - t0) / 1_000_000.0;

        System.out.println("Cac cong dang MO (theo ket qua quet song song):");
        int dem = 0;
        for (PortScanner.KetQua k : kq2) {
            if (k.trangThai.equals("MO")) {
                dem++;
                System.out.printf("  Cong %d - bat tay %.2f ms%n", k.cong, k.msBatTay);
            }
        }
        if (dem == 0) {
            System.out.println("  (khong co cong nao mo)");
        }
        System.out.printf("Tuan tu: %.1f ms | Song song: %.1f ms | Nhanh gap %.1f lan%n",
                msTuanTu, msSongSong, msTuanTu / msSongSong);
    }
}