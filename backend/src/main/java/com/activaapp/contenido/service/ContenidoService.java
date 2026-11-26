package com.activaapp.contenido.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.contenido.dto.ContenidoDetalle;
import com.activaapp.contenido.dto.ContenidoListado;
import com.activaapp.contenido.dto.PaginaResponse;
import com.activaapp.contenido.entity.Microcontenido;
import com.activaapp.contenido.repository.CategoriaRepository;
import com.activaapp.contenido.repository.MicrocontenidoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContenidoService {

    private static final int MAX_SIZE = 50;

    private final MicrocontenidoRepository microcontenidoRepository;
    private final CategoriaRepository categoriaRepository;

    public ContenidoService(MicrocontenidoRepository microcontenidoRepository,
                            CategoriaRepository categoriaRepository) {
        this.microcontenidoRepository = microcontenidoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public PaginaResponse<ContenidoListado> listar(String categoriaId, String q, int page, int size) {
        if (page < 0) {
            throw new BadRequestException("PAGINACION_INVALIDA", "La página debe ser mayor o igual a cero.");
        }
        if (size < 1) {
            throw new BadRequestException("PAGINACION_INVALIDA", "El tamaño debe ser mayor a cero.");
        }
        int pageSize = Math.min(size, MAX_SIZE);
        String categoria = normalizar(categoriaId);
        String busqueda = normalizar(q);

        if (categoria != null && !categoriaRepository.existsByIdCategoriaAndActivoTrue(categoria)) {
            throw new BadRequestException("CATEGORIA_INVALIDA", "La categoría indicada no existe.");
        }

        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "publicadoEn"));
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

        List<ContenidoListado> items = resultados.getContent().stream()
                .map(this::toListado)
                .toList();
        return new PaginaResponse<>(items, resultados.getNumber(), resultados.getSize(),
                resultados.getTotalElements(), resultados.getTotalPages());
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
