package com.saludvital.service;

import com.saludvital.model.Medico;
import com.saludvital.repository.MedicoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository medicoRepository;

    // ✅ Lista todos los médicos
    public List<Medico> listarTodos() {
        return medicoRepository.findAll();
    }

    // ✅ Devuelve directamente el médico o lanza excepción si no existe
    public Medico obtenerPorId(Long id) {
        return medicoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Médico no encontrado con ID: " + id));
    }

    // ✅ Guarda un nuevo médico
    public Medico guardar(Medico medico) {
        return medicoRepository.save(medico);
    }

    // ✅ Actualiza un médico existente
    public Medico actualizar(Long id, Medico medicoActualizado) {
        Medico medico = obtenerPorId(id);
        medico.setNombre(medicoActualizado.getNombre());
        medico.setEspecialidad(medicoActualizado.getEspecialidad());
        return medicoRepository.save(medico);
    }

    // ✅ Elimina un médico por ID
    public void eliminar(Long id) {
        medicoRepository.deleteById(id);
    }

    // ✅ Buscar médico por nombre de usuario
    public Medico buscarPorUsuarioUsername(String username) {
        return medicoRepository.findByUsuarioUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("Médico no encontrado para el usuario: " + username));
    }
}
