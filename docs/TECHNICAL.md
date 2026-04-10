# Notification Dispatcher - Documentación Técnica

## Arquitectura General

El microservicio implementa una **Arquitectura Hexagonal** (Ports & Adapters) que desacopla el dominio de negocio de las infrastructuras externas.

```
┌─────────────────────────────────────────────────────────────────┐
│                     INFRAESTRUCTURA                              │
│                                                                  │
│  ┌──────────────────┐                     ┌──────────────────┐  │
│  │   Kafka Broker   │                     │   SMTP Server    │  │
│  │   (Consumer)     │                     │   (Email)        │  │
│  └────────┬─────────┘                     └────────▲─────────┘  │
│           │                                        │             │
│           ▼                                        │             │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │                   ADAPTERS (INBOUND)                       │  │
│  │                                                            │  │
│  │   ┌─────────────────────────────────────────────────────┐  │  │
│  │   │           KafkaNotificationListener                 │  │  │
│  │   │   • Deserializa JSON → NotificationEvent            │  │  │
│  │   │   • Convierte a Notification (dominio)              │  │  │
│  │   │   • Delega al Use Case                              │  │  │
│  │   └─────────────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      APPLICATION LAYER                           │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │              PORTS (INTERFACES)                            │  │
│  │                                                            │  │
│  │   InBound:                                                 │  │
│  │   • SendNotificationUseCase                               │  │
│  │                                                            │  │
│  │   OutBound:                                               │  │
│  │   • NotificationSenderPort (contrato para adapters)       │  │
│  │   • NotificationProducerPort                              │  │
│  └────────────────────────────────────────────────────────────┘  │
│                              │                                   │
│                              ▼                                   │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │              NotificationDispatcherService                  │  │
│  │                                                            │  │
│  │   Implementa Strategy Pattern:                            │  │
│  │   1. Recibe Notification                                  │  │
│  │   2. Busca adapter que soporte el ChannelType             │  │
│  │   3. Delega el envío al adapter                           │  │
│  │                                                            │  │
│  │   Pattern Matching (Java 25):                            │  │
│  │   var sender = switch (notification.channelType()) {      │  │
│  │       case EMAIL -> emailAdapter;                          │  │
│  │       case TELEGRAM -> telegramAdapter;                   │  │
│  │       case SMS, WHATSAPP -> smsAdapter;                   │  │
│  │   };                                                       │  │
│  └────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      INFRAESTRUCTURA                             │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │                   ADAPTERS (OUTBOUND)                       │  │
│  │                                                            │  │
│  │   SmtpMailAdapter                                         │  │
│  │   ├── Implementa NotificationSenderPort                   │  │
│  │   ├── Usa JavaMailSender de Spring                       │  │
│  │   ├── Crea MimeMessage para HTML                         │  │
│  │   └── Detecta automáticamente contenido HTML             │  │
│  │                                                            │  │
│  │   TelegramAdapter (MOCK)                                 │  │
│  │   ├── Placeholder para Bot API                            │  │
│  │   └── Requiere implementación de Telegram Bot API        │  │
│  │                                                            │  │
│  │   SmsAdapter (MOCK)                                      │  │
│  │   ├── Soporta SMS y WHATSAPP                             │  │
│  │   ├── Placeholder para Twilio/Vonage                     │  │
│  │   └── Requiere integración con proveedor SMS             │  │
│  └────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

## Flujo de Datos Detallado

### 1. Recepción de Evento Kafka

```
Kafka Topic: "notifications"
     │
     ▼
┌────────────────────────────────────────┐
│  KafkaNotificationListener             │
│  @KafkaListener                        │
│                                        │
│  1. Recibe NotificationEvent (JSON)   │
│  2. @Payload deserializa automático    │
│  3. Convierte a Notification           │
│     event.toNotification()             │
│  4. Llama:                             │
│     sendNotificationUseCase.send()    │
└────────────────────────────────────────┘
     │
     ▼
```

### 2. Despacho por Canal

```
Notification (EMAIL, "user@test.com", "Subject", "<h1>Hi</h1>")
     │
     ▼
┌────────────────────────────────────────┐
│  NotificationDispatcherService         │
│                                        │
│  1. Stream de NotificationSenderPorts  │
│  2. Filtra por supports(notification)  │
│  3. Obtiene primer match               │
│  4. Llama: sender.send(notification)  │
└────────────────────────────────────────┘
     │
     ├── EMAIL ──────► SmtpMailAdapter
     ├── TELEGRAM ───► TelegramAdapter  
     ├── SMS ────────► SmsAdapter
     └── WHATSAPP ───► SmsAdapter
```

### 3. Envío de Email (SMTP)

```
SmtpMailAdapter.send(notification)
     │
     ▼
┌────────────────────────────────────────┐
│  1. mailSender.createMimeMessage()     │
│  2. MimeMessageHelper con HTML=true    │
│  3. helper.setFrom(fromAddress)        │
│  4. helper.setTo(recipientAddress)    │
│  5. helper.setSubject(subject)        │
│  6. helper.setText(message, isHtml)   │
│  7. mailSender.send(mimeMessage)      │
│  8. Log: "Email sent successfully"    │
└────────────────────────────────────────┘
```

## Componentes Clave

### Domain Layer

| Componente | Tipo | Descripción |
|------------|------|-------------|
| `Notification` | Record | Modelo de dominio immutable |
| `ChannelType` | Enum | EMAIL, TELEGRAM, SMS, WHATSAPP |
| `Recipient` | Record | Información del destinatario |
| `NotificationEvent` | Record | DTO para deserialización Kafka |
| `UnsupportedChannelException` | Exception | Canal no soportado |
| `NotificationSendException` | Exception | Error al enviar |

### Application Layer (Ports)

| Port | Dirección | Propósito |
|------|-----------|-----------|
| `SendNotificationUseCase` | InBound | Interface para envío de notificaciones |
| `NotificationSenderPort` | OutBound | Contrato para adaptadores de envío |
| `NotificationProducerPort` | OutBound | Interface para publicar a Kafka |

### Infrastructure Layer

| Adapter | Canal | Estado |
|---------|-------|--------|
| `KafkaNotificationListener` | Kafka | ✅ Productivo |
| `SmtpMailAdapter` | SMTP | ✅ Productivo |
| `TelegramAdapter` | Telegram | 🔧 Mock |
| `SmsAdapter` | SMS/WhatsApp | 🔧 Mock |

## Configuración

### application.yml

```yaml
server:
  port: 3020

spring:
  threads:
    virtual:
      enabled: true    # Virtual Threads para alta concurrencia

  kafka:
    consumer:
      group-id: notification-group
      auto-offset-reset: earliest

  mail:
    host: ${SMTP_HOST}
    port: ${SMTP_PORT}
    username: ${SMTP_USERNAME}
    password: ${SMTP_PASSWORD}

notification:
  kafka:
    topic: notifications
    retry:
      max-attempts: 3
      backoff-ms: 1000
```

### Variables de Entorno

| Variable | Descripción | Default |
|----------|-------------|---------|
| `KAFKA_BOOTSTRAP_SERVERS` | Servidores Kafka | localhost:9092 |
| `KAFKA_GROUP_ID` | Consumer group ID | notification-group |
| `KAFKA_TOPIC` | Topic a consumir | notifications |
| `SMTP_HOST` | Host SMTP | proinsa505.com |
| `SMTP_PORT` | Puerto SMTP | 587 |
| `SMTP_USERNAME` | Usuario SMTP | - |
| `SMTP_PASSWORD` | Contraseña SMTP | - |
| `SMTP_FROM` | Remitente por defecto | no-reply@proinsa-nic.com |

## Virtual Threads

El servicio habilita Virtual Threads para:
- Procesar múltiples mensajes concurrentes
- Mejor utilización de memoria
- Bloqueo no monopoliza threads del sistema

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

## Manejo de Errores

### Retry Configurado
```java
DefaultErrorHandler errorHandler = new DefaultErrorHandler(
    new FixedBackOff(backoffMs, maxRetryAttempts)
);
```

- **3 intentos** con **1 segundo** de delay entre intentos
- Después de 3 fallos, el mensaje va a Dead Letter Queue

### Logging
Cada notificación genera logs con:
- `notificationId`
- `channelType`
- Estado del envío (éxito/error)

## Docker

### Imagen Multi-Stage
1. **Builder**: Maven + JDK 25
2. **Runtime**: JRE 25 Alpine

### Puertos Expuestos
| Puerto | Servicio |
|--------|----------|
| 3020 | Application |
| 9092 | Kafka |
| 8080 | Kafka UI |
| 2181 | Zookeeper |

## Tests

```
src/test/java/com/notification/
├── application/service/
│   └── NotificationDispatcherServiceTest.java
├── domain/model/
│   ├── NotificationTest.java
│   └── NotificationEventTest.java
└── infrastructure/adapter/outbound/
    └── SmtpMailAdapterTest.java
```

Ejecutar: `./mvnw test`
