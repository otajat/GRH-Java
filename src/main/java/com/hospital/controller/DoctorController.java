package com.hospital.controller;

import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/doctors")
public class DoctorController {
    
    @Autowired
    private DoctorService doctorService;
    
    @GetMapping
    public String listDoctors(Model model, @RequestParam(required = false) String search) {
        List<Doctor> doctors;
        if (search != null && !search.trim().isEmpty()) {
            doctors = doctorService.searchDoctors(search.trim());
            model.addAttribute("search", search);
        } else {
            doctors = doctorService.getAllDoctors();
        }
        model.addAttribute("doctors", doctors);
        return "doctors/list";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
        return "doctors/form";
    }
    
    @PostMapping
    public String createDoctor(@Valid @ModelAttribute Doctor doctor, 
                              BindingResult result, 
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (result.hasErrors()) {
            model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
            return "doctors/form";
        }
        
        if (doctor.getDoctorId() != null && doctorService.existsByDoctorId(doctor.getDoctorId())) {
            result.rejectValue("doctorId", "error.doctor", "Cet identifiant médecin existe déjà");
            model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
            return "doctors/form";
        }
        
        if (doctorService.existsByEmail(doctor.getEmail())) {
            result.rejectValue("email", "error.doctor", "Cet email existe déjà");
            model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
            return "doctors/form";
        }
        
        doctorService.saveDoctor(doctor);
        redirectAttributes.addFlashAttribute("successMessage", "Médecin créé avec succès!");
        return "redirect:/doctors";
    }
    
    @GetMapping("/{id}")
    public String viewDoctor(@PathVariable String id, Model model) {
        Optional<Doctor> doctor = doctorService.getDoctorById(id);
        if (doctor.isPresent()) {
            model.addAttribute("doctor", doctor.get());
            return "doctors/view";
        }
        return "redirect:/doctors";
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Optional<Doctor> doctor = doctorService.getDoctorById(id);
        if (doctor.isPresent()) {
            model.addAttribute("doctor", doctor.get());
            model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
            return "doctors/form";
        }
        return "redirect:/doctors";
    }
    
    @PostMapping("/{id}")
    public String updateDoctor(@PathVariable String id, 
                              @Valid @ModelAttribute Doctor doctor, 
                              BindingResult result, 
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (result.hasErrors()) {
            model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
            return "doctors/form";
        }
        
        Optional<Doctor> existingDoctor = doctorService.getDoctorById(id);
        if (existingDoctor.isPresent()) {
            Doctor existing = existingDoctor.get();
            
            // Check if email is being changed and if new email already exists
            if (!existing.getEmail().equals(doctor.getEmail()) && 
                doctorService.existsByEmail(doctor.getEmail())) {
                result.rejectValue("email", "error.doctor", "Cet email existe déjà");
                model.addAttribute("weekDays", Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
                return "doctors/form";
            }
            
            doctor.setId(id);
            doctorService.updateDoctor(doctor);
            redirectAttributes.addFlashAttribute("successMessage", "Médecin mis à jour avec succès!");
        }
        return "redirect:/doctors";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteDoctor(@PathVariable String id, RedirectAttributes redirectAttributes) {
        doctorService.deleteDoctor(id);
        redirectAttributes.addFlashAttribute("successMessage", "Médecin supprimé avec succès!");
        return "redirect:/doctors";
    }
}