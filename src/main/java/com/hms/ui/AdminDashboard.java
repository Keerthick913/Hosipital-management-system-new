package com.hms.ui;

import com.hms.dao.HospitalDAO;
import com.hms.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {

    private User user;
    private HospitalDAO dao = new HospitalDAO();

    public AdminDashboard(User user) {
        this.user = user;
        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Overview", createOverviewPanel());
        tabs.addTab("Manage Doctors", createDoctorsPanel());
        tabs.addTab("Manage Patients", createPatientsPanel());
        tabs.addTab("All Appointments", createAppointmentsPanel());
        tabs.addTab("All Prescriptions", createPrescriptionsPanel());
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(60, 60, 80));
        header.setPreferredSize(new Dimension(1050, 55));

        JLabel title = new JLabel("  Admin Control Panel - " + user.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(new Color(60, 60, 80));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(); });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(logoutBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("System Overview", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(60, 60, 80));
        title.setBounds(0, 30, 1050, 35);
        panel.add(title);

        // Stats cards
        int docs = dao.countDoctors();
        int pats = dao.countPatients();
        int apts = dao.countAppointments();

        addStatCard(panel, "Active Doctors", String.valueOf(docs), new Color(0, 102, 153), 120, 100);
        addStatCard(panel, "Active Patients", String.valueOf(pats), new Color(0, 153, 76), 400, 100);
        addStatCard(panel, "Total Appointments", String.valueOf(apts), new Color(153, 76, 0), 680, 100);

        JLabel creds = new JLabel("Default Login Credentials:");
        creds.setFont(new Font("Segoe UI", Font.BOLD, 14));
        creds.setBounds(120, 280, 300, 25);
        panel.add(creds);

        String[][] credData = {
            {"Admin", "admin", "admin123"},
            {"Doctor (Smith)", "drsmith", "doc123"},
            {"Doctor (Patel)", "drpatel", "doc456"},
            {"Patient", "patient1", "pat123"}
        };

        String[] credCols = {"Role", "Username", "Password"};
        DefaultTableModel credModel = new DefaultTableModel(credCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (String[] row : credData) credModel.addRow(row);

        JTable credTable = new JTable(credModel);
        credTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        credTable.setRowHeight(28);
        credTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        credTable.getTableHeader().setBackground(new Color(60, 60, 80));
        credTable.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(credTable);
        scroll.setBounds(120, 310, 500, 160);
        panel.add(scroll);

        return panel;
    }

    private void addStatCard(JPanel panel, String label, String value, Color color, int x, int y) {
        JPanel card = new JPanel(null);
        card.setBackground(color);
        card.setBounds(x, y, 230, 120);
        card.setBorder(BorderFactory.createEmptyBorder());

        JLabel valLabel = new JLabel(value, SwingConstants.CENTER);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        valLabel.setForeground(Color.WHITE);
        valLabel.setBounds(0, 15, 230, 55);
        card.add(valLabel);

        JLabel lblLabel = new JLabel(label, SwingConstants.CENTER);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblLabel.setForeground(new Color(255, 255, 255, 200));
        lblLabel.setBounds(0, 72, 230, 30);
        card.add(lblLabel);

        panel.add(card);
    }

    private JPanel createDoctorsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel info = new JLabel("  Manage Doctors");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(new Color(60, 60, 80));
        info.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Username", "Specialization", "Fee (Rs.)", "Email", "Phone", "Active"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);
        loadDoctors(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Add doctor form
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.setBackground(new Color(245, 245, 250));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Doctor"));

        JTextField nameF = new JTextField(10); JTextField userF = new JTextField(8);
        JTextField passF = new JTextField(8); JTextField emailF = new JTextField(10);
        JTextField phoneF = new JTextField(8); JTextField specF = new JTextField(10);
        JTextField feeF = new JTextField(6);

        formPanel.add(new JLabel("Name:")); formPanel.add(nameF);
        formPanel.add(new JLabel("Username:")); formPanel.add(userF);
        formPanel.add(new JLabel("Password:")); formPanel.add(passF);
        formPanel.add(new JLabel("Email:")); formPanel.add(emailF);
        formPanel.add(new JLabel("Phone:")); formPanel.add(phoneF);
        formPanel.add(new JLabel("Specialization:")); formPanel.add(specF);
        formPanel.add(new JLabel("Fee:")); formPanel.add(feeF);

        JButton addBtn = new JButton("Add Doctor");
        addBtn.setBackground(new Color(0, 102, 153));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        formPanel.add(addBtn);

        JButton toggleBtn = new JButton("Toggle Active");
        toggleBtn.setFocusPainted(false);
        formPanel.add(toggleBtn);

        JButton refreshBtn = new JButton("Refresh");
        formPanel.add(refreshBtn);

        addBtn.addActionListener(e -> {
            double fee = 0;
            try { fee = Double.parseDouble(feeF.getText()); } catch (Exception ignored) {}
            boolean ok = dao.addDoctor(nameF.getText(), userF.getText(), passF.getText(),
                emailF.getText(), phoneF.getText(), specF.getText(), fee);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Doctor added successfully!");
                loadDoctors(model);
                nameF.setText(""); userF.setText(""); passF.setText(""); emailF.setText("");
                phoneF.setText(""); specF.setText(""); feeF.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed. Username may already exist.");
            }
        });

        toggleBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
            int docId = (int) model.getValueAt(row, 0);
            boolean isActive = "Yes".equals(model.getValueAt(row, 7));
            dao.toggleDoctorStatus(docId, !isActive);
            loadDoctors(model);
        });

        refreshBtn.addActionListener(e -> loadDoctors(model));

        panel.add(formPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadDoctors(DefaultTableModel model) {
        model.setRowCount(0);
        for (Doctor d : dao.getAllDoctorsAdmin()) {
            model.addRow(new Object[]{
                d.getId(), d.getName(), d.getUsername(), d.getSpecialization(),
                String.format("%.0f", d.getConsultationFee()), d.getEmail(), d.getPhone(),
                d.isActive() ? "Yes" : "No"
            });
        }
    }

    private JPanel createPatientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel info = new JLabel("  Manage Patients");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(new Color(60, 60, 80));
        info.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Username", "DOB", "Blood Group", "Email", "Phone", "Active"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);
        loadPatients(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton toggleBtn = new JButton("Toggle Active");
        JButton refreshBtn = new JButton("Refresh");

        toggleBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
            int patId = (int) model.getValueAt(row, 0);
            boolean isActive = "Yes".equals(model.getValueAt(row, 7));
            dao.togglePatientStatus(patId, !isActive);
            loadPatients(model);
        });
        refreshBtn.addActionListener(e -> loadPatients(model));

        bottom.add(toggleBtn); bottom.add(refreshBtn);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadPatients(DefaultTableModel model) {
        model.setRowCount(0);
        for (Patient p : dao.getAllPatientsAdmin()) {
            model.addRow(new Object[]{
                p.getId(), p.getName(), p.getUsername(),
                p.getDateOfBirth(), p.getBloodGroup(),
                p.getEmail(), p.getPhone(), p.isActive() ? "Yes" : "No"
            });
        }
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel info = new JLabel("  All Appointments (Database View)");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(new Color(60, 60, 80));
        info.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Patient", "Doctor", "Specialization", "Date", "Time", "Status", "Fee", "Symptoms"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Appointment a : dao.getAllAppointments()) {
            model.addRow(new Object[]{
                a.getId(), a.getPatientName(), a.getDoctorName(), a.getSpecialization(),
                a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus(),
                "Rs." + String.format("%.0f", a.getConsultationFee()),
                a.getSymptoms() != null ? a.getSymptoms() : "-"
            });
        }

        JTable table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            for (Appointment a : dao.getAllAppointments()) {
                model.addRow(new Object[]{
                    a.getId(), a.getPatientName(), a.getDoctorName(), a.getSpecialization(),
                    a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus(),
                    "Rs." + String.format("%.0f", a.getConsultationFee()),
                    a.getSymptoms() != null ? a.getSymptoms() : "-"
                });
            }
        });
        bottom.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createPrescriptionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel info = new JLabel("  All Prescriptions & Bills (Database View)");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(new Color(60, 60, 80));
        info.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Pres.ID", "Appt.ID", "Patient", "Doctor", "Date", "Diagnosis", "Consult Fee", "Med Total", "Grand Total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Prescription p : dao.getAllPrescriptions()) {
            model.addRow(new Object[]{
                p.getId(), p.getAppointmentId(), p.getPatientName(), p.getDoctorName(),
                p.getAppointmentDate(), p.getDiagnosis(),
                "Rs." + String.format("%.2f", p.getConsultationFee()),
                "Rs." + String.format("%.2f", p.getTotalMedicineCost()),
                "Rs." + String.format("%.2f", p.getTotalBill())
            });
        }

        JTable table = new JTable(model);
        styleTable(table);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            for (Prescription p : dao.getAllPrescriptions()) {
                model.addRow(new Object[]{
                    p.getId(), p.getAppointmentId(), p.getPatientName(), p.getDoctorName(),
                    p.getAppointmentDate(), p.getDiagnosis(),
                    "Rs." + String.format("%.2f", p.getConsultationFee()),
                    "Rs." + String.format("%.2f", p.getTotalMedicineCost()),
                    "Rs." + String.format("%.2f", p.getTotalBill())
                });
            }
        });
        bottom.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(60, 60, 80));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(210, 230, 255));
    }
}
