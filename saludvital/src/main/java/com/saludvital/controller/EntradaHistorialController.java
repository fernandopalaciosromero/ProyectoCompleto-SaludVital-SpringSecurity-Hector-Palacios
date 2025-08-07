package com.saludvital.controller;

import com.saludvital.dto.EntradaHistorialDTO;
import com.saludvital.service.EntradaHistorialService;
import com.saludvital.service.MedicoService;
import com.saludvital.service.PacienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/historial")
@RequiredArgsConstructor
public class EntradaHistorialController {

    private final EntradaHistorialService historialService;
    private final PacienteService pacienteService;
    private final MedicoService medicoService;

    // ✅ Menú principal del historial
    @GetMapping
    public String mostrarMenu(Model model) {
        model.addAttribute("pacientes", pacienteService.listarTodos());
        return "historial/menu";
    }

    // ✅ Ver historial de un paciente
    @GetMapping("/paciente/{id}")
    public String verHistorial(@PathVariable("id") Long pacienteId, Model model) {
        model.addAttribute("historial", historialService.obtenerHistorialPorPaciente(pacienteId));
        model.addAttribute("paciente", pacienteService.obtenerPorId(pacienteId));
        return "historial/ver";
    }

    // ✅ Mostrar formulario para nueva entrada
    @GetMapping("/nueva")
    public String nuevaEntrada(Model model) {
        model.addAttribute("entrada", new EntradaHistorialDTO());
        model.addAttribute("pacientes", pacienteService.listarTodos());
        model.addAttribute("medicos", medicoService.listarTodos());
        return "historial/formulario";
    }

    // ✅ Guardar nueva entrada
    @PostMapping("/guardar")
    public String guardarEntrada(@Valid @ModelAttribute("entrada") EntradaHistorialDTO dto,
                                 BindingResult result,
                                 Model model) {

        if (result.hasErrors()) {
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("medicos", medicoService.listarTodos());
            return "historial/formulario";
        }

        try {
            // 🔒 Obtenemos el nombre del usuario autenticado
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            // Se lo pasamos al servicio para que allí se valide el rol y se procese correctamente
            historialService.agregarEntrada(dto, username);

        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("medicos", medicoService.listarTodos());
            return "historial/formulario";
        }

        return "redirect:/historial/paciente/" + dto.getPacienteId();
    }
}
