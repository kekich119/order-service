# Order Service (pay-load-service)

Учебный микросервис на Spring Boot, который читает события заказов из Apache Kafka, десериализует их JSON-полезную нагрузку в DTO и логирует.

## О проекте

Сервис подписан на Kafka-топик `topic-1` (группа `kek`). Каждое сообщение — JSON вида:

```json
{
  "orderId": 42,
  "productIds": [10, 20],
  "amount": 99.5
}
```

`KafkaConsumerService.consumeOrderEvent` принимает строку, разбирает её через Jackson в `OrderDTO` (`orderId`, `productIds`, `amount`) и пишет результат в лог. Некорректный JSON приводит к `RuntimeException`. Вспомогательная модель `OrderEvent` (`name`, `orderId`) описывает событие заказа, а контроллер `/api/getOrder` зарезервирован под будущие REST-эндпоинты (сейчас методов в нём нет).

## Стек

| Технология | Версия / примечание |
| --- | --- |
| Java | 17 (`java.version` в `pom.xml`) |
| Spring Boot | 3.5.5 (`spring-boot-starter-web`, `spring-boot-starter-test`) |
| Spring Kafka | `spring-kafka` + `kafka-clients` |
| Jackson | `ObjectMapper` из `spring-boot-starter-web` |
| Lombok | `@Data`, `@Slf4j` |
| Maven | Maven Wrapper (`mvnw` / `mvnw.cmd`), Maven 3.9.16 |
| Kafka (локально) | Confluent `cp-kafka` + `cp-zookeeper` 7.3.0 в `docker-kafka/docker-compose.yml` |

## Структура

```
src/main/java/com/kekich/payloadservice
├── PayLoadServiceApplication.java        # точка входа Spring Boot
├── configuration/
│   └── KafkaConsumer.java                # @EnableKafka, ConsumerFactory (localhost:9092, String/Json deserializer)
├── controller/
│   └── OrderController.java              # @RestController @RequestMapping("/api/getOrder"), пока без эндпоинтов
├── service/
│   └── KafkaConsumerService.java         # @KafkaListener(topics = "topic-1", groupId = "kek")
├── DTO/
│   └── OrderDTO.java                     # orderId, productIds, amount
└── model/
    └── OrderEvent.java                   # name, orderId

docker-kafka/docker-compose.yml           # локальный Kafka + Zookeeper
```

Настройки — в `src/main/resources/application.properties`: порт `8081`, `spring.kafka.bootstrap-servers=localhost:9092`, группа `kek`, `auto-offset-reset=earliest`, ключ — `StringDeserializer`, значение — `JsonDeserializer` (делегирует в `OrderDTO`).

## Запуск локально

Требования: JDK 17+ и Docker.

1. Поднять Kafka и Zookeeper:

   ```powershell
   cd docker-kafka
   docker compose up -d
   ```

   Брокер будет доступен на `localhost:9092`.

2. Запустить сервис из корня репозитория:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   (Linux/macOS: `./mvnw spring-boot:run`)

   Сервис слушает порт `8081` (REST-эндпоинтов пока нет, полезная работа — в Kafka-листенере).

3. Отправить тестовое сообщение в топик `topic-1` (из каталога `docker-kafka`):

   ```powershell
   docker compose exec kafka kafka-console-producer --bootstrap-server localhost:9092 --topic topic-1
   ```

   Затем ввести JSON-строку, например `{"orderId":42,"productIds":[10,20],"amount":99.5}`.

Переменные окружения не требуются — адрес брокера задан в `application.properties`.

## Тесты

```powershell
.\mvnw.cmd test
```

Набор из 9 тестов (JUnit 5, Mockito, AssertJ) не требует запущенных Kafka/Zookeeper:

- `KafkaConsumerServiceTest` — разбор валидного JSON, значения по умолчанию для пустого объекта, ошибка на невалидном JSON и неизвестных полях;
- `OrderDtoJsonTest` — сериализация/десериализация `OrderDTO` и `OrderEvent`;
- `KafkaConsumerConfigTest` — настройки `ConsumerFactory` (bootstrap-сервер, десериализаторы);
- `PayLoadServiceApplicationTests` — загрузка контекста Spring.
