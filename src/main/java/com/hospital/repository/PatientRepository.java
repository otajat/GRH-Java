package com.hospital.repository;

import com.hospital.model.Patient;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends MongoRepository<Patient, String> {
    
    Optional<Patient> findByPatientId(String patientId);
    
    @Query("{'name': {$regex: ?0, $options: 'i'}}")
    List<Patient> findByNameContainingIgnoreCase(String name);
    
    @Query("{'$or': [{'name': {$regex: ?0, $options: 'i'}}, {'patientId': {$regex: ?0, $options: 'i'}}]}")
    List<Patient> findByNameOrPatientIdContainingIgnoreCase(String searchTerm);
    
    boolean existsByPatientId(String patientId);
    
    boolean existsByEmail(String email);
}