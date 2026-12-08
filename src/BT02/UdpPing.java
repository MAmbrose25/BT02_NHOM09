package BT02;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * UDP ping: gui N goi co so thu tu va thoi diem gui toi UdpEchoServer,
 * tinh RTT nho nhat/trung binh/lon nhat, jitter va ti le mat goi.
 * Co them ham hoi dia chi IP:cong cong khai (kieu STUN).
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class UdpPing {

    /** Ping tuan tu: gui 1 goi, cho PONG hoac het timeout roi gui goi ke tiep. */
    public static void ping(String host, int soGoi, int timeoutMs, String tepCsv) throws Exception {
        InetAddress diaChi = InetAddress.getByName(host);
        List<Double> dsRtt = new ArrayList<>();

        try (DatagramSocket socket = new DatagramSocket();
             PrintWriter log = new PrintWriter(new FileWriter(tepCsv))) {

            log.println("seq,rtt_ms");
            byte[] buf = new byte[1024];
            DatagramPacket nhan = new DatagramPacket(buf, buf.length);

            for (int seq = 1; seq <= soGoi; seq++) {
                // Ghi thoi diem gui vao goi, server se tra lai nguyen gia tri nay
                byte[] goi = Protocol.taoGoi(Protocol.PING, seq, System.nanoTime(), null);
                socket.send(new DatagramPacket(goi, goi.length, diaChi, Protocol.CONG_UDP));
                long hetHan = System.nanoTime() + timeoutMs * 1_000_000L;

                boolean nhanDuoc = false;
                while (!nhanDuoc) {
                    long conLaiMs = (hetHan - System.nanoTime()) / 1_000_000L;
                    if (conLaiMs <= 0) {
                        break;                       // het han: tinh la mat goi
                    }
                    socket.setSoTimeout((int) conLaiMs);
                    try {
                        nhan.setLength(buf.length);
                        socket.receive(nhan);
                    } catch (SocketTimeoutException e) {
                        break;
                    }

                    int len = nhan.getLength();
                    if (!Protocol.dungDinhDanh(buf, len)) {
                        continue;                    // sai ma nhom thi bo qua
                    }
                    ByteBuffer bb = ByteBuffer.wrap(buf, 0, len);
                    bb.position(4);                  // bo qua 4 byte ma nhom
                    byte loai = bb.get();
                    int seqNhan = bb.getInt();
                    long guiLuc = bb.getLong();

                    // Goi PONG cua lan truoc den muon thi bo, khong tinh cho lan nay
                    if (loai != Protocol.PONG || seqNhan != seq) {
                        continue;
                    }
                    double rttMs = (System.nanoTime() - guiLuc) / 1_000_000.0;
                    dsRtt.add(rttMs);
                    log.println(seq + "," + rttMs);
                    nhanDuoc = true;
                }
                Thread.sleep(10);                    // nghi chut de khong gui dong loat
            }
        }

        // Thong ke
        int nhanDu = dsRtt.size();
        double matGoi = 100.0 * (soGoi - nhanDu) / soGoi;
        System.out.println("Da gui " + soGoi + " goi, nhan duoc " + nhanDu
                + ", mat goi " + String.format("%.1f", matGoi) + "%");
        if (nhanDu == 0) {
            System.out.println("Khong nhan duoc goi nao (kiem tra server, cong va tuong lua).");
            return;
        }
        double min = Collections.min(dsRtt);
        double max = Collections.max(dsRtt);
        double tong = 0;
        for (double r : dsRtt) {
            tong += r;
        }
        // Jitter = trung binh do lech tuyet doi giua 2 RTT lien tiep
        double tongLech = 0;
        for (int i = 1; i < nhanDu; i++) {
            tongLech += Math.abs(dsRtt.get(i) - dsRtt.get(i - 1));
        }
        double jitter = (nhanDu > 1) ? tongLech / (nhanDu - 1) : 0;

        System.out.printf("RTT min/avg/max = %.3f / %.3f / %.3f ms%n", min, tong / nhanDu, max);
        System.out.printf("Jitter = %.3f ms%n", jitter);
        System.out.println("Da ghi log vao tep " + tepCsv);
    }

    /** Gui WHOAMI_REQ, doc IP:cong ma server nhin thay (dia chi sau NAT). */
    public static String layDiaChiPublic(String host, int timeoutMs) throws Exception {
        InetAddress diaChi = InetAddress.getByName(host);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMs);
            byte[] goi = Protocol.taoGoi(Protocol.WHOAMI_REQ, 0, System.nanoTime(), null);
            socket.send(new DatagramPacket(goi, goi.length, diaChi, Protocol.CONG_UDP));

            byte[] buf = new byte[1024];
            DatagramPacket nhan = new DatagramPacket(buf, buf.length);
            try {
                socket.receive(nhan);
            } catch (SocketTimeoutException e) {
                return null;                         // server khong tra loi
            }
            int len = nhan.getLength();
            if (!Protocol.dungDinhDanh(buf, len)) {
                return null;
            }
            ByteBuffer bb = ByteBuffer.wrap(buf, 0, len);
            bb.position(4);
            if (bb.get() != Protocol.WHOAMI_RESP) {
                return null;
            }
            bb.position(Protocol.HEADER);            // phan du lieu them nam sau header
            int hoDiaChi = bb.get();                 // 4 hoac 6
            byte[] ip = new byte[hoDiaChi == 4 ? 4 : 16];
            bb.get(ip);
            int cong = bb.getShort() & 0xFFFF;       // doi short co dau thanh so khong am
            return InetAddress.getByAddress(ip).getHostAddress() + ":" + cong;
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        Scanner sc = new Scanner(System.in);
        System.out.print("Dia chi server UDP (IP hoac ten): ");
        String host = sc.nextLine().trim();
        System.out.print("So goi ping: ");
        int n = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Ten tep CSV (vi du udp_0pct_lan1.csv): ");
        String tep = sc.nextLine().trim();

        ping(host, n, 1000, tep);
        System.out.println("Dia chi server nhin thay: " + layDiaChiPublic(host, 1000));
    }
}