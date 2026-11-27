package kaboygarage.gui;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.util.ReportGenerator;
import kaboygarage.util.StudioConnector;
import javax.swing.*;
import java.awt.*;

public class ReportsPanel extends JPanel implements Refreshable {

    private ReportGenerator reportGenerator;

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        
        JPanel container = new JPanel();
        container.setLayout(new GridBagLayout());
        container.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JLabel title = new JLabel("Laporan Kaboy Garage");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Theme.TEXT);
        gbc.gridy = 0;
        container.add(title, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 10, 10, 10);

        JButton btnSemua = Theme.primaryButton("Lihat Semua Laporan");
        btnSemua.setPreferredSize(new Dimension(260, 38));
        btnSemua.addActionListener(e -> generateGabunganReport());
        container.add(btnSemua, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(30, 10, 6, 10);
        JLabel studioLabel = new JLabel("Edit desain di Jaspersoft Studio:");
        studioLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        studioLabel.setForeground(Theme.TEXT);
        container.add(studioLabel, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(4, 10, 6, 10);
        JComboBox<String> cmbStudioReport = new JComboBox<>(new String[]{
            "PelangganReport.jrxml",
            "PesananReport.jrxml",
            "SparepartReport.jrxml"
        });
        cmbStudioReport.setPreferredSize(new Dimension(260, 30));
        container.add(cmbStudioReport, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 10, 10, 10);
        JButton btnBukaStudio = Theme.secondaryButton("Buka di Jaspersoft Studio");
        btnBukaStudio.addActionListener(e ->
                bukaDiStudio((String) cmbStudioReport.getSelectedItem()));
        container.add(btnBukaStudio, gbc);

        add(container, BorderLayout.CENTER);
    }

    private ReportGenerator getReportGenerator() {
        if (reportGenerator == null) {
            try {
                reportGenerator = ApplicationContextHolder.getBean(ReportGenerator.class);
            } catch (Exception ex) {
                Theme.showError(this, "ReportGenerator tidak tersedia: " + ex.getMessage());
                return null;
            }
        }
        return reportGenerator;
    }

    private void generateGabunganReport() {
        ReportGenerator generator = getReportGenerator();
        if (generator != null) {
            try {
                generator.generateGabunganReport();
            } catch (Exception ex) {
                Theme.showError(this, "Gagal membuat laporan: " + ex.getMessage());
            }
        }
    }

    private void bukaDiStudio(String namaFile) {
        try {
            StudioConnector.bukaDiStudio(namaFile);
        } catch (Exception ex) {
            Theme.showError(this, "Gagal membuka Jaspersoft Studio: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        // No data to refresh for reports panel
    }
}
