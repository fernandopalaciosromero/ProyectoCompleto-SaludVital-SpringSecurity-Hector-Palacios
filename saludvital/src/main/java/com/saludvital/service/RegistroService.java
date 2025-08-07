package com.saludvital.service;

import com.saludvital.dto.RegistroPacienteDTO;
import com.saludvital.model.Paciente;
import com.saludvital.model.Rol;
import com.saludvital.model.Usuario;
import com.saludvital.repository.PacienteRepository;
import com.saludvital.repository.RolRepository;
import com.saludvital.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PacienteRepository pacienteRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registrarPaciente(RegistroPacienteDTO dto) {
        if (usuarioRepo.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setUsername(dto.getUsername());         // username puede ser distinto al email
        usuario.setEmail(dto.getEmail());               // ✅ ahora lo seteamos aquí
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));

        Rol rolPaciente = rolRepo.findByNombre("ROLE_PACIENTE")
                .orElseThrow(() -> new RuntimeException("Rol ROLE_PACIENTE no encontrado"));
        usuario.setRoles(Set.of(rolPaciente));
        usuario = usuarioRepo.save(usuario);

        // Crear paciente
        Paciente paciente = new Paciente();
        paciente.setNombre(dto.getNombre());
        paciente.setNumeroIdentificacion(dto.getNumeroIdentificacion());
        paciente.setFechaNacimiento(dto.getFechaNacimiento());
        paciente.setTieneAlergias(dto.getTieneAlergias());
        paciente.setListaAlergias(dto.getListaAlergias());
        paciente.setTelefono(dto.getTelefono());
        paciente.setDireccion(dto.getDireccion());
        paciente.setUsuario(usuario); // ✅ email ya está en Usuario

        pacienteRepo.save(paciente);
    }
}
