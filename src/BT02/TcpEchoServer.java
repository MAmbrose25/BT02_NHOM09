package BT02;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Server TCP cua nhom: nhan HELLO, tra HELLO_ACK (giu nguyen so thu tu va
 * thoi diem gui) de client do thoi gian bat tay va RTT cua TCP.
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class TcpEchoServer {

    // Loai goi tin TCP (theo bang dinh dang goi TCP trong bao cao)
    public static final byte HELLO = 0x01;
    public static final byte HELLO_ACK = 0x02;
    public static final byte ERROR = 0x7F;

    public static void main(String[] args) throws Exception {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        System.out.println("TCP Echo Server (nhom 09) dang lang nghe cong " + Protocol.CONG_TCP);

        ExecutorService pool = Executors.newCachedThreadPool();   // moi client 1 luong
        try (ServerSocket server = new ServerSocket(Protocol.CONG_TCP)) {
            while (true) {
                Socket client = server.accept();
                pool.execute(() -> xuLyClient(client));
            }
        }
    }

    private static void xuLyClient(Socket client) {
        String nguon = client.getInetAddress().getHostAddress() + ":" + client.getPort();
        System.out.println(LocalTime.now() + " Ket noi moi tu " + nguon);

        try (Socket s = client;
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()))) {

            while (true) {
                // TCP la luong byte nen doc dung so byte cua tung truong
                byte[] ma = new byte[4];
                in.readFully(ma);                      // nem EOFException khi client dong ket noi
                byte loai = in.readByte();
                int doDai = in.readUnsignedShort();
                int seq = in.readInt();
                long thoiDiem = in.readLong();
                byte[] duLieu = new byte[doDai];
                in.readFully(duLieu);

                String maNhan = new String(ma, StandardCharsets.US_ASCII);
                if (!Protocol.MA_NHOM.equals(maNhan)) {
                    System.out.println(LocalTime.now() + " DONG KET NOI: sai dinh danh tu " + nguon);
                    return;                            // sai ma nhom thi dong ket noi
                }

                byte loaiTraLoi = (loai == HELLO) ? HELLO_ACK : ERROR;
                out.write(Protocol.MA_NHOM.getBytes(StandardCharsets.US_ASCII));
                out.writeByte(loaiTraLoi);
                out.writeShort(0);                     // khong co du lieu them
                out.writeInt(seq);
                out.writeLong(thoiDiem);
                out.flush();                           // phai flush vi dang dung luong dem
                System.out.println(LocalTime.now() + " " + nguon + " loai=" + loai + " seq=" + seq);
            }
        } catch (EOFException e) {
            System.out.println(LocalTime.now() + " Client " + nguon + " da ngat ket noi");
        } catch (IOException e) {
            System.out.println(LocalTime.now() + " Loi voi " + nguon + ": " + e.getMessage());
        }
    }
}