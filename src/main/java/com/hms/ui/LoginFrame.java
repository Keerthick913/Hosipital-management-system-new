package com.hms.ui;

import com.hms.dao.HospitalDAO;
import com.hms.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private HospitalDAO dao = new HospitalDAO();

    public LoginFrame() {
        setTitle("Hospital Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 248, 255));

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.setBackground(new Color(0, 102, 153));
        header.setPreferredSize(new Dimension(480, 60));
        JLabel title = new JLabel("Hospital Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);
        mainPanel.add(header, BorderLayout.NORTH);

        // Tabs for roles
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Patient Login", createLoginPanel("PATIENT", "patient1", "pat123"));
        tabs.addTab("Doctor Login", createLoginPanel("DOCTOR", "drsmith", "doc123"));
        tabs.addTab("Admin Login", createLoginPanel("ADMIN", "admin", "admin123"));
        mainPanel.add(tabs, BorderLayout.CENTER);

        // Register link
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(new Color(240, 248, 255));
        bottomPanel.add(new JLabel("New Patient?"));
        JButton registerBtn = new JButton("Register Here");
        registerBtn.setForeground(new Color(0, 102, 153));
        registerBtn.setBorderPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> new RegisterFrame(this));
        bottomPanel.add(registerBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createLoginPanel(String role, String sampleUser, String samplePass) {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        addLabel(panel, "Username:", 70, 45);
        JTextField userField = addTextField(panel, 70, 70);

        addLabel(panel, "Password:", 70, 120);
        JPasswordField passField = new JPasswordField();
        passField.setBounds(70, 145, 320, 38);
        styleField(passField);
        panel.add(passField);

        JLabel infoLabel = new JLabel("Sample: " + sampleUser + " / " + samplePass);
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setBounds(70, 190, 320, 20);
        panel.add(infoLabel);

        JLabel errLabel = new JLabel("");
        errLabel.setForeground(Color.RED);
        errLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errLabel.setBounds(70, 215, 320, 20);
        panel.add(errLabel);

        JButton loginBtn = new JButton("Login as " + role);
        loginBtn.setBounds(70, 245, 320, 42);
        loginBtn.setBackground(new Color(0, 102, 153));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(loginBtn);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                errLabel.setText("Please enter username and password.");
                return;
            }
            User user = dao.authenticate(username, password, role);
            if (user != null) {
                dispose();
                switch (user.getRole()) {
                    case "PATIENT" -> new PatientDashboard(user);
                    case "DOCTOR" -> new DoctorDashboard(user);
                    case "ADMIN" -> new AdminDashboard(user);
                }
            } else {
                errLabel.setText("Invalid credentials. Try again.");
                passField.setText("");
            }
        });

        return panel;
    }

    private void addLabel(JPanel panel, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setBounds(x, y, 150, 25);
        panel.add(label);
    }

    private JTextField addTextField(JPanel panel, int x, int y) {
        JTextField field = new JTextField();
        field.setBounds(x, y, 320, 38);
        styleField(field);
        panel.add(field);
        return field;
    }

    private void styleField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 153), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }
}
