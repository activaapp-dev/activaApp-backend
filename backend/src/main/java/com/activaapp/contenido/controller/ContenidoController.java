package com.activaapp.contenido.controller;

import com.activaapp.common.api.ErrorResponse;
import com.activaapp.contenido.dto.ContenidoDetalle;
import com.activaapp.contenido.dto.ContenidoListado;
import com.activaapp.contenido.dto.ContenidoMotivacional;
import com.activaapp.contenido.dto.PaginaResponse;
import com.activaapp.contenido.service.ContenidoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/v1/contenidos")
public class ContenidoController {

    private static final ZoneId ZONA_BOGOTA = ZoneId.of("America/Bogota");

    private final ContenidoService contenidoService;

    public ContenidoController(ContenidoService contenidoService) {
        this.contenidoService = contenidoService;
    }

    @GetMapping
    public PaginaResponse<ContenidoListado> listar(
            @RequestParam(name = "categoria_id", required = false) String categoriaId,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return contenidoService.listar(categoriaId, q, page, size);
    }

    @GetMapping("/motivacional")
    public ContenidoMotivacional motivacional() {
        return contenidoService.motivacional(LocalDate.now(ZONA_BOGOTA));
    }

    @GetMapping("/{id}")
    public ContenidoDetalle detalle(@PathVariable String id) {
        return contenidoService.detalle(id);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> mongoNoDisponible(DataAccessException ex,
                                                            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ErrorResponse.of("MONGO_NO_DISPONIBLE", "MongoDB no disponible.",
                        List.of(), request.getRequestURI()));
    }
}
