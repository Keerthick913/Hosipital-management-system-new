package com.hms.util;

import java.io.*;
import java.util.*;

/**
 * Simple file-based data store. No external JDBC driver needed.
 * Stores data as CSV-like files in the working directory.
 */
public class DataStore {
    private static final String DATA_DIR = "hms_data";

    static {
        new File(DATA_DIR).mkdirs();
    }

    public static String getPath(String table) {
        return DATA_DIR + File.separator + table + ".csv";
    }

    /** Read all rows from a table file */
    public static List<String[]> readAll(String table) {
        List<String[]> rows = new ArrayList<>();
        File f = new File(getPath(table));
        if (!f.exists()) return rows;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) rows.add(parseCsvLine(line));
            }
        } catch (IOException e) { e.printStackTrace(); }
        return rows;
    }

    /** Append a row to a table file */
    public static synchronized void append(String table, String[] row) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(getPath(table), true))) {
            pw.println(toCsvLine(row));
        } catch (IOException e) { e.printStackTrace(); }
    }

    /** Overwrite entire table */
    public static synchronized void writeAll(String table, List<String[]> rows) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(getPath(table), false))) {
            for (String[] row : rows) pw.println(toCsvLine(row));
        } catch (IOException e) { e.printStackTrace(); }
    }

    /** Get next auto-increment ID for a table */
    public static int nextId(String table) {
        List<String[]> rows = readAll(table);
        int max = 0;
        for (String[] r : rows) {
            try { int id = Integer.parseInt(r[0]); if (id > max) max = id; } catch (Exception ignored) {}
        }
        return max + 1;
    }

    private static String toCsvLine(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append("|");
            sb.append(fields[i] != null ? fields[i].replace("|", ";") : "");
        }
        return sb.toString();
    }

    public static String[] parseCsvLine(String line) {
        return line.split("\\|", -1);
    }

    public static void initSampleData() {
        // Init users if empty
        if (readAll("users").isEmpty()) {
            // id|username|password|role|name|email|phone
            append("users", new String[]{"1","admin","admin123","ADMIN","System Administrator","admin@hms.com","0000000000"});
            append("users", new String[]{"2","drsmith","doc123","DOCTOR","Dr. John Smith","drsmith@hms.com","9876543210"});
            append("users", new String[]{"3","drpatel","doc456","DOCTOR","Dr. Priya Patel","drpatel@hms.com","9876543211"});
            append("users", new String[]{"4","patient1","pat123","PATIENT","Ravi Kumar","ravi@email.com","9123456789"});
        }
        // Init doctors if empty
        if (readAll("doctors").isEmpty()) {
            // id|user_id|specialization|consultation_fee|available_slots|is_active
            append("doctors", new String[]{"1","2","Cardiology","800","MON,WED,FRI 09:00-17:00","1"});
            append("doctors", new String[]{"2","3","Neurology","1000","TUE,THU 10:00-16:00","1"});
        }
        // Init patients if empty
        if (readAll("patients").isEmpty()) {
            // id|user_id|date_of_birth|blood_group|chronic_conditions|is_active
            append("patients", new String[]{"1","4","1990-05-15","O+","None","1"});
        }
        System.out.println("Data store initialized.");
    }
}
