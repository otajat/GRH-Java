package com.hospital.controller;

import com.hospital.model.Patient;
import com.hospital.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/patients")
public class PatientController {
    
    @Autowired
    private PatientService patientService;
    
    @GetMapping
    public String listPatients(Model model, @RequestParam(required = false) String search) {
        List<Patient> patients;
        if (search != null && !search.trim().isEmpty()) {
            patients = patientService.searchPatients(search.trim());
            model.addAttribute("search", search);
        } else {
            patients = patientService.getAllPatients();
        }
        model.addAttribute("patients", patients);
        return "patients/list";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "patients/form";
    }
    
    @PostMapping
    public String createPatient(@Valid @ModelAttribute Patient patient, 
                               BindingResult result, 
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "patients/form";
        }
        
        if (patient.getPatientId() != null && patientService.existsByPatientId(patient.getPatientId())) {
            result.rejectValue("patientId", "error.patient", "Cet identifiant patient existe déjà");
            return "patients/form";
        }
        
        if (patientService.existsByEmail(patient.getEmail())) {
            result.rejectValue("email", "error.patient", "Cet email existe déjà");
            return "patients/form";
        }
        
        patientService.savePatient(patient);
        redirectAttributes.addFlashAttribute("successMessage", "Patient créé avec succès!");
        return "redirect:/patients";
    }
    
    @GetMapping("/{id}")
    public String viewPatient(@PathVariable String id, Model model) {
        Optional<Patient> patient = patientService.getPatientById(id);
        if (patient.isPresent()) {
            model.addAttribute("patient", patient.get());
            return "patients/view";
        }
        return "redirect:/patients";
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Optional<Patient> patient = patientService.getPatientById(id);
        if (patient.isPresent()) {
            model.addAttribute("patient", patient.get());
            return "patients/form";
        }
        return "redirect:/patients";
    }
    
    @PostMapping("/{id}")
    public String updatePatient(@PathVariable String id, 
                               @Valid @ModelAttribute Patient patient, 
                               BindingResult result, 
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "patients/form";
        }
        
        Optional<Patient> existingPatient = patientService.getPatientById(id);
        if (existingPatient.isPresent()) {
            Patient existing = existingPatient.get();
            
            // Check if email is being changed and if new email already exists
            if (!existing.getEmail().equals(patient.getEmail()) && 
                patientService.existsByEmail(patient.getEmail())) {
                result.rejectValue("email", "error.patient", "Cet email existe déjà");
                return "patients/form";
            }
            
            patient.setId(id);
            patientService.updatePatient(patient);
            redirectAttributes.addFlashAttribute("successMessage", "Patient mis à jour avec succès!");
        }
        return "redirect:/patients";
    }
    
    @PostMapping("/{id}/delete")
    public String deletePatient(@PathVariable String id, RedirectAttributes redirectAttributes) {
        patientService.deletePatient(id);
        redirectAttributes.addFlashAttribute("successMessage", "Patient supprimé avec succès!");
        return "redirect:/patients";
    }
}