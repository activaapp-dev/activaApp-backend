package com.activaapp.recordatorio.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HabitoLecturaService {

    private final JdbcTemplate jdbcTemplate;

    public HabitoLecturaService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public boolean perteneceAlUsuario(Long habitoId, Long usuarioId) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM habitos "
                        + "WHERE id = ? AND usuario_id = ? AND activo = TRUE AND eliminado_en IS NULL",
                Integer.class, habitoId, usuarioId);
        return total != null && total > 0;
    }
}
