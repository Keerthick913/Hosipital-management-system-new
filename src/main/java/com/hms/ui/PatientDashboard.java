package com.hms.ui;

import com.hms.dao.HospitalDAO;
import com.hms.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PatientDashboard extends JFrame {

    private User user;
    private Patient patient;
    private HospitalDAO dao = new HospitalDAO();

    public PatientDashboard(User user) {
        this.user = user;
        this.patient = dao.getPatientByUserId(user.getId());

        setTitle("Patient Dashboard - " + user.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        // Tabbed content
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Book Appointment", createBookingPanel());
        tabs.addTab("My Appointments", createAppointmentsPanel());
        tabs.addTab("My Prescriptions", createPrescriptionsPanel());
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 153, 76));
        header.setPreferredSize(new Dimension(900, 55));

        JLabel title = new JLabel("  Patient Portal - Welcome, " + user.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(new Color(0, 153, 76));
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(); });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(logoutBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Book an Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(new Color(0, 102, 153));
        title.setBounds(30, 20, 300, 25);
        panel.add(title);

        // Doctor selection
        addLabel(panel, "Select Doctor:", 30, 60);
        JComboBox<Doctor> doctorBox = new JComboBox<>();
        List<Doctor> doctors = dao.getAllDoctors();
        for (Doctor d : doctors) doctorBox.addItem(d);
        doctorBox.setBounds(30, 83, 400, 35);
        doctorBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(doctorBox);

        // Fee display
        JLabel feeLabel = new JLabel("Consultation Fee: ₹---");
        feeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        feeLabel.setForeground(new Color(0, 153, 76));
        feeLabel.setBounds(450, 90, 300, 25);
        panel.add(feeLabel);

        doctorBox.addActionListener(e -> {
            Doctor selected = (Doctor) doctorBox.getSelectedItem();
            if (selected != null) {
                feeLabel.setText("Consultation Fee: Rs." + String.format("%.0f", selected.getConsultationFee()));
            }
        });
        if (!doctors.isEmpty()) {
            feeLabel.setText("Consultation Fee: Rs." + String.format("%.0f", doctors.get(0).getConsultationFee()));
        }

        // Date & Time
        addLabel(panel, "Appointment Date (YYYY-MM-DD):", 30, 130);
        JTextField dateField = addTextField(panel, 30, 153, 200, 35);

        addLabel(panel, "Time (e.g. 10:00 AM):", 260, 130);
        JTextField timeField = addTextField(panel, 260, 153, 150, 35);

        addLabel(panel, "Symptoms / Reason:", 30, 200);
        JTextArea symptomsArea = new JTextArea();
        symptomsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        symptomsArea.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        JScrollPane scrollPane = new JScrollPane(symptomsArea);
        scrollPane.setBounds(30, 223, 500, 80);
        panel.add(scrollPane);

        JLabel errLabel = new JLabel("");
        errLabel.setForeground(Color.RED);
        errLabel.setBounds(30, 315, 500, 20);
        panel.add(errLabel);

        JButton bookBtn = new JButton("Confirm & Book Appointment");
        bookBtn.setBounds(30, 345, 280, 42);
        bookBtn.setBackground(new Color(0, 102, 153));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookBtn.setFocusPainted(false);
        bookBtn.setBorderPainted(false);
        panel.add(bookBtn);

        bookBtn.addActionListener(e -> {
            Doctor selected = (Doctor) doctorBox.getSelectedItem();
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            String symptoms = symptomsArea.getText().trim();

            if (selected == null || date.isEmpty() || time.isEmpty()) {
                errLabel.setText("Please fill doctor, date, and time.");
                return;
            }
            if (patient == null) {
                errLabel.setText("Patient profile not found. Contact admin.");
                return;
            }

            boolean ok = dao.bookAppointment(patient.getId(), selected.getId(), date, time, symptoms);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                    "Appointment booked successfully!\nDoctor: " + selected.getName() +
                    "\nDate: " + date + " at " + time +
                    "\nConsultation Fee: Rs." + String.format("%.0f", selected.getConsultationFee()) +
                    "\nStatus: PENDING (Awaiting doctor confirmation)",
                    "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
                dateField.setText("");
                timeField.setText("");
                symptomsArea.setText("");
                errLabel.setText("");
            } else {
                errLabel.setText("Booking failed. Please try again.");
            }
        });

        return panel;
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("  My Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(new Color(0, 102, 153));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Doctor", "Specialization", "Date", "Time", "Symptoms", "Status", "Consult Fee"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (patient != null) {
            for (Appointment a : dao.getAppointmentsByPatient(patient.getId())) {
                model.addRow(new Object[]{
                    a.getId(), a.getDoctorName(), a.getSpecialization(),
                    a.getAppointmentDate(), a.getAppointmentTime(),
                    a.getSymptoms() != null ? a.getSymptoms() : "-",
                    a.getStatus(), "Rs." + String.format("%.0f", a.getConsultationFee())
                });
            }
        }

        JTable table = new JTable(model);
        styleTable(table);
        // Color-code status
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            if (patient != null) {
                for (Appointment a : dao.getAppointmentsByPatient(patient.getId())) {
                    model.addRow(new Object[]{
                        a.getId(), a.getDoctorName(), a.getSpecialization(),
                        a.getAppointmentDate(), a.getAppointmentTime(),
                        a.getSymptoms() != null ? a.getSymptoms() : "-",
                        a.getStatus(), "Rs." + String.format("%.0f", a.getConsultationFee())
                    });
                }
            }
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(refreshBtn);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createPrescriptionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("  My Prescriptions & Bills");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(new Color(0, 102, 153));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(new Color(248, 250, 252));

        if (patient != null) {
            StringBuilder sb = new StringBuilder();
            List<Appointment> appointments = dao.getAppointmentsByPatient(patient.getId());
            for (Appointment a : appointments) {
                if ("COMPLETED".equals(a.getStatus())) {
                    Prescription p = dao.getPrescriptionByAppointment(a.getId());
                    if (p != null) {
                        sb.append("==================================================\n");
                        sb.append("  PRESCRIPTION / BILL\n");
                        sb.append("==================================================\n");
                        sb.append("  Patient   : ").append(p.getPatientName()).append("\n");
                        sb.append("  Doctor    : ").append(p.getDoctorName()).append("\n");
                        sb.append("  Date      : ").append(p.getAppointmentDate()).append("\n");
                        sb.append("  Diagnosis : ").append(p.getDiagnosis()).append("\n\n");
                        sb.append("  MEDICINES:\n");
                        if (p.getMedicines().isEmpty()) {
                            sb.append("    No medicines prescribed.\n");
                        } else {
                            for (Medicine m : p.getMedicines()) {
                                sb.append("    - ").append(m.getMedicineName())
                                  .append(" | ").append(m.getDosage())
                                  .append(" | ").append(m.getDuration())
                                  .append(" | Rs.").append(String.format("%.2f", m.getPrice())).append("\n");
                            }
                        }
                        sb.append("\n  BILL SUMMARY:\n");
                        sb.append("  Consultation Fee : Rs.").append(String.format("%.2f", p.getConsultationFee())).append("\n");
                        sb.append("  Medicine Total   : Rs.").append(String.format("%.2f", p.getTotalMedicineCost())).append("\n");
                        sb.append("  ----------------------------------------------\n");
                        sb.append("  TOTAL AMOUNT     : Rs.").append(String.format("%.2f", p.getTotalBill())).append("\n");
                        sb.append("==================================================\n\n");
                    }
                }
            }
            if (sb.length() == 0) {
                sb.append("\n  No prescriptions available yet.\n  (Prescriptions appear after appointment is COMPLETED)\n");
            }
            area.setText(sb.toString());
        }

        JScrollPane scroll = new JScrollPane(area);
        panel.add(scroll, BorderLayout.CENTER);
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
