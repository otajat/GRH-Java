package com.hospital.repository;

import com.hospital.model.Doctor;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends MongoRepository<Doctor, String> {
    
    Optional<Doctor> findByDoctorId(String doctorId);
    
    @Query("{'name': {$regex: ?0, $options: 'i'}}")
    List<Doctor> findByNameContainingIgnoreCase(String name);
    
    @Query("{'specialization': {$regex: ?0, $options: 'i'}}")
    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);
    
    @Query("{'$or': [{'name': {$regex: ?0, $options: 'i'}}, {'specialization': {$regex: ?0, $options: 'i'}}]}")
    List<Doctor> findByNameOrSpecializationContainingIgnoreCase(String searchTerm);
    
    boolean existsByDoctorId(String doctorId);
    
    boolean existsByEmail(String email);
    
    List<Doctor> findBySpecialization(String specialization);
}