package com.activaapp.recordatorio.controller;

import com.activaapp.common.api.NotFoundException;
import com.activaapp.common.security.UsuarioPrincipal;
import com.activaapp.recordatorio.dto.ActualizarEstadoHabitoRequest;
import com.activaapp.recordatorio.dto.ActualizarEstadoRecordatorioRequest;
import com.activaapp.recordatorio.dto.ActualizarPreferenciaNotificacionRequest;
import com.activaapp.recordatorio.dto.CrearRecordatorioRequest;
import com.activaapp.recordatorio.dto.NotificacionEnviadaResponse;
import com.activaapp.recordatorio.dto.PreferenciaHabitoResponse;
import com.activaapp.recordatorio.dto.PreferenciaNotificacionResponse;
import com.activaapp.recordatorio.dto.RecordatorioResponse;
import com.activaapp.recordatorio.service.HabitoLecturaService;
import com.activaapp.recordatorio.service.HistorialNotificacionService;
import com.activaapp.recordatorio.service.PreferenciaNotificacionService;
import com.activaapp.recordatorio.service.RecordatorioService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/recordatorios")
public class RecordatorioController {

    private final RecordatorioService recordatorioService;
    private final PreferenciaNotificacionService preferenciaService;
    private final HistorialNotificacionService historialService;
    private final HabitoLecturaService habitoLecturaService;

    public RecordatorioController(RecordatorioService recordatorioService,
                                  PreferenciaNotificacionService preferenciaService,
                                  HistorialNotificacionService historialService,
                                  HabitoLecturaService habitoLecturaService) {
        this.recordatorioService = recordatorioService;
        this.preferenciaService = preferenciaService;
        this.historialService = historialService;
        this.habitoLecturaService = habitoLecturaService;
    }

    @GetMapping
    public ResponseEntity<List<RecordatorioResponse>> listar(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @RequestParam(name = "habito_id", required = false) Long habitoId) {
        List<RecordatorioResponse> respuesta = habitoId == null
                ? recordatorioService.listarPorUsuario(principal.getId())
                : recordatorioService.listarPorHabito(principal.getId(), habitoId);
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping
    public ResponseEntity<RecordatorioResponse> crear(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody CrearRecordatorioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recordatorioService.crear(principal.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecordatorioResponse> actualizar(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody CrearRecordatorioRequest request) {
        return ResponseEntity.ok(recordatorioService.actualizar(principal.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@AuthenticationPrincipal UsuarioPrincipal principal,
                                         @PathVariable Long id) {
        recordatorioService.eliminar(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoRecordatorioRequest request) {
        preferenciaService.actualizarEstadoRecordatorio(principal.getId(), id, request);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/habitos/{habitoId}/estado")
    public ResponseEntity<PreferenciaHabitoResponse> cambiarEstadoHabito(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable Long habitoId,
            @Valid @RequestBody ActualizarEstadoHabitoRequest request) {
        if (!habitoLecturaService.perteneceAlUsuario(habitoId, principal.getId())) {
            throw new NotFoundException("Hábito no encontrado.");
        }
        return ResponseEntity.ok(preferenciaService.actualizarPreferenciaHabito(principal.getId(), habitoId, request));
    }

    @GetMapping("/preferencias")
    public ResponseEntity<PreferenciaNotificacionResponse> obtenerPreferencias(
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(preferenciaService.obtenerPreferencias(principal.getId()));
    }

    @PutMapping("/preferencias")
    public ResponseEntity<PreferenciaNotificacionResponse> actualizarPreferencias(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody ActualizarPreferenciaNotificacionRequest request) {
        return ResponseEntity.ok(preferenciaService.actualizarPreferencias(principal.getId(), request));
    }

    @GetMapping("/historial")
    public ResponseEntity<List<NotificacionEnviadaResponse>> historial(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(historialService.listar(principal.getId(), desde, hasta));
    }
}
