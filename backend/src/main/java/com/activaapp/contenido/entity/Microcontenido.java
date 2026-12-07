package com.activaapp.contenido.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@Document(collection = "microcontenidos")
@CompoundIndexes({
        @CompoundIndex(name = "idx_microcontenidos_categoria",
                def = "{'activo': 1, 'visible_estudiantes': 1, 'categoria_id': 1, 'publicado_en': -1}"),
        @CompoundIndex(name = "idx_microcontenidos_tipo",
                def = "{'activo': 1, 'visible_estudiantes': 1, 'tipo': 1, 'publicado_en': -1}")
})
public class Microcontenido {

    @Id
    private String id;

    @Field("id_contenido")
    private String idContenido;

    private String titulo;

    private String cuerpo;

    private String tipo;

    @Field("categoria_id")
    private String categoriaId;

    @Field("categoria_nombre")
    private String categoriaNombre;

    private String fuente;

    private boolean activo;

    @Field("visible_estudiantes")
    private boolean visibleEstudiantes;

    @Field("publicado_en")
    private Instant publicadoEn;

    private List<String> tags;

    @Field("url_media")
    private String urlMedia;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdContenido() {
        return idContenido;
    }

    public void setIdContenido(String idContenido) {
        this.idContenido = idContenido;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public void setCuerpo(String cuerpo) {
        this.cuerpo = cuerpo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(String categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isVisibleEstudiantes() {
        return visibleEstudiantes;
    }

    public void setVisibleEstudiantes(boolean visibleEstudiantes) {
        this.visibleEstudiantes = visibleEstudiantes;
    }

    public Instant getPublicadoEn() {
        return publicadoEn;
    }

    public void setPublicadoEn(Instant publicadoEn) {
        this.publicadoEn = publicadoEn;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getUrlMedia() {
        return urlMedia;
    }

    public void setUrlMedia(String urlMedia) {
        this.urlMedia = urlMedia;
    }
}
