# Reglas del proyecto ActivaApp

## Commits

- Seguir **Conventional Commits v1.0.0**.
- Escribir todos los mensajes de commit en **español**.
- Formato: `<tipo>(<alcance>): <descripción>`.
- La descripción va en imperativo, minúscula y sin punto final.
- Cambios incompatibles: usar `!` y footer `BREAKING CHANGE:`.

La guía completa y los tipos permitidos están en `CONTRIBUTING.md`. La guía de trabajo del
equipo está en `docs/guia-trabajo-equipo.pdf` (fuente en
`docs/guia-trabajo-equipo.md`).

## Flujo de trabajo

- No editar migraciones ya aplicadas (`V1`, `V2`); crear una nueva versión.
- Coordinar por PR cualquier cambio en `common/` o en migraciones compartidas.
- Una rama por módulo y PR hacia `main`.
- No incluir secretos, tokens ni credenciales en el repositorio.
- Después de crear, mover o eliminar cualquier archivo o carpeta, actualizar `docs/estructura-proyecto.md` usando rutas relativas a la raíz del repositorio.

## Verificación

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -f backend/pom.xml test
```
