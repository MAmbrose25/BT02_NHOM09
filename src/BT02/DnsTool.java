package BT02;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Cong cu phan giai ten mien: lay toan bo dia chi bang getAllByName,
 * tach rieng IPv4 va IPv6, va phan giai nguoc tu IP ra ten.
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class DnsTool {

    /** Phan giai xuoi: ten mien -> tat ca dia chi IP. */
    public static void phanGiai(String ten) {
        long t0 = System.nanoTime();
        try {
            InetAddress[] ds = InetAddress.getAllByName(ten);
            double ms = (System.nanoTime() - t0) / 1_000_000.0;

            List<String> v4 = new ArrayList<>();
            List<String> v6 = new ArrayList<>();
            for (InetAddress a : ds) {
                if (a instanceof Inet4Address) {
                    v4.add(a.getHostAddress());
                } else if (a instanceof Inet6Address) {
                    v6.add(a.getHostAddress());
                }
            }

            System.out.println("Ten mien: " + ten + " (phan giai mat "
                    + String.format("%.1f", ms) + " ms)");
            System.out.println("  IPv4 (" + v4.size() + "):");
            for (String ip : v4) {
                System.out.println("    " + ip);
            }
            System.out.println("  IPv6 (" + v6.size() + "):");
            for (String ip : v6) {
                System.out.println("    " + ip);
            }
        } catch (UnknownHostException e) {
            System.out.println("Khong phan giai duoc ten: " + ten);
        }
    }

    /** Phan giai nguoc: dia chi IP -> ten may (ban ghi PTR). */
    public static void phanGiaiNguoc(String ip) {
        try {
            InetAddress a = InetAddress.getByName(ip);
            String ten = a.getCanonicalHostName();
            // Neu khong co ban ghi PTR thi Java tra lai chinh dia chi IP
            if (ten.equals(a.getHostAddress())) {
                System.out.println(ip + " -> khong co ban ghi PTR (khong tra ve ten)");
            } else {
                System.out.println(ip + " -> " + ten);
            }
        } catch (UnknownHostException e) {
            System.out.println("Dia chi khong hop le: " + ip);
        }
    }

    public static void main(String[] args) {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1. Phan giai ten mien   2. Phan giai nguoc   0. Thoat");
            System.out.print("Chon: ");
            String chon = sc.nextLine().trim();
            if (chon.equals("1")) {
                System.out.print("Nhap ten mien: ");
                phanGiai(sc.nextLine().trim());
            } else if (chon.equals("2")) {
                System.out.print("Nhap dia chi IP: ");
                phanGiaiNguoc(sc.nextLine().trim());
            } else if (chon.equals("0")) {
                break;
            }
        }
    }
}