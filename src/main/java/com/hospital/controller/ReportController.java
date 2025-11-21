package com.hospital.controller;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
public class ReportController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private DoctorService doctorService;
    
    @Autowired
    private PatientService patientService;
    
    @GetMapping
    public String reportsHome(Model model) {
        // 1. Set defaults
        LocalDate today = LocalDate.now();
        model.addAttribute("selectedDate", today);

        // 2. Get Daily Appointments (Reuse your service)
        List<Appointment> dailyAppointments = appointmentService.getAppointmentsByDate(today);
        model.addAttribute("dailyAppointments", dailyAppointments);

        // 3. Get Doctor Stats (Snapshot)
        List<Doctor> doctors = doctorService.getAllDoctors();
        Map<String, Long> doctorStats = new HashMap<>();
        for (Doctor doctor : doctors) {
            long count = appointmentService.countAppointmentsByDoctor(doctor.getDoctorId());
            // key = Doctor Name, value = count
            doctorStats.put(doctor.getName(), count); 
        }
        model.addAttribute("doctorStats", doctorStats);

        // 4. Get Frequent Patients (Snapshot - last 30 days, min 2 visits)
        List<Patient> frequentPatientsList = appointmentService.getPatientsWithMultipleRecentVisits(30, 2);
        
        // Convert List<Patient> to Map<Name, Count> for the view
        Map<String, Integer> frequentPatientsMap = new HashMap<>();
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        
        for (Patient patient : frequentPatientsList) {
            List<Appointment> appts = appointmentService.getAppointmentsByPatient(patient.getPatientId());
            int count = (int) appts.stream()
                .filter(a -> a.getDate().isAfter(thirtyDaysAgo))
                .count();
            frequentPatientsMap.put(patient.getName(), count);
        }
        model.addAttribute("frequentPatients", frequentPatientsMap);

        // 5. Initialize empty availability variables so the page doesn't crash
        model.addAttribute("searchedDoctorId", "");
        model.addAttribute("searchedDate", today);
        model.addAttribute("availableSlots", null); 

        return "reports/index";
    }
    
    @GetMapping("/daily")
    public String dailyReport(Model model, 
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        
        List<Appointment> appointments = appointmentService.getAppointmentsByDate(date);
        model.addAttribute("appointments", appointments);
        model.addAttribute("selectedDate", date);
        model.addAttribute("totalAppointments", appointments.size());
        
        return "reports/daily";
    }
    
    @GetMapping("/doctor-stats")
    public String doctorStats(Model model) {
        List<Doctor> doctors = doctorService.getAllDoctors();
        Map<String, Long> appointmentCounts = new HashMap<>();
        Map<String, String> doctorNames = new HashMap<>();
        
        for (Doctor doctor : doctors) {
            long count = appointmentService.countAppointmentsByDoctor(doctor.getDoctorId());
            appointmentCounts.put(doctor.getDoctorId(), count);
            doctorNames.put(doctor.getDoctorId(), doctor.getName());
        }
        
        model.addAttribute("doctors", doctors);
        model.addAttribute("appointmentCounts", appointmentCounts);
        model.addAttribute("doctorNames", doctorNames);
        
        return "reports/doctor-stats";
    }
    
    @GetMapping("/specialty-stats")
    public String specialtyStats(Model model) {
        List<Doctor> doctors = doctorService.getAllDoctors();
        Map<String, Long> specialtyCounts = new HashMap<>();
        
        for (Doctor doctor : doctors) {
            long count = appointmentService.countAppointmentsByDoctor(doctor.getDoctorId());
            specialtyCounts.merge(doctor.getSpecialization(), count, Long::sum);
        }
        
        model.addAttribute("specialtyCounts", specialtyCounts);
        
        return "reports/specialty-stats";
    }
    
    @GetMapping("/frequent-patients")
    public String frequentPatients(Model model, 
                                  @RequestParam(defaultValue = "30") int days,
                                  @RequestParam(defaultValue = "3") int minVisits) {
        List<Patient> frequentPatients = appointmentService.getPatientsWithMultipleRecentVisits(days, minVisits);
        
        // Get visit counts for each patient
        Map<String, Integer> visitCounts = new HashMap<>();
        LocalDate startDate = LocalDate.now().minusDays(days);
        
        for (Patient patient : frequentPatients) {
            List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient.getPatientId());
            int recentVisits = (int) appointments.stream()
                .filter(apt -> apt.getDate().isAfter(startDate) || apt.getDate().isEqual(startDate))
                .count();
            visitCounts.put(patient.getPatientId(), recentVisits);
        }
        
        model.addAttribute("frequentPatients", frequentPatients);
        model.addAttribute("visitCounts", visitCounts);
        model.addAttribute("days", days);
        model.addAttribute("minVisits", minVisits);
        
        return "reports/frequent-patients";
    }
    
    @GetMapping("/available-slots")
    public String availableSlots(Model model, 
                                @RequestParam(required = false) String doctorId,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        
        List<Doctor> doctors = doctorService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        model.addAttribute("selectedDate", date);
        
        if (doctorId != null && !doctorId.trim().isEmpty()) {
            model.addAttribute("selectedDoctorId", doctorId);
            model.addAttribute("availableSlots", appointmentService.getAvailableTimeSlots(doctorId, date));
            
            doctorService.getDoctorByDoctorId(doctorId)
                .ifPresent(doctor -> model.addAttribute("selectedDoctor", doctor));
        }
        
        return "reports/available-slots";
    }
}