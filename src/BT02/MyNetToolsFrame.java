package BT02;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Giao dien JFrame cua MyNetTools: gom cac chuc nang vao cac tab,
 * ket qua hien thi trong vung log (System.out duoc chuyen huong vao day).
 *
 * @author Võ Ngọc Đức Mạnh - MSSV: 2380601321 - Lớp: 23DTHE5
 */
public class MyNetToolsFrame extends JFrame {

    /** Mot tac vu chay nen, co the nem ngoai le. */
    private interface TacVu {
        void chay() throws Exception;
    }

    private final JTextArea txtLog = new JTextArea();
    private final List<JButton> dsNut = new ArrayList<>();   // de khoa/mo cac nut khi dang chay

    // Tab 1: phan giai ten
    private final JTextField txtTen = new JTextField("");
    // Tab 2: quet cong
    private final JTextField txtQuetHost = new JTextField("localhost");
    private final JTextField txtQuetTu = new JTextField("6085");
    private final JTextField txtQuetDen = new JTextField("6095");
    private final JTextField txtQuetTimeout = new JTextField("500");
    private final JTextField txtQuetTuyen = new JTextField("8");
    // Tab 3: UDP ping
    private final JTextField txtUdpHost = new JTextField("localhost");
    private final JTextField txtUdpSoGoi = new JTextField("100");
    private final JTextField txtUdpTep = new JTextField("udp_test.csv");
    // Tab 4: bat tay TCP
    private final JTextField txtTcpHost = new JTextField("localhost");
    private final JTextField txtTcpSoLan = new JTextField("20");
    private final JTextField txtTcpTep = new JTextField("tcp_test.csv");

    public MyNetToolsFrame() {
        super("MyNetTools - Nhom 09");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        txtLog.setEditable(false);
        txtLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        chuyenSystemOut();

        // Phan dau: thong tin sinh vien va tham so nhom
        JPanel dau = new JPanel(new GridLayout(2, 1));
        dau.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel lbSv = new JLabel("Nhóm 09");
        lbSv.setFont(lbSv.getFont().deriveFont(Font.BOLD, 14f));
        dau.add(lbSv);
        dau.add(new JLabel("Nhóm 09 | TCP " + Protocol.CONG_TCP + " | UDP " + Protocol.CONG_UDP
                + " | Định danh " + Protocol.MA_NHOM + " | Mất gói giả lập 5%"));

        // Cac tab
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Phân giải tên", taoTabDns());
        tabs.addTab("Quét cổng TCP", taoTabQuet());
        tabs.addTab("UDP ping", taoTabUdp());
        tabs.addTab("Bắt tay TCP", taoTabTcp());

        // Vung log va nut xoa log
        JButton btnXoa = new JButton("Xóa log");
        btnXoa.addActionListener(e -> txtLog.setText(""));
        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        duoi.add(btnXoa);
        JPanel khuLog = new JPanel(new BorderLayout());
        khuLog.add(new JScrollPane(txtLog), BorderLayout.CENTER);
        khuLog.add(duoi, BorderLayout.SOUTH);

        JSplitPane chia = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, khuLog);
        chia.setResizeWeight(0.35);

        add(dau, BorderLayout.NORTH);
        add(chia, BorderLayout.CENTER);
        setSize(900, 700);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);

        System.out.println("Nhom 09");
        System.out.println("MyNetTools - nhom 09 (TCP " + Protocol.CONG_TCP + ", UDP "
                + Protocol.CONG_UDP + ", dinh danh " + Protocol.MA_NHOM + ")");
        System.out.println("Chon tab, nhap thong so roi bam nut. Ket qua hien o day.\n");
    }

    // ---------- Chuyen System.out vao vung log ----------

    private void chuyenSystemOut() {
        OutputStream luong = new OutputStream() {
            @Override
            public void write(int b) {
                write(new byte[]{(byte) b}, 0, 1);
            }

            @Override
            public void write(byte[] b, int off, int len) {
                final String s = new String(b, off, len, StandardCharsets.UTF_8);
                SwingUtilities.invokeLater(() -> {
                    txtLog.append(s);
                    txtLog.setCaretPosition(txtLog.getDocument().getLength());
                });
            }
        };
        System.setOut(new PrintStream(luong, true, StandardCharsets.UTF_8));
    }

    // ---------- Chay tac vu o luong rieng de giao dien khong bi dung ----------

    private void chay(TacVu tacVu) {
        datNut(false);
        new Thread(() -> {
            try {
                tacVu.chay();
            } catch (Exception e) {
                System.out.println("Loi: " + e.getMessage());
            } finally {
                System.out.println();
                SwingUtilities.invokeLater(() -> datNut(true));
            }
        }).start();
    }

    private void datNut(boolean choPhep) {
        for (JButton b : dsNut) {
            b.setEnabled(choPhep);
        }
    }

    private void baoLoiNhap(String noiDung) {
        JOptionPane.showMessageDialog(this, noiDung, "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
    }

    private static int so(JTextField f) {
        return Integer.parseInt(f.getText().trim());
    }

    // ---------- Dung giao dien cho tung tab ----------

    private JPanel taoTab(String[] nhan, JTextField[] truong, JButton... nut) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 8, 4, 8);
        gc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < nhan.length; i++) {
            gc.gridx = 0;
            gc.gridy = i;
            gc.weightx = 0;
            gc.fill = GridBagConstraints.NONE;
            form.add(new JLabel(nhan[i]), gc);
            gc.gridx = 1;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            form.add(truong[i], gc);
        }
        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : nut) {
            hangNut.add(b);
            dsNut.add(b);
        }
        JPanel tab = new JPanel(new BorderLayout());
        tab.add(form, BorderLayout.NORTH);
        tab.add(hangNut, BorderLayout.CENTER);
        return tab;
    }

    private JPanel taoTabDns() {
        JButton btnXuoi = new JButton("Phân giải tên miền");
        JButton btnNguoc = new JButton("Phân giải ngược (nhập IP)");
        btnXuoi.addActionListener(e -> {
            String ten = txtTen.getText().trim();
            chay(() -> DnsTool.phanGiai(ten));
        });
        btnNguoc.addActionListener(e -> {
            String ip = txtTen.getText().trim();
            chay(() -> DnsTool.phanGiaiNguoc(ip));
        });
        return taoTab(new String[]{"Tên miền / địa chỉ IP:"}, new JTextField[]{txtTen}, btnXuoi, btnNguoc);
    }

    private JPanel taoTabQuet() {
        JButton btn = new JButton("Quét cổng (tuần tự và song song)");
        btn.addActionListener(e -> {
            try {
                String host = txtQuetHost.getText().trim();
                int tu = so(txtQuetTu);
                int den = so(txtQuetDen);
                int timeout = so(txtQuetTimeout);
                int tuyen = so(txtQuetTuyen);
                if (tu < 1 || den > 65535 || tu > den) {
                    baoLoiNhap("Dải cổng phải nằm trong 1–65535 và cổng bắt đầu ≤ cổng kết thúc.");
                    return;
                }
                if (timeout < 1 || tuyen < 1) {
                    baoLoiNhap("Timeout và số tuyến phải lớn hơn 0.");
                    return;
                }
                chay(() -> quetCong(host, tu, den, timeout, tuyen));
            } catch (NumberFormatException ex) {
                baoLoiNhap("Vui lòng nhập số hợp lệ.");
            }
        });
        return taoTab(
                new String[]{"Máy cần quét (IP hoặc tên):", "Cổng bắt đầu:", "Cổng kết thúc:",
                    "Timeout mỗi cổng (ms):", "Số tuyến quét song song:"},
                new JTextField[]{txtQuetHost, txtQuetTu, txtQuetDen, txtQuetTimeout, txtQuetTuyen}, btn);
    }

    private JPanel taoTabUdp() {
        JButton btnPing = new JButton("UDP ping");
        JButton btnPublic = new JButton("Lấy địa chỉ public (STUN)");
        btnPing.addActionListener(e -> {
            try {
                String host = txtUdpHost.getText().trim();
                int n = so(txtUdpSoGoi);
                String tep = txtUdpTep.getText().trim();
                if (n < 1 || tep.isEmpty()) {
                    baoLoiNhap("Số gói phải lớn hơn 0 và tên tệp CSV không được để trống.");
                    return;
                }
                chay(() -> UdpPing.ping(host, n, 1000, tep));
            } catch (NumberFormatException ex) {
                baoLoiNhap("Vui lòng nhập số hợp lệ.");
            }
        });
        btnPublic.addActionListener(e -> {
            String host = txtUdpHost.getText().trim();
            chay(() -> {
                String kq = UdpPing.layDiaChiPublic(host, 1000);
                System.out.println(kq == null
                        ? "Khong nhan duoc phan hoi tu server"
                        : "Server nhin thay dia chi cua ban la: " + kq);
            });
        });
        return taoTab(new String[]{"Server UDP (IP hoặc tên):", "Số gói ping:", "Tên tệp CSV:"},
                new JTextField[]{txtUdpHost, txtUdpSoGoi, txtUdpTep}, btnPing, btnPublic);
    }

    private JPanel taoTabTcp() {
        JButton btn = new JButton("Đo bắt tay TCP và RTT");
        btn.addActionListener(e -> {
            try {
                String host = txtTcpHost.getText().trim();
                int lan = so(txtTcpSoLan);
                String tep = txtTcpTep.getText().trim();
                if (lan < 1 || tep.isEmpty()) {
                    baoLoiNhap("Số lần đo phải lớn hơn 0 và tên tệp CSV không được để trống.");
                    return;
                }
                chay(() -> TcpHandshakeClient.do_(host, lan, tep));
            } catch (NumberFormatException ex) {
                baoLoiNhap("Vui lòng nhập số hợp lệ.");
            }
        });
        return taoTab(new String[]{"Server TCP (IP hoặc tên):", "Số lần đo:", "Tên tệp CSV:"},
                new JTextField[]{txtTcpHost, txtTcpSoLan, txtTcpTep}, btn);
    }

    // ---------- Chuc nang quet cong: quet tuan tu roi song song, in cong mo ----------

    private static void quetCong(String host, int tu, int den, int timeout, int soTuyen) throws Exception {
        InetAddress diaChi = InetAddress.getByName(host);
        System.out.println("=== Quet cong TCP " + diaChi.getHostAddress() + ", cong " + tu + " den " + den
                + " (timeout " + timeout + " ms) ===");

        long t0 = System.nanoTime();
        PortScanner.quetTuanTu(diaChi, tu, den, timeout);
        double msTuanTu = (System.nanoTime() - t0) / 1_000_000.0;

        t0 = System.nanoTime();
        List<PortScanner.KetQua> kq = PortScanner.quetSongSong(diaChi, tu, den, timeout, soTuyen);
        double msSongSong = (System.nanoTime() - t0) / 1_000_000.0;

        int mo = 0, dong = 0, loc = 0;
        for (PortScanner.KetQua k : kq) {
            if (k.trangThai.equals("MO")) {
                mo++;
                System.out.printf("  Cong %d: MO (bat tay %.2f ms)%n", k.cong, k.msBatTay);
            } else if (k.trangThai.equals("DONG")) {
                dong++;
            } else {
                loc++;
            }
        }
        System.out.println("Tong: " + mo + " mo, " + dong + " dong, " + loc + " bi loc");
        System.out.printf("Tuan tu: %.1f ms | Song song (%d tuyen): %.1f ms | Nhanh gap %.1f lan%n",
                msTuanTu, soTuyen, msSongSong, msTuanTu / msSongSong);
    }

    public static void main(String[] args) {
        System.out.println("Sinh vien: Vo Ngoc Duc Manh - MSSV: 2380601321 - Lop: 23DTHE5");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // khong doi duoc giao dien he thong thi dung giao dien mac dinh
        }
        SwingUtilities.invokeLater(() -> new MyNetToolsFrame().setVisible(true));
    }
}