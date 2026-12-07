package com.activaapp.contenido.service;

import com.activaapp.common.api.ApiException;
import com.activaapp.contenido.dto.ContenidoListado;
import com.activaapp.contenido.dto.PaginaResponse;
import com.activaapp.contenido.entity.ContenidoVisto;
import com.activaapp.contenido.entity.ContenidoVistoId;
import com.activaapp.contenido.repository.ContenidoVistoRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ContenidoVistoService {

    private static final String BASE_DATOS_NO_DISPONIBLE = "BASE_DATOS_NO_DISPONIBLE";

    private final ContenidoVistoRepository contenidoVistoRepository;
    private final ContenidoService contenidoService;
    private final Clock clock;

    public ContenidoVistoService(ContenidoVistoRepository contenidoVistoRepository,
                                 ContenidoService contenidoService,
                                 Clock clock) {
        this.contenidoVistoRepository = contenidoVistoRepository;
        this.contenidoService = contenidoService;
        this.clock = clock;
    }

    @Transactional
    public void marcarFavorito(Long usuarioId, String contenidoId) {
        contenidoService.detalle(contenidoId);
        ContenidoVistoId id = new ContenidoVistoId(usuarioId, contenidoId);
        try {
            ContenidoVisto registro = contenidoVistoRepository.findById(id)
                    .orElseGet(() -> new ContenidoVisto(usuarioId, contenidoId));
            if (!registro.isFavorito()) {
                registro.setFavorito(true);
                registro.setFavoritoEn(LocalDateTime.now(clock));
                contenidoVistoRepository.save(registro);
            }
        } catch (DataAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, BASE_DATOS_NO_DISPONIBLE,
                    "No fue posible guardar el favorito.");
        }
    }

    @Transactional
    public void desmarcarFavorito(Long usuarioId, String contenidoId) {
        contenidoService.detalle(contenidoId);
        ContenidoVistoId id = new ContenidoVistoId(usuarioId, contenidoId);
        try {
            Optional<ContenidoVisto> encontrado = contenidoVistoRepository.findById(id);
            if (encontrado.isEmpty() || !encontrado.get().isFavorito()) {
                return;
            }
            ContenidoVisto registro = encontrado.get();
            registro.setFavorito(false);
            registro.setFavoritoEn(null);
            contenidoVistoRepository.save(registro);
        } catch (DataAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, BASE_DATOS_NO_DISPONIBLE,
                    "No fue posible quitar el favorito.");
        }
    }

    @Transactional
    public void marcarVisto(Long usuarioId, String contenidoId) {
        contenidoService.detalle(contenidoId);
        ContenidoVistoId id = new ContenidoVistoId(usuarioId, contenidoId);
        try {
            ContenidoVisto registro = contenidoVistoRepository.findById(id)
                    .orElseGet(() -> new ContenidoVisto(usuarioId, contenidoId));
            registro.setVistoEn(LocalDateTime.now(clock));
            contenidoVistoRepository.save(registro);
        } catch (DataAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, BASE_DATOS_NO_DISPONIBLE,
                    "No fue posible guardar el visto.");
        }
    }

    @Transactional
    public void desmarcarVisto(Long usuarioId, String contenidoId) {
        contenidoService.detalle(contenidoId);
        ContenidoVistoId id = new ContenidoVistoId(usuarioId, contenidoId);
        try {
            Optional<ContenidoVisto> encontrado = contenidoVistoRepository.findById(id);
            if (encontrado.isEmpty() || encontrado.get().getVistoEn() == null) {
                return;
            }
            ContenidoVisto registro = encontrado.get();
            registro.setVistoEn(null);
            contenidoVistoRepository.save(registro);
        } catch (DataAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, BASE_DATOS_NO_DISPONIBLE,
                    "No fue posible quitar el visto.");
        }
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ContenidoListado> listarVistos(Long usuarioId, int page, int size) {
        List<String> contenidoIds;
        try {
            contenidoIds = contenidoVistoRepository.findContenidoIdsByUsuarioIdAndVistoEnIsNotNull(usuarioId);
        } catch (DataAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, BASE_DATOS_NO_DISPONIBLE,
                    "No fue posible cargar los vistos.");
        }
        return contenidoService.listarPorIds(contenidoIds, page, size);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ContenidoListado> listarFavoritos(Long usuarioId, int page, int size) {
        List<String> contenidoIds;
        try {
            contenidoIds = contenidoVistoRepository.findContenidoIdsByUsuarioIdAndFavoritoTrue(usuarioId);
        } catch (DataAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, BASE_DATOS_NO_DISPONIBLE,
                    "No fue posible cargar los favoritos.");
        }
        if (contenidoIds.isEmpty()) {
            return contenidoService.listarPorIds(List.of(), page, size);
        }
        return contenidoService.listarPorIds(contenidoIds, page, size);
    }
}
