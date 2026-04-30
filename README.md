Video: https://github.com/user-attachments/assets/11fffbb1-783d-4077-b454-22fa6de5da8e

# E2 - Formulario + BBDD Cloud (Supabase)

Aplicacion Android desarrollada en Kotlin que implementa un formulario con validacion en tiempo real,
persistencia de datos en Supabase (PostgreSQL cloud) y listado de registros propios ordenados por fecha.

---

## Objetivo

Formulario con validacion que inserta registros en Supabase y muestra el listado de solicitudes
ordenado por fecha descendente, con manejo de errores de red y posibilidad de reintento.

---

## Funcionalidades

### Formulario
- Campos: titulo, descripcion, categoria, prioridad (1-5), email
- Validaciones en tiempo real:
    - Titulo: entre 5 y 60 caracteres
    - Descripcion: entre 20 y 500 caracteres
    - Prioridad: numero entero entre 1 y 5
    - Email: formato valido con @
- Boton deshabilitado hasta que todos los campos sean validos
- Estado "Enviando..." durante el envio (sin doble envio)

### Persistencia y listado
- Insercion en Supabase con confirmacion visual (Guardado correctamente)
- Error claro con mensaje y posibilidad de reintento manual ante fallo de red
- Listado "Mis solicitudes" ordenado por created_at descendente
- Sin duplicados: el boton se bloquea durante el envio

---

## Tecnologias

| Tecnologia              | Version |
|-------------------------|---------|
| Kotlin                  | 1.9.23  |
| Android Gradle Plugin   | 8.5.0   |
| compileSdk / targetSdk  | 34      |
| minSdk                  | 24      |
| Supabase (postgrest-kt) | 1.4.0   |
| Ktor Client Android     | 2.3.0   |
| Kotlinx Coroutines      | 1.7.3   |
| Kotlinx Serialization   | 1.6.0   |

---

## Base de datos - Supabase

### Tabla solicitudes

```sql
CREATE TABLE solicitudes (
    id          BIGSERIAL PRIMARY KEY,
    titulo      TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    categoria   TEXT,
    prioridad   INT  NOT NULL CHECK (prioridad BETWEEN 1 AND 5),
    email       TEXT NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE solicitudes ENABLE ROW LEVEL SECURITY;

CREATE POLICY "allow_all" ON solicitudes
    FOR ALL USING (true) WITH CHECK (true);
```text

---

## Instalacion y configuracion

### 1. Clonar el repositorio

```bash
git clone https://github.com/TU_USUARIO/FormularioSupabase.git
cd FormularioSupabase
```text

### 2. Configurar Supabase

En MainActivity.kt, sustituye las credenciales si usas tu propio proyecto:

```kotlin
supabase = createSupabaseClient(
    supabaseUrl = "https://TU_PROYECTO.supabase.co",
    supabaseKey = "TU_ANON_KEY"
) {
    install(Postgrest)
}
```text

### 3. Crear la tabla en Supabase

Ejecuta el SQL del apartado anterior en Supabase -> SQL Editor.

### 4. Compilar y ejecutar

Abre el proyecto en Android Studio, sincroniza Gradle y pulsa Run.

---

## Estructura del proyecto
app/ ├── src/main/ │ ├── java/com/cpadilso/formulariosupabase/ │ │ ├── MainActivity.kt # Logica principal, validacion y llamadas a Supabase │ │ └── Solicitud.kt # Data class serializable para mapear la tabla │ └── res/ │ └── layout/ │ └── activity_main.xml # UI del formulario y listado ├── build.gradle.kts # Dependencias y configuracion del modulo gradle/ └── libs.versions.toml # Catalogo de versiones centralizado


---

## Demo de prueba

### Fase 1 - Validaciones
1. Dejar campos vacios -> boton deshabilitado
2. Titulo corto (menos de 5 caracteres) -> boton sigue deshabilitado
3. Descripcion corta (menos de 20 caracteres) -> boton sigue deshabilitado
4. Prioridad 9 -> boton sigue deshabilitado
5. Email sin @ -> boton sigue deshabilitado
6. Rellenar todo correctamente -> boton se activa

### Fase 2 - Envio correcto
1. Rellenar formulario con datos validos
2. Pulsar Enviar -> aparece "Enviando..."
3. Confirmar "Guardado correctamente"
4. Verificar que el registro aparece en la lista
5. Verificar en Supabase -> Table Editor que el registro existe

### Fase 3 - Error de red y reintento
1. Activar modo avion en el emulador (... -> Cellular -> No network)
2. Rellenar y pulsar Enviar
3. Confirmar mensaje de error de red
4. Reactivar la red
5. Pulsar Enviar -> Guardado correctamente
6. Verificar que solo hay 1 registro nuevo en Supabase (sin duplicados)

---

## Comandos Git

```bash
# Primer commit
git init
git add .
git commit -m "feat: E2 formulario Supabase funcional"
git remote add origin https://github.com/TU_USUARIO/FormularioSupabase.git
git push -u origin main

# Commits posteriores
git add .
git commit -m "fix: descripcion del cambio"
git push

# Ver historial
git log --oneline

# Ver estado actual
git status
```text

---

## Autor

cpadilso
Proyecto academico - Ejercicio E2
NTT Data
