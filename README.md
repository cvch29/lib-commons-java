# lib-commons-java

Librería Java (Maven) de referencia para publicar paquetes en **GitHub Packages** con el flujo
**Trunk-Based Development** de la plataforma. Incluye `Slugs.slugify` y el enmascarado `Masks.email` y `Masks.card`.

## Pipeline

| Workflow | Disparador | Qué hace | Orquestador |
|---|---|---|---|
| `workflow-pr.yml` | PR a `main` o `release/**`, nocturno y manual | validación (gitleaks) → PR lint → build + pruebas + JaCoCo + Sonar → CodeQL + SCA → `PR gate` | `workflow-library-pr` |
| `workflow-dev.yml` | push a `main` y manual | empaqueta `X.Y.Z-dev.N` sin publicarlo (artefacto del run) y, con el label `cherry-pick`, lleva el fix a las `release/*` activas | `workflow-library-dev` |
| `workflow-qa.yml` | push a `release/X.Y.Z` | build → publica `X.Y.Z-rc.N` (environment `qa`) → tag `vX.Y.Z-rc.N` → sign-off de QA (environment `release-approval`) → tag `vX.Y.Z` certificado (pre-release) | `workflow-library-qa` |
| `workflow-prod.yml` | manual con `release-tag: vX.Y.Z` (o desde el tag) | valida la versión certificada → build desde el tag → aprobación (`prod-approval`) → publica `X.Y.Z` → Release *Latest* | `workflow-library-prod` |

- La versión sale del `CHANGELOG.md`: en dev, la siguiente a la última publicada según los commits (`feat` = minor); en release, la de la rama `release/X.Y.Z`. El `pom.xml` queda en `0.0.0-SNAPSHOT`.
- Las pruebas y Sonar corren solo en el PR. El job `build` empaqueta con `-DskipTests` y deja el paquete como artefacto del run; `publish` (solo qa y prod) sube esos mismos archivos.
- Dónde se publica lo decide `vars.ARTIFACT_PUBLISH`: `github` (por defecto, GitHub Packages) o `nexus` (`ARTIFACT_PUBLISH_REPOSITORY`).
- Las dependencias se resuelven por el mirror de Nexus (`ARTIFACT_PROVIDER=nexus`).
- Las versiones son inmutables. Si una versión ya existe, el job no la vuelve a subir, así se puede re-ejecutar.

## Probarlo

1. Environments `dev`, `qa`, `release-approval` (revisores de QA), `prod` y `prod-approval`: platform-selfservice → `github-repo-environments`.
2. Variables y secretos de organización habilitados para el repo: `PLATFORM_APP_CLIENT_ID`, `PLATFORM_APP_PRIVATE_KEY` (o `GH_TOKEN` mientras tanto), `SONAR_TOKEN`, `ARTIFACT_PROVIDER=nexus`, `ARTIFACT_URL`, `ARTIFACT_REPOSITORY`, `ARTIFACT_USERNAME` y `ARTIFACT_PASSWORD`.
3. **PR:** rama `feature/skus` → PR a `main` con título `feat: normalizar SKUs [TICKET-1]`. Pasa `PR gate`.
4. **dev:** al fusionar, `workflow-dev.yml` empaqueta `0.2.0-dev.N` y lo deja como artefacto `library-0.2.0-dev.N` del run (no publica).
5. **release:** platform-selfservice → `github-repo-release-cut` (`repository: lib-commons-java`, `type: release`) crea `release/0.2.0` y publica `0.2.0-rc.1` en GitHub Packages (pestaña **Packages** del repo). QA aprueba `release-approval` y se crea el tag `v0.2.0`.
6. **prod:** `workflow-prod.yml` con `release-tag: v0.2.0`. Tras aprobar `prod-approval`, publica `0.2.0` y marca el Release como *Latest*.

## Consumirla

Los servicios no declaran repositorios en su `pom.xml`: `artifact-registry` configura Nexus como mirror (`mirrorOf *`) y quita del repo cualquier otro. Para que Nexus entregue lo publicado en GitHub Packages:

| En Nexus | Valor |
|---|---|
| Repositorio `maven-github` (maven2 proxy, Release) | URL remota `https://maven.pkg.github.com/cvch29/lib-commons-java`; autenticación *Username*: usuario de GitHub + PAT (classic) con `read:packages` |
| Grupo de `ARTIFACT_REPOSITORY` (ej. `maven-public`) | agregar `maven-github` como miembro |

```xml
<!-- pom.xml del consumidor (ej. ms-products-tbd) -->
<dependency>
  <groupId>com.miorg</groupId>
  <artifactId>lib-commons</artifactId>
  <version>0.2.0</version>
</dependency>
```

Las versiones `-rc.N` también se pueden consumir para probar antes de la final (ej. `0.2.0-rc.1` en ms-products-tbd).

## Desarrollo local

```bash
mvn verify   # pruebas + JaCoCo (mínimo 80 % de líneas)
```
