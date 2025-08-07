package com.saludvital.controller;

import com.saludvital.dto.RegistroPacienteDTO;
import com.saludvital.service.RegistroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final RegistroService registroService;

    // Página de login
    @GetMapping("/login")
    public String login() {
        return "login"; // templates/login.html
    }

    // Página de acceso denegado
    @GetMapping("/access-denied")
    public String accesoDenegado() {
        return "access-denied";
    }

    // Formulario de registro
    @GetMapping("/register")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("registroForm", new RegistroPacienteDTO());
        return "register"; // templates/register.html
    }

    // Procesar registro
    @PostMapping("/register")
    public String registrarPaciente(
            @Valid @ModelAttribute("registroForm") RegistroPacienteDTO form,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            registroService.registrarPaciente(form);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }

        return "redirect:/login?success";
    }
}
