package com.saludvital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelPacienteController {

    @GetMapping("/paciente/dashboard")
    public String dashboardPaciente() {
        return "paciente/dashboard"; // Ruta del archivo HTML en templates/paciente/
    }
}
