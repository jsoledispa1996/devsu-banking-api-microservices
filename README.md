# 🏦 Devsu Banking API - Microservices Platform

**Versión**: 1.3.0  
**Última actualización**: Noviembre 2025

[![Java](https://img.shields.io/badge/Java-11-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-Private-red.svg)]()

---

## 📋 Tabla de Contenidos

1. [Descripción General](#-descripción-general)
2. [Arquitectura del Sistema](#-arquitectura-del-sistema)
3. [Características Principales](#-características-principales)
4. [Tecnologías Utilizadas](#-tecnologías-utilizadas)
5. [Estructura del Proyecto](#-estructura-del-proyecto)
6. [Requisitos Previos](#-requisitos-previos)
7. [Instalación y Configuración](#-instalación-y-configuración)
8. [Uso del Sistema](#-uso-del-sistema)
9. [Endpoints Disponibles](#-endpoints-disponibles)
10. [Testing](#-testing)
11. [Documentación Adicional](#-documentación-adicional)
12. [Roadmap](#-roadmap)

---

## 🎯 Descripción General

**Devsu Banking API** es una plataforma de microservicios empresarial para gestión bancaria completa, diseñada con las mejores prácticas de arquitectura de software, seguridad y observabilidad.

### ¿Qué hace este sistema?

- **Gestión de Clientes**: CRUD completo de clientes con validaciones y estados
- **Gestión de Cuentas**: Administración de cuentas bancarias (Ahorro/Corriente) vinculadas a clientes
- **Movimientos Bancarios**: Registro de depósitos y retiros con validación de saldos
- **Reportes**: Generación de reportes por cliente, cuenta y rangos de fechas
- **Autenticación y Autorización**: Control de acceso basado en roles (ADMIN/USER)
- **Observabilidad**: Métricas, logs y health checks para monitoreo

### Arquitectura Defense in Depth 🛡️

El sistema implementa **defensa en profundidad** con validación JWT en el Gateway y blacklist en memoria:

```
┌─────────────────────────────────────────────────────────────┐
│  Cliente (Postman, Mobile, Web)                             │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│  API Gateway (Puerto 8080) ✅ ÚNICO PUERTO PÚBLICO           │
│  ├─ Autenticación JWT (validación)                          │
│  ├─ Blacklist en memoria (revocación)                       │
│  ├─ Routing inteligente                                     │
│  ├─ CORS centralizado                                       │
│  └─ Circuit Breaker                                         │
└─────────────────────────┬───────────────────────────────────┘
                          │
          ┌───────────────┴────────────────┐
          │     Docker Network (Internal)   │
          │                                 │
┌─────────▼──────────┐           ┌──────────▼─────────┐
│ Client Service     │           │ Account Service    │
│ (Puerto 8081)      │           │ (Puerto 8082)      │
│ ✅ Header Auth     │           │ ✅ Header Auth     │
│ ✅ Spring Security │           │ ✅ Spring Security │
│ ✅ Redis Cache     │           │ ✅ Redis Cache     │
│ 🔒 INTERNO         │           │ 🔒 INTERNO         │
└────────┬───────────┘           └──────────┬─────────┘
         │                                   │
         └───────────┬───────────────────────┘
                     │
         ┌───────────▼────────────┐
         │  MySQL Databases       │
         │  ├─ clientdb (8081)    │
         │  └─ accountdb (8082)   │
         │  🔒 INTERNO            │
         └────────────────────────┘
```

**Características de Seguridad**:
- ✅ JWT validation en Gateway
- ✅ Header propagation (X-User-Username, X-User-Roles)
- ✅ Puertos internos no expuestos al host
- ✅ Network isolation con Docker
- ✅ Control de acceso basado en roles (RBAC)
- ✅ JWT expira en 5 minutos (300000ms)

---

## 🏗️ Arquitectura del Sistema

### Microservicios

| Servicio           | Puerto         | Responsabilidad                                 | Autenticación   |
|--------------------|----------------|-------------------------------------------------|-----------------|
| **API Gateway**    | 8080           | Punto de entrada único, routing, JWT validation | ✅ JWT          |
| **Client Service** | 8081 (interno) | CRUD de clientes                                | ✅ Header Auth  |
| **Account Service** | 8082 (interno) | Cuentas, movimientos, reportes, auth            | ✅ Header Auth  |

### Bases de Datos

| Base de Datos | Puerto         | Uso                                        | Características                          |
|---------------|----------------|--------------------------------------------|------------------------------------------|
| **MySQL**     | 3306 (interno) | Almacena clientes, cuentas y movimientos   | Volumen persistente, 2 bases de datos    |
| **Redis**     | 6379 (interno) | Cache distribuido                          | Usado por client-service y account-service |

### Flujo de Autenticación

```
1. Cliente → POST /api/auth/login (Gateway:8080)
2. Gateway → Redirige a Account Service (8082)
3. Account Service → Valida credenciales, genera JWT (expira en 5 minutos)
4. Gateway ← Retorna JWT al cliente
5. Cliente → Almacena JWT para futuras requests

6. Cliente → GET /api/clientes (Gateway:8080) + Header: Authorization Bearer <JWT>
7. Gateway → Valida JWT ✅
8. Gateway → Si válido, redirige a Client Service (8081) + inyecta headers (X-User-Username, X-User-Roles)
9. Client Service → Valida headers de autenticación ✅
10. Client Service → Ejecuta lógica de negocio
11. Client Service → Retorna respuesta
12. Gateway ← Retorna al cliente
```

---

## ✨ Características Principales

### 🔐 Seguridad

- **JWT Authentication**: Tokens seguros con HS256 y secret de 256 bits
- **JWT Expiration**: 5 minutos (300000ms) configurado centralmente en .env
- **Header Propagation**: Gateway propaga X-User-Username y X-User-Roles
- **Role-Based Authorization**:
  - `ROLE_ADMIN`: Acceso completo (GET, POST, PUT, DELETE)
  - `ROLE_USER`: Solo lectura (GET)
- **Network Isolation**: Servicios solo accesibles dentro de Docker network
- **Spring Security**: Configuración en todos los servicios
- **Health Endpoints**: Sin autenticación para monitoreo

### ⚡ Performance y Optimización

- **Redis Cache**: Cache distribuido para consultas frecuentes
  - Clientes: 15 minutos TTL
  - Cuentas: 15 minutos TTL
  - Cuentas por cliente: 10 minutos TTL
  - Movimientos: 5 minutos TTL
- **Cache Deserialization**: ObjectMapper flexible configurado para Redis
- **Queries JPA Optimizadas**: Fetch JOIN para evitar N+1 queries
- **Operaciones Asíncronas**: Notificaciones no bloqueantes con `@Async`
- **Connection Pooling**: HikariCP configurado para máximo rendimiento

### 🔄 Resiliencia

- **Circuit Breaker**: Resilience4j protege contra fallos en cascada
- **Retry Automático**: 3 intentos con backoff exponencial
- **Health Checks**: Endpoints de salud en todos los servicios
- **Graceful Degradation**: Respuestas parciales en caso de fallo

### 📊 Observabilidad

- **Health Endpoints**: GET /health en todos los servicios (sin autenticación)
- **Logs Estructurados**: SLF4J con Logback
- **Docker Logs**: Centralizados con `docker-compose logs`
- **Spring Profiles**: dev, prod configurados

### 🧪 Testing

- **63 Tests Automatizados**:
  - Tests unitarios con JUnit 5 y Mockito
  - Tests de integración con `@SpringBootTest`
  - Tests de repositorio con `@DataJpaTest`
- **Cobertura**: ~80% de cobertura de código
- **CI/CD Ready**: Tests ejecutables en pipelines

### 🐳 Containerización

- **Docker Compose**: Orquestación completa con un comando
- **Multi-stage Builds**: Imágenes optimizadas
- **Health Checks**: Docker verifica estado de servicios
- **Volúmenes Persistentes**: 
  - mysql-data: Persistencia de base de datos
  - redis-data: Persistencia de cache
- **Network Isolation**: banking-network (bridge driver)

---

## 🛠️ Tecnologías Utilizadas

### Backend

| Tecnología                 | Versión | Uso                          |
|----------------------------|---------|------------------------------|
| **Java**                   | 11      | Lenguaje principal           |
| **Spring Boot**            | 2.7.0   | Framework de aplicación      |
| **Spring Cloud Gateway**   | 3.1.3   | API Gateway reactivo         |
| **Spring Security**        | 5.7.1   | Autenticación y autorización |
| **Spring Data JPA**        | 2.7.0   | Persistencia de datos        |
| **Hibernate**              | 5.6.9   | ORM                          |
| **Lombok**                 | 1.18.24 | Reducción de boilerplate     |

### Seguridad

| Tecnología     | Versión           | Uso                  |
|----------------|-------------------|----------------------|
| **JJWT (JWT)** | 0.11.5            | Tokens JWT           |
| **BCrypt**     | (Spring Security) | Hash de contraseñas  |

### Bases de Datos

| Tecnología   | Versión | Uso                       |
|--------------|---------|---------------------------|
| **MySQL**    | 8.0     | Base de datos relacional  |
| **HikariCP** | 5.0.1   | Connection pooling        |

### Caché y Resiliencia

| Tecnología              | Versión  | Uso                      |
|-------------------------|----------|--------------------------|
| **Redis**               | 7-alpine | Cache distribuido        |
| **Spring Data Redis**   | 2.7.0    | Cliente Redis            |
| **Resilience4j**        | 1.7.1    | Circuit breaker, retry   |

### Observabilidad

| Tecnología   | Versión | Uso                    |
|--------------|---------|------------------------|
| **Logback**  | 1.2.11  | Logging estructurado   |
| **SLF4J**    | 1.7.36  | Logging facade         |

### DevOps

| Tecnología          | Versión | Uso                     |
|---------------------|---------|-------------------------|
| **Docker**          | 20.10+  | Containerización        |
| **Docker Compose**  | 1.29+   | Orquestación            |
| **Maven**           | 3.8+    | Build y dependencias    |

---

## 📂 Estructura del Proyecto

```
devsu-banking-api-microservices/
│
├── 📁 devsu-banking-microservices/          # Multi-módulo Maven
│   ├── 📄 pom.xml                           # POM padre (dependencyManagement)
│   │
│   ├── 📁 devsu-gateway-service/            # API Gateway (Spring Cloud Gateway)
│   │   ├── 📄 Dockerfile
│   │   ├── 📄 pom.xml
│   │   └── 📁 src/main/java/com/devsu/banking/gateway/
│   │       ├── 📄 GatewayServiceApplication.java
│   │       ├── 📁 security/                 # JWT validation
│   │       │   ├── 📄 JwtTokenProvider.java
│   │       │   └── 📄 AuthenticationFilter.java
│   │       ├── 📁 filter/                   # Gateway filters
│   │       ├── 📁 controller/               # Auth endpoints (proxy)
│   │       ├── 📁 config/                   # CORS, Routes
│   │       └── 📁 resources/
│   │           ├── 📄 application.yml
│   │           ├── 📄 application-dev.yml
│   │           └── 📄 application-prod.yml
│   │
│   ├── 📁 devsu-client-service/             # Microservicio de Clientes
│   │   ├── 📄 Dockerfile
│   │   ├── 📄 pom.xml
│   │   └── 📁 src/
│   │       ├── 📁 main/java/com/devsu/banking/client/
│   │       │   ├── 📄 ClientServiceApplication.java
│   │       │   ├── 📁 controller/           # REST Controllers
│   │       │   │   └── 📄 ClienteController.java
│   │       │   ├── 📁 service/              # Business Logic
│   │       │   │   └── 📄 ClienteService.java
│   │       │   ├── 📁 repository/           # Data Access (JPA)
│   │       │   │   └── 📄 ClienteRepository.java
│   │       │   ├── 📁 entity/               # JPA Entities
│   │       │   │   ├── 📄 Cliente.java
│   │       │   │   └── 📄 Persona.java
│   │       │   ├── 📁 dto/                  # Data Transfer Objects
│   │       │   │   └── 📄 ClienteDto.java
│   │       │   ├── 📁 exception/            # Custom Exceptions
│   │       │   ├── 📁 security/             # JWT validation (v1.2.0+)
│   │       │   │   ├── 📄 JwtTokenProvider.java
│   │       │   │   ├── 📄 JwtAuthenticationFilter.java
│   │       │   │   └── 📄 SecurityConfig.java
│   │       │   └── 📁 config/               # Async, Cache
│   │       └── 📁 test/java/                # Tests (JUnit 5, Mockito)
│   │
│   └── 📁 devsu-account-service/            # Microservicio de Cuentas
│       ├── 📄 Dockerfile
│       ├── 📄 pom.xml
│       └── 📁 src/
│           ├── 📁 main/java/com/devsu/banking/account/
│           │   ├── 📄 AccountServiceApplication.java
│           │   ├── 📁 controller/           # REST Controllers
│           │   │   ├── 📄 AuthController.java      # JWT login/validate
│           │   │   ├── 📄 CuentaController.java
│           │   │   ├── 📄 MovimientoController.java
│           │   │   └── 📄 ReporteController.java
│           │   ├── 📁 service/              # Business Logic
│           │   │   ├── 📄 CuentaService.java
│           │   │   ├── 📄 MovimientoService.java
│           │   │   ├── 📄 ReporteService.java
│           │   │   └── 📄 NotificacionService.java  # Async
│           │   ├── 📁 repository/           # Data Access (JPA)
│           │   │   ├── 📄 CuentaRepository.java
│           │   │   └── 📄 MovimientoRepository.java
│           │   ├── 📁 entity/               # JPA Entities
│           │   │   ├── 📄 Cuenta.java
│           │   │   └── 📄 Movimiento.java
│           │   ├── 📁 dto/                  # Data Transfer Objects
│           │   ├── 📁 exception/            # Custom Exceptions
│           │   ├── 📁 security/             # Header authentication
│           │   │   ├── 📄 HeaderAuthenticationFilter.java
│           │   │   └── 📄 SecurityConfig.java
│           │   ├── 📁 config/               # Redis cache, WebClient
│           │   │   ├── 📄 RedisConfig.java
│           │   │   └── 📄 WebClientConfig.java
│           │   └── 📁 resources/
│           │       ├── 📄 application.yml
│           │       ├── 📄 application-dev.yml
│           │       ├── 📄 application-prod.yml
│           │       ├── 📄 schema.sql
│           │       └── 📄 data.sql
│           └── 📁 test/java/                # Tests
│
├── 📁 BaseDatos/                            # Scripts SQL
│   ├── 📄 clientdb.sql                      # Schema + data para clientes
│   └── 📄 accountdb.sql                     # Schema + data para cuentas
│
├── 📁 postman/                              # Testing y documentación de API
│   ├── 📄 Banking API - Microservicios V2.postman_collection.json
│   └── 📄 README.md                         # Guía completa de testing
│
├── 📄 docker-compose.yml                     # Orquestación de servicios
├── 📄 .env                                   # Variables de entorno (JWT, MySQL, etc)
└── 📄 README.md                              # Este archivo - Documentación completa
```

---

## ✅ Requisitos Previos

### Software Requerido

| Software            | Versión Mínima | Verificación                                |
|---------------------|----------------|---------------------------------------------|
| **Docker Desktop**  | 20.10+         | `docker --version`                          |
| **Docker Compose**  | 1.29+          | `docker-compose --version`                  |
| **Git**             | 2.30+          | `git --version`                             |
| **Java JDK**        | 11             | `java -version` (solo para desarrollo local) |
| **Maven**           | 3.8+           | `mvn --version` (solo para desarrollo local) |

### Configuración del Sistema

- **RAM**: Mínimo 4GB disponible para Docker
- **Disco**: 10GB de espacio libre
- **Puertos disponibles**:
  - `8080` - API Gateway (ÚNICO puerto público)
  - `3306` - MySQL (interno Docker)

---

## 🚀 Instalación y Configuración

### Opción 1: Docker Compose (RECOMENDADO)

Esta es la forma **más rápida y sencilla** de ejecutar todo el sistema:

```bash
# 1. Clonar el repositorio
git clone <repository-url>
cd devsu-banking-api-microservices

# 2. (Opcional) Revisar variables de entorno
cp .env.example .env
# Editar .env si necesitas cambiar configuraciones

# 3. Levantar todos los servicios
docker-compose up -d --build

# 4. Verificar que todos los servicios estén corriendo
docker-compose ps

# Esperado:
# devsu-gateway-service   Up   0.0.0.0:8080->8080/tcp  ✅
# devsu-client-service    Up   8081/tcp (interno)      ✅
# devsu-account-service   Up   8082/tcp (interno)      ✅
# mysql-devsu-banking     Up   0.0.0.0:3306->3306/tcp  ✅
# redis-devsu-banking     Up   0.0.0.0:6379->6379/tcp  ✅

# 5. Esperar inicialización (~60 segundos primera vez)
# Verificar health check
curl http://localhost:8080/api/clientes/health

# Esperado: UP
```

**✅ ¡Listo!** El sistema está corriendo en `http://localhost:8080`

#### Comandos Útiles Docker

```bash
# Ver logs en tiempo real
docker-compose logs -f

# Ver logs de un servicio específico
docker-compose logs -f devsu-gateway-service

# Reiniciar un servicio
docker-compose restart devsu-client-service

# Detener todos los servicios
docker-compose down

# Detener y eliminar volúmenes (CUIDADO: borra datos)
docker-compose down -v

# Reconstruir servicios
docker-compose up -d --build
```

---

### Opción 2: Desarrollo Local (sin Docker)

Para desarrollo local con hot-reload:

#### Paso 1: Configurar Bases de Datos MySQL

```bash
# Instalar MySQL 8.0 localmente

# Crear bases de datos
mysql -u root -p

CREATE DATABASE clientdb;
CREATE DATABASE accountdb;

# Ejecutar scripts de inicialización
mysql -u root -p clientdb < BaseDatos/clientdb.sql
mysql -u root -p accountdb < BaseDatos/accountdb.sql
```

#### Paso 2: Configurar Variables de Entorno

**Windows**:
```bash
set JWT_SECRET=MySecretKeyForJWTTokenGenerationThatMustBeAtLeast256BitsLongForHS256Algorithm
set SPRING_PROFILES_ACTIVE=dev
```

**Linux/Mac**:
```bash
export JWT_SECRET="MySecretKeyForJWTTokenGenerationThatMustBeAtLeast256BitsLongForHS256Algorithm"
export SPRING_PROFILES_ACTIVE=dev
```

#### Paso 3: Compilar Proyecto

```bash
cd devsu-banking-microservices

# Compilar todos los módulos
mvn clean install -DskipTests

# O compilar módulo específico
mvn clean install -DskipTests -pl devsu-client-service
```

#### Paso 4: Ejecutar Servicios

**Opción A: Con Maven**
```bash
# Terminal 1 - Account Service
cd devsu-account-service
mvn spring-boot:run

# Terminal 2 - Client Service
cd devsu-client-service
mvn spring-boot:run

# Terminal 3 - Gateway Service
cd devsu-gateway-service
mvn spring-boot:run
```

**Opción B: Con JAR**
```bash
# Terminal 1 - Account Service
java -jar devsu-account-service/target/devsu-account-service-1.0.0.jar

# Terminal 2 - Client Service
java -jar devsu-client-service/target/devsu-client-service-1.0.0.jar

# Terminal 3 - Gateway Service
java -jar devsu-gateway-service/target/devsu-gateway-service-1.0.0.jar
```

**Opción C: Con IntelliJ IDEA**
1. Importar proyecto como Maven
2. Ejecutar `ClientServiceApplication.java` (puerto 8081)
3. Ejecutar `AccountServiceApplication.java` (puerto 8082)
4. Ejecutar `GatewayServiceApplication.java` (puerto 8080)

#### Paso 5: Verificar

```bash
# Health checks
curl http://localhost:8080/api/clientes/health    # Client Service via Gateway
curl http://localhost:8080/api/cuentas/health     # Account Service via Gateway
curl http://localhost:8080/api/reportes/health    # Reportes via Gateway
```

**Nota**: En desarrollo local sin Docker, los puertos 8081 y 8082 están disponibles directamente.

---

## 📖 Uso del Sistema

### 1. Autenticación (Obligatorio primero)

Todos los endpoints (excepto `/api/auth/**` y `/health`) requieren autenticación JWT.

**Token expira en 5 minutos** - configurado en `.env` como `JWT_EXPIRATION=300000`

```bash
# Obtener token JWT (ADMIN - acceso completo)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "any"
  }'

# Respuesta:
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin",
  "roles": ["ROLE_ADMIN"],
  "expiresIn": 300000
}

# Guardar el token para futuras requests
export TOKEN="eyJhbGciOiJIUzI1NiJ9..."
```

**Usuarios disponibles** (definidos en data.sql):
- `admin/any` → `ROLE_ADMIN` (GET, POST, PUT, DELETE)
- `user/any` → `ROLE_USER` (solo GET)

---

### 2. Gestión de Clientes

```bash
# Listar todos los clientes (requiere token)
curl -X GET http://localhost:8080/api/clientes \
  -H "Authorization: Bearer $TOKEN"

# Crear un nuevo cliente (requiere ROLE_ADMIN)
curl -X POST http://localhost:8080/api/clientes \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": "CLI400",
    "nombre": "Ana García",
    "genero": "Femenino",
    "edad": 32,
    "identificacion": "0998877665",
    "direccion": "Av. Principal 456",
    "telefono": "0987654321",
    "contrasena": "password123",
    "estado": true
  }'

# Obtener cliente por ClienteId
curl -X GET http://localhost:8080/api/clientes/clienteId/CLI100 \
  -H "Authorization: Bearer $TOKEN"

# Actualizar cliente
curl -X PUT http://localhost:8080/api/clientes/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": "CLI100",
    "nombre": "Jose Lema Actualizado",
    "genero": "Masculino",
    "edad": 31,
    "identificacion": "1234567890",
    "direccion": "Nueva Dirección 789",
    "telefono": "098254785",
    "contrasena": "password123",
    "estado": true
  }'

# Desactivar/Activar cliente
curl -X PATCH http://localhost:8080/api/clientes/6/estado \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"estado": false}'

# Eliminar cliente (lógica - marca como inactivo)
curl -X DELETE http://localhost:8080/api/clientes/5 \
  -H "Authorization: Bearer $TOKEN"

# Eliminar cliente (física - elimina de BD)
curl -X DELETE http://localhost:8080/api/clientes/4/fisico \
  -H "Authorization: Bearer $TOKEN"
```

---

### 3. Gestión de Cuentas

```bash
# Crear cuenta bancaria (requiere ROLE_ADMIN)
curl -X POST http://localhost:8080/api/cuentas \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "2400050",
    "tipoCuenta": "Ahorro",
    "saldoInicial": 5000.00,
    "saldoActual": 5000.00,
    "estado": true,
    "clienteId": "CLI100"
  }'

# Listar todas las cuentas
curl -X GET http://localhost:8080/api/cuentas \
  -H "Authorization: Bearer $TOKEN"

# Obtener cuenta por número
curl -X GET http://localhost:8080/api/cuentas/numero/2400036 \
  -H "Authorization: Bearer $TOKEN"

# Obtener cuentas de un cliente
curl -X GET http://localhost:8080/api/cuentas/cliente/CLI100 \
  -H "Authorization: Bearer $TOKEN"

# Actualizar cuenta
curl -X PUT http://localhost:8080/api/cuentas/numero/2400050 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "2400050",
    "tipoCuenta": "Corriente",
    "saldoInicial": 5000.00,
    "estado": true,
    "clienteId": "CLI100"
  }'
```

---

### 4. Movimientos Bancarios

```bash
# Registrar depósito (requiere ROLE_ADMIN)
curl -X POST http://localhost:8080/api/movimientos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "DEPOSITO",
    "valor": 3000.00,
    "numeroCuenta": "2400036",
    "descripcion": "Depósito mensual"
  }'

# Registrar retiro
curl -X POST http://localhost:8080/api/movimientos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "RETIRO",
    "valor": 500.00,
    "numeroCuenta": "2400036",
    "descripcion": "Retiro cajero"
  }'

# Listar movimientos de una cuenta
curl -X GET http://localhost:8080/api/movimientos/cuenta/2400036 \
  -H "Authorization: Bearer $TOKEN"

# Listar movimientos de un cliente
curl -X GET http://localhost:8080/api/movimientos/cliente/CLI100 \
  -H "Authorization: Bearer $TOKEN"
```

---

### 5. Reportes

```bash
# Reporte de cliente con rango de fechas
curl -X GET "http://localhost:8080/api/reportes/cliente/CLI100?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59" \
  -H "Authorization: Bearer $TOKEN"

# Reporte de cuenta específica
curl -X GET "http://localhost:8080/api/reportes/cuenta/2400036?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59" \
  -H "Authorization: Bearer $TOKEN"

# Movimientos recientes (últimos 30 días)
curl -X GET "http://localhost:8080/api/reportes/cliente/CLI100/recientes?dias=30" \
  -H "Authorization: Bearer $TOKEN"

# Estadísticas de cuenta
curl -X GET "http://localhost:8080/api/reportes/cuenta/2400036/estadisticas?fechaInicio=2025-01-01T00:00:00&fechaFin=2025-12-31T23:59:59" \
  -H "Authorization: Bearer $TOKEN"

# Reportes rápidos
curl -X GET http://localhost:8080/api/reportes/cliente/CLI100/hoy \
  -H "Authorization: Bearer $TOKEN"

curl -X GET http://localhost:8080/api/reportes/cliente/CLI100/semana \
  -H "Authorization: Bearer $TOKEN"

curl -X GET http://localhost:8080/api/reportes/cliente/CLI100/mes \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🌐 Endpoints Disponibles

### Resumen por Servicio

| Servicio                         | Base Path          | Autenticación | Total Endpoints |
|----------------------------------|--------------------|---------------|-----------------|
| **Auth Service**                 | `/api/auth`        | -             | 2               |
| **Client Service**               | `/api/clientes`    | JWT           | 8               |
| **Account Service - Cuentas**    | `/api/cuentas`     | JWT           | 9               |
| **Account Service - Movimientos** | `/api/movimientos` | JWT           | 8               |
| **Account Service - Reportes**   | `/api/reportes`    | JWT           | 8               |

**Total**: 35 endpoints

### Tabla Completa de Endpoints

| Método | Endpoint                                      | Descripción                             | Role Requerido |
|--------|-----------------------------------------------|-----------------------------------------|----------------|
| **Auth Service**| | | |
| POST   | `/api/auth/login`                             | Obtener token JWT                       | -              |
| GET    | `/api/auth/validate`                          | Validar token JWT                       | JWT            |
| **Client Service** | | | |
| GET    | `/api/clientes/health`                        | Health check                            | -              |
| GET    | `/api/clientes`                               | Listar clientes                         | USER/ADMIN     |
| POST   | `/api/clientes`                               | Crear cliente                           | ADMIN          |
| GET    | `/api/clientes/clienteId/{id}`                | Obtener por ClienteId                   | USER/ADMIN     |
| PUT    | `/api/clientes/{id}`                          | Actualizar cliente                      | ADMIN          |
| PATCH  | `/api/clientes/{id}/estado`                   | Activar/Desactivar                      | ADMIN          |
| DELETE | `/api/clientes/{id}`                          | Eliminar (lógica)                       | ADMIN          |
| DELETE | `/api/clientes/{id}/fisico`                   | Eliminar (física)                       | ADMIN          |
| **Account Service - Cuentas** | | | |
| GET    | `/api/cuentas/health`                         | Health check                            | -              |
| GET    | `/api/cuentas`                                | Listar cuentas                          | USER/ADMIN     |
| POST   | `/api/cuentas`                                | Crear cuenta                            | ADMIN          |
| GET    | `/api/cuentas/{id}`                           | Obtener por ID                          | USER/ADMIN     |
| GET    | `/api/cuentas/numero/{numero}`                | Obtener por número                      | USER/ADMIN     |
| GET    | `/api/cuentas/cliente/{clienteId}`            | Cuentas de cliente                      | USER/ADMIN     |
| PUT    | `/api/cuentas/{id}`                           | Actualizar (por ID)                     | ADMIN          |
| PUT    | `/api/cuentas/numero/{numero}`                | Actualizar (por número)                 | ADMIN          |
| PATCH  | `/api/cuentas/{id}/estado`                    | Activar/Desactivar                      | ADMIN          |
| DELETE | `/api/cuentas/{id}`                           | Eliminar (lógica)                       | ADMIN          |
| DELETE | `/api/cuentas/{id}/fisico`                    | Eliminar (física)                       | ADMIN          |
| **Account Service - Movimientos** | | | |
| GET    | `/api/movimientos/health`                     | Health check                            | -              |
| GET    | `/api/movimientos`                            | Listar movimientos                      | USER/ADMIN     |
| POST   | `/api/movimientos`                            | Registrar movimiento                    | ADMIN          |
| GET    | `/api/movimientos/{id}`                       | Obtener por ID                          | USER/ADMIN     |
| GET    | `/api/movimientos/cuenta/{numero}`            | Movimientos de cuenta                   | USER/ADMIN     |
| GET    | `/api/movimientos/cliente/{clienteId}`        | Movimientos de cliente                  | USER/ADMIN     |
| PATCH  | `/api/movimientos/{id}`                       | Actualizar descripción                  | ADMIN          |
| DELETE | `/api/movimientos/{id}`                       | Eliminar movimiento                     | ADMIN          |
| **Account Service - Reportes** | | | |
| GET    | `/api/reportes/health`                        | Health check                            | -              |
| GET    | `/api/reportes/cliente/{clienteId}`           | Reporte + fechas                        | USER/ADMIN     |
| GET    | `/api/reportes/cuenta/{numero}`               | Reporte cuenta + fechas                 | USER/ADMIN     |
| GET    | `/api/reportes/cliente/{clienteId}/recientes` | Recientes (N días)                      | USER/ADMIN     |
| GET    | `/api/reportes/cuenta/{numero}/estadisticas`  | Estadísticas                            | USER/ADMIN     |
| GET    | `/api/reportes/cliente/{clienteId}/hoy`       | Reporte del día                         | USER/ADMIN     |
| GET    | `/api/reportes/cliente/{clienteId}/semana`    | Reporte semana                          | USER/ADMIN     |
| GET    | `/api/reportes/cliente/{clienteId}/mes`       | Reporte mes                             | USER/ADMIN     |

Para detalles completos de payloads y respuestas, ver la [Guía de Pruebas](postman/README.md).

---

## 🧪 Testing

### Tests Automatizados

El proyecto incluye **63 tests automatizados**:

```bash
# Ejecutar todos los tests
mvn clean test

# Ejecutar tests de un módulo específico
mvn test -pl devsu-client-service

# Ejecutar tests con reporte de cobertura
mvn clean test jacoco:report

# Ver reporte de cobertura
open devsu-client-service/target/site/jacoco/index.html
```

### Tipos de Tests

| Tipo                     | Cantidad | Frameworks                           |
|--------------------------|----------|--------------------------------------|
| **Tests Unitarios**      | ~40      | JUnit 5, Mockito                     |
| **Tests de Integración** | ~15      | `@SpringBootTest`, TestRestTemplate  |
| **Tests de Repositorio** | ~8       | `@DataJpaTest`, H2                   |

### Cobertura de Código

- **Client Service**: ~85% cobertura
- **Account Service**: ~80% cobertura
- **Gateway Service**: ~75% cobertura

---

### Testing con Postman

**Requisito**: Importar la colección `postman/Banking API - Microservicios V2.postman_collection.json`

Ver el [README de Postman](postman/README.md) para:
- Flujos de prueba paso a paso
- Casos de prueba por módulo
- Ejemplos de requests y responses
- Troubleshooting

**Quick Start**:

1. Importar colección en Postman
2. Ejecutar `POST /api/auth/login` (folder "Auth Service")
3. El token se guarda automáticamente en `{{authToken}}`
4. Ejecutar cualquier request de los otros folders

---

## 📚 Documentación Adicional

| Documento                                                                                     | Descripción                             |
|-----------------------------------------------------------------------------------------------|-----------------------------------------|
| [`postman/README.md`](postman/README.md)                                                      | Guía completa de pruebas con Postman    |
| [Colección Postman](postman/Banking%20API%20-%20Microservicios%20V2.postman_collection.json)  | Colección de 35 endpoints para testing  |

---

## 🗺️ Roadmap

### Versión 1.3.0 (Próxima)

- [ ] **Swagger/OpenAPI**: Documentación interactiva de API
- [ ] **Rate Limiting**: Limitación de requests por cliente
- [ ] **API Versioning**: Versionado de endpoints (`/api/v1`, `/api/v2`)
- [ ] **Refresh Tokens**: Renovación automática de tokens JWT
- [ ] **OAuth2**: Integración con proveedores externos (Google, GitHub)

### Versión 1.4.0 (Futuro)

- [ ] **Kubernetes**: Deployment en Kubernetes con Helm
- [ ] **Service Mesh**: Istio para comunicación inter-servicios
- [ ] **Distributed Tracing**: Zipkin/Jaeger para trazas distribuidas
- [ ] **Grafana Dashboards**: Visualización de métricas Prometheus
- [ ] **ELK Stack**: Centralización de logs con Elasticsearch, Logstash, Kibana

### Versión 2.0.0 (Largo Plazo)

- [ ] **Event-Driven Architecture**: Kafka/RabbitMQ para comunicación asíncrona
- [ ] **CQRS**: Separación de comandos y queries
- [ ] **Event Sourcing**: Registro de todos los eventos del sistema
- [ ] **GraphQL**: API alternativa con GraphQL
- [ ] **WebSockets**: Notificaciones en tiempo real

---

## 👥 Contribuidores

- **Devsu Banking Team** - Desarrollo inicial y mantenimiento

---

## 📝 Licencia

Este proyecto es privado y confidencial. Todos los derechos reservados.

---

## 🆘 Soporte y Contacto

Para reportar issues, sugerencias o preguntas:

1. **Revisar documentación**:
   - [README de Postman](postman/README.md)
   - Este documento README.md

2. **Verificar logs**:
   ```bash
   docker-compose logs -f
   ```

3. **Health checks**:
   ```bash
   curl http://localhost:8080/api/clientes/health
   curl http://localhost:8080/api/cuentas/health
   ```

---

**🏦 Devsu Banking API - Microservices Platform**  
**Versión 1.3.0**  
**© 2025 Devsu - Todos los derechos reservados**
