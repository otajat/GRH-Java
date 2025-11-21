package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private PatientService patientService;
    
    @Autowired
    private DoctorService doctorService;
    
    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return enrichAppointmentsWithNames(appointments);
    }
    
    public Optional<Appointment> getAppointmentById(String id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isPresent()) {
            enrichAppointmentWithNames(appointment.get());
        }
        return appointment;
    }
    
    public Optional<Appointment> getAppointmentByAppointmentId(String appointmentId) {
        Optional<Appointment> appointment = appointmentRepository.findByAppointmentId(appointmentId);
        if (appointment.isPresent()) {
            enrichAppointmentWithNames(appointment.get());
        }
        return appointment;
    }
    
    public Appointment saveAppointment(Appointment appointment) {
        if (appointment.getAppointmentId() == null || appointment.getAppointmentId().isEmpty()) {
            appointment.setAppointmentId(generateAppointmentId());
        }
        if (appointment.getStatus() == null || appointment.getStatus().isEmpty()) {
            appointment.setStatus("Planifié");
        }
        return appointmentRepository.save(appointment);
    }
    
    public Appointment updateAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }
    
    public void deleteAppointment(String id) {
        appointmentRepository.deleteById(id);
    }
    
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> appointments = appointmentRepository.findByDate(date);
        return enrichAppointmentsWithNames(appointments);
    }
    
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
        return enrichAppointmentsWithNames(appointments);
    }
    
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
        return enrichAppointmentsWithNames(appointments);
    }
    
    public List<Appointment> getUpcomingAppointments() {
        List<Appointment> appointments = appointmentRepository.findUpcomingAppointments(LocalDate.now());
        return enrichAppointmentsWithNames(appointments);
    }
    
    public boolean isTimeSlotAvailable(String doctorId, LocalDate date, LocalTime time) {
        List<Appointment> conflictingAppointments = appointmentRepository
            .findByDoctorIdAndDateAndTime(doctorId, date, time);
        return conflictingAppointments.stream()
            .noneMatch(apt -> !"Annulé".equals(apt.getStatus()));
    }
    
    public List<LocalTime> getAvailableTimeSlots(String doctorId, LocalDate date) {
        Optional<Doctor> doctorOpt = doctorService.getDoctorByDoctorId(doctorId);
        if (doctorOpt.isEmpty()) {
            return List.of();
        }
        
        Doctor doctor = doctorOpt.get();
        String dayOfWeek = date.getDayOfWeek().toString();
        
        if (!doctor.getWorkingDays().contains(dayOfWeek)) {
            return List.of();
        }
        
        // Parse working hours (format: "09:00-17:00")
        String[] hours = doctor.getWorkingHours().split("-");
        LocalTime startTime = LocalTime.parse(hours[0]);
        LocalTime endTime = LocalTime.parse(hours[1]);
        
        List<Appointment> existingAppointments = appointmentRepository.findByDoctorIdAndDate(doctorId, date);
        List<LocalTime> bookedTimes = existingAppointments.stream()
            .filter(apt -> !"Annulé".equals(apt.getStatus()))
            .map(Appointment::getTime)
            .collect(Collectors.toList());
        
        List<LocalTime> availableSlots = List.of();
        LocalTime current = startTime;
        while (current.isBefore(endTime)) {
            if (!bookedTimes.contains(current)) {
                availableSlots.add(current);
            }
            current = current.plusMinutes(30); // 30-minute slots
        }
        
        return availableSlots;
    }
    
    public long countAppointmentsByDoctor(String doctorId) {
        return appointmentRepository.countByDoctorId(doctorId);
    }
    
    public List<Patient> getPatientsWithMultipleRecentVisits(int days, int minVisits) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        LocalDate endDate = LocalDate.now();
        
        return patientService.getAllPatients().stream()
            .filter(patient -> {
                List<Appointment> recentAppointments = appointmentRepository
                    .findByPatientIdAndDateBetween(patient.getPatientId(), startDate, endDate);
                return recentAppointments.size() >= minVisits;
            })
            .collect(Collectors.toList());
    }
    
    @Scheduled(cron = "0 0 1 * * ?") // Run daily at 1 AM
    public void markPastAppointmentsAsCompleted() {
        List<Appointment> pastAppointments = appointmentRepository
            .findPastPendingAppointments(LocalDate.now());
        
        pastAppointments.forEach(appointment -> {
            appointment.setStatus("Terminé");
            appointmentRepository.save(appointment);
        });
    }
    
    private void enrichAppointmentWithNames(Appointment appointment) {
        patientService.getPatientByPatientId(appointment.getPatientId())
            .ifPresent(patient -> appointment.setPatientName(patient.getName()));
        
        doctorService.getDoctorByDoctorId(appointment.getDoctorId())
            .ifPresent(doctor -> {
                appointment.setDoctorName(doctor.getName());
                appointment.setDoctorSpecialization(doctor.getSpecialization());
            });
    }
    
    private List<Appointment> enrichAppointmentsWithNames(List<Appointment> appointments) {
        appointments.forEach(this::enrichAppointmentWithNames);
        return appointments;
    }
    
    private String generateAppointmentId() {
        String prefix = "A";
        String uniqueId;
        do {
            uniqueId = prefix + String.format("%04d", (int)(Math.random() * 10000));
        } while (appointmentRepository.existsByAppointmentId(uniqueId));
        return uniqueId;
    }
}