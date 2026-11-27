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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataRetrievalFailureException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContenidoServiceTest {

    @Mock
    private MicrocontenidoRepository microcontenidoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ContenidoService service;

    @Test
    void listarSinFiltrosDevuelveSoloVisiblesOrdenadosPorFecha() {
        Microcontenido contenido = contenido("1", "Hidratación", "alimentacion", "Alimentación",
                Instant.parse("2026-11-10T10:00:00Z"));
        Page<Microcontenido> pagina = new PageImpl<>(List.of(contenido), PageRequest.of(0, 20), 1);
        when(microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrue(any(Pageable.class)))
                .thenReturn(pagina);

        PaginaResponse<ContenidoListado> respuesta = service.listar(null, "  ", 0, 20);

        assertThat(respuesta.items()).hasSize(1);
        assertThat(respuesta.items().get(0).id()).isEqualTo("1");
        assertThat(respuesta.items().get(0).titulo()).isEqualTo("Hidratación");
        assertThat(respuesta.items().get(0).categoriaNombre()).isEqualTo("Alimentación");
        assertThat(respuesta.page()).isZero();
        assertThat(respuesta.size()).isEqualTo(20);
        assertThat(respuesta.total()).isEqualTo(1);
        assertThat(respuesta.totalPages()).isEqualTo(1);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(microcontenidoRepository).findByActivoTrueAndVisibleEstudiantesTrue(captor.capture());
        Sort.Order orden = captor.getValue().getSort().getOrderFor("publicadoEn");
        assertThat(orden).isNotNull();
        assertThat(orden.getDirection()).isEqualTo(Sort.Direction.DESC);
        verifyNoInteractions(categoriaRepository);
    }

    @Test
    void listarConCategoriaValidaFiltraPorCategoria() {
        when(categoriaRepository.existsByIdCategoriaAndActivoTrue("alimentacion")).thenReturn(true);
        when(microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrueAndCategoriaId(
                eq("alimentacion"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        PaginaResponse<ContenidoListado> respuesta = service.listar("alimentacion", null, 0, 20);

        assertThat(respuesta.items()).isEmpty();
        assertThat(respuesta.total()).isZero();
        verify(microcontenidoRepository).findByActivoTrueAndVisibleEstudiantesTrueAndCategoriaId(
                eq("alimentacion"), any(Pageable.class));
    }

    @Test
    void listarConCategoriaInexistenteDevuelve400() {
        when(categoriaRepository.existsByIdCategoriaAndActivoTrue("inexistente")).thenReturn(false);

        assertThatThrownBy(() -> service.listar("inexistente", null, 0, 20))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("categoría");

        verifyNoInteractions(microcontenidoRepository);
    }

    @Test
    void listarConBusquedaUsaTexto() {
        when(microcontenidoRepository.buscarPorTexto(eq("agua"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 10), 0));

        PaginaResponse<ContenidoListado> respuesta = service.listar(null, "agua", 1, 10);

        assertThat(respuesta.items()).isEmpty();
        assertThat(respuesta.page()).isEqualTo(1);
        verify(microcontenidoRepository).buscarPorTexto(eq("agua"), any(Pageable.class));
        verify(microcontenidoRepository, never())
                .findByActivoTrueAndVisibleEstudiantesTrue(any(Pageable.class));
    }

    @Test
    void listarConBusquedaYCategoriaUsaConsultaCombinada() {
        when(categoriaRepository.existsByIdCategoriaAndActivoTrue("alimentacion")).thenReturn(true);
        when(microcontenidoRepository.buscarPorTextoYCategoria(
                eq("agua"), eq("alimentacion"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        service.listar("alimentacion", "agua", 0, 10);

        verify(microcontenidoRepository).buscarPorTextoYCategoria(
                eq("agua"), eq("alimentacion"), any(Pageable.class));
    }

    @Test
    void listarLimitaTamanoMaximoYValidaPaginacion() {
        when(microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrue(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 50), 0));

        service.listar(null, null, 0, 999);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(microcontenidoRepository).findByActivoTrueAndVisibleEstudiantesTrue(captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(50);

        assertThatThrownBy(() -> service.listar(null, null, -1, 20))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.listar(null, null, 0, 0))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void listarPorIdsDevuelveSoloVisiblesOrdenadosPorFecha() {
        Microcontenido contenido = contenido("1", "Hidratación", "alimentacion", "Alimentación",
                Instant.parse("2026-11-10T10:00:00Z"));
        Page<Microcontenido> pagina = new PageImpl<>(List.of(contenido), PageRequest.of(0, 20), 1);
        when(microcontenidoRepository.findByIdInAndActivoTrueAndVisibleEstudiantesTrue(
                anyCollection(), any(Pageable.class))).thenReturn(pagina);

        PaginaResponse<ContenidoListado> respuesta = service.listarPorIds(List.of("1", "2"), 0, 20);

        assertThat(respuesta.items()).hasSize(1);
        assertThat(respuesta.items().get(0).id()).isEqualTo("1");
        assertThat(respuesta.total()).isEqualTo(1);
        ArgumentCaptor<Collection<String>> ids = ArgumentCaptor.forClass(Collection.class);
        ArgumentCaptor<Pageable> paginacion = ArgumentCaptor.forClass(Pageable.class);
        verify(microcontenidoRepository).findByIdInAndActivoTrueAndVisibleEstudiantesTrue(
                ids.capture(), paginacion.capture());
        assertThat(ids.getValue()).containsExactly("1", "2");
        Sort.Order orden = paginacion.getValue().getSort().getOrderFor("publicadoEn");
        assertThat(orden).isNotNull();
        assertThat(orden.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void listarPorIdsSinIdentificadoresDevuelvePaginaVacia() {
        PaginaResponse<ContenidoListado> respuesta = service.listarPorIds(List.of(), 0, 20);

        assertThat(respuesta.items()).isEmpty();
        assertThat(respuesta.total()).isZero();
        assertThat(respuesta.size()).isEqualTo(20);
        verifyNoInteractions(microcontenidoRepository);
    }

    @Test
    void detalleDevuelveCuerpoCompletoYFuente() {
        Microcontenido contenido = contenido("1", "Hidratación", "alimentacion", "Alimentación",
                Instant.parse("2026-11-10T10:00:00Z"));
        when(microcontenidoRepository.findByIdAndActivoTrueAndVisibleEstudiantesTrue("1"))
                .thenReturn(Optional.of(contenido));

        ContenidoDetalle detalle = service.detalle("1");

        assertThat(detalle.id()).isEqualTo("1");
        assertThat(detalle.cuerpo()).isEqualTo("Cuerpo de Hidratación");
        assertThat(detalle.fuente()).isEqualTo("OMS");
        assertThat(detalle.tags()).containsExactly("tag");
        assertThat(detalle.urlMedia()).isNull();
    }

    @Test
    void detalleDeContenidoInactivoOcultoOInexistenteDevuelve404() {
        when(microcontenidoRepository.findByIdAndActivoTrueAndVisibleEstudiantesTrue("oculto"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.detalle("oculto"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("no está disponible");
    }

    @Test
    void detalleConIdVacioDevuelve400() {
        assertThatThrownBy(() -> service.detalle("  "))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(microcontenidoRepository);
    }

    @Test
    void motivacionalSeleccionaFraseDeFormaDeterministaPorFechaBogota() {
        List<Microcontenido> frases = List.of(
                frase("1", "Constancia", Instant.parse("2026-11-01T08:00:00Z")),
                frase("2", "Pausa activa", Instant.parse("2026-11-02T08:00:00Z")),
                frase("3", "Descanso", Instant.parse("2026-11-03T08:00:00Z")));
        when(microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrueAndTipo(
                eq("frase"), any(Sort.class))).thenReturn(frases);

        ContenidoMotivacional primera = service.motivacional(LocalDate.of(2026, 11, 27));
        ContenidoMotivacional repetida = service.motivacional(LocalDate.of(2026, 11, 27));
        ContenidoMotivacional siguiente = service.motivacional(LocalDate.of(2026, 11, 28));

        assertThat(primera.id()).isEqualTo("1");
        assertThat(primera.titulo()).isEqualTo("Constancia");
        assertThat(primera.cuerpo()).isEqualTo("Cuerpo de Constancia");
        assertThat(primera.fuente()).isNull();
        assertThat(repetida).isEqualTo(primera);
        assertThat(siguiente.id()).isEqualTo("2");

        ArgumentCaptor<Sort> captor = ArgumentCaptor.forClass(Sort.class);
        verify(microcontenidoRepository, times(3))
                .findByActivoTrueAndVisibleEstudiantesTrueAndTipo(eq("frase"), captor.capture());
        Sort.Order orden = captor.getValue().getOrderFor("publicadoEn");
        assertThat(orden).isNotNull();
        assertThat(orden.getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void motivacionalSinFrasesDevuelveMensajePredeterminado() {
        when(microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrueAndTipo(
                eq("frase"), any(Sort.class))).thenReturn(List.of());

        ContenidoMotivacional respuesta = service.motivacional(LocalDate.of(2026, 11, 27));

        assertThat(respuesta.id()).isNull();
        assertThat(respuesta.titulo()).isEqualTo("Motivación del día");
        assertThat(respuesta.cuerpo()).isEqualTo("Cada pequeño paso cuenta. Mantén tu rutina de estudio.");
        assertThat(respuesta.fuente()).isNull();
    }

    @Test
    void motivacionalConMongoCaidoDevuelveMensajePredeterminado() {
        when(microcontenidoRepository.findByActivoTrueAndVisibleEstudiantesTrueAndTipo(
                eq("frase"), any(Sort.class)))
                .thenThrow(new DataRetrievalFailureException("Mongo no disponible"));

        ContenidoMotivacional respuesta = service.motivacional(LocalDate.of(2026, 11, 27));

        assertThat(respuesta.id()).isNull();
        assertThat(respuesta.titulo()).isEqualTo("Motivación del día");
        assertThat(respuesta.cuerpo()).isEqualTo("Cada pequeño paso cuenta. Mantén tu rutina de estudio.");
        assertThat(respuesta.fuente()).isNull();
    }

    private Microcontenido frase(String id, String titulo, Instant publicadoEn) {
        Microcontenido frase = contenido(id, titulo, "habitos_estudio", "Hábitos de estudio", publicadoEn);
        frase.setTipo("frase");
        frase.setFuente(null);
        return frase;
    }

    private Microcontenido contenido(String id, String titulo, String categoriaId,
                                     String categoriaNombre, Instant publicadoEn) {
        Microcontenido contenido = new Microcontenido();
        contenido.setId(id);
        contenido.setIdContenido("con-" + id);
        contenido.setTitulo(titulo);
        contenido.setCuerpo("Cuerpo de " + titulo);
        contenido.setTipo("tip");
        contenido.setCategoriaId(categoriaId);
        contenido.setCategoriaNombre(categoriaNombre);
        contenido.setFuente("OMS");
        contenido.setActivo(true);
        contenido.setVisibleEstudiantes(true);
        contenido.setPublicadoEn(publicadoEn);
        contenido.setTags(List.of("tag"));
        contenido.setUrlMedia(null);
        return contenido;
    }
}
