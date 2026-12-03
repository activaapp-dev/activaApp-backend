package com.activaapp.habito.controller;

import com.activaapp.common.security.UsuarioPrincipal;
import com.activaapp.habito.dto.HabitoCreadoResponse;
import com.activaapp.habito.dto.HabitoRequest;
import com.activaapp.habito.dto.HabitoResponse;
import com.activaapp.habito.dto.RegistroRequest;
import com.activaapp.habito.dto.RegistroResponse;
import com.activaapp.habito.service.HabitoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/habitos")
public class HabitoController {

    private final HabitoService habitoService;

    public HabitoController(HabitoService habitoService) {
        this.habitoService = habitoService;
    }

    @GetMapping
    public List<HabitoResponse> listar(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return habitoService.listar(principal.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HabitoCreadoResponse crear(@AuthenticationPrincipal UsuarioPrincipal principal,
                                      @Valid @RequestBody HabitoRequest request) {
        return habitoService.crear(principal.getId(), request);
    }

    @PutMapping("/{id}/registros/{fecha}")
    public RegistroResponse registrarCumplimiento(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable Long id,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Valid @RequestBody RegistroRequest request) {
        return habitoService.registrarCumplimiento(principal.getId(), id, fecha, request.cumplido());
    }
}
