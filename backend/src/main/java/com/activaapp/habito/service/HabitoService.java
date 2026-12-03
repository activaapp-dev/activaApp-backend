package com.activaapp.habito.service;

import com.activaapp.common.api.BadRequestException;
import com.activaapp.common.api.ConflictException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.habito.dto.HabitoCreadoResponse;
import com.activaapp.habito.dto.HabitoRequest;
import com.activaapp.habito.dto.HabitoResponse;
import com.activaapp.habito.dto.RegistroResponse;
import com.activaapp.habito.entity.Frecuencia;
import com.activaapp.habito.entity.Habito;
import com.activaapp.habito.entity.HabitoProgramacion;
import com.activaapp.habito.entity.RegistroHabito;
import com.activaapp.habito.repository.HabitoProgramacionRepository;
import com.activaapp.habito.repository.HabitoRepository;
import com.activaapp.habito.repository.RegistroHabitoRepository;
import com.activaapp.usuario.entity.Usuario;
import com.activaapp.usuario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HabitoService {

    private static final String MSG_CREADO = "Hábito creado exitosamente.";
    private static final String MSG_DUPLICADO = "Ya tienes un hábito con ese nombre.";

    private final HabitoRepository habitoRepository;
    private final HabitoProgramacionRepository habitoProgramacionRepository;
    private final RegistroHabitoRepository registroHabitoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    public HabitoService(HabitoRepository habitoRepository,
                         HabitoProgramacionRepository habitoProgramacionRepository,
                         RegistroHabitoRepository registroHabitoRepository,
                         UsuarioRepository usuarioRepository,
                         Clock clock) {
        this.habitoRepository = habitoRepository;
        this.habitoProgramacionRepository = habitoProgramacionRepository;
        this.registroHabitoRepository = registroHabitoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<HabitoResponse> listar(Long usuarioId) {
        LocalDate hoy = LocalDate.now(clock);
        List<Habito> habitos = habitoRepository.findActivosByUsuarioId(usuarioId);
        Set<Long> cumplidosHoy = new HashSet<>(registroHabitoRepository
                .findHabitoIdsCumplidosByUsuarioIdAndFecha(usuarioId, hoy));
        return habitos.stream()
                .map(h -> toResponse(h, cumplidosHoy.contains(h.getId())))
                .toList();
    }

    @Transactional
    public HabitoCreadoResponse crear(Long usuarioId, HabitoRequest request) {
        String nombre = normalizarNombre(request.nombre());
        String nombreNormalizado = nombre.toLowerCase();
        String diasSemana = normalizarDias(request.frecuencia(), request.diasSemana());
        validarDuracion(request.duracionDias());

        if (habitoRepository.existsActivoByUsuarioIdAndNombreNormalizado(usuarioId, nombreNormalizado)) {
            throw new ConflictException("HABITO_DUPLICADO", MSG_DUPLICADO);
        }

        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        LocalDate hoy = LocalDate.now(clock);

        Habito habito = new Habito();
        habito.setUsuario(usuario);
        habito.setNombre(nombre);
        habito.setNombreNormalizado(nombreNormalizado);
        habito.setCategoria(request.categoria());
        habito.setFrecuencia(request.frecuencia());
        habito.setDiasSemana(diasSemana);
        habito.setDuracionDias(request.duracionDias());
        habito.setActivo(true);
        Habito guardado = habitoRepository.save(habito);

        HabitoProgramacion programacion = new HabitoProgramacion();
        programacion.setHabito(guardado);
        programacion.setFrecuencia(request.frecuencia());
        programacion.setDiasSemana(diasSemana);
        programacion.setVigenteDesde(hoy);
        habitoProgramacionRepository.save(programacion);

        return new HabitoCreadoResponse(MSG_CREADO, toResponse(guardado, false));
    }

    @Transactional
    public RegistroResponse registrarCumplimiento(Long usuarioId, Long habitoId, LocalDate fecha, boolean cumplido) {
        LocalDate hoy = LocalDate.now(clock);
        if (fecha == null || fecha.isBefore(hoy.minusMonths(6)) || fecha.isAfter(hoy)) {
            throw new BadRequestException("FECHA_FUERA_RANGO",
                    "La fecha debe estar dentro de los últimos 6 meses.");
        }

        Habito habito = habitoRepository.findActivoByIdAndUsuarioId(habitoId, usuarioId)
                .orElseThrow(() -> new NotFoundException("Hábito no encontrado."));

        RegistroHabito registro = registroHabitoRepository.findByHabitoIdAndFecha(habitoId, fecha)
                .orElseGet(() -> {
                    RegistroHabito nuevo = new RegistroHabito();
                    nuevo.setHabito(habito);
                    nuevo.setUsuario(habito.getUsuario());
                    nuevo.setFecha(fecha);
                    return nuevo;
                });
        registro.setCumplido(cumplido);
        registro.setRegistradoEn(LocalDateTime.now(clock));
        registroHabitoRepository.save(registro);

        return new RegistroResponse(habitoId, fecha, cumplido);
    }

    private String normalizarNombre(String nombre) {
        if (nombre == null) {
            throw new BadRequestException("VALIDACION", "El nombre es obligatorio.");
        }
        String normalizado = nombre.trim().replaceAll("\\s+", " ");
        if (normalizado.isBlank()) {
            throw new BadRequestException("VALIDACION", "El nombre es obligatorio.");
        }
        return normalizado;
    }

    private void validarDuracion(Integer duracionDias) {
        if (duracionDias != null && duracionDias <= 0) {
            throw new BadRequestException("VALIDACION", "La duración debe ser mayor a 0.");
        }
    }

    private String normalizarDias(Frecuencia frecuencia, String diasSemana) {
        if (frecuencia == null) {
            throw new BadRequestException("VALIDACION", "La frecuencia es obligatoria.");
        }
        String valor = diasSemana == null ? "" : diasSemana.trim();
        if (frecuencia == Frecuencia.DIARIA) {
            if (!valor.isEmpty()) {
                throw new BadRequestException("FRECUENCIA_INVALIDA",
                        "Un hábito diario no debe incluir dias_semana.");
            }
            return "";
        }
        if (valor.isEmpty()) {
            throw new BadRequestException("FRECUENCIA_INVALIDA",
                    "Un hábito semanal debe incluir dias_semana.");
        }
        List<Integer> dias;
        try {
            dias = java.util.Arrays.stream(valor.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Integer::parseInt)
                    .toList();
        } catch (NumberFormatException ex) {
            throw new BadRequestException("FRECUENCIA_INVALIDA", "dias_semana no es válido.");
        }
        if (dias.isEmpty()) {
            throw new BadRequestException("FRECUENCIA_INVALIDA",
                    "Un hábito semanal debe incluir dias_semana.");
        }
        Set<Integer> unicos = new HashSet<>(dias);
        if (unicos.size() != dias.size()) {
            throw new BadRequestException("FRECUENCIA_INVALIDA",
                    "dias_semana no debe contener días duplicados.");
        }
        for (int i = 0; i < dias.size(); i++) {
            int dia = dias.get(i);
            if (dia < 1 || dia > 7) {
                throw new BadRequestException("FRECUENCIA_INVALIDA",
                        "dias_semana debe contener valores ISO entre 1 y 7.");
            }
            if (i > 0 && dias.get(i - 1) >= dia) {
                throw new BadRequestException("FRECUENCIA_INVALIDA",
                        "dias_semana debe estar ordenado y sin duplicados.");
            }
        }
        return dias.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private HabitoResponse toResponse(Habito habito, boolean cumplidoHoy) {
        return new HabitoResponse(
                habito.getId(),
                habito.getNombre(),
                habito.getCategoria(),
                habito.getFrecuencia(),
                habito.getDiasSemana(),
                habito.getDuracionDias(),
                habito.isActivo(),
                cumplidoHoy
        );
    }
}
