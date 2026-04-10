# Notification Dispatcher

Event-driven microservice for consuming Kafka events and dispatching notifications across multiple channels (Email, Telegram, SMS, WhatsApp).

## Description

`notification-dispatcher` es un microservicio basado en Spring Boot 3.x que implementa una arquitectura hexagonal (Ports & Adapters). El servicio escucha eventos desde Apache Kafka y los procesa de forma asíncrona, selectando el adaptador correcto según el tipo de canal solicitado.

**Características principales:**
- Consumo de eventos desde Kafka con deserialización JSON automática
- Motor de notificaciones con Strategy Pattern
- Envío de correos electrónicos con soporte HTML
- Procesamiento asíncrono con Virtual Threads
- Reintentos automáticos con backoff configurable
- Health checks expuestos para CI/CD (Jenkins)

## Technical Stack

| Componente | Tecnología |
|------------|------------|
| Runtime | Java 25 |
| Framework | Spring Boot 3.4+ |
| Messaging | Apache Kafka (Spring Kafka) |
| Email | Spring Mail (SMTP) |
| Architecture | Hexagonal (Ports & Adapters) |
| Concurrency | Virtual Threads |

## Project Structure

```
notification-dispatcher/
├── src/main/java/com/notification/
│   ├── domain/                    # Business models
│   │   ├── model/                # Notification, Recipient, ChannelType
│   │   └── exception/            # Custom exceptions
│   ├── application/              # Ports (interfaces)
│   │   ├── port/inbound/         # Use cases
│   │   └── port/outbound/        # External integrations
│   └── infrastructure/           # Adapters
│       ├── adapter/inbound/      # Kafka listener
│       ├── adapter/outbound/     # SMTP, Telegram, SMS adapters
│       └── config/               # Spring configurations
├── src/test/                     # Unit tests
├── docker-compose.yml            # Kafka + Kafka UI
├── Dockerfile                    # Container image
└── pom.xml                       # Maven dependencies
```

## Configuration

### Environment Variables

```bash
# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_GROUP_ID=notification-group
KAFKA_TOPIC=notifications

# SMTP
SMTP_HOST=proinsa505.com
SMTP_PORT=587
SMTP_USERNAME=no-reply@proinsa-nic.com
SMTP_PASSWORD=<password>
SMTP_FROM=no-reply@proinsa-nic.com
```

### Kafka Event Schema

```json
{
  "notification_id": "uuid-string",
  "channel_type": "EMAIL | TELEGRAM | SMS | WHATSAPP",
  "recipient_id": "user-123",
  "recipient_address": "email@example.com | @chat_id | +1234567890",
  "subject": "Notification Subject",
  "message": "<html>...</html>",
  "created_at": "2024-01-01T00:00:00Z"
}
```

## Quick Start

### 1. Start Kafka Infrastructure

```bash
docker compose up -d
# Kafka UI: http://localhost:8080
```

### 2. Configure Environment

```bash
cp .env.example .env
# Edit .env with your credentials
```

### 3. Build & Run

```bash
# Build
./mvnw clean package -DskipTests

# Run
java -jar target/notification-service-1.0.0.jar
```

### 4. Docker

```bash
# Build image
docker build -t notification-dispatcher .

# Run container
docker run -p 3020:3020 \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  -e SMTP_HOST=proinsa505.com \
  -e SMTP_USERNAME=no-reply@proinsa-nic.com \
  -e SMTP_PASSWORD=<password> \
  notification-dispatcher
```

## Health Check

```bash
curl http://localhost:3020/api/v1/actuator/health
```

## Supported Channels

| Channel | Adapter | Status |
|---------|---------|--------|
| EMAIL | SmtpMailAdapter | ✅ Production Ready |
| TELEGRAM | TelegramAdapter | 🔧 Mock (implementación pendiente) |
| SMS | SmsAdapter | 🔧 Mock (implementación pendiente) |
| WHATSAPP | SmsAdapter | 🔧 Mock (implementación pendiente) |

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      INBOUND LAYER                         │
│  ┌─────────────────────────────────────────────────────┐   │
│  │            KafkaNotificationListener                │   │
│  │              (Kafka Consumer)                       │   │
│  └────────────────────────┬────────────────────────────┘   │
└───────────────────────────┼─────────────────────────────────┘
                            │
┌───────────────────────────┼─────────────────────────────────┐
│                      APPLICATION LAYER                     │
│                            │                                 │
│  ┌────────────────────────▼────────────────────────────┐   │
│  │          NotificationDispatcherService               │   │
│  │              (Strategy Pattern)                      │   │
│  └────────────────────────┬────────────────────────────┘   │
│                           │                                 │
│         ┌─────────────────┼─────────────────┐               │
│         ▼                 ▼                 ▼               │
│  ┌────────────┐    ┌────────────┐    ┌────────────┐          │
│  │  SmtpMail  │    │  Telegram  │    │    SMS     │          │
│  │  Adapter   │    │  Adapter   │    │  Adapter   │          │
│  └────────────┘    └────────────┘    └────────────┘          │
└─────────────────────────────────────────────────────────────┘
```

## API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/actuator/health` | GET | Health check |
| `/api/v1/actuator/info` | GET | Application info |
| `/api/v1/actuator/metrics` | GET | Prometheus metrics |

## Testing

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

## CI/CD

Compatible con Jenkins pipelines:
- Health check en puerto `3020`
- Imagen Docker multi-stage
- Configuración via variables de entorno

## License

Proprietary - PROINSA
