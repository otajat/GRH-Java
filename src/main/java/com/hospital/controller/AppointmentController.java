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
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private PatientService patientService;
    
    @Autowired
    private DoctorService doctorService;
    
    @GetMapping
    public String listAppointments(Model model, 
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                  @RequestParam(required = false) String doctorId) {
        List<Appointment> appointments;
        
        if (date != null) {
            appointments = appointmentService.getAppointmentsByDate(date);
            model.addAttribute("filterDate", date);
        } else if (doctorId != null && !doctorId.trim().isEmpty()) {
            appointments = appointmentService.getAppointmentsByDoctor(doctorId.trim());
            model.addAttribute("filterDoctorId", doctorId);
        } else {
            appointments = appointmentService.getUpcomingAppointments();
        }
        
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "appointments/list";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "appointments/form";
    }
    
    @PostMapping
    public String createAppointment(@Valid @ModelAttribute Appointment appointment, 
                                   BindingResult result, 
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("doctors", doctorService.getAllDoctors());
            return "appointments/form";
        }
        
        // Check if time slot is available
        if (!appointmentService.isTimeSlotAvailable(appointment.getDoctorId(), 
                                                   appointment.getDate(), 
                                                   appointment.getTime())) {
            result.rejectValue("time", "error.appointment", "Ce créneau horaire n'est pas disponible");
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("doctors", doctorService.getAllDoctors());
            return "appointments/form";
        }
        
        // Check if appointment is in the past
        if (appointment.getDate().isBefore(LocalDate.now()) || 
            (appointment.getDate().isEqual(LocalDate.now()) && 
             appointment.getTime().isBefore(LocalTime.now()))) {
            result.rejectValue("date", "error.appointment", "Impossible de réserver un rendez-vous dans le passé");
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("doctors", doctorService.getAllDoctors());
            return "appointments/form";
        }
        
        appointmentService.saveAppointment(appointment);
        redirectAttributes.addFlashAttribute("successMessage", "Rendez-vous créé avec succès!");
        return "redirect:/appointments";
    }
    
    @GetMapping("/{id}")
    public String viewAppointment(@PathVariable String id, Model model) {
        Optional<Appointment> appointment = appointmentService.getAppointmentById(id);
        if (appointment.isPresent()) {
            model.addAttribute("appointment", appointment.get());
            return "appointments/view";
        }
        return "redirect:/appointments";
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Optional<Appointment> appointment = appointmentService.getAppointmentById(id);
        if (appointment.isPresent()) {
            model.addAttribute("appointment", appointment.get());
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("doctors", doctorService.getAllDoctors());
            return "appointments/form";
        }
        return "redirect:/appointments";
    }
    
    @PostMapping("/{id}")
    public String updateAppointment(@PathVariable String id, 
                                   @Valid @ModelAttribute Appointment appointment, 
                                   BindingResult result, 
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("doctors", doctorService.getAllDoctors());
            return "appointments/form";
        }
        
        Optional<Appointment> existingAppointment = appointmentService.getAppointmentById(id);
        if (existingAppointment.isPresent()) {
            Appointment existing = existingAppointment.get();
            
            // Check if time slot is available (excluding current appointment)
            if (!existing.getDoctorId().equals(appointment.getDoctorId()) ||
                !existing.getDate().equals(appointment.getDate()) ||
                !existing.getTime().equals(appointment.getTime())) {
                
                if (!appointmentService.isTimeSlotAvailable(appointment.getDoctorId(), 
                                                           appointment.getDate(), 
                                                           appointment.getTime())) {
                    result.rejectValue("time", "error.appointment", "Ce créneau horaire n'est pas disponible");
                    model.addAttribute("patients", patientService.getAllPatients());
                    model.addAttribute("doctors", doctorService.getAllDoctors());
                    return "appointments/form";
                }
            }
            
            appointment.setId(id);
            appointment.setAppointmentId(existing.getAppointmentId());
            appointmentService.updateAppointment(appointment);
            redirectAttributes.addFlashAttribute("successMessage", "Rendez-vous mis à jour avec succès!");
        }
        return "redirect:/appointments";
    }
    
    @PostMapping("/{id}/cancel")
    public String cancelAppointment(@PathVariable String id, RedirectAttributes redirectAttributes) {
        Optional<Appointment> appointment = appointmentService.getAppointmentById(id);
        if (appointment.isPresent()) {
            Appointment apt = appointment.get();
            apt.setStatus("Annulé");
            appointmentService.updateAppointment(apt);
            redirectAttributes.addFlashAttribute("successMessage", "Rendez-vous annulé avec succès!");
        }
        return "redirect:/appointments";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteAppointment(@PathVariable String id, RedirectAttributes redirectAttributes) {
        appointmentService.deleteAppointment(id);
        redirectAttributes.addFlashAttribute("successMessage", "Rendez-vous supprimé avec succès!");
        return "redirect:/appointments";
    }
    
    @GetMapping("/available-slots")
    @ResponseBody
    public List<LocalTime> getAvailableSlots(@RequestParam String doctorId, 
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.getAvailableTimeSlots(doctorId, date);
    }
}