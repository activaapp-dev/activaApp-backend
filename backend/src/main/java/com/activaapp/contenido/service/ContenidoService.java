package com.activaapp.contenido.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.contenido.dto.ContenidoDetalle;
import com.activaapp.contenido.dto.ContenidoListado;
import com.activaapp.contenido.dto.ContenidoMotivacional;
import com.activaapp.contenido.dto.PaginaResponse;
import com.activaapp.contenido.entity.Microcontenido;
import com.activaapp.contenido.repository.CategoriaRepository;
import com.activaapp.contenido.repository.MicrocontenidoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;

@Service
public class ContenidoService {

    private static final int MAX_SIZE = 50;
    private static final String TIPO_FRASE = "frase";
    private static final String FALLBACK_TITULO = "Motivación del día";
    private static final String FALLBACK_CUERPO = "Cada pequeño paso cuenta. Mantén tu rutina de estudio.";
    private static final ZoneId ZONA_BOGOTA = ZoneId.of("America/Bogota");

    private final MicrocontenidoRepository microcontenidoRepository;
    private final CategoriaRepository categoriaRepository;

    public ContenidoService(MicrocontenidoRepository microcontenidoRepository,
                            CategoriaRepository categoriaRepository) {
        this.microcontenidoRepository = microcontenidoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public PaginaResponse<ContenidoListado> listar(String categoriaId, String q, int page, int size) {
        int[] paginacion = validarPaginacion(page, size);
        String categoria = normalizar(categoriaId);
        String busqueda = normalizar(q);

        if (categoria != null && !categoriaRepository.existsByIdCategoriaAndActivoTrue(categoria)) {
            throw new BadRequestException("CATEGORIA_INVALIDA", "La categoría indicada no existe.");
        }

        Pageable pageable = PageRequest.of(paginacion[0], paginacion[1],
                Sort.by(Sort.Direction.DESC, "publicadoEn"));
        Page<Microcontenido> resultados;
        if (busqueda == null && categoria == null) {
            resultados = microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrue(pageable);
        } else if (busqueda == null) {
            resultados = microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrueAndCategoriaId(
                    categoria, pageable);
        } else if (categoria == null) {
            resultados = microcontenidoRepository.buscarPorTexto(busqueda, pageable);
        } else {
            resultados = microcontenidoRepository.buscarPorTextoYCategoria(busqueda, categoria, pageable);
        }

        return toPagina(resultados);
    }

    public PaginaResponse<ContenidoListado> listarPorIds(Collection<String> ids, int page, int size) {
        int[] paginacion = validarPaginacion(page, size);
        if (ids == null || ids.isEmpty()) {
            return new PaginaResponse<>(List.of(), paginacion[0], paginacion[1], 0, 0);
        }
        Pageable pageable = PageRequest.of(paginacion[0], paginacion[1],
                Sort.by(Sort.Direction.DESC, "publicadoEn"));
        Page<Microcontenido> resultados = microcontenidoRepository
                .findByIdInAndActivoTrueAndVisibleEstudiantesTrue(ids, pageable);
        return toPagina(resultados);
    }

    public ContenidoDetalle detalle(String id) {
        String contenidoId = normalizar(id);
        if (contenidoId == null) {
            throw new BadRequestException("ID_INVALIDO", "El identificador del contenido es obligatorio.");
        }
        Microcontenido contenido = microcontenidoRepository
                .findByIdAndActivoTrueAndVisibleEstudiantesTrue(contenidoId)
                .orElseThrow(() -> new NotFoundException("El contenido no existe o no está disponible."));
        return new ContenidoDetalle(
                contenido.getId(), contenido.getTitulo(), contenido.getCuerpo(), contenido.getTipo(),
                contenido.getCategoriaId(), contenido.getCategoriaNombre(), contenido.getFuente(),
                contenido.getPublicadoEn(), contenido.getTags(), contenido.getUrlMedia());
    }

    public ContenidoMotivacional motivacional(LocalDate fecha) {
        LocalDate fechaReferencia = fecha != null ? fecha : LocalDate.now(ZONA_BOGOTA);
        try {
            List<Microcontenido> frases = microcontenidoRepository
                    .findByActivoTrueAndVisibleEstudiantesTrueAndTipo(
                            TIPO_FRASE, Sort.by(Sort.Direction.ASC, "publicadoEn"));
            if (frases == null || frases.isEmpty()) {
                return fallback();
            }
            Microcontenido frase = frases.get(Math.floorMod(fechaReferencia.toEpochDay(), frases.size()));
            return new ContenidoMotivacional(
                    frase.getId(), frase.getTitulo(), frase.getCuerpo(), frase.getFuente());
        } catch (DataAccessException e) {
            return fallback();
        }
    }

    private ContenidoMotivacional fallback() {
        return new ContenidoMotivacional(null, FALLBACK_TITULO, FALLBACK_CUERPO, null);
    }

    private PaginaResponse<ContenidoListado> toPagina(Page<Microcontenido> resultados) {
        List<ContenidoListado> items = resultados.getContent().stream()
                .map(this::toListado)
                .toList();
        return new PaginaResponse<>(items, resultados.getNumber(), resultados.getSize(),
                resultados.getTotalElements(), resultados.getTotalPages());
    }

    private int[] validarPaginacion(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("PAGINACION_INVALIDA", "La página debe ser mayor o igual a cero.");
        }
        if (size < 1) {
            throw new BadRequestException("PAGINACION_INVALIDA", "El tamaño debe ser mayor a cero.");
        }
        return new int[]{page, Math.min(size, MAX_SIZE)};
    }

    private ContenidoListado toListado(Microcontenido contenido) {
        return new ContenidoListado(
                contenido.getId(), contenido.getTitulo(), contenido.getCuerpo(), contenido.getTipo(),
                contenido.getCategoriaId(), contenido.getCategoriaNombre(), contenido.getFuente(),
                contenido.getPublicadoEn());
    }

    private String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
