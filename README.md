# lib-commons-java

Librería Java (Maven) de referencia para publicar paquetes en **GitHub Packages** con el flujo
**Trunk-Based Development** de la plataforma. Incluye `Slugs.slugify` y el enmascarado `Masks.email` y `Masks.card`.

## Pipeline

| Workflow | Disparador | Qué hace | Orquestador |
|---|---|---|---|
| `workflow-pr.yml` | PR a `main` o `release/**`, nocturno y manual | validación (gitleaks) → PR lint → build + pruebas + JaCoCo + Sonar → CodeQL + SCA → `PR gate` | `workflow-library-pr` |
| `workflow-qa.yml` | push a `release/X.Y.Z` | publica `X.Y.Z-rc.N` (environment `qa`) → tag `vX.Y.Z-rc.N` → aprobación de QA (environment `release`) → tag `vX.Y.Z` certificado (pre-release) | `workflow-library-qa` |
| `workflow-prod.yml` | manual con `release-tag: vX.Y.Z` (o desde el tag) | Valida versión certificada → **aprobación en `prod`** → publica `X.Y.Z` del mismo commit → Release *Latest* | `workflow-library-prod` |

- La versión sale del primer encabezado `## [X.Y.Z]` de `CHANGELOG.md`; el `pom.xml` queda en `0.0.0-SNAPSHOT`.
- Las pruebas y Sonar corren solo en el PR. release empaqueta con `-DskipTests` y publica.
- Por ahora no hay `workflow-dev.yml`: un merge a `main` no publica nada. Para publicar versiones `X.Y.Z-dev.N` desde `main`, agrega un caller de `workflow-library-dev`; el orquestador sigue disponible.
- Sin `workflow-dev.yml` tampoco corre el cherry-pick automático de `main` a `release/*`. Un fix para una release activa se lleva con platform-selfservice → `github-repo-cherry-pick`.
- Las versiones son inmutables. Si una versión ya existe en GitHub Packages, el job no la vuelve a subir, así se puede re-ejecutar.

## Probarlo

1. Crear el repositorio en la organización y subir este código a `main`:
   ```bash
   git init -b main && git add . && git commit -m "feat: librería inicial lib-commons"
   gh repo create cvch29/lib-commons-java --private --source . --push
   ```
2. Environments `qa`, `release` (revisores de QA) y `prod` (con revisores). Se crean con platform-selfservice → `github-repo-environments` (`environments: qa,release,prod`) o en Settings → Environments.
3. Secretos y variables de organización habilitados para el repo: `PLATFORM_APP_CLIENT_ID` (variable), `PLATFORM_APP_PRIVATE_KEY` y `SONAR_TOKEN`. Nexus es opcional.
4. **release:** `git switch -c release/0.1.0 && git push -u origin release/0.1.0` publica `0.1.0-rc.1`. QA aprueba `release` y se crea el tag `v0.1.0`; luego ejecuta `workflow-prod.yml` con `release-tag: v0.1.0`: tras aprobar `prod`, publica `0.1.0` y marca el GitHub Release como *Latest*.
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
