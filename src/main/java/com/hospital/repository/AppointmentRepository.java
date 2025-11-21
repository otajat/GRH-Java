package com.hospital.repository;

import com.hospital.model.Appointment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends MongoRepository<Appointment, String> {
    
    Optional<Appointment> findByAppointmentId(String appointmentId);
    
    List<Appointment> findByDate(LocalDate date);
    
    List<Appointment> findByDoctorId(String doctorId);
    
    List<Appointment> findByPatientId(String patientId);
    
    List<Appointment> findByDoctorIdAndDate(String doctorId, LocalDate date);
    
    List<Appointment> findByDoctorIdAndDateAndTime(String doctorId, LocalDate date, LocalTime time);
    
    @Query("{'date': {$gte: ?0}, 'status': {$ne: 'Annulé'}}")
    List<Appointment> findUpcomingAppointments(LocalDate currentDate);
    
    @Query("{'date': {$lt: ?0}, 'status': 'Planifié'}")
    List<Appointment> findPastPendingAppointments(LocalDate currentDate);
    
    @Query("{'patientId': ?0, 'date': {$gte: ?1, $lte: ?2}}")
    List<Appointment> findByPatientIdAndDateBetween(String patientId, LocalDate startDate, LocalDate endDate);
    
    long countByDoctorId(String doctorId);
    
    @Query(value = "{'doctorId': ?0}", count = true)
    long countAppointmentsByDoctorId(String doctorId);
    
    boolean existsByAppointmentId(String appointmentId);
}