package com.activaapp.contenido.service;

import com.activaapp.common.api.ApiException;
import com.activaapp.common.api.NotFoundException;
import com.activaapp.contenido.dto.ContenidoDetalle;
import com.activaapp.contenido.dto.ContenidoListado;
import com.activaapp.contenido.dto.PaginaResponse;
import com.activaapp.contenido.entity.ContenidoVisto;
import com.activaapp.contenido.entity.ContenidoVistoId;
import com.activaapp.contenido.repository.ContenidoVistoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContenidoVistoServiceTest {

    private static final Instant INSTANTE = Instant.parse("2026-11-27T10:00:00Z");

    @Mock
    private ContenidoVistoRepository contenidoVistoRepository;

    @Mock
    private ContenidoService contenidoService;

    private ContenidoVistoService service;

    private final Clock clock = Clock.fixed(INSTANTE, ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new ContenidoVistoService(contenidoVistoRepository, contenidoService, clock);
    }

    @Test
    void marcarFavoritoCreaRegistroDelUsuario() {
        when(contenidoService.detalle("1")).thenReturn(detalle("1"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "1")))
                .thenReturn(Optional.empty());

        service.marcarFavorito(10L, "1");

        ArgumentCaptor<ContenidoVisto> captor = ArgumentCaptor.forClass(ContenidoVisto.class);
        verify(contenidoVistoRepository).save(captor.capture());
        ContenidoVisto guardado = captor.getValue();
        assertThat(guardado.getUsuarioId()).isEqualTo(10L);
        assertThat(guardado.getContenidoId()).isEqualTo("1");
        assertThat(guardado.isFavorito()).isTrue();
        assertThat(guardado.getFavoritoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, clock.getZone()));
    }

    @Test
    void marcarFavoritoDosVecesNoDuplicaNiCambiaFecha() {
        LocalDateTime favoritoEn = LocalDateTime.parse("2026-11-01T09:00:00");
        ContenidoVisto existente = favorito(10L, "1", favoritoEn);
        when(contenidoService.detalle("1")).thenReturn(detalle("1"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "1")))
                .thenReturn(Optional.of(existente));

        service.marcarFavorito(10L, "1");

        assertThat(existente.isFavorito()).isTrue();
        assertThat(existente.getFavoritoEn()).isEqualTo(favoritoEn);
        verify(contenidoVistoRepository, never()).save(any());
    }

    @Test
    void desmarcarFavoritoConservaRegistroParaVisto() {
        LocalDateTime vistoEn = LocalDateTime.parse("2026-11-02T08:00:00");
        ContenidoVisto existente = favorito(10L, "1", LocalDateTime.parse("2026-11-01T09:00:00"));
        existente.setVistoEn(vistoEn);
        when(contenidoService.detalle("1")).thenReturn(detalle("1"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "1")))
                .thenReturn(Optional.of(existente));

        service.desmarcarFavorito(10L, "1");

        assertThat(existente.isFavorito()).isFalse();
        assertThat(existente.getFavoritoEn()).isNull();
        assertThat(existente.getVistoEn()).isEqualTo(vistoEn);
        verify(contenidoVistoRepository).save(existente);
    }

    @Test
    void desmarcarFavoritoInexistenteNoFallaNiGuarda() {
        when(contenidoService.detalle("1")).thenReturn(detalle("1"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "1")))
                .thenReturn(Optional.empty());

        service.desmarcarFavorito(10L, "1");

        verify(contenidoVistoRepository, never()).save(any());
    }

    @Test
    void marcarFavoritoDeContenidoOcultoNoGuarda() {
        when(contenidoService.detalle("oculto"))
                .thenThrow(new NotFoundException("El contenido no existe o no está disponible."));

        assertThatThrownBy(() -> service.marcarFavorito(10L, "oculto"))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(contenidoVistoRepository);
    }

    @Test
    void marcarFavoritoConFalloDeBaseDatosDevuelve503() {
        when(contenidoService.detalle("1")).thenReturn(detalle("1"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "1")))
                .thenThrow(new DataRetrievalFailureException("MySQL no disponible"));

        assertThatThrownBy(() -> service.marcarFavorito(10L, "1"))
                .isInstanceOf(ApiException.class)
                .satisfies(error -> {
                    ApiException ex = (ApiException) error;
                    assertThat(ex.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(ex.getCode()).isEqualTo("BASE_DATOS_NO_DISPONIBLE");
                });

        verify(contenidoVistoRepository, never()).save(any());
    }

    @Test
    void listarFavoritosAislaPorUsuarioYPideOrdenAlServicioDeContenidos() {
        PaginaResponse<ContenidoListado> esperada = new PaginaResponse<>(List.of(), 0, 20, 0, 0);
        when(contenidoVistoRepository.findContenidoIdsByUsuarioIdAndFavoritoTrue(10L))
                .thenReturn(List.of("1", "2"));
        when(contenidoService.listarPorIds(List.of("1", "2"), 0, 20)).thenReturn(esperada);

        PaginaResponse<ContenidoListado> respuesta = service.listarFavoritos(10L, 0, 20);

        assertThat(respuesta).isEqualTo(esperada);
        verify(contenidoVistoRepository).findContenidoIdsByUsuarioIdAndFavoritoTrue(10L);
        verify(contenidoService).listarPorIds(List.of("1", "2"), 0, 20);
    }

    @Test
    void marcarVistoCreaRegistroDelUsuarioConFechaActual() {
        when(contenidoService.detalle("2")).thenReturn(detalle("2"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "2")))
                .thenReturn(Optional.empty());

        service.marcarVisto(10L, "2");

        ArgumentCaptor<ContenidoVisto> captor = ArgumentCaptor.forClass(ContenidoVisto.class);
        verify(contenidoVistoRepository).save(captor.capture());
        ContenidoVisto guardado = captor.getValue();
        assertThat(guardado.getUsuarioId()).isEqualTo(10L);
        assertThat(guardado.getContenidoId()).isEqualTo("2");
        assertThat(guardado.getVistoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, clock.getZone()));
        assertThat(guardado.isFavorito()).isFalse();
    }

    @Test
    void marcarVistoDosVecesActualizaFechaSinDuplicar() {
        ContenidoVisto existente = visto(10L, "2", LocalDateTime.parse("2026-11-01T08:00:00"));
        when(contenidoService.detalle("2")).thenReturn(detalle("2"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "2")))
                .thenReturn(Optional.of(existente));

        service.marcarVisto(10L, "2");

        assertThat(existente.getVistoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, clock.getZone()));
        verify(contenidoVistoRepository).save(existente);
    }

    @Test
    void marcarVistoConservaFavorito() {
        LocalDateTime favoritoEn = LocalDateTime.parse("2026-11-01T09:00:00");
        ContenidoVisto existente = favorito(10L, "2", favoritoEn);
        when(contenidoService.detalle("2")).thenReturn(detalle("2"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "2")))
                .thenReturn(Optional.of(existente));

        service.marcarVisto(10L, "2");

        assertThat(existente.isFavorito()).isTrue();
        assertThat(existente.getFavoritoEn()).isEqualTo(favoritoEn);
        verify(contenidoVistoRepository).save(existente);
    }

    @Test
    void desmarcarVistoConservaFavorito() {
        LocalDateTime favoritoEn = LocalDateTime.parse("2026-11-01T09:00:00");
        ContenidoVisto existente = favorito(10L, "2", favoritoEn);
        existente.setVistoEn(LocalDateTime.parse("2026-11-02T08:00:00"));
        when(contenidoService.detalle("2")).thenReturn(detalle("2"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "2")))
                .thenReturn(Optional.of(existente));

        service.desmarcarVisto(10L, "2");

        assertThat(existente.getVistoEn()).isNull();
        assertThat(existente.isFavorito()).isTrue();
        assertThat(existente.getFavoritoEn()).isEqualTo(favoritoEn);
        verify(contenidoVistoRepository).save(existente);
    }

    @Test
    void desmarcarVistoInexistenteNoFallaNiGuarda() {
        when(contenidoService.detalle("2")).thenReturn(detalle("2"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "2")))
                .thenReturn(Optional.empty());

        service.desmarcarVisto(10L, "2");

        verify(contenidoVistoRepository, never()).save(any());
    }

    @Test
    void marcarVistoDeContenidoOcultoNoGuarda() {
        when(contenidoService.detalle("oculto"))
                .thenThrow(new NotFoundException("El contenido no existe o no está disponible."));

        assertThatThrownBy(() -> service.marcarVisto(10L, "oculto"))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(contenidoVistoRepository);
    }

    @Test
    void desmarcarVistoDeContenidoOcultoNoGuarda() {
        when(contenidoService.detalle("oculto"))
                .thenThrow(new NotFoundException("El contenido no existe o no está disponible."));

        assertThatThrownBy(() -> service.desmarcarVisto(10L, "oculto"))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(contenidoVistoRepository);
    }

    @Test
    void marcarVistoConFalloDeBaseDatosDevuelve503() {
        when(contenidoService.detalle("2")).thenReturn(detalle("2"));
        when(contenidoVistoRepository.findById(new ContenidoVistoId(10L, "2")))
                .thenThrow(new DataRetrievalFailureException("MySQL no disponible"));

        assertThatThrownBy(() -> service.marcarVisto(10L, "2"))
                .isInstanceOf(ApiException.class)
                .satisfies(error -> {
                    ApiException ex = (ApiException) error;
                    assertThat(ex.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(ex.getCode()).isEqualTo("BASE_DATOS_NO_DISPONIBLE");
                });

        verify(contenidoVistoRepository, never()).save(any());
    }

    @Test
    void listarVistosAislaPorUsuarioYPideOrdenAlServicioDeContenidos() {
        PaginaResponse<ContenidoListado> esperada = new PaginaResponse<>(List.of(), 0, 20, 0, 0);
        when(contenidoVistoRepository.findContenidoIdsByUsuarioIdAndVistoEnIsNotNull(10L))
                .thenReturn(List.of("2", "3"));
        when(contenidoService.listarPorIds(List.of("2", "3"), 0, 20)).thenReturn(esperada);

        PaginaResponse<ContenidoListado> respuesta = service.listarVistos(10L, 0, 20);

        assertThat(respuesta).isEqualTo(esperada);
        verify(contenidoVistoRepository).findContenidoIdsByUsuarioIdAndVistoEnIsNotNull(10L);
        verify(contenidoService).listarPorIds(List.of("2", "3"), 0, 20);
    }

    private ContenidoDetalle detalle(String id) {
        return new ContenidoDetalle(
                id, "Hidratación", "Cuerpo", "tip", "alimentacion", "Alimentación", "OMS",
                Instant.parse("2026-11-10T10:00:00Z"), List.of("tag"), null);
    }

    private ContenidoVisto favorito(Long usuarioId, String contenidoId, LocalDateTime favoritoEn) {
        ContenidoVisto registro = new ContenidoVisto(usuarioId, contenidoId);
        registro.setFavorito(true);
        registro.setFavoritoEn(favoritoEn);
        return registro;
    }

    private ContenidoVisto visto(Long usuarioId, String contenidoId, LocalDateTime vistoEn) {
        ContenidoVisto registro = new ContenidoVisto(usuarioId, contenidoId);
        registro.setVistoEn(vistoEn);
        return registro;
    }
}
