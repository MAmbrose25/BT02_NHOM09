package BT02;

import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Lop dung chung: cac hang so va ham tao/kiem tra goi tin cua nhom 09.
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class Protocol {

    // Tham so rieng cua nhom 09
    public static final String MA_NHOM = "G091";   // "G" + 09 + phien ban 1
    public static final int CONG_TCP = 6090;       // 6000 + 10 * 9
    public static final int CONG_UDP = 6091;       // cong TCP + 1

    // Loai goi tin UDP
    public static final byte PING = 0x01;
    public static final byte PONG = 0x02;
    public static final byte WHOAMI_REQ = 0x03;
    public static final byte WHOAMI_RESP = 0x04;

    // Do dai phan header: 4 (ma nhom) + 1 (loai) + 4 (so thu tu) + 8 (thoi diem gui)
    public static final int HEADER = 17;

    /** Tao goi tin: header + du lieu them (co the null). */
    public static byte[] taoGoi(byte loai, int seq, long thoiDiem, byte[] duLieuThem) {
        byte[] them = (duLieuThem == null) ? new byte[0] : duLieuThem;
        ByteBuffer bb = ByteBuffer.allocate(HEADER + them.length); // mac dinh big-endian
        bb.put(MA_NHOM.getBytes(StandardCharsets.US_ASCII));
        bb.put(loai);
        bb.putInt(seq);
        bb.putLong(thoiDiem);
        bb.put(them);
        return bb.array();
    }

    /** Kiem tra 4 byte dau co dung ma dinh danh cua nhom khong. */
    public static boolean dungDinhDanh(byte[] data, int length) {
        if (length < HEADER) {
            return false;
        }
        String ma = new String(data, 0, 4, StandardCharsets.US_ASCII);
        return MA_NHOM.equals(ma);
    }

    /** Ma hoa dia chi IP:cong thanh byte de gui trong goi WHOAMI_RESP. */
    public static byte[] maHoaDiaChi(InetAddress ip, int cong) {
        byte[] raw = ip.getAddress();                 // 4 byte (IPv4) hoac 16 byte (IPv6)
        ByteBuffer bb = ByteBuffer.allocate(1 + raw.length + 2);
        bb.put((byte) (raw.length == 4 ? 4 : 6));     // ho dia chi
        bb.put(raw);
        bb.putShort((short) cong);                    // cong 2 byte
        return bb.array();
    }
}