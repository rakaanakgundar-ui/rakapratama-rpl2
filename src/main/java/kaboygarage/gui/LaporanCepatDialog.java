package kaboygarage.gui;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.util.ReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog akses cepat laporan JasperReports tanpa perlu login admin.
 * Dipanggil langsung dari layar LoginFrame.
 */
public class LaporanCepatDialog extends JDialog {

    public LaporanCepatDialog(Frame owner) {
        super(owner, "Laporan Kaboy Garage (Tanpa Login)", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(430, 400);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        setContentPane(root);

        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(buatForm(), BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel();
        header.setBackground(Theme.ACCENT_DARK);
        header.setBorder(new EmptyBorder(20, 24, 18, 24));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("LAPORAN KABOY GARAGE");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Akses cepat tanpa login admin");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(new Color(255, 224, 196));
        sub.setAlignmentX(LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        return header;
    }

    private JPanel buatForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.CARD);
        wrapper.setBorder(new EmptyBorder(20, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel keterangan = new JLabel(
                "<html>Data diambil langsung dari database <b>kaboy_garage</b>.<br>"
                        + "Klik tombol untuk membuka ketiga laporan dalam satu tampilan.</html>");
        keterangan.setFont(Theme.FONT_SMALL);
        keterangan.setForeground(Theme.MUTED);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        wrapper.add(keterangan, gbc);

        tambahTombol(wrapper, gbc, 1, "Lihat Semua Laporan",
                ReportGenerator::generateGabunganReport);

        JButton tutup = Theme.secondaryButton("Tutup");
        tutup.setPreferredSize(new Dimension(0, 34));
        tutup.addActionListener(e -> dispose());
        gbc.gridy = 2;
        gbc.insets = new Insets(14, 0, 0, 0);
        wrapper.add(tutup, gbc);

        return wrapper;
    }

    private void tambahTombol(JPanel panel, GridBagConstraints gbc, int baris,
                              String label, LaporanTask task) {
        JButton tombol = Theme.primaryButton(label);
        tombol.setPreferredSize(new Dimension(0, 38));
        tombol.addActionListener(e -> jalankan(task));
        gbc.gridy = baris;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(tombol, gbc);
    }

    private void jalankan(LaporanTask task) {
        try {
            ReportGenerator generator = ApplicationContextHolder.getBean(ReportGenerator.class);
            task.jalankan(generator);
        } catch (Exception ex) {
            Theme.showError(this, "Gagal membuat laporan: " + ex.getMessage());
        }
    }

    @FunctionalInterface
    private interface LaporanTask {
        void jalankan(ReportGenerator generator) throws Exception;
    }
}
