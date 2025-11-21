package com.hospital.service;

import com.hospital.model.Patient;
import com.hospital.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientService {
    
    @Autowired
    private PatientRepository patientRepository;
    
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    
    public Optional<Patient> getPatientById(String id) {
        return patientRepository.findById(id);
    }
    
    public Optional<Patient> getPatientByPatientId(String patientId) {
        return patientRepository.findByPatientId(patientId);
    }
    
    public Patient savePatient(Patient patient) {
        if (patient.getPatientId() == null || patient.getPatientId().isEmpty()) {
            patient.setPatientId(generatePatientId());
        }
        return patientRepository.save(patient);
    }
    
    public Patient updatePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    public void deletePatient(String id) {
        patientRepository.deleteById(id);
    }
    
    public List<Patient> searchPatients(String searchTerm) {
        return patientRepository.findByNameOrPatientIdContainingIgnoreCase(searchTerm);
    }
    
    public boolean existsByPatientId(String patientId) {
        return patientRepository.existsByPatientId(patientId);
    }
    
    public boolean existsByEmail(String email) {
        return patientRepository.existsByEmail(email);
    }
    
    private String generatePatientId() {
        String prefix = "P";
        String uniqueId;
        do {
            uniqueId = prefix + String.format("%04d", (int)(Math.random() * 10000));
        } while (existsByPatientId(uniqueId));
        return uniqueId;
    }
}