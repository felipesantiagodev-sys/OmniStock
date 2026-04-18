package com.projeto.omnistock.config;

import com.projeto.omnistock.model.Perfil;
import com.projeto.omnistock.model.Usuario;
import com.projeto.omnistock.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class DataInitializer {

    @Bean
    CommandLineRunner initDevData(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarioRepository.findByLogin("admin").isEmpty()) {
                var admin = new Usuario();
                admin.setLogin("admin");
                admin.setSenha(passwordEncoder.encode("admin123"));
                admin.setPerfil(Perfil.ADMIN);
                usuarioRepository.save(admin);
                System.out.println("[DEV] Admin user created: admin / admin123");
            }
        };
    }
}
