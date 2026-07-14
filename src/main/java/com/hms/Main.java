package com.hms;

import com.hms.ui.LoginFrame;
import com.hms.util.DataStore;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize DB
        DataStore.initSampleData();

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // use default
        }

        // Launch UI on Swing thread
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
