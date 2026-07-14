package com.hms.model;

import java.util.List;
import java.util.ArrayList;

public class Prescription {
    private int id;
    private int appointmentId;
    private String diagnosis;
    private String notes;
    private String createdAt;
    private List<Medicine> medicines = new ArrayList<>();
    private double totalMedicineCost;
    private double consultationFee;
    private String patientName;
    private String doctorName;
    private String appointmentDate;

    public Prescription() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public List<Medicine> getMedicines() { return medicines; }
    public void setMedicines(List<Medicine> medicines) { this.medicines = medicines; }
    public double getTotalMedicineCost() { return totalMedicineCost; }
    public void setTotalMedicineCost(double totalMedicineCost) { this.totalMedicineCost = totalMedicineCost; }
    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }

    public double getTotalBill() {
        return consultationFee + totalMedicineCost;
    }
}
