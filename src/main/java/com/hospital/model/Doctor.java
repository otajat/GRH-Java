package com.hospital.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import jakarta.validation.constraints.*;
import java.util.List;

@Document(collection = "doctors")
public class Doctor {
    
    @Id
    private String id;
    
    @NotBlank(message = "L'identifiant médecin est requis")
    @Indexed(unique = true)
    private String doctorId;
    
    @NotBlank(message = "Le nom est requis")
    private String name;
    
    @NotBlank(message = "La spécialité est requise")
    private String specialization;
    
    @NotBlank(message = "L'email est requis")
    @Email(message = "Format d'email invalide")
    private String email;
    
    @NotBlank(message = "Le téléphone est requis")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Format de téléphone invalide")
    private String phone;
    
    @NotEmpty(message = "Les jours de travail sont requis")
    private List<String> workingDays;
    
    @NotBlank(message = "Les heures de travail sont requises")
    private String workingHours; // Format: "09:00-17:00"

    // Constructors
    public Doctor() {}

    public Doctor(String doctorId, String name, String specialization, String email, 
                 String phone, List<String> workingDays, String workingHours) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.email = email;
        this.phone = phone;
        this.workingDays = workingDays;
        this.workingHours = workingHours;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<String> getWorkingDays() { return workingDays; }
    public void setWorkingDays(List<String> workingDays) { this.workingDays = workingDays; }

    public String getWorkingHours() { return workingHours; }
    public void setWorkingHours(String workingHours) { this.workingHours = workingHours; }
}