# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y [SemVer](https://semver.org/lang/es/).
El pipeline toma la versión del **primer encabezado versionado** de este archivo.

## [Unreleased]

### Added
- `Skus.normalize`: SKU canónico en mayúsculas con `-` como separador (espacios, `_` y `.` se convierten); rechaza caracteres fuera de `A-Z`, `0-9` y `-`.

## [0.2.0] - 2026-12-09

### Added
- `Skus.normalize`: SKU canónico en mayúsculas con `-` como separador (espacios, `_` y `.` se convierten); rechaza caracteres fuera de `A-Z`, `0-9` y `-`.

## [0.1.0] - 2026-12-09

### Added
- `Slugs.slugify`: texto a slug ASCII en minúsculas (sin tildes, separador `-`).
- `Masks.email` y `Masks.card`: enmascarado de correos y números de tarjeta para logs.
