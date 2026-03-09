# SmartQA-AI 🧠⚡
### AI-Powered Enterprise Test Automation Platform

> **Demostrativo técnico para NTT DATA** — Integra Java Backend Enterprise, QA Automatizado e Inteligencia Artificial en un solo proyecto cohesivo con dominio de Servicios Financieros.

---

## 🎯 ¿Qué resuelve este proyecto?

NTT DATA trabaja con clientes del sector financiero que necesitan **APIs robustas, probadas y confiables**. Este proyecto simula exactamente eso: un sistema de gestión de clientes y transacciones financieras, con:

- **Calidad garantizada** por una suite de pruebas automatizadas
- **Generación inteligente de tests** usando IA (Anthropic Claude)
- **Arquitectura enterprise** lista para producción

---

## 🏗️ Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                     SmartQA-AI Stack                        │
├─────────────────┬───────────────────┬───────────────────────┤
│   Java Backend  │   QA Automation   │   AI Integration      │
│                 │                   │                       │
│ Spring Boot 3   │ JUnit 5 + Mockito │ Claude API            │
│ JPA / H2        │ MockMvc           │ Auto Test Generation  │
│ OpenAPI/Swagger │ REST Assured      │ Coverage Analysis     │
│ Bean Validation │ JaCoCo (≥80%)     │ Smart Suggestions     │
└─────────────────┴───────────────────┴───────────────────────┘
```

### Capas de la aplicación

```
com.nttdata.smartqa/
├── controller/       → HTTP layer (REST endpoints, request mapping)
├── service/          → Business logic (reglas de negocio, validaciones)
├── repository/       → Data access layer (JPA queries)
├── model/            → Entidades JPA (Customer, Transaction)
├── dto/              → Data Transfer Objects
└── exception/        → Global exception handling + custom exceptions
```

---

## 🚀 Tecnologías

| Área | Tecnología | Versión |
|------|-----------|---------|
| Framework | Spring Boot | 3.2.3 |
| Lenguaje | Java | 17 |
| Persistencia | Spring Data JPA + H2 | latest |
| Documentación | OpenAPI / Swagger UI | 2.3.0 |
| Pruebas unitarias | JUnit 5 + Mockito | 5.x |
| Pruebas de integración | MockMvc + REST Assured | 5.4.0 |
| Cobertura | JaCoCo | 0.8.11 |
| IA | Anthropic Claude API | claude-sonnet-4 |
| Build | Maven | 3.x |

---

## 📋 Endpoints REST

### Customers
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET`    | `/api/v1/customers` | Lista todos (soporta `?search=` y `?status=`) |
| `GET`    | `/api/v1/customers/{id}` | Obtener por ID |
| `POST`   | `/api/v1/customers` | Crear cliente |
| `PUT`    | `/api/v1/customers/{id}` | Actualizar cliente |
| `PATCH`  | `/api/v1/customers/{id}/status` | Cambiar status |
| `DELETE` | `/api/v1/customers/{id}` | Eliminar (solo sin transacciones) |

### Transactions
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET`    | `/api/v1/transactions` | Lista todas las transacciones |
| `GET`    | `/api/v1/transactions/{id}` | Transacción por ID |
| `GET`    | `/api/v1/customers/{id}/transactions` | Transacciones de un cliente |
| `POST`   | `/api/v1/customers/{id}/transactions` | Crear transacción |
| `PATCH`  | `/api/v1/transactions/{id}/status` | Actualizar estado |
| `GET`    | `/api/v1/customers/{id}/balance` | Balance del cliente |
| `GET`    | `/api/v1/transactions/stats` | Estadísticas globales |

---

## 🧪 Estrategia de QA

### Pirámide de pruebas implementada:

```
        ┌────────────────┐
        │  Integration   │  ← MockMvc (HTTP layer)
        │     Tests      │
      ┌─┴────────────────┴─┐
      │    Unit Tests      │  ← JUnit 5 + Mockito (service layer)
      │  (mayor cobertura) │
    ┌─┴────────────────────┴─┐
    │   Business Rules Tests │  ← Reglas financieras críticas
    └────────────────────────┘
```

### Casos de prueba cubiertos:
- ✅ CRUD completo de clientes y transacciones
- ✅ Validaciones de negocio (RFC duplicado, email único, balance insuficiente)
- ✅ Guards de estado (cliente INACTIVE/SUSPENDED no puede transaccionar)
- ✅ Regla de monto: >$50,000 requiere revisión manual (PENDING)
- ✅ Transiciones de estado inválidas (no se puede modificar COMPLETED/CANCELLED)
- ✅ Eliminación protegida (cliente con transacciones no se puede borrar)
- ✅ Pruebas parametrizadas para todos los valores de enum

### Métricas de cobertura (JaCoCo):
```
Service layer:  ~92% line coverage
Controller:     ~88% line coverage
Umbral mínimo:  80% (enforced — build falla si no se cumple)
```

---

## 🤖 Integración con IA

El dashboard interactivo usa **Claude AI** para:

1. **Generar casos de prueba** automáticamente desde especificaciones de endpoint
2. **Analizar cobertura** y sugerir escenarios no cubiertos
3. **Documentar comportamiento** de la API en lenguaje natural
4. **Detectar edge cases** en reglas de negocio financiero

---

## ⚡ Inicio rápido

```bash
# Clonar el proyecto
git clone https://github.com/brancerc/smart-qa-ai.git
cd smart-qa-ai

# Ejecutar pruebas con reporte de cobertura
mvn test

# Ver reporte JaCoCo
open target/site/jacoco/index.html

# Iniciar servidor
mvn spring-boot:run

# Explorar API
open http://localhost:8080/swagger-ui.html
```

---

## 🏢 Relevancia para NTT DATA

| Skill requerido | Cómo se demuestra |
|----------------|-------------------|
| **Java Enterprise** | Spring Boot 3, arquitectura por capas, validaciones, transacciones JPA, manejo global de errores |
| **QA / Test Automation** | JUnit 5, Mockito, MockMvc, REST Assured, JaCoCo con umbral enforced, pirámide de pruebas |
| **Inteligencia Artificial** | Generador de tests con Claude API, análisis de cobertura, documentación automática |

---

*Desarrollado como demostrativo técnico — Bran Valencia · UPIITA-IPN · 2026*
