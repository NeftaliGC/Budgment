---
layout: prose
title: Registro de cambios
description: Cambios notables de Budgment entre versiones.
permalink: /changelog/
---

# Registro de cambios

Todos los cambios notables de Budgment se documentan aquí. El formato sigue
[Keep a Changelog](https://keepachangelog.com/es/1.1.0/) y el versionado
[Semantic Versioning](https://semver.org/lang/es/).

## [1.1.1] - 2026-12-03

### Correcciones
- *(exchange-rates)* Conservar el modelo de respuesta en builds minificados

### Documentación
- *(changelog)* Actualizar registro de cambios para la versión 1.1.0
- Licenciar el proyecto bajo GPLv3 y pasar el README al inglés

### Compilación
- Incrementar versionCode a 2 para la versión 1.1.0
- Actualizar versión a 1.1.1

### Mantenimiento
- Ignorar la carpeta de documentación interna
- Versionar proguard-rules.pro

## [1.1.0] - 2026-12-01

### Nuevas funcionalidades
- *(transactions)* Impedir gastos mayores que el saldo disponible
- *(auth)* Validar el correo electrónico en el registro
- *(settings)* Permitir elegir el idioma de la app
- *(notifications)* Agregar recordatorio recurrente para registrar gastos
- *(settings)* Agregar alemán y francés y rediseñar selector de idioma
- *(auth)* Requerir aceptación de términos y políticas de privacidad

### Correcciones
- *(ui)* Evitar que el teclado tape campos en formularios

### Documentación
- *(changelog)* Añadir registro de cambios generado con git-cliff
- *(changelog)* Actualizar registro con cambios recientes

### Compilación
- Configurar applicationId y versión del build debug
- Actualizar versión a 1.1.0 y habilitar minificación

### Mantenimiento
- *(git)* Ignorar archivos locales de Android Studio
- *(i18n)* Añadir descripciones de la configuración de moneda en alemán y francés
- Ignorar archivo proguard-rules.pro generado localmente

## [1.0.0] - 2026-11-16

### Nuevas funcionalidades
- *(ui)* Mejorar accesibilidad, borrado seguro y formularios
- *(ui)* Rediseñar Inicio, añadir Configuración y pulir textos
- *(transfers)* Añadir transferencias entre cuentas
- *(budgets)* Renovar presupuestos por periodo semanal, mensual o anual
- *(recurring)* Añadir movimientos recurrentes con confirmación manual
- *(statistics)* Añadir pantalla de estadísticas
- *(notifications)* Añadir bandeja y ajustes de notificaciones
- *(notifications)* Avisar cuando un presupuesto se acerca a su límite
- *(goals)* Añadir metas de ahorro
- *(transactions)* Añadir búsqueda y filtros de movimientos
- *(backup)* Configurar el respaldo automático de Android
- *(security)* Bloquear la app con PIN, huella o rostro
- *(backup)* Respaldar y restaurar los datos en un archivo cifrado
- *(attachments)* Adjuntar fotos de recibos a los movimientos
- *(settings)* Añadir tema, exportación a CSV y ajustes de cuenta
- *(web)* Añadir sitio de GitHub Pages con la política de privacidad
- *(i18n)* Añadir traducción al inglés

### Correcciones
- *(db)* Conservar los datos al actualizar desde cualquier versión
- *(auth)* No depender del PBKDF2 del sistema para derivar claves

### Refactorización
- *(di)* Corregir nombre del parámetro en bindAuthRepository

### Documentación
- Actualizar dev.md con el mapa de pendientes
- Añadir la política de privacidad

### Mantenimiento
- Ignorar la carpeta de salida de release

### Otros cambios
- First commit
- Readme and docs init
- Modelos iniciales
- Daos y bd
- Bd completa
- Pantallas de login y register
- Pantallas de categorias y movimientos
- Presupuestos, rediseno home y categorias, system bars y tasas de cambio
- Exclude app/schemas/ from tracking
- Work in progress: UI improvements (accounts, budgets, home), AccountIcons, dev.md, README update
- Actualizar dev.md: schemas eliminados del historial

