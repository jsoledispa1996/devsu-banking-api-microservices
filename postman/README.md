# 🧪 Guía Completa de Pruebas - Banking API Microservices

**Versión**: 2.1.0  
**Última actualización**: 1 de Noviembre 2025

---

## � Documentación Disponible

### 🚀 Para Empezar Rápido
- **[QUICK_START_V2.md](./QUICK_START_V2.md)** - Inicio en 5 minutos
  - Configuración rápida
  - Primeros pasos
  - Flujos comunes
  - Troubleshooting básico

### 📋 Para Entender las Mejoras
- **[RELEASE_NOTES_V2.md](./RELEASE_NOTES_V2.md)** - Notas de la versión 2.0.0
  - Características principales
  - Scripts automáticos
  - Tests incluidos
  - Beneficios por rol

### 📊 Para Comparar Versiones
- **[COMPARISON_V1_VS_V2.md](./COMPARISON_V1_VS_V2.md)** - V1 vs V2 detallado
  - Tabla comparativa
  - Antes/Después
  - Métricas de mejora
  - Impacto en UX

### 📖 Para Ver Detalles Técnicos
- **[CHANGELOG_V2.md](./CHANGELOG_V2.md)** - Registro de cambios
  - Todas las mejoras implementadas
  - Ejemplos de código
  - Roadmap futuro
  - Problemas resueltos

### 📁 Archivo Principal
- **[Banking API - Microservicios V2.postman_collection.json](./Banking%20API%20-%20Microservicios%20V2.postman_collection.json)** - Colección Postman
  - Importar en Postman
  - Scripts automáticos incluidos
  - Tests pre-configurados
  - Ejemplos de respuestas

---

## �📋 Tabla de Contenidos

1. [Novedades Versión 2.0](#-novedades-versión-20)
2. [Requisitos Previos](#-requisitos-previos)
3. [Configuración Inicial](#-configuración-inicial)
4. [Importar Colección en Postman](#-importar-colección-en-postman)
5. [Configurar Variables](#-configurar-variables)
6. [Flujo de Pruebas Completo](#-flujo-de-pruebas-completo)
7. [Casos de Prueba por Módulo](#-casos-de-prueba-por-módulo)
8. [Troubleshooting](#-troubleshooting)
9. [Ejemplos de Respuestas](#-ejemplos-de-respuestas)

---

## 🎉 Novedades Versión 2.1

### Cambios Importantes en la Arquitectura

#### ✅ JWT Expira en 5 Minutos (300000ms)
El token ahora expira en **5 minutos** para mayor seguridad. Configurado centralmente en `.env`:
```bash
JWT_EXPIRATION=300000
```

#### ✅ Blacklist en Memoria (No Redis en Gateway)
El Gateway usa validación JWT estándar sin sistema de blacklist implementado.

#### ✅ Redis Solo para Cache
Redis ahora se usa **únicamente** para cache distribuido en:
- Client Service (clientes)
- Account Service (cuentas, movimientos)

#### ✅ Health Endpoints Simplificados
Todos los servicios tienen endpoint `/health` que retorna "UP" sin autenticación:
- `GET /api/clientes/health`
- `GET /api/cuentas/health`
- `GET /api/movimientos/health`
- `GET /api/reportes/health`

### Mejoras de v2.0 (Mantenidas)

#### ✅ Auto-guardado de Token JWT
El token se guarda automáticamente después del login y se incluye en todas las peticiones autenticadas.

```javascript
// Ya no necesitas copiar/pegar el token manualmente
// El script post-login lo hace automáticamente
✅ Token guardado exitosamente
⏰ Expira en 5 minutos: 01/11/2025 14:30:00
```

#### ✅ Advertencias de Expiración
Sistema inteligente que te avisa cuando el token está por expirar:

```javascript
⏰ Token válido por 2 minuto(s) más
⚠️ Token expirado. Ejecuta Login nuevamente.
```

#### ✅ Tests Automáticos
Cada endpoint incluye validaciones automáticas:
- Códigos de estado HTTP
- Estructura de respuestas
- Campos obligatorios
- Tipos de datos

#### ✅ Ejemplos de Respuestas
Respuestas de ejemplo para:
- Casos exitosos (200, 201, 204)
- Errores comunes (401, 404, 409)

#### ✅ Documentación Enriquecida
- Tablas de permisos (ADMIN vs USER)
- Descripciones detalladas con Markdown
- Casos de uso y validaciones

### 🔄 Migración desde v2.0

Si usas la versión anterior:

**Cambios que debes saber**:
1. **JWT expira en 5 minutos** (antes era 3 minutos en v2.0 o 24h en v1.0)
2. **Health endpoints**: Ahora retornan texto simple "UP" en lugar de JSON
3. **No más Actuator**: Endpoints `/actuator/*` eliminados
4. **Redis**: Solo para cache (no en Gateway)

---

## ✅ Requisitos Previos

### 1. Software Necesario
- ✅ **Docker Desktop** instalado y corriendo
- ✅ **Postman** (última versión recomendada)
- ✅ **Git** (para clonar el repositorio)
- ✅ **Java 11** (solo para desarrollo local sin Docker)

### 2. Servicios Levantados

**Con Docker Compose (RECOMENDADO)**:
```bash
# Desde la raíz del proyecto
docker-compose up -d --build

# Verificar que todos los servicios estén corriendo
docker-compose ps

# Deberías ver:
# devsu-mysql-account    Up  3306/tcp (internal)
# devsu-mysql-client     Up  3306/tcp (internal)
# devsu-gateway-service  Up  0.0.0.0:8080->8080/tcp ← ÚNICO puerto público
# devsu-account-service  Up  8082/tcp (internal only)
# devsu-client-service   Up  8081/tcp (internal only)
```

**⚠️ IMPORTANTE**: Solo el puerto **8080** (Gateway) está expuesto al host desde v1.2.0.

### 3. Verificar Estado de Servicios

```bash
# Health check simple (sin autenticación)
curl http://localhost:8080/api/clientes/health
curl http://localhost:8080/api/cuentas/health
curl http://localhost:8080/api/reportes/health

# Esperado: UP
```

---

## 🚀 Configuración Inicial

### Paso 1: Clonar el Repositorio (si aún no lo has hecho)

```bash
git clone <repository-url>
cd devsu-banking-api-microservices
```

### Paso 2: Levantar los Servicios

```bash
# Construir y levantar todos los servicios
docker-compose up -d --build

# Ver logs en tiempo real (opcional)
docker-compose logs -f

# Para detener los servicios
docker-compose down
```

### Paso 3: Esperar Inicialización (primera vez)

Los servicios tardan ~30-60 segundos en estar completamente operativos:
- MySQL inicializa las bases de datos
- Spring Boot arranca los servicios
- Gateway se conecta a los servicios backend

**Verificación**:
```bash
# Esperar hasta que este comando retorne UP
curl http://localhost:8080/api/clientes/health
```

---

## 📥 Importar Colección en Postman

### Opción 1: Importar desde Archivo (RECOMENDADO)

1. Abre **Postman**
2. Click en **Import** (botón superior izquierdo)
3. Selecciona **File**
4. Navega a: `postman/Banking API - Microservicios V2.postman_collection.json`
5. Click **Import**
6. ✅ Verás la colección "Banking API - Microservicios V2"

### ✨ Nuevas Características v2.1

Después de importar, notarás:

#### 📝 Documentación Actualizada
- JWT expira en **5 minutos** (300000ms)
- Health endpoints simplificados
- Sin Actuator, sin MongoDB
- Sin sistema de blacklist

#### 🤖 Scripts Automáticos (v2.0+)
- Auto-guardado de token en `{{authToken}}`
- Tracking de expiración en `{{tokenExpiration}}`
- Logs con emojis en Postman Console

#### 🧪 Tests Incluidos
- Validaciones automáticas de HTTP status
- Verificación de estructura JSON
- Tests de campos obligatorios

#### 📚 Ejemplos de Respuestas
- Casos exitosos (200, 201, 204)
- Errores comunes (401, 404, 409)
- Cuerpos de respuesta reales

---

## ⚙️ Configurar Variables

### Variables Incluidas (Auto-configuradas)

La colección v2.1 ya incluye las variables necesarias:

| Variable          | Valor por Defecto         | Descripción                           |
|-------------------|---------------------------|---------------------------------------|
| `baseURLGW`       | `http://localhost:8080`   | ✅ Gateway único                      |
| `authToken`       | `(vacío)`                 | 🔑 Auto-guardado desde login          |
| `tokenExpiration` | `(vacío)`                 | ⏰ Timestamp ISO 8601 de expiración   |

### ⚠️ Variables Obsoletas Eliminadas

Las siguientes variables **YA NO existen** en v2.0+:

| Variable     | Estado        | Motivo                               |
|--------------|---------------|--------------------------------------|
| `baseURLCLI` | ❌ Eliminada  | Puerto 8081 no expuesto en Docker    |
| `baseURLCU`  | ❌ Eliminada  | Puerto 8082 no expuesto en Docker    |

### Verificar Variables

1. Click derecho en la colección
2. **Edit**
3. Pestaña **Variables**
4. Verificar que `baseURLGW` = `http://localhost:8080`

**No necesitas modificar nada más** - las variables `authToken` y `tokenExpiration` se gestionan automáticamente.

---

## 🔄 Flujo de Pruebas Completo

### 1️⃣ Autenticación (OBLIGATORIO)

#### A. Ejecutar Login

1. Expandir carpeta **Auth Service**
2. Seleccionar **Login (Obtener Token JWT)**
3. Verificar body:
   ```json
   {
     "username": "admin",
     "password": "any"
   }
   ```
4. Click **Send**

#### B. Verificar Auto-guardado

Después del login, abre **Postman Console** (View → Show Postman Console):

```
✅ Token guardado exitosamente
⏰ Expira en 5 minutos: 01/11/2025 14:30:00
🔑 Token: eyJhbGciOiJIUzI1NiI...
```

#### C. Validar Token (Opcional)

1. Seleccionar **Validar Token JWT**
2. Click **Send**
3. Verificar respuesta:
   ```json
   {
     "username": "admin",
     "roles": ["ROLE_ADMIN"],
     "valid": true
   }
   ```

Console mostrará:
```
⏰ Token válido por 5 minuto(s) más
```

### 2️⃣ Gestión de Clientes

Todos los endpoints usan automáticamente `{{authToken}}`:

#### A. Crear Cliente
```json
POST /api/clientes
{
  "nombre": "José Soledispa",
  "genero": "Masculino",
  "edad": 30,
  "identificacion": "2400036498",
  "direccion": "Calle 123",
  "telefono": "0960696292",
  "clienteId": "CLI105",
  "contrasena": "prueba123"
}
```

**Tests automáticos verifican**:
- ✅ Status 201 Created
- ✅ Respuesta contiene `id`, `clienteId`, `nombre`

#### B. Consultar Cliente
```
GET /api/clientes/clienteId/CLI105
```

**Tests automáticos verifican**:
- ✅ Status 200 OK
- ✅ Datos completos del cliente

#### C. Listar Clientes
```
GET /api/clientes
```

**Tests automáticos verifican**:
- ✅ Status 200 OK
- ✅ Respuesta es un array

### 3️⃣ Gestión de Cuentas

#### A. Crear Cuenta
```json
POST /api/cuentas
{
  "numeroCuenta": "2400040",
  "tipoCuenta": "Ahorro",
  "saldoInicial": 10000.00,
  "estado": true,
  "clienteId": "CLI105"
}
```

#### B. Consultar Cuenta
```
GET /api/cuentas/numero/2400040
```

### 4️⃣ Movimientos Bancarios

#### A. Registrar Depósito
```json
POST /api/movimientos
{
  "tipoMovimiento": "DEPOSITO",
  "valor": 5000.00,
  "numeroCuenta": "2400040",
  "descripcion": "Depósito en efectivo"
}
```

#### B. Registrar Retiro
```json
POST /api/movimientos
{
  "tipoMovimiento": "RETIRO",
  "valor": 1000.00,
  "numeroCuenta": "2400040",
  "descripcion": "Retiro en cajero"
}
```

#### C. Intentar Retiro sin Saldo (Error Esperado)
```json
POST /api/movimientos
{
  "tipoMovimiento": "RETIRO",
  "valor": 999999.00,
  "numeroCuenta": "2400040",
  "descripcion": "Retiro sin fondos"
}
```

**Respuesta esperada** (409 Conflict):
```json
{
  "error": "Saldo no disponible"
}
```

### 5️⃣ Reportes

#### A. Reporte por Cliente y Fechas
```
GET /api/reportes/cliente/CLI105?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59
```

#### B. Movimientos Recientes (Último Mes)
```
GET /api/reportes/cliente/CLI105/recientes?dias=30
```

#### C. Estadísticas de Cuenta
```
GET /api/reportes/cuenta/2400040/estadisticas?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59
```

---

## ⏰ Gestión de Expiración del Token

### ¿Qué pasa después de 5 minutos?

El token JWT expira exactamente **5 minutos** después del login (configurado en `.env` como `JWT_EXPIRATION=300000`).

### Síntomas de Token Expirado

#### 1. Error 401 en Requests
```json
{
  "error": "Token expirado o inválido"
}
```

#### 2. Advertencia en Console
Ejecuta **Validar Token JWT** y verás:
```
⚠️ Token expirado. Ejecuta Login nuevamente.
```

### Solución: Re-autenticarse

1. Volver a **Auth Service** → **Login**
2. Click **Send**
3. Verificar en console:
   ```
   ✅ Token guardado exitosamente
   ⏰ Expira en 5 minutos: [nueva fecha]
   ```
4. Continuar con las pruebas

### Monitoreo Proactivo

Antes de ejecutar requests importantes, verifica el estado:

1. Ejecutar **Validar Token JWT**
2. Ver en console:
   ```
   ⏰ Token válido por 1 minuto(s) más
   ```
3. Si queda poco tiempo, renovar con Login

---### Opción 2: Importar arrastrando

1. Abre **Postman**
2. Arrastra el archivo `Banking API - Microservicios V2.postman_collection.json` a la ventana de Postman
3. Confirma la importación

### Verificación de Importación

Deberías ver una colección con estos folders:
- 🔐 **Auth Service** (2 requests: Login, Validate)
- 👤 **Client Service** (8 requests incluye Health)
- 💰 **Account Service - Cuentas** (9 requests incluye Health)
- 💸 **Account Service - Movimientos** (8 requests incluye Health)
- 📊 **Account Service - Reportes** (8 requests incluye Health)

**Total**: 35 endpoints listos para probar

---

## ⚙️ Configurar Variables

### Variables de Colección

La colección ya viene configurada con variables por defecto:

| Variable    | Valor                     | Uso                                      |
|-------------|---------------------------|------------------------------------------|
| `baseURLGW` | `http://localhost:8080`   | ✅ **Usar siempre** (Gateway)            |
| `authToken` | (auto)                    | Token JWT (se guarda automáticamente)    |

### Verificar Variables

1. Click derecho en la colección **"Banking API - Microservicios V2"**
2. Selecciona **Edit**
3. Ve a la pestaña **Variables**
4. Verifica que `baseURLGW` tenga el valor `http://localhost:8080`

### Cambiar para Otros Entornos

**Para desarrollo local** (sin Docker):
- Cambia `baseURLGW` a `http://localhost:8080`
- Los puertos 8081/8082 estarán disponibles directamente

**Para producción/staging**:
- Cambia `baseURLGW` a la URL del gateway en la nube
- Ejemplo: `https://api.banking.example.com`

---

## 🎯 Flujo de Pruebas Completo

### Flujo Básico (Quick Start - 5 minutos)

```
1. Login (Obtener Token JWT)
   └─ POST /api/auth/login
   
2. Listar Clientes (Validar autenticación)
   └─ GET /api/clientes
   
3. Crear Cuenta (Validar autorización ADMIN)
   └─ POST /api/cuentas
   
4. Registrar Movimiento (Depósito)
   └─ POST /api/movimientos
   
5. Consultar Reporte
   └─ GET /api/reportes/cliente/CLI100
```

### Flujo Completo (CRUD Completo - 15 minutos)

#### 1️⃣ Autenticación (OBLIGATORIO primero)

```http
POST {{baseURLGW}}/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "any"
}
```

**Usuarios disponibles**:
- `admin/any` → ROLE_ADMIN (acceso completo)
- `user/any` → ROLE_USER (solo lectura)

✅ **El token se guarda automáticamente** en la variable `{{authToken}}`

#### 2️⃣ CRUD de Clientes

```http
# Listar Clientes
GET {{baseURLGW}}/api/clientes
Authorization: Bearer {{authToken}}

# Crear Cliente (requiere ROLE_ADMIN)
POST {{baseURLGW}}/api/clientes
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "clienteId": "CLI200",
  "nombre": "Juan Pérez",
  "genero": "Masculino",
  "edad": 35,
  "identificacion": "1234567890",
  "direccion": "Calle 123",
  "telefono": "0987654321",
  "contrasena": "password123",
  "estado": true
}

# Actualizar Cliente
PUT {{baseURLGW}}/api/clientes/1
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "clienteId": "CLI200",
  "nombre": "Juan Pérez Actualizado",
  "genero": "Masculino",
  "edad": 36,
  "identificacion": "1234567890",
  "direccion": "Calle 456 Nueva",
  "telefono": "0987654321",
  "contrasena": "password123",
  "estado": true
}

# Obtener por ClienteId
GET {{baseURLGW}}/api/clientes/clienteId/CLI200
Authorization: Bearer {{authToken}}

# Activar/Desactivar
PATCH {{baseURLGW}}/api/clientes/6/estado
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "estado": false
}

# Eliminar (lógica - marca estado=false)
DELETE {{baseURLGW}}/api/clientes/5
Authorization: Bearer {{authToken}}

# Eliminar (física - elimina de BD)
DELETE {{baseURLGW}}/api/clientes/4/fisico
Authorization: Bearer {{authToken}}
```

#### 3️⃣ CRUD de Cuentas

```http
# Crear Cuenta
POST {{baseURLGW}}/api/cuentas
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "numeroCuenta": "2400040",
  "tipoCuenta": "Ahorro",
  "saldoInicial": 10000.00,
  "saldoActual": 10000.00,
  "estado": true,
  "clienteId": "CLI100"
}

# Listar Cuentas
GET {{baseURLGW}}/api/cuentas
Authorization: Bearer {{authToken}}

# Obtener por Número de Cuenta
GET {{baseURLGW}}/api/cuentas/numero/2400036
Authorization: Bearer {{authToken}}

# Obtener Cuentas de un Cliente
GET {{baseURLGW}}/api/cuentas/cliente/CLI100
Authorization: Bearer {{authToken}}

# Actualizar Cuenta
PUT {{baseURLGW}}/api/cuentas/numero/2400039
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "numeroCuenta": "2400039",
  "tipoCuenta": "Ahorro",
  "saldoInicial": 700.00,
  "estado": true,
  "clienteId": "CLI100"
}

# Activar/Desactivar Cuenta
PATCH {{baseURLGW}}/api/cuentas/7/estado
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "estado": false
}

# Eliminar Cuenta (lógica)
DELETE {{baseURLGW}}/api/cuentas/2
Authorization: Bearer {{authToken}}

# Eliminar Cuenta (física)
DELETE {{baseURLGW}}/api/cuentas/3/fisico
Authorization: Bearer {{authToken}}
```

#### 4️⃣ Movimientos Bancarios

```http
# Registrar Depósito
POST {{baseURLGW}}/api/movimientos
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "tipoMovimiento": "DEPOSITO",
  "valor": 6000.00,
  "numeroCuenta": "2400036",
  "descripcion": "Depósito en efectivo"
}

# Registrar Retiro
POST {{baseURLGW}}/api/movimientos
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "tipoMovimiento": "RETIRO",
  "valor": 1000.00,
  "numeroCuenta": "2400036",
  "descripcion": "Retiro en cajero"
}

# Intentar Retiro sin Saldo (Error esperado)
POST {{baseURLGW}}/api/movimientos
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "tipoMovimiento": "RETIRO",
  "valor": 10000000.00,
  "numeroCuenta": "2400036",
  "descripcion": "Retiro sin saldo suficiente"
}

# Esperado: 409 Conflict - "Saldo no disponible"

# Listar Movimientos
GET {{baseURLGW}}/api/movimientos
Authorization: Bearer {{authToken}}

# Movimientos por Cuenta
GET {{baseURLGW}}/api/movimientos/cuenta/2400036
Authorization: Bearer {{authToken}}

# Movimientos por Cliente
GET {{baseURLGW}}/api/movimientos/cliente/CLI100
Authorization: Bearer {{authToken}}

# Actualizar Movimiento (solo descripción)
PATCH {{baseURLGW}}/api/movimientos/2
Authorization: Bearer {{authToken}}
Content-Type: application/json

{
  "descripcion": "Retiro cajero automático TEST"
}

# Eliminar Movimiento
DELETE {{baseURLGW}}/api/movimientos/3
Authorization: Bearer {{authToken}}
```

#### 5️⃣ Reportes

```http
# Reporte por Cliente y Fechas
GET {{baseURLGW}}/api/reportes/cliente/CLI100?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59
Authorization: Bearer {{authToken}}

# Reporte por Cuenta y Fechas
GET {{baseURLGW}}/api/reportes/cuenta/2400036?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59
Authorization: Bearer {{authToken}}

# Movimientos Recientes (últimos 30 días)
GET {{baseURLGW}}/api/reportes/cliente/CLI100/recientes?dias=30
Authorization: Bearer {{authToken}}

# Estadísticas de Cuenta
GET {{baseURLGW}}/api/reportes/cuenta/2400036/estadisticas?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59
Authorization: Bearer {{authToken}}

# Reportes rápidos
GET {{baseURLGW}}/api/reportes/cliente/CLI100/hoy
GET {{baseURLGW}}/api/reportes/cliente/CLI100/semana
GET {{baseURLGW}}/api/reportes/cliente/CLI100/mes
```

---

## 📝 Casos de Prueba por Módulo

### 🔐 Auth Service

| # | Caso de Prueba              | Endpoint            | Método | Expected Result     |
|---|-----------------------------|---------------------|--------|---------------------|
| 1 | Login exitoso (ADMIN)       | `/api/auth/login`   | POST   | 200 OK + Token JWT  |
| 2 | Login exitoso (USER)        | `/api/auth/login`   | POST   | 200 OK + Token JWT  |
| 3 | Login credenciales inválidas | `/api/auth/login`   | POST   | 401 Unauthorized    |
| 4 | Validar token válido        | `/api/auth/validate` | GET    | 200 OK + claims     |
| 5 | Validar token inválido      | `/api/auth/validate` | GET    | 401 Unauthorized    |

**Datos de prueba**:
```json
// Admin
{"username": "admin", "password": "any"}

// User (solo lectura)
{"username": "user", "password": "any"}
```

---

### 👤 Client Service

| #  | Caso de Prueba                | Endpoint                         | Método | Role  | Expected         |
|----|-------------------------------|----------------------------------|--------|-------|------------------|
| 1  | Health check                  | `/api/clientes/health`           | GET    | -     | 200 OK           |
| 2  | Listar clientes (ADMIN)       | `/api/clientes`                  | GET    | ADMIN | 200 OK + lista   |
| 3  | Listar clientes (USER)        | `/api/clientes`                  | GET    | USER  | 200 OK + lista   |
| 4  | Listar clientes (sin token)   | `/api/clientes`                  | GET    | -     | 401 Unauthorized |
| 5  | Crear cliente (ADMIN)         | `/api/clientes`                  | POST   | ADMIN | 201 Created      |
| 6  | Crear cliente (USER)          | `/api/clientes`                  | POST   | USER  | 403 Forbidden    |
| 7  | Crear cliente duplicado       | `/api/clientes`                  | POST   | ADMIN | 409 Conflict     |
| 8  | Obtener por ClienteId         | `/api/clientes/clienteId/CLI100` | GET    | USER  | 200 OK           |
| 9  | Obtener ClienteId inexistente | `/api/clientes/clienteId/XXX`    | GET    | USER  | 404 Not Found    |
| 10 | Actualizar cliente (ADMIN)    | `/api/clientes/1`                | PUT    | ADMIN | 200 OK           |
| 11 | Actualizar cliente (USER)     | `/api/clientes/1`                | PUT    | USER  | 403 Forbidden    |
| 12 | Activar/Desactivar            | `/api/clientes/6/estado`         | PATCH  | ADMIN | 200 OK           |
| 13 | Eliminar lógica               | `/api/clientes/5`                | DELETE | ADMIN | 204 No Content   |
| 14 | Eliminar física               | `/api/clientes/4/fisico`         | DELETE | ADMIN | 204 No Content   |

**Clientes precargados**:
- `CLI100` - Jose Lema
- `CLI200` - Marianela Montalvo
- `CLI300` - Juan Osorio

---

### 💰 Account Service - Cuentas

| #  | Caso de Prueba                   | Endpoint                        | Método | Role  | Expected        |
|----|----------------------------------|---------------------------------|--------|-------|-----------------|
| 1  | Health check                     | `/api/cuentas/health`           | GET    | -     | 200 OK          |
| 2  | Crear cuenta (ADMIN)             | `/api/cuentas`                  | POST   | ADMIN | 201 Created     |
| 3  | Crear cuenta (USER)              | `/api/cuentas`                  | POST   | USER  | 403 Forbidden   |
| 4  | Crear cuenta duplicada           | `/api/cuentas`                  | POST   | ADMIN | 409 Conflict    |
| 5  | Crear cuenta cliente inexistente | `/api/cuentas`                  | POST   | ADMIN | 404 Not Found   |
| 6  | Listar cuentas                   | `/api/cuentas`                  | GET    | USER  | 200 OK + lista  |
| 7  | Obtener por número cuenta        | `/api/cuentas/numero/2400036`   | GET    | USER  | 200 OK          |
| 8  | Obtener cuentas de cliente       | `/api/cuentas/cliente/CLI100`   | GET    | USER  | 200 OK + lista  |
| 9  | Actualizar cuenta (ID)           | `/api/cuentas/5`                | PUT    | ADMIN | 200 OK          |
| 10 | Actualizar (número cuenta)       | `/api/cuentas/numero/2400039`   | PUT    | ADMIN | 200 OK          |
| 11 | Activar/Desactivar               | `/api/cuentas/7/estado`         | PATCH  | ADMIN | 200 OK          |
| 12 | Eliminar lógica                  | `/api/cuentas/2`                | DELETE | ADMIN | 204 No Content  |
| 13 | Eliminar física                  | `/api/cuentas/3/fisico`         | DELETE | ADMIN | 204 No Content  |

**Cuentas precargadas**:
- `2400036` - Ahorro - CLI100 - $2000
- `2400037` - Corriente - CLI200 - $100
- `2400038` - Ahorro - CLI300 - $0
- `2400039` - Ahorro - CLI100 - $540

---

### 💸 Account Service - Movimientos

| #  | Caso de Prueba               | Endpoint                           | Método | Expected         |
|----|------------------------------|------------------------------------|--------|------------------|
| 1  | Health check                 | `/api/movimientos/health`          | GET    | 200 OK           |
| 2  | Registrar depósito           | `/api/movimientos`                 | POST   | 201 Created      |
| 3  | Registrar retiro válido      | `/api/movimientos`                 | POST   | 201 Created      |
| 4  | Retiro sin saldo             | `/api/movimientos`                 | POST   | 409 Conflict     |
| 5  | Movimiento cuenta inexistente | `/api/movimientos`                 | POST   | 404 Not Found    |
| 6  | Movimiento cuenta inactiva   | `/api/movimientos`                 | POST   | 400 Bad Request  |
| 7  | Listar movimientos           | `/api/movimientos`                 | GET    | 200 OK + lista   |
| 8  | Movimientos por cuenta       | `/api/movimientos/cuenta/2400036`  | GET    | 200 OK + filtrados |
| 9  | Movimientos por cliente      | `/api/movimientos/cliente/CLI100`  | GET    | 200 OK + filtrados |
| 10 | Actualizar descripción       | `/api/movimientos/2`               | PATCH  | 200 OK           |
| 11 | Eliminar movimiento          | `/api/movimientos/3`               | DELETE | 204 No Content   |

**Tipos de movimiento**:
- `DEPOSITO` - Incrementa saldo
- `RETIRO` - Decrementa saldo (valida saldo disponible)

---

### 📊 Account Service - Reportes

| # | Caso de Prueba                 | Endpoint                                          | Expected       |
|---|--------------------------------|---------------------------------------------------|----------------|
| 1 | Health check                   | `/api/reportes/health`                            | 200 OK         |
| 2 | Reporte cliente + fechas       | `/api/reportes/cliente/CLI100?fechas`             | 200 OK + JSON  |
| 3 | Reporte cuenta + fechas        | `/api/reportes/cuenta/2400036?fechas`             | 200 OK + JSON  |
| 4 | Movimientos recientes 30 días  | `/api/reportes/cliente/CLI100/recientes?dias=30`  | 200 OK         |
| 5 | Estadísticas cuenta            | `/api/reportes/cuenta/2400036/estadisticas?fechas` | 200 OK + stats |
| 6 | Reporte del día                | `/api/reportes/cliente/CLI100/hoy`                | 200 OK         |
| 7 | Reporte de la semana           | `/api/reportes/cliente/CLI100/semana`             | 200 OK         |

---

## ⚠️ Troubleshooting

### Error: Connection Refused (Puerto 8081/8082)

```
GET http://localhost:8081/api/clientes
Error: connect ECONNREFUSED 127.0.0.1:8081
```

**Causa**: Desde v1.2.0, los puertos 8081 y 8082 **NO están expuestos** al host en Docker.

**Solución**: Usar el gateway en puerto 8080:
```
✅ GET http://localhost:8080/api/clientes
```

---

### Error: 401 Unauthorized

```json
{
  "timestamp": "2025-10-31T12:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required"
}
```

**Causa**: No se envió el token JWT o el token es inválido/expirado.

**Solución**:
1. Ejecutar `POST /api/auth/login` primero
2. Verificar que Postman guardó el token en `{{authToken}}`
3. Verificar que el request tiene header: `Authorization: Bearer {{authToken}}`

---

### Error: 403 Forbidden

```json
{
  "timestamp": "2025-10-31T12:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied"
}
```

**Causa**: El token es válido pero el usuario no tiene el rol necesario.

**Solución**:
- Para operaciones `POST/PUT/DELETE`: Usar `admin/any`
- Para operaciones `GET`: Puede usar `user/any` o `admin/any`

---

### Error: 409 Conflict - Saldo no disponible

```json
{
  "error": "Saldo no disponible"
}
```

**Causa**: Intentaste hacer un retiro mayor al saldo disponible.

**Solución**:
1. Consultar saldo actual: `GET /api/cuentas/numero/2400036`
2. Ajustar el monto del retiro
3. O hacer un depósito primero

---

### Error: 404 Not Found - Cliente no encontrado

```json
{
  "error": "Cliente no encontrado con clienteId: XXX"
}
```

**Causa**: El `clienteId` no existe en la base de datos.

**Solución**:
1. Listar clientes existentes: `GET /api/clientes`
2. Usar un `clienteId` válido: `CLI100`, `CLI200`, `CLI300`
3. O crear un nuevo cliente primero

---

### Error: 409 Conflict - Ya existe

```json
{
  "error": "Ya existe un cliente con el clienteId: CLI100"
}
```

**Causa**: Intentaste crear un cliente/cuenta con un ID que ya existe.

**Solución**:
- Usar un `clienteId` o `numeroCuenta` diferente
- O actualizar el existente con `PUT`

---

### Servicios no responden después de docker-compose up

**Síntomas**:
- `curl http://localhost:8080/api/clientes/health` retorna error
- Docker logs muestran errores de conexión a MySQL

**Solución**:
```bash
# Detener todos los contenedores
docker-compose down

# Limpiar volúmenes (CUIDADO: borra datos)
docker-compose down -v

# Reconstruir e iniciar
docker-compose up -d --build

# Esperar ~60 segundos y verificar
docker-compose ps
curl http://localhost:8080/api/clientes/health
```

---

### Token JWT expira muy rápido

**Configuración actual**: 5 minutos (300000ms) configurado en `.env`

**Para cambiar** (solo desarrollo):
```bash
# En .env
JWT_EXPIRATION=600000  # 10 minutos
```

Luego reiniciar servicios:
```bash
docker-compose down
docker-compose up -d --build
```

---

## 📊 Ejemplos de Respuestas

### Login Exitoso (200 OK)

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIlJPTEVfQURNSU4iXSwiaWF0IjoxNjk4NzY4MDAwLCJleHAiOjE2OTg4NTQ0MDB9.abc123...",
  "type": "Bearer",
  "username": "admin",
  "roles": ["ROLE_ADMIN"],
  "expiresIn": 86400000
}
```

### Listar Clientes (200 OK)

```json
[
  {
    "id": 1,
    "clienteId": "CLI100",
    "nombre": "Jose Lema",
    "genero": "Masculino",
    "edad": 30,
    "identificacion": "1234567890",
    "direccion": "Otavalo sn y principal",
    "telefono": "098254785",
    "estado": true
  },
  {
    "id": 2,
    "clienteId": "CLI200",
    "nombre": "Marianela Montalvo",
    "genero": "Femenino",
    "edad": 28,
    "identificacion": "0987654321",
    "direccion": "Amazonas y NNUU",
    "telefono": "097548965",
    "estado": true
  }
]
```

### Crear Cuenta (201 Created)

```json
{
  "id": 5,
  "numeroCuenta": "2400040",
  "tipoCuenta": "Ahorro",
  "saldoInicial": 10000.00,
  "saldoActual": 10000.00,
  "estado": true,
  "clienteId": "CLI100",
  "nombreCliente": "Jose Lema"
}
```

### Registrar Depósito (201 Created)

```json
{
  "id": 10,
  "fecha": "2025-10-31T15:30:00",
  "tipoMovimiento": "DEPOSITO",
  "valor": 6000.00,
  "saldo": 8000.00,
  "numeroCuenta": "2400036",
  "nombreCliente": "Jose Lema",
  "descripcion": "Depósito en efectivo"
}
```

### Reporte Cliente (200 OK)

```json
{
  "clienteId": "CLI100",
  "nombreCliente": "Jose Lema",
  "fechaInicio": "2025-01-01T00:00:00",
  "fechaFin": "2025-12-31T23:59:59",
  "cuentas": [
    {
      "numeroCuenta": "2400036",
      "tipoCuenta": "Ahorro",
      "saldoActual": 8000.00,
      "estado": true,
      "movimientos": [
        {
          "id": 10,
          "fecha": "2025-10-31T15:30:00",
          "tipoMovimiento": "DEPOSITO",
          "valor": 6000.00,
          "saldo": 8000.00,
          "descripcion": "Depósito en efectivo"
        },
        {
          "id": 9,
          "fecha": "2025-10-30T10:15:00",
          "tipoMovimiento": "RETIRO",
          "valor": -1000.00,
          "saldo": 2000.00,
          "descripcion": "Retiro en cajero"
        }
      ]
    }
  ]
}
```

### Health Check (200 OK)

```
UP
```

**Nota**: Health endpoints retornan texto simple "UP".

---

## 🎯 Checklist de Validación Completa

Usa este checklist para verificar que todos los módulos funcionan:

### Autenticación
- [ ] Login como ADMIN exitoso
- [ ] Login como USER exitoso
- [ ] Token se guarda automáticamente en `{{authToken}}`
- [ ] Validar token retorna claims correctos

### Client Service
- [ ] Listar clientes (con token)
- [ ] Crear cliente con ROLE_ADMIN
- [ ] Crear cliente con ROLE_USER falla (403)
- [ ] Obtener cliente por ClienteId
- [ ] Actualizar cliente
- [ ] Desactivar cliente
- [ ] Eliminar cliente

### Account Service - Cuentas
- [ ] Crear cuenta para cliente existente
- [ ] Crear cuenta para cliente inexistente falla (404)
- [ ] Listar todas las cuentas
- [ ] Obtener cuentas de un cliente
- [ ] Actualizar cuenta
- [ ] Desactivar cuenta

### Account Service - Movimientos
- [ ] Registrar depósito incrementa saldo
- [ ] Registrar retiro decrementa saldo
- [ ] Retiro sin saldo falla (409)
- [ ] Listar movimientos de una cuenta
- [ ] Actualizar descripción de movimiento

### Reportes
- [ ] Reporte de cliente con rango de fechas
- [ ] Reporte de cuenta específica
- [ ] Movimientos recientes (últimos 30 días)
- [ ] Estadísticas de cuenta
- [ ] Reportes rápidos (hoy/semana/mes)

### Observabilidad
- [ ] Health check de Client Service retorna UP
- [ ] Health check de Account Service retorna UP
- [ ] Health check de Reportes retorna UP

---

## 📚 Recursos Adicionales

- **Documentación Principal**: Ver `../README.md`
- **Arquitectura del Sistema**: Ver sección de arquitectura en README principal
- **Configuración Docker**: Ver `../docker-compose.yml` y `../.env`
- **Scripts SQL**: Ver `../BaseDatos/` para schema y datos iniciales

---

## 🆘 Soporte

Si encuentras problemas:

1. **Verificar logs de Docker**:
   ```bash
   docker-compose logs -f
   ```

2. **Verificar estado de servicios**:
   ```bash
   docker-compose ps
   curl http://localhost:8080/api/clientes/health
   ```

3. **Revisar este documento**: Sección [Troubleshooting](#-troubleshooting)

4. **Verificar configuración**:
   - JWT expira en 5 minutos
   - Redis solo para cache
   - Health endpoints sin autenticación

---

**Última actualización**: Noviembre 2025  
**Versión de API**: 1.3.0  
**Autor**: Devsu Banking Team
