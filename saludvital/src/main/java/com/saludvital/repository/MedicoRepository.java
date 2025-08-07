package com.saludvital.repository;

import com.saludvital.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    // 🔍 Buscar un médico por el username del usuario asociado
    Optional<Medico> findByUsuarioUsername(String username);
}
