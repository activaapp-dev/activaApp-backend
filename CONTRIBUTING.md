# Contribución

## Guía de trabajo

Antes de implementar tu primer módulo, lee `docs/guia-trabajo-equipo.pdf`. Allí están el
flujo spec-driven, la puesta en marcha, las convenciones, las migraciones y la definición
de terminado.

Consulta `docs/estructura-proyecto.md` para conocer las rutas del repositorio. Al crear,
mover o eliminar archivos, actualiza ese documento en el mismo PR.

Para regenerar el PDF desde el Markdown:

```bash
python3 scripts/build-guia-pdf.py
```

## Commits

Todos los mensajes de commit deben seguir
[Conventional Commits v1.0.0](https://www.conventionalcommits.org/en/v1.0.0/)
y escribirse en **español**.

Formato:

```text
<tipo>(<alcance opcional>): <descripción>

[cuerpo opcional]

[footer opcional]
```

Tipos permitidos:

| Tipo       | Uso                                      |
|------------|------------------------------------------|
| `feat`     | Nueva funcionalidad                      |
| `fix`      | Corrección de errores                    |
| `docs`     | Documentación                            |
| `style`    | Formato sin cambios de lógica            |
| `refactor` | Cambio de código sin nueva funcionalidad |
| `perf`     | Mejora de rendimiento                    |
| `test`     | Pruebas                                  |
| `build`    | Sistema de build o dependencias          |
| `ci`       | Integración continua                     |
| `chore`    | Tareas de mantenimiento                  |
| `revert`   | Revertir un commit                       |

Reglas de la descripción:

- En español, imperativa y en minúscula: `agregar`, `corregir`, `actualizar`.
- Sin punto final.
- Máximo 100 caracteres en la primera línea.
- El alcance es opcional y en minúsculas: `backend`, `frontend`, `common`,
  `usuario`, `habitos`, `recordatorios`, `contenidos`, `infra`, `specs`.

Ejemplos:

```text
feat(habitos): agregar creacion de habitos
fix(auth): corregir bloqueo tras cinco intentos
docs(specs): actualizar contrato de recordatorios
refactor(common): simplificar manejo de errores
test(usuario): cubrir recuperacion de contrasena
chore(infra): actualizar docker compose
```

Cambio incompatible:

```text
feat(api)!: cambiar formato de respuesta de errores

BREAKING CHANGE: el campo error pasa a llamarse code.
```

## Validación local

El repositorio incluye un hook `commit-msg`. Actívalo una vez por clon:

```bash
./scripts/setup-git-hooks.sh
```

El hook rechaza mensajes que no cumplan el formato. Los commits de merge,
revert de Git y `fixup!`/`squash!` se permiten para no romper rebases.
