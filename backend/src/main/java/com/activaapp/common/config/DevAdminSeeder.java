package com.activaapp.common.config;

import com.activaapp.common.util.EmailNormalizer;
import com.activaapp.usuario.entity.EstadoUsuario;
import com.activaapp.usuario.entity.Rol;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.seed.admin", havingValue = "true")
public class DevAdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevAdminSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    public DevAdminSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          AppProperties properties) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String email = EmailNormalizer.normalize(properties.getSeed().getAdminEmail());
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setNombreCompleto("Administrador ActivaApp");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(properties.getSeed().getAdminPassword()));
        admin.setRol(Rol.ADMINISTRADOR);
        admin.setEstado(EstadoUsuario.ACTIVO);
        usuarioRepository.save(admin);
        log.info("Usuario administrador de desarrollo creado: {}", email);
    }
}
