package com.saludvital;

import com.saludvital.model.Rol;
import com.saludvital.model.Usuario;
import com.saludvital.repository.RolRepository;
import com.saludvital.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@SpringBootApplication
public class SaludvitalApplication {

    public static void main(String[] args) {
        SpringApplication.run(SaludvitalApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(UsuarioRepository usuarioRepo, RolRepository rolRepo, PasswordEncoder encoder) {
        return args -> {
            // Crear roles si no existen
            if (rolRepo.findByNombre("ROLE_ADMIN").isEmpty()) {
                rolRepo.save(new Rol(null, "ROLE_ADMIN"));
                rolRepo.save(new Rol(null, "ROLE_MEDICO"));
                rolRepo.save(new Rol(null, "ROLE_PACIENTE"));
            }

            // Crear usuario admin si no existe
            if (usuarioRepo.findByUsername("admin").isEmpty()) {
                Rol rolAdmin = rolRepo.findByNombre("ROLE_ADMIN")
                        .orElseThrow(() -> new RuntimeException("Rol ROLE_ADMIN no encontrado"));

                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setEmail("admin@saludvital.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRoles(Set.of(rolAdmin));
                usuarioRepo.save(admin);
            }
        };
    }
}
