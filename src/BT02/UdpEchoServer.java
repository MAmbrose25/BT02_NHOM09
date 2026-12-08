package BT02;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;
import java.time.LocalTime;

/**
 * Server UDP cua nhom: tra PONG cho PING va tra dia chi IP:cong ma server
 * nhin thay cho WHOAMI_REQ (nguyen ly cua STUN).
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class UdpEchoServer {

    public static void main(String[] args) throws Exception {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        System.out.println("UDP Echo Server (nhom 09) dang lang nghe cong " + Protocol.CONG_UDP);

        try (DatagramSocket socket = new DatagramSocket(Protocol.CONG_UDP)) {
            byte[] buf = new byte[1024];
            DatagramPacket nhan = new DatagramPacket(buf, buf.length);

            while (true) {
                nhan.setLength(buf.length);   // dat lai do dai, neu khong goi sau bi cat ngan
                socket.receive(nhan);         // phong toa cho den khi co goi toi
                int len = nhan.getLength();

                // Goi sai dinh danh hoac qua ngan thi bo va ghi log
                if (!Protocol.dungDinhDanh(buf, len)) {
                    System.out.println(LocalTime.now() + " BO GOI sai dinh danh tu "
                            + nhan.getAddress().getHostAddress() + ":" + nhan.getPort());
                    continue;
                }

                // Doc header: bo qua 4 byte ma nhom
                ByteBuffer bb = ByteBuffer.wrap(buf, 0, len);
                bb.position(4);
                byte loai = bb.get();
                int seq = bb.getInt();
                long thoiDiem = bb.getLong();

                byte[] traLoi;
                if (loai == Protocol.PING) {
                    // Tra lai nguyen thoi diem gui de client tu tinh RTT
                    traLoi = Protocol.taoGoi(Protocol.PONG, seq, thoiDiem, null);
                } else if (loai == Protocol.WHOAMI_REQ) {
                    byte[] diaChi = Protocol.maHoaDiaChi(nhan.getAddress(), nhan.getPort());
                    traLoi = Protocol.taoGoi(Protocol.WHOAMI_RESP, seq, thoiDiem, diaChi);
                } else {
                    System.out.println(LocalTime.now() + " BO GOI loai la: " + loai);
                    continue;
                }

                // Gui ve dung dia chi va cong lay tu goi vua nhan
                DatagramPacket gui = new DatagramPacket(traLoi, traLoi.length,
                        nhan.getAddress(), nhan.getPort());
                socket.send(gui);
                System.out.println(LocalTime.now() + " " + nhan.getAddress().getHostAddress()
                        + ":" + nhan.getPort() + " loai=" + loai + " seq=" + seq);
            }
        }
    }
}