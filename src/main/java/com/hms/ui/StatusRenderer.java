package com.hms.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StatusRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(SwingConstants.CENTER);
        String status = value != null ? value.toString() : "";
        if (!isSelected) {
            switch (status) {
                case "PENDING"   -> { setBackground(new Color(255, 243, 205)); setForeground(new Color(133, 100, 4)); }
                case "ACCEPTED"  -> { setBackground(new Color(209, 236, 241)); setForeground(new Color(12, 84, 96)); }
                case "REJECTED"  -> { setBackground(new Color(248, 215, 218)); setForeground(new Color(114, 28, 36)); }
                case "COMPLETED" -> { setBackground(new Color(212, 237, 218)); setForeground(new Color(21, 87, 36)); }
                default          -> { setBackground(Color.WHITE); setForeground(Color.BLACK); }
            }
        }
        setText(status);
        return this;
    }
}
