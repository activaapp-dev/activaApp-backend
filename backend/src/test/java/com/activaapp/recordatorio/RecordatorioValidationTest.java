package com.activaapp.recordatorio;

import com.activaapp.recordatorio.dto.ActualizarPreferenciaNotificacionRequest;
import com.activaapp.recordatorio.dto.CrearRecordatorioRequest;
import com.activaapp.recordatorio.entity.PreferenciaHabitoNotificacion;
import com.activaapp.recordatorio.entity.PreferenciaNotificacion;
import com.activaapp.recordatorio.entity.PushSubscription;
import com.activaapp.recordatorio.entity.Recordatorio;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RecordatorioValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void recordatorioValidoNoTieneViolaciones() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "Hora de caminar", "20:30", "1,2,3,4,5", true);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void recordatorioDiarioAceptaTodosLosDias() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "Hora de caminar", "07:00", "1,2,3,4,5,6,7", true);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void habitoIdFaltanteEsObligatorio() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                null, "Hora de caminar", "20:30", "1,2,3,4,5", true);

        assertThat(messages(request)).contains("Este campo es obligatorio.");
    }

    @Test
    void mensajeVacioEsObligatorio() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "", "20:30", "1,2,3,4,5", true);

        assertThat(messages(request)).contains("Este campo es obligatorio.");
    }

    @Test
    void mensajeMayorA140CaracteresSeRechaza() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "a".repeat(141), "20:30", "1,2,3,4,5", true);

        assertThat(messages(request))
                .contains("El mensaje no puede superar los 140 caracteres.");
    }

    @Test
    void horaInvalidaSeRechaza() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "Hora de caminar", "25:30", "1,2,3,4,5", true);

        assertThat(messages(request))
                .contains("Ingresa una hora válida en formato HH:MM.");
    }

    @Test
    void horaConMinutosFueraDeRangoSeRechaza() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "Hora de caminar", "12:60", "1,2,3,4,5", true);

        assertThat(messages(request))
                .contains("Ingresa una hora válida en formato HH:MM.");
    }

    @Test
    void diasVaciosSeRechazan() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "Hora de caminar", "20:30", "", true);

        assertThat(messages(request)).contains("Selecciona al menos un día.");
    }

    @Test
    void diaFueraDeRangoSeRechaza() {
        CrearRecordatorioRequest request = new CrearRecordatorioRequest(
                1L, "Hora de caminar", "20:30", "1,8", true);

        assertThat(messages(request)).contains("Selecciona al menos un día.");
    }

    @Test
    void limiteDiarioDefaultEsCinco() {
        PreferenciaNotificacion preferencia = new PreferenciaNotificacion();

        assertThat(preferencia.getLimiteDiario()).isEqualTo(5);
        assertThat(preferencia.isNotificacionesActivas()).isTrue();
    }

    @Test
    void limiteDiarioFueraDeRangoSeRechaza() {
        ActualizarPreferenciaNotificacionRequest fueraDeRango =
                new ActualizarPreferenciaNotificacionRequest(null, 11);
        ActualizarPreferenciaNotificacionRequest bajoCero =
                new ActualizarPreferenciaNotificacionRequest(null, 0);

        assertThat(messages(fueraDeRango))
                .contains("El límite debe estar entre 1 y 10.");
        assertThat(messages(bajoCero))
                .contains("El límite debe estar entre 1 y 10.");
    }

    @Test
    void limiteDiarioDentroDeRangoSeAcepta() {
        ActualizarPreferenciaNotificacionRequest request =
                new ActualizarPreferenciaNotificacionRequest(true, 10);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void entidadesActivasPorDefecto() {
        Recordatorio recordatorio = new Recordatorio();
        PreferenciaHabitoNotificacion preferenciaHabito = new PreferenciaHabitoNotificacion();
        PushSubscription suscripcion = new PushSubscription();

        assertThat(recordatorio.isActivo()).isTrue();
        assertThat(preferenciaHabito.isActiva()).isTrue();
        assertThat(suscripcion.isActiva()).isTrue();
    }

    private <T> Set<String> messages(T object) {
        return validator.validate(object).stream()
                .map(ConstraintViolation::getMessage)
                .collect(java.util.stream.Collectors.toSet());
    }
}
