package com.hospital.service;

import com.hospital.model.Doctor;
import com.hospital.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }
    
    public Optional<Doctor> getDoctorById(String id) {
        return doctorRepository.findById(id);
    }
    
    public Optional<Doctor> getDoctorByDoctorId(String doctorId) {
        return doctorRepository.findByDoctorId(doctorId);
    }
    
    public Doctor saveDoctor(Doctor doctor) {
        if (doctor.getDoctorId() == null || doctor.getDoctorId().isEmpty()) {
            doctor.setDoctorId(generateDoctorId());
        }
        return doctorRepository.save(doctor);
    }
    
    public Doctor updateDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }
    
    public void deleteDoctor(String id) {
        doctorRepository.deleteById(id);
    }
    
    public List<Doctor> searchDoctors(String searchTerm) {
        return doctorRepository.findByNameOrSpecializationContainingIgnoreCase(searchTerm);
    }
    
    public List<Doctor> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecializationContainingIgnoreCase(specialization);
    }
    
    public boolean existsByDoctorId(String doctorId) {
        return doctorRepository.existsByDoctorId(doctorId);
    }
    
    public boolean existsByEmail(String email) {
        return doctorRepository.existsByEmail(email);
    }
    
    private String generateDoctorId() {
        String prefix = "D";
        String uniqueId;
        do {
            uniqueId = prefix + String.format("%04d", (int)(Math.random() * 10000));
        } while (existsByDoctorId(uniqueId));
        return uniqueId;
    }
}