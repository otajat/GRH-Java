package com.hospital.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Document(collection = "appointments")
public class Appointment {
    
    @Id
    private String id;
    
    @NotBlank(message = "L'identifiant rendez-vous est requis")
    private String appointmentId;
    
    @NotBlank(message = "L'identifiant patient est requis")
    private String patientId;
    
    @NotBlank(message = "L'identifiant médecin est requis")
    private String doctorId;
    
    @NotNull(message = "La date est requise")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    
    @NotNull(message = "L'heure est requise")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime time;
    
    @NotBlank(message = "Le statut est requis")
    private String status; // "Planifié", "Terminé", "Annulé"
    
    private String remarks;

    // Transient fields for display
    private String patientName;
    private String doctorName;
    private String doctorSpecialization;

    // Constructors
    public Appointment() {}

    public Appointment(String appointmentId, String patientId, String doctorId, 
                      LocalDate date, LocalTime time, String status, String remarks) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = status;
        this.remarks = remarks;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorSpecialization() { return doctorSpecialization; }
    public void setDoctorSpecialization(String doctorSpecialization) { this.doctorSpecialization = doctorSpecialization; }
}