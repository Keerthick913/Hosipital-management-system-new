package com.hms.ui;

import com.hms.dao.HospitalDAO;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JDialog {

    private HospitalDAO dao = new HospitalDAO();

    public RegisterFrame(JFrame parent) {
        super(parent, "Patient Registration", true);
        setSize(460, 520);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        // Header
        JLabel header = new JLabel("New Patient Registration", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 153));
        header.setBounds(0, 15, 460, 30);
        panel.add(header);

        String[] labels = {"Full Name:", "Username:", "Password:", "Email:", "Phone:", "Date of Birth (YYYY-MM-DD):", "Blood Group:"};
        JTextField[] fields = new JTextField[labels.length];
        String[] placeholders = {"John Doe", "johndoe", "••••••", "john@email.com", "9876543210", "1990-01-15", "O+"};

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setBounds(30, 55 + i * 52, 200, 20);
            panel.add(lbl);

            if (i == 2) {
                fields[i] = new JPasswordField();
            } else {
                fields[i] = new JTextField(placeholders[i]);
                fields[i].setForeground(Color.GRAY);
                final int idx = i;
                final String ph = placeholders[i];
                fields[i].addFocusListener(new java.awt.event.FocusAdapter() {
                    public void focusGained(java.awt.event.FocusEvent e) {
                        if (fields[idx].getText().equals(ph)) {
                            fields[idx].setText("");
                            fields[idx].setForeground(Color.BLACK);
                        }
                    }
                    public void focusLost(java.awt.event.FocusEvent e) {
                        if (fields[idx].getText().isEmpty()) {
                            fields[idx].setText(ph);
                            fields[idx].setForeground(Color.GRAY);
                        }
                    }
                });
            }
            fields[i].setBounds(30, 77 + i * 52, 390, 33);
            fields[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));
            fields[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            panel.add(fields[i]);
        }

        JLabel errLabel = new JLabel("");
        errLabel.setForeground(Color.RED);
        errLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        errLabel.setBounds(30, 430, 390, 20);
        panel.add(errLabel);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(30, 455, 185, 38);
        registerBtn.setBackground(new Color(0, 153, 76));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        panel.add(registerBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(235, 455, 185, 38);
        cancelBtn.setBackground(new Color(180, 0, 0));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.addActionListener(e -> dispose());
        panel.add(cancelBtn);

        registerBtn.addActionListener(e -> {
            String name = fields[0].getText().trim();
            String username = fields[1].getText().trim();
            String password = new String(((JPasswordField) fields[2]).getPassword());
            String email = fields[3].getText().trim();
            String phone = fields[4].getText().trim();
            String dob = fields[5].getText().trim();
            String blood = fields[6].getText().trim();

            String[] placeholderVals = {"John Doe", "johndoe", "", "john@email.com", "9876543210", "1990-01-15", "O+"};
            if (name.isEmpty() || name.equals(placeholderVals[0]) ||
                username.isEmpty() || username.equals(placeholderVals[1]) ||
                password.isEmpty()) {
                errLabel.setText("Name, username, and password are required.");
                return;
            }

            boolean success = dao.registerPatient(name, username, password, email, phone, dob, blood);
            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Registration successful! You can now login.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                errLabel.setText("Username already taken. Choose another.");
            }
        });

        add(panel);
        setVisible(true);
    }
}
