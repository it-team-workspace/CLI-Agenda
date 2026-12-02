# Resumen de Git: ramas y Pull Requests

## Ramas

| Rama | Uso | Cómo se modifica |
|------|-----|------------------|
| `main` | Versión estable | Solo con PR desde `dev` |
| `dev` | Integración del trabajo | Solo con PR desde sub-ramas |
| `feature/...` | Sub-rama de trabajo, sale de `dev` | Commits de quien la desarrolla |

Una **sub-rama** es una rama normal creada a partir de `dev`, en la que se hace una sola tarea. Cuando termina, vuelve a `dev` mediante un Pull Request (PR) y se borra.

```text
feature/login ──PR──> dev ──PR──> main
```

**Reglas:**

- Nunca trabajes ni hagas `push` directamente en `main` o `dev`.
- Todo PR lo revisa y aprueba la otra persona.
- Haz `rebase` solo sobre tu sub-rama, nunca sobre `dev` ni `main`.

## Moverse por las ramas

```bash
git status                  # En qué rama estás y qué has cambiado
git branch                  # Ramas locales (* = la actual)
git branch -a               # Incluye las ramas de GitHub
git checkout nombre-rama    # Cambiar de rama
```

### Cambiar de rama sin hacer commit: `stash`

Si tienes cambios sin commit, Git puede impedirte cambiar de rama o hacer `rebase`. El **stash** es un cajón temporal: guarda tus cambios a medias, deja tu carpeta limpia y te permite recuperarlos después.

```bash
git stash -u                # 1. Guarda los cambios a medias (-u incluye archivos nuevos)
git checkout otra-rama      # 2. Cambia a la otra rama
# ...                       # 3. Haz lo que necesites en ella
git checkout mi-rama        # 4. Vuelve a tu rama ANTES de recuperarlos
git stash pop               # 5. Recupera los cambios guardados
```

- `git stash list` muestra lo que tienes guardado.
- Si `git stash pop` da conflicto: resuélvelo, haz `git add archivo` y, cuando esté bien, vacía el cajón con `git stash drop`.
- El stash solo está en tu ordenador (no se sube a GitHub). Úsalo para guardar cambios un rato, no días.

## Nombres de las sub-ramas

Formato: `feature/descripcion-corta`

Normas:

- Siempre empiezan por `feature/`.
- Solo minúsculas, números y guiones (`-`). Sin espacios, tildes ni `ñ`.
- Descripción corta y clara: dos o tres palabras que digan qué se hace.

Ejemplos: `feature/login`, `feature/api-client`, `feature/calculadora`.

## Crear una sub-rama desde `dev`

En los ejemplos de aquí en adelante, la sub-rama es `feature/login`.

Antes, en el **GitHub Project** del equipo, asígnate la historia de usuario y muévela a **En progreso**.

```bash
git checkout dev
git pull origin dev              # Trae lo último de dev
git checkout -b feature/login    # Crea la sub-rama y cambia a ella
```

Trabaja y haz commits pequeños:

```bash
git add .
git commit -m "feat: añadir validación de usuario en el login"
```

Los mensajes siguen [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/): `tipo: descripción`, con la descripción en minúscula y sin punto final.

| Tipo | Para qué |
|------|----------|
| `feat` | Funcionalidad nueva |
| `fix` | Corrección de un error |
| `docs` | Solo documentación |
| `style` | Formato, sin cambiar la lógica |
| `refactor` | Reorganizar código sin cambiar su comportamiento |
| `test` | Añadir o corregir pruebas |
| `chore` | Mantenimiento: dependencias, configuración... |

Opcional: un ámbito entre paréntesis → `feat(login): añadir validación de usuario`.

Antes de crear el PR, pon tu sub-rama al día con `dev`:

```bash
git checkout dev
git pull origin dev
git checkout feature/login
git rebase dev
```

- **Si hay conflicto:** abre el archivo, deja el código como debe quedar y borra las marcas `<<<<<<<`, `=======` y `>>>>>>>`. Después ejecuta `git add archivo` y `git rebase --continue`. Repite si aparece otro conflicto.
- **Para cancelar el rebase** y dejarlo todo como estaba: `git rebase --abort`.

Si tienes cambios a medias que aún no quieres meter en un commit (por ejemplo, tu compañero ha fusionado algo en `dev` y quieres descargarlo ya), guárdalos en el stash antes y recupéralos al final:

```bash
git stash -u                     # 1. Guarda tus cambios a medias
git checkout dev                 # 2. Cambia a dev
git pull origin dev              # 3. Descarga lo nuevo de dev
git checkout feature/login       # 4. Vuelve a tu sub-rama
git rebase dev                   # 5. Pon tu sub-rama al día
git stash pop                    # 6. Recupera tus cambios
```

## Crear un Pull Request (autor)

1. Sube la sub-rama a GitHub:

   ```bash
   git push origin feature/login
   ```

   Si ya la habías subido antes y después hiciste `rebase`, el push se rechaza. Usa:

   ```bash
   git push --force-with-lease origin feature/login
   ```

2. En GitHub, pulsa **Compare & pull request** (o **Pull requests → New pull request**).
3. Comprueba las ramas: `base: dev` y `compare: feature/login`. GitHub suele proponer `main` como base: cámbiala a `dev`.
4. Escribe un título con formato Conventional Commits (`feat: login de usuario`), porque será el mensaje del commit al hacer "Squash and merge". En la descripción, indica: qué hace, cómo probarlo y `Closes #12` si hay issue.
5. En **Reviewers** elige a tu compañero y pulsa **Create pull request**.

## Gestionar un Pull Request

**Revisor:**

1. Abre el PR y ve a la pestaña **Files changed**. Para comentar una línea, pulsa el **+** azul.
2. Opcional, probarlo en local:

   ```bash
   git fetch origin
   git checkout feature/login
   # probar...
   git checkout dev
   ```

3. Pulsa **Review changes**, elige **Approve** o **Request changes** y pulsa **Submit review**.
4. Si has aprobado: **Squash and merge** → **Confirm squash and merge** → **Delete branch**.

**Autor, si te piden cambios:**

```bash
git checkout feature/login
# hacer las correcciones
git add .
git commit -m "fix: corregir mensaje de error del login"
git push origin feature/login
```

No hace falta crear otro PR: se actualiza solo. Responde a los comentarios, pulsa **Resolve conversation** y después **Re-request review** para que tu compañero lo revise de nuevo.

**Después del merge (las dos personas):**

```bash
git checkout dev
git pull origin dev
git branch -D feature/login   # El autor, y el revisor si la descargó
```

Se usa `-D` (mayúscula) porque, tras un "Squash and merge", Git no reconoce que la rama ya está fusionada y `-d` se negaría a borrarla.

Por último, mueve la historia de usuario a **Hecho** en el tablero.

## Pasar de `dev` a `main`

Se hace cuando `dev` tiene una versión estable.

1. Crea un PR con `base: main` y `compare: dev`. Título, por ejemplo: `chore: versión 1.0.0`.
2. La otra persona lo revisa y lo aprueba.
3. Fusiónalo con **Create a merge commit** (no con "Squash and merge"). **No borres `dev`.**
4. Las dos personas actualizan en local:

   ```bash
   git checkout main
   git pull origin main
   git checkout dev
   ```
