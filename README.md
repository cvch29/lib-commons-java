# lib-commons-java

Librería Java (Maven) de referencia para publicar paquetes en **GitHub Packages** con el flujo
**Trunk-Based Development** de la plataforma. Incluye `Slugs.slugify` y el enmascarado `Masks.email` y `Masks.card`.

## Pipeline

| Workflow | Disparador | Qué hace | Orquestador |
|---|---|---|---|
| `pr.yml` | PR a `main` o `release/**`, nocturno y manual | validación (gitleaks) → PR lint → build + pruebas + JaCoCo + Sonar → CodeQL + SCA → `PR gate` | `workflow-library-pr` |
| `release.yml` | push a `release/X.Y.Z` | publica `X.Y.Z-rc.N` (environment `qa`) → tag `vX.Y.Z-rc.N` → **aprobación en `prod`** → publica `X.Y.Z` del mismo commit + tag `vX.Y.Z` + GitHub Release | `workflow-library-release` |

- La versión sale del primer encabezado `## [X.Y.Z]` de `CHANGELOG.md`; el `pom.xml` queda en `0.0.0-SNAPSHOT`.
- Las pruebas y Sonar corren solo en el PR. release empaqueta con `-DskipTests` y publica.
- Por ahora no hay `dev.yml`: un merge a `main` no publica nada. Para publicar versiones `X.Y.Z-dev.N` desde `main`, agrega un caller de `workflow-library-dev`; el orquestador sigue disponible.
- Sin `dev.yml` tampoco corre el cherry-pick automático de `main` a `release/*`. Un fix para una release activa se lleva con platform-selfservice → `github-repo-cherry-pick`.
- Las versiones son inmutables. Si una versión ya existe en GitHub Packages, el job no la vuelve a subir, así se puede re-ejecutar.

## Probarlo

1. Crear el repositorio en la organización y subir este código a `main`:
   ```bash
   git init -b main && git add . && git commit -m "feat: librería inicial lib-commons"
   gh repo create cvch29/lib-commons-java --private --source . --push
   ```
2. Environments `qa` y `prod` (con revisores en `prod`). Se crean con platform-selfservice → `github-repo-environments` (`environments: qa,prod`) o en Settings → Environments.
3. Secretos y variables de organización habilitados para el repo: `PLATFORM_APP_CLIENT_ID` (variable), `PLATFORM_APP_PRIVATE_KEY` y `SONAR_TOKEN`. Nexus es opcional.
4. **release:** `git switch -c release/0.1.0 && git push -u origin release/0.1.0` publica `0.1.0-rc.1`. Tras aprobar `prod`, publica `0.1.0` y crea el GitHub Release.
5. Los paquetes aparecen en la pestaña **Packages** del repositorio.

## Consumirla

GitHub Packages (Maven) exige autenticación incluso para leer. Desde otro workflow basta `permissions: packages: read`
con el `GITHUB_TOKEN`, si el paquete da acceso a ese repositorio (Package settings → Manage Actions access). En local se
necesita un PAT (classic) con `read:packages`.

```xml
<!-- pom.xml del consumidor -->
<repositories>
  <repository>
    <id>github-lib-commons</id>
    <url>https://maven.pkg.github.com/cvch29/lib-commons-java</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.miorg</groupId>
  <artifactId>lib-commons</artifactId>
  <version>0.1.0</version>
</dependency>
```

```xml
<!-- ~/.m2/settings.xml -->
<servers>
  <server>
    <id>github-lib-commons</id>
    <username>TU_USUARIO</username>
    <password>${env.GITHUB_TOKEN}</password>
  </server>
</servers>
```

## Desarrollo local

```bash
mvn verify   # pruebas + JaCoCo (mínimo 80 % de líneas)
```
