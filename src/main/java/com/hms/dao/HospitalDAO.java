package com.hms.dao;

import com.hms.model.*;
import com.hms.util.DataStore;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Data Access Object using file-based storage.
 * Tables: users, doctors, patients, appointments, prescriptions, medicines
 *
 * Column layouts:
 * users:         id|username|password|role|name|email|phone
 * doctors:       id|user_id|specialization|consultation_fee|available_slots|is_active
 * patients:      id|user_id|date_of_birth|blood_group|chronic_conditions|is_active
 * appointments:  id|patient_id|doctor_id|date|time|status|symptoms|notes|created_at
 * prescriptions: id|appointment_id|diagnosis|notes|created_at
 * medicines:     id|prescription_id|medicine_name|dosage|duration|price
 */
public class HospitalDAO {

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // ==================== AUTH ====================

    public User authenticate(String username, String password, String role) {
        for (String[] r : DataStore.readAll("users")) {
            if (r.length >= 7 && r[1].equals(username) && r[2].equals(password) && r[3].equals(role)) {
                User u = new User();
                u.setId(Integer.parseInt(r[0]));
                u.setUsername(r[1]);
                u.setPassword(r[2]);
                u.setRole(r[3]);
                u.setName(r[4]);
                u.setEmail(r[5]);
                u.setPhone(r[6]);
                return u;
            }
        }
        return null;
    }

    private boolean usernameExists(String username) {
        for (String[] r : DataStore.readAll("users")) {
            if (r.length > 1 && r[1].equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    // ==================== DOCTORS ====================

    public List<Doctor> getAllDoctors() {
        return getDoctorsInternal(true);
    }

    public List<Doctor> getAllDoctorsAdmin() {
        return getDoctorsInternal(false);
    }

    private List<Doctor> getDoctorsInternal(boolean activeOnly) {
        List<String[]> doctorRows = DataStore.readAll("doctors");
        List<String[]> userRows = DataStore.readAll("users");
        List<Doctor> list = new ArrayList<>();
        for (String[] d : doctorRows) {
            if (d.length < 6) continue;
            boolean active = "1".equals(d[5]);
            if (activeOnly && !active) continue;
            // find matching user
            for (String[] u : userRows) {
                if (u.length >= 7 && u[0].equals(d[1])) {
                    Doctor doc = new Doctor();
                    doc.setId(Integer.parseInt(d[0]));
                    doc.setUserId(Integer.parseInt(d[1]));
                    doc.setSpecialization(d[2]);
                    doc.setConsultationFee(Double.parseDouble(d[3]));
                    doc.setAvailableSlots(d[4]);
                    doc.setActive(active);
                    doc.setName(u[4]);
                    doc.setUsername(u[1]);
                    doc.setEmail(u[5]);
                    doc.setPhone(u[6]);
                    list.add(doc);
                    break;
                }
            }
        }
        return list;
    }

    public Doctor getDoctorByUserId(int userId) {
        for (Doctor d : getAllDoctorsAdmin()) {
            if (d.getUserId() == userId) return d;
        }
        return null;
    }

    public boolean addDoctor(String name, String username, String password, String email, String phone,
                              String specialization, double fee) {
        if (usernameExists(username)) return false;
        int userId = DataStore.nextId("users");
        int docId = DataStore.nextId("doctors");
        DataStore.append("users", new String[]{String.valueOf(userId), username, password, "DOCTOR", name, email, phone});
        DataStore.append("doctors", new String[]{String.valueOf(docId), String.valueOf(userId),
            specialization, String.valueOf(fee), "MON-FRI 09:00-17:00", "1"});
        return true;
    }

    public boolean toggleDoctorStatus(int doctorId, boolean active) {
        List<String[]> rows = DataStore.readAll("doctors");
        boolean found = false;
        for (String[] r : rows) {
            if (r.length > 0 && Integer.parseInt(r[0]) == doctorId) {
                r[5] = active ? "1" : "0";
                found = true;
            }
        }
        if (found) DataStore.writeAll("doctors", rows);
        return found;
    }

    // ==================== PATIENTS ====================

    public List<Patient> getAllPatientsAdmin() {
        List<String[]> patRows = DataStore.readAll("patients");
        List<String[]> userRows = DataStore.readAll("users");
        List<Patient> list = new ArrayList<>();
        for (String[] p : patRows) {
            if (p.length < 6) continue;
            for (String[] u : userRows) {
                if (u.length >= 7 && u[0].equals(p[1])) {
                    Patient pat = new Patient();
                    pat.setId(Integer.parseInt(p[0]));
                    pat.setUserId(Integer.parseInt(p[1]));
                    pat.setDateOfBirth(p[2]);
                    pat.setBloodGroup(p[3]);
                    pat.setChronicConditions(p[4]);
                    pat.setActive("1".equals(p[5]));
                    pat.setName(u[4]);
                    pat.setUsername(u[1]);
                    pat.setEmail(u[5]);
                    pat.setPhone(u[6]);
                    list.add(pat);
                    break;
                }
            }
        }
        return list;
    }

    public Patient getPatientByUserId(int userId) {
        for (Patient p : getAllPatientsAdmin()) {
            if (p.getUserId() == userId) return p;
        }
        return null;
    }

    public boolean registerPatient(String name, String username, String password, String email, String phone,
                                    String dob, String bloodGroup) {
        if (usernameExists(username)) return false;
        int userId = DataStore.nextId("users");
        int patId = DataStore.nextId("patients");
        DataStore.append("users", new String[]{String.valueOf(userId), username, password, "PATIENT", name, email, phone});
        DataStore.append("patients", new String[]{String.valueOf(patId), String.valueOf(userId), dob, bloodGroup, "None", "1"});
        return true;
    }

    public boolean togglePatientStatus(int patientId, boolean active) {
        List<String[]> rows = DataStore.readAll("patients");
        boolean found = false;
        for (String[] r : rows) {
            if (r.length > 0 && Integer.parseInt(r[0]) == patientId) {
                r[5] = active ? "1" : "0";
                found = true;
            }
        }
        if (found) DataStore.writeAll("patients", rows);
        return found;
    }

    // ==================== APPOINTMENTS ====================

    public boolean bookAppointment(int patientId, int doctorId, String date, String time, String symptoms) {
        int id = DataStore.nextId("appointments");
        DataStore.append("appointments", new String[]{
            String.valueOf(id), String.valueOf(patientId), String.valueOf(doctorId),
            date, time, "PENDING", symptoms != null ? symptoms : "", "", now()
        });
        return true;
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) {
        List<Appointment> all = getAllAppointmentsRaw();
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : all) if (a.getPatientId() == patientId) result.add(a);
        return result;
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) {
        List<Appointment> all = getAllAppointmentsRaw();
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : all) if (a.getDoctorId() == doctorId) result.add(a);
        return result;
    }

    public List<Appointment> getAllAppointments() {
        return getAllAppointmentsRaw();
    }

    private List<Appointment> getAllAppointmentsRaw() {
        List<String[]> rows = DataStore.readAll("appointments");
        List<Doctor> doctors = getAllDoctorsAdmin();
        List<Patient> patients = getAllPatientsAdmin();
        List<Appointment> list = new ArrayList<>();

        for (String[] r : rows) {
            if (r.length < 9) continue;
            Appointment a = new Appointment();
            a.setId(Integer.parseInt(r[0]));
            a.setPatientId(Integer.parseInt(r[1]));
            a.setDoctorId(Integer.parseInt(r[2]));
            a.setAppointmentDate(r[3]);
            a.setAppointmentTime(r[4]);
            a.setStatus(r[5]);
            a.setSymptoms(r[6]);
            a.setNotes(r[7]);
            a.setCreatedAt(r[8]);

            // Enrich with names
            for (Doctor d : doctors) {
                if (d.getId() == a.getDoctorId()) {
                    a.setDoctorName(d.getName());
                    a.setSpecialization(d.getSpecialization());
                    a.setConsultationFee(d.getConsultationFee());
                    break;
                }
            }
            for (Patient p : patients) {
                if (p.getId() == a.getPatientId()) {
                    a.setPatientName(p.getName());
                    break;
                }
            }
            list.add(a);
        }
        // Sort newest first
        list.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return list;
    }

    public Appointment getAppointmentById(int id) {
        for (Appointment a : getAllAppointmentsRaw()) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public boolean updateAppointmentStatus(int appointmentId, String status) {
        List<String[]> rows = DataStore.readAll("appointments");
        boolean found = false;
        for (String[] r : rows) {
            if (r.length > 0 && Integer.parseInt(r[0]) == appointmentId) {
                r[5] = status;
                found = true;
            }
        }
        if (found) DataStore.writeAll("appointments", rows);
        return found;
    }

    // ==================== PRESCRIPTIONS ====================

    public int addPrescription(int appointmentId, String diagnosis, String notes) {
        // Check not duplicate
        for (String[] r : DataStore.readAll("prescriptions")) {
            if (r.length > 1 && Integer.parseInt(r[1]) == appointmentId) return -1;
        }
        int id = DataStore.nextId("prescriptions");
        DataStore.append("prescriptions", new String[]{
            String.valueOf(id), String.valueOf(appointmentId),
            diagnosis, notes != null ? notes : "", now()
        });
        return id;
    }

    public boolean addMedicine(int prescriptionId, String name, String dosage, String duration, double price) {
        int id = DataStore.nextId("medicines");
        DataStore.append("medicines", new String[]{
            String.valueOf(id), String.valueOf(prescriptionId), name, dosage, duration, String.valueOf(price)
        });
        return true;
    }

    public Prescription getPrescriptionByAppointment(int appointmentId) {
        for (String[] r : DataStore.readAll("prescriptions")) {
            if (r.length >= 5 && Integer.parseInt(r[1]) == appointmentId) {
                Prescription p = buildPrescription(r, appointmentId);
                return p;
            }
        }
        return null;
    }

    public List<Medicine> getMedicinesByPrescription(int prescriptionId) {
        List<Medicine> list = new ArrayList<>();
        for (String[] r : DataStore.readAll("medicines")) {
            if (r.length >= 6 && Integer.parseInt(r[1]) == prescriptionId) {
                Medicine m = new Medicine();
                m.setId(Integer.parseInt(r[0]));
                m.setPrescriptionId(prescriptionId);
                m.setMedicineName(r[2]);
                m.setDosage(r[3]);
                m.setDuration(r[4]);
                m.setPrice(Double.parseDouble(r[5]));
                list.add(m);
            }
        }
        return list;
    }

    public List<Prescription> getAllPrescriptions() {
        List<Prescription> list = new ArrayList<>();
        for (String[] r : DataStore.readAll("prescriptions")) {
            if (r.length >= 5) {
                int apptId = Integer.parseInt(r[1]);
                list.add(buildPrescription(r, apptId));
            }
        }
        return list;
    }

    private Prescription buildPrescription(String[] r, int appointmentId) {
        Prescription p = new Prescription();
        p.setId(Integer.parseInt(r[0]));
        p.setAppointmentId(appointmentId);
        p.setDiagnosis(r[2]);
        p.setNotes(r[3]);
        p.setCreatedAt(r[4]);
        p.setMedicines(getMedicinesByPrescription(p.getId()));
        double medTotal = p.getMedicines().stream().mapToDouble(Medicine::getPrice).sum();
        p.setTotalMedicineCost(medTotal);

        // Enrich from appointment
        Appointment a = getAppointmentById(appointmentId);
        if (a != null) {
            p.setPatientName(a.getPatientName());
            p.setDoctorName(a.getDoctorName());
            p.setAppointmentDate(a.getAppointmentDate());
            p.setConsultationFee(a.getConsultationFee());
        }
        return p;
    }

    // ==================== STATS ====================

    public int countDoctors() {
        int count = 0;
        for (String[] r : DataStore.readAll("doctors")) {
            if (r.length >= 6 && "1".equals(r[5])) count++;
        }
        return count;
    }

    public int countPatients() {
        int count = 0;
        for (String[] r : DataStore.readAll("patients")) {
            if (r.length >= 6 && "1".equals(r[5])) count++;
        }
        return count;
    }

    public int countAppointments() {
        return DataStore.readAll("appointments").size();
    }
}
