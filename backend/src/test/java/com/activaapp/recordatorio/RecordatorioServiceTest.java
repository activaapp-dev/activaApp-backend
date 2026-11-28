package com.activaapp.recordatorio;

import com.activaapp.recordatorio.dto.CrearRecordatorioRequest;
import com.activaapp.recordatorio.dto.RecordatorioResponse;
import com.activaapp.recordatorio.repository.RecordatorioRepository;
import com.activaapp.recordatorio.service.RecordatorioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class RecordatorioServiceTest {

    @Autowired
    private RecordatorioService recordatorioService;

    @Autowired
    private RecordatorioRepository recordatorioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long usuarioId;
    private Long habitoId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM recordatorios");
        jdbcTemplate.update("DELETE FROM habitos");
        jdbcTemplate.update("DELETE FROM usuarios");

        String passwordHash = passwordEncoder.encode("Secreta123");
        jdbcTemplate.update(
                "INSERT INTO usuarios (nombre_completo, email, password_hash, rol, estado, intentos_fallidos, created_at, updated_at) " +
                        "VALUES (?, ?, ?, 'ESTUDIANTE', 'ACTIVO', 0, NOW(), NOW())",
                "Ana Pérez", "ana@correo.com", passwordHash);
        usuarioId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM usuarios WHERE email = 'ana@correo.com'", Long.class);

        jdbcTemplate.update(
                "INSERT INTO habitos (usuario_id, nombre, nombre_normalizado, categoria, frecuencia, dias_semana, duracion_dias, activo, created_at, updated_at) " +
                        "VALUES (?, 'Caminar 20 min', 'caminar 20 min', 'ACTIVIDAD_FISICA', 'SEMANAL', '1,3,5', 30, TRUE, NOW(), NOW())",
                usuarioId);
        habitoId = jdbcTemplate.queryForObject(
                "SELECT MAX(id) FROM habitos WHERE usuario_id = ?", Long.class, usuarioId);
    }

    @Test
    void crearRecordatorioValidoRetornaRespuesta() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                habitoId, "Hora de caminar", "20:30", "1,2,3,4,5", true);

        RecordatorioResponse response = recordatorioService.crear(usuarioId, request);

        assertThat(response.id()).isNotNull();
        assertThat(response.habitoId()).isEqualTo(habitoId);
        assertThat(response.mensaje()).isEqualTo("Hora de caminar");
        assertThat(response.hora()).isEqualTo("20:30");
        assertThat(response.diasSemana()).isEqualTo("1,2,3,4,5");
        assertThat(response.activo()).isTrue();
    }

    @Test
    void crearRecordatorioSinActivoPorDefectoEsActivo() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                habitoId, "Hora de caminar", "07:00", "1,2,3,4,5,6,7", null);

        RecordatorioResponse response = recordatorioService.crear(usuarioId, request);

        assertThat(response.activo()).isTrue();
    }
    @Test
    void actualizarRecordatorioPropio() {
        RecordatorioResponse creado = recordatorioService.crear(usuarioId,
                new CrearRecordatorioRequest(habitoId, "Hora de caminar", "20:30", "1,2,3,4,5", true));

        RecordatorioResponse actualizado = recordatorioService.actualizar(usuarioId, creado.id(),
                new CrearRecordatorioRequest(habitoId, "Hora de desayunar", "08:00", "1,2,3", false));

        assertThat(actualizado.mensaje()).isEqualTo("Hora de desayunar");
        assertThat(actualizado.hora()).isEqualTo("08:00");
        assertThat(actualizado.diasSemana()).isEqualTo("1,2,3");
        assertThat(actualizado.activo()).isFalse();
    }

    @Test
    void actualizarRecordatorioDeOtroUsuarioFalla() {
        RecordatorioResponse creado = recordatorioService.crear(usuarioId,
                new CrearRecordatorioRequest(habitoId, "Hora de caminar", "20:30", "1,2,3,4,5", true));

        assertThatThrownBy(() -> recordatorioService.actualizar(999L, creado.id(),
                new CrearRecordatorioRequest(habitoId, "X", "08:00", "1", true)))
                .isInstanceOf(com.activaapp.common.api.NotFoundException.class);
    }

    @Test
    void eliminarRecordatorioPropio() {
        RecordatorioResponse creado = recordatorioService.crear(usuarioId,
                new CrearRecordatorioRequest(habitoId, "Hora de caminar", "20:30", "1,2,3,4,5", true));

        recordatorioService.eliminar(usuarioId, creado.id());

        assertThat(recordatorioRepository.findById(creado.id())).isEmpty();
    }

    @Test
    void listarPorUsuarioDevuelveSoloDelUsuario() {
        recordatorioService.crear(usuarioId,
                new CrearRecordatorioRequest(habitoId, "Hora de caminar", "20:30", "1,2,3,4,5", true));

        List<RecordatorioResponse> lista = recordatorioService.listarPorUsuario(usuarioId);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).mensaje()).isEqualTo("Hora de caminar");
    }

    @Test
    void listarPorHabitoDevuelveSoloDelHábitoYUsuario() {
        recordatorioService.crear(usuarioId,
                new CrearRecordatorioRequest(habitoId, "Hora de caminar", "20:30", "1,2,3,4,5", true));

        List<RecordatorioResponse> lista = recordatorioService.listarPorHabito(usuarioId, habitoId);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).mensaje()).isEqualTo("Hora de caminar");
    }
}
