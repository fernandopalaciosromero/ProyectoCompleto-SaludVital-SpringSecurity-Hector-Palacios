package com.saludvital.controller;

import com.saludvital.dto.RecetaDTO;
import com.saludvital.model.Cita;
import com.saludvital.model.Medico;
import com.saludvital.model.Paciente;
import com.saludvital.service.CitaService;
import com.saludvital.service.MedicoService;
import com.saludvital.service.MedicamentoService;
import com.saludvital.service.RecetaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/medico")
@RequiredArgsConstructor
public class PanelMedicoController {

    private final MedicoService medicoService;
    private final CitaService citaService;
    private final MedicamentoService medicamentoService;
    private final RecetaService recetaService;

    // 📌 Dashboard del médico
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        Medico medico = medicoService.buscarPorUsuarioUsername(username);

        if (medico == null) {
            return "redirect:/login?error";
        }

        model.addAttribute("medico", medico);
        return "medico/dashboard";
    }

    // 📌 Listar todas las citas del médico logueado
    @GetMapping("/citas")
    public String verCitas(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        Medico medico = medicoService.buscarPorUsuarioUsername(username);

        if (medico == null) {
            return "redirect:/login?error";
        }

        List<Cita> citas = citaService.obtenerCitasPorMedico(medico);
        model.addAttribute("citas", citas);
        model.addAttribute("medico", medico);
        return "medico/citas"; // Vista: templates/medico/citas.html
    }

    // 📌 Cancelar una cita del médico
    @GetMapping("/citas/cancelar/{id}")
    public String cancelarCita(@PathVariable("id") Long citaId,
                               @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        Medico medico = medicoService.buscarPorUsuarioUsername(username);

        if (medico != null) {
            citaService.cancelarCitaPorMedico(citaId, medico);
        }

        return "redirect:/medico/citas";
    }

    // 📌 Mostrar formulario para recetar medicamentos
    @GetMapping("/recetas")
    public String mostrarFormularioReceta(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        Medico medico = medicoService.buscarPorUsuarioUsername(username);

        if (medico == null) {
            return "redirect:/login?error";
        }

        // 🔄 Obtener pacientes únicos desde las citas del médico (opcionalmente solo activas)
        Set<Paciente> pacientes = medico.getCitas().stream()
                .filter(c -> c.getEstado() == com.saludvital.enums.EstadoCita.ACTIVA)
                .map(Cita::getPaciente)
                .collect(Collectors.toSet());

        model.addAttribute("medico", medico);
        model.addAttribute("recetaForm", new RecetaDTO());
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("medicamentos", medicamentoService.listarTodos());

        return "medico/recetar"; // Vista: templates/medico/recetar.html
    }

    // 📌 Guardar receta
    @PostMapping("/recetas")
    public String guardarReceta(@ModelAttribute("recetaForm") RecetaDTO recetaDTO,
                                @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        Medico medico = medicoService.buscarPorUsuarioUsername(username);

        if (medico == null) {
            return "redirect:/login?error";
        }

        recetaDTO.setMedicoId(medico.getId()); // Asegúrate de asignar correctamente el médico
        recetaService.crearReceta(recetaDTO);

        return "redirect:/medico/recetas?success";
    }
}
