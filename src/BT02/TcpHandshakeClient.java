package BT02;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Client TCP do thoi gian bat tay (connect) va RTT cua thong diep HELLO/HELLO_ACK
 * toi TcpEchoServer. Moi lan do dung mot ket noi moi. Ghi log CSV.
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class TcpHandshakeClient {

    private static double msTu(long t0) {
        return (System.nanoTime() - t0) / 1_000_000.0;
    }

    public static void do_(String host, int soLan, String tepCsv) throws Exception {
        InetAddress diaChi = InetAddress.getByName(host);
        List<Double> dsBatTay = new ArrayList<>();
        List<Double> dsRtt = new ArrayList<>();

        try (PrintWriter log = new PrintWriter(new FileWriter(tepCsv))) {
            log.println("lan,connect_ms,rtt_ms");

            for (int lan = 1; lan <= soLan; lan++) {
                try (Socket s = new Socket()) {
                    s.setTcpNoDelay(true);    // gui ngay goi nho, khong cho gom (thuat toan Nagle)

                    // 1) Do thoi gian bat tay: tu luc connect den khi ket noi duoc thiet lap
                    long t0 = System.nanoTime();
                    s.connect(new InetSocketAddress(diaChi, Protocol.CONG_TCP), 3000);
                    double batTayMs = msTu(t0);

                    s.setSoTimeout(3000);
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                    DataInputStream in = new DataInputStream(s.getInputStream());

                    // 2) Gui HELLO theo dung dinh dang goi TCP cua nhom
                    long guiLuc = System.nanoTime();
                    out.write(Protocol.MA_NHOM.getBytes(StandardCharsets.US_ASCII));
                    out.writeByte(TcpEchoServer.HELLO);
                    out.writeShort(0);          // khong co du lieu them
                    out.writeInt(lan);
                    out.writeLong(guiLuc);
                    out.flush();

                    // 3) Doc HELLO_ACK
                    byte[] ma = new byte[4];
                    in.readFully(ma);
                    byte loai = in.readByte();
                    int doDai = in.readUnsignedShort();
                    int seq = in.readInt();
                    long thoiDiem = in.readLong();
                    in.readFully(new byte[doDai]);
                    double rttMs = msTu(guiLuc);

                    String maNhan = new String(ma, StandardCharsets.US_ASCII);
                    if (!Protocol.MA_NHOM.equals(maNhan) || loai != TcpEchoServer.HELLO_ACK
                            || seq != lan) {
                        System.out.println("Lan " + lan + ": phan hoi khong dung dinh dang");
                        log.println(lan + ",,");
                        continue;
                    }

                    dsBatTay.add(batTayMs);
                    dsRtt.add(rttMs);
                    log.println(lan + "," + batTayMs + "," + rttMs);
                } catch (IOException e) {
                    System.out.println("Lan " + lan + " that bai: " + e.getMessage());
                    log.println(lan + ",,");
                }
            }
        }

        int thanhCong = dsBatTay.size();
        System.out.println("Thanh cong " + thanhCong + "/" + soLan + " lan");
        if (thanhCong == 0) {
            System.out.println("Khong lan nao thanh cong (kiem tra server, cong va tuong lua).");
            return;
        }
        inThongKe("Thoi gian bat tay (connect)", dsBatTay);
        inThongKe("RTT thong diep HELLO     ", dsRtt);
        System.out.println("Da ghi log vao tep " + tepCsv);
    }

    private static void inThongKe(String ten, List<Double> ds) {
        double tong = 0;
        for (double d : ds) {
            tong += d;
        }
        System.out.printf("%s: min/avg/max = %.3f / %.3f / %.3f ms%n",
                ten, Collections.min(ds), tong / ds.size(), Collections.max(ds));
    }
}