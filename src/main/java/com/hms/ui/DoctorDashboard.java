package com.hms.ui;

import com.hms.dao.HospitalDAO;
import com.hms.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorDashboard extends JFrame {

    private User user;
    private Doctor doctor;
    private HospitalDAO dao = new HospitalDAO();

    public DoctorDashboard(User user) {
        this.user = user;
        this.doctor = dao.getDoctorByUserId(user.getId());

        setTitle("Doctor Dashboard - " + user.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Pending Appointments", createPendingPanel());
        tabs.addTab("All Appointments", createAllAppointmentsPanel());
        tabs.addTab("Write Prescription", createPrescriptionPanel());
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 102, 153));
        header.setPreferredSize(new Dimension(950, 55));

        String spec = doctor != null ? " | " + doctor.getSpecialization() + " | Fee: Rs." + String.format("%.0f", doctor.getConsultationFee()) : "";
        JLabel title = new JLabel("  Doctor Portal - Dr. " + user.getName() + spec);
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(new Color(0, 102, 153));
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(); });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(logoutBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createPendingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel info = new JLabel("  Pending Appointments (Accept or Reject)");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(new Color(0, 102, 153));
        info.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Patient", "Date", "Time", "Symptoms", "Consult Fee", "Action"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);
        loadPending(model);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setBackground(Color.WHITE);

        JButton acceptBtn = new JButton("Accept Selected");
        acceptBtn.setBackground(new Color(0, 153, 76));
        acceptBtn.setForeground(Color.WHITE);
        acceptBtn.setFocusPainted(false);
        acceptBtn.setBorderPainted(false);

        JButton rejectBtn = new JButton("Reject Selected");
        rejectBtn.setBackground(new Color(180, 0, 0));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setFocusPainted(false);
        rejectBtn.setBorderPainted(false);

        JButton refreshBtn = new JButton("Refresh");

        acceptBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Please select an appointment."); return; }
            int id = (int) model.getValueAt(row, 0);
            dao.updateAppointmentStatus(id, "ACCEPTED");
            JOptionPane.showMessageDialog(this, "Appointment ACCEPTED.");
            loadPending(model);
        });

        rejectBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Please select an appointment."); return; }
            int id = (int) model.getValueAt(row, 0);
            dao.updateAppointmentStatus(id, "REJECTED");
            JOptionPane.showMessageDialog(this, "Appointment REJECTED.");
            loadPending(model);
        });

        refreshBtn.addActionListener(e -> loadPending(model));

        bottom.add(acceptBtn);
        bottom.add(rejectBtn);
        bottom.add(refreshBtn);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadPending(DefaultTableModel model) {
        model.setRowCount(0);
        if (doctor == null) return;
        for (Appointment a : dao.getAppointmentsByDoctor(doctor.getId())) {
            if ("PENDING".equals(a.getStatus())) {
                model.addRow(new Object[]{
                    a.getId(), a.getPatientName(), a.getAppointmentDate(),
                    a.getAppointmentTime(), a.getSymptoms() != null ? a.getSymptoms() : "-",
                    "Rs." + String.format("%.0f", a.getConsultationFee()), "PENDING"
                });
            }
        }
    }

    private JPanel createAllAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel info = new JLabel("  All My Appointments");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(new Color(0, 102, 153));
        info.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Patient", "Date", "Time", "Symptoms", "Status", "Consult Fee"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (doctor != null) {
            for (Appointment a : dao.getAppointmentsByDoctor(doctor.getId())) {
                model.addRow(new Object[]{
                    a.getId(), a.getPatientName(), a.getAppointmentDate(),
                    a.getAppointmentTime(), a.getSymptoms() != null ? a.getSymptoms() : "-",
                    a.getStatus(), "Rs." + String.format("%.0f", a.getConsultationFee())
                });
            }
        }

        JTable table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton markComplete = new JButton("Mark as Completed");
        markComplete.setBackground(new Color(0, 102, 153));
        markComplete.setForeground(Color.WHITE);
        markComplete.setFocusPainted(false);
        markComplete.setBorderPainted(false);
        markComplete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
            int id = (int) model.getValueAt(row, 0);
            dao.updateAppointmentStatus(id, "COMPLETED");
            model.setValueAt("COMPLETED", row, 5);
        });
        bottom.add(markComplete);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createPrescriptionPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Write Prescription (for COMPLETED appointments)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(new Color(0, 102, 153));
        title.setBounds(20, 15, 500, 25);
        panel.add(title);

        addLabel(panel, "Appointment ID:", 20, 55);
        JTextField apptIdField = addTextField(panel, 20, 75, 120, 33);

        JButton loadBtn = new JButton("Load");
        loadBtn.setBounds(155, 75, 80, 33);
        loadBtn.setBackground(new Color(0, 102, 153));
        loadBtn.setForeground(Color.WHITE);
        loadBtn.setFocusPainted(false);
        loadBtn.setBorderPainted(false);
        panel.add(loadBtn);

        JLabel apptInfo = new JLabel("Enter appointment ID and click Load");
        apptInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        apptInfo.setForeground(Color.GRAY);
        apptInfo.setBounds(255, 83, 400, 20);
        panel.add(apptInfo);

        addLabel(panel, "Diagnosis:", 20, 120);
        JTextField diagField = addTextField(panel, 20, 140, 500, 33);

        addLabel(panel, "Doctor's Notes:", 20, 185);
        JTextArea notesArea = new JTextArea();
        notesArea.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        notesArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBounds(20, 205, 500, 60);
        panel.add(notesScroll);

        // Medicines
        JLabel medTitle = new JLabel("Medicines:");
        medTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        medTitle.setBounds(20, 278, 150, 20);
        panel.add(medTitle);

        String[] medCols = {"Medicine Name", "Dosage", "Duration", "Price (Rs.)"};
        DefaultTableModel medModel = new DefaultTableModel(medCols, 0);
        JTable medTable = new JTable(medModel);
        medTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        medTable.setRowHeight(26);
        medTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JScrollPane medScroll = new JScrollPane(medTable);
        medScroll.setBounds(20, 300, 600, 120);
        panel.add(medScroll);

        JButton addMedBtn = new JButton("+ Add Medicine");
        addMedBtn.setBounds(20, 430, 150, 33);
        addMedBtn.setBackground(new Color(0, 153, 76));
        addMedBtn.setForeground(Color.WHITE);
        addMedBtn.setFocusPainted(false);
        addMedBtn.setBorderPainted(false);
        panel.add(addMedBtn);

        JButton removeMedBtn = new JButton("- Remove");
        removeMedBtn.setBounds(180, 430, 100, 33);
        removeMedBtn.setFocusPainted(false);
        panel.add(removeMedBtn);

        JLabel errLabel = new JLabel("");
        errLabel.setForeground(Color.RED);
        errLabel.setBounds(20, 475, 500, 20);
        panel.add(errLabel);

        JButton saveBtn = new JButton("Save Prescription");
        saveBtn.setBounds(20, 500, 200, 40);
        saveBtn.setBackground(new Color(0, 102, 153));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        panel.add(saveBtn);

        // Holders
        int[] appointmentIdHolder = {-1};

        loadBtn.addActionListener(e -> {
            try {
                int apptId = Integer.parseInt(apptIdField.getText().trim());
                Appointment a = dao.getAppointmentById(apptId);
                if (a == null) {
                    apptInfo.setText("Appointment not found.");
                    return;
                }
                if (doctor != null && a.getDoctorId() != doctor.getId()) {
                    apptInfo.setText("This appointment is not yours.");
                    return;
                }
                appointmentIdHolder[0] = apptId;
                apptInfo.setText("Patient: " + a.getPatientName() + " | Date: " + a.getAppointmentDate() + " | Status: " + a.getStatus());
                apptInfo.setForeground(new Color(0, 153, 76));
            } catch (NumberFormatException ex) {
                apptInfo.setText("Invalid ID.");
            }
        });

        addMedBtn.addActionListener(e -> {
            JTextField nameF = new JTextField();
            JTextField doseF = new JTextField();
            JTextField durF = new JTextField();
            JTextField priceF = new JTextField();
            JPanel p2 = new JPanel(new GridLayout(4, 2, 5, 5));
            p2.add(new JLabel("Medicine Name:")); p2.add(nameF);
            p2.add(new JLabel("Dosage:")); p2.add(doseF);
            p2.add(new JLabel("Duration:")); p2.add(durF);
            p2.add(new JLabel("Price (Rs.):")); p2.add(priceF);
            int res = JOptionPane.showConfirmDialog(this, p2, "Add Medicine", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                double price = 0;
                try { price = Double.parseDouble(priceF.getText()); } catch (Exception ignored) {}
                medModel.addRow(new Object[]{nameF.getText(), doseF.getText(), durF.getText(), price});
            }
        });

        removeMedBtn.addActionListener(e -> {
            int row = medTable.getSelectedRow();
            if (row >= 0) medModel.removeRow(row);
        });

        saveBtn.addActionListener(e -> {
            int apptId = appointmentIdHolder[0];
            if (apptId == -1) { errLabel.setText("Load an appointment first."); return; }
            String diag = diagField.getText().trim();
            if (diag.isEmpty()) { errLabel.setText("Diagnosis is required."); return; }

            int presId = dao.addPrescription(apptId, diag, notesArea.getText());
            if (presId > 0) {
                for (int i = 0; i < medModel.getRowCount(); i++) {
                    String name = medModel.getValueAt(i, 0).toString();
                    String dose = medModel.getValueAt(i, 1).toString();
                    String dur = medModel.getValueAt(i, 2).toString();
                    double price = Double.parseDouble(medModel.getValueAt(i, 3).toString());
                    dao.addMedicine(presId, name, dose, dur, price);
                }
                dao.updateAppointmentStatus(apptId, "COMPLETED");
                JOptionPane.showMessageDialog(this, "Prescription saved! Appointment marked COMPLETED.");
                diagField.setText(""); notesArea.setText(""); medModel.setRowCount(0);
                apptIdField.setText(""); appointmentIdHolder[0] = -1;
                errLabel.setText("");
            } else {
                errLabel.setText("Failed to save. Prescription may already exist.");
            }
        });

        return panel;
    }

    private void addLabel(JPanel panel, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setBounds(x, y, 250, 20);
        panel.add(label);
    }

    private JTextField addTextField(JPanel panel, int x, int y, int w, int h) {
        JTextField field = new JTextField();
        field.setBounds(x, y, w, h);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(field);
        return field;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(0, 102, 153));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(210, 230, 255));
    }
}
