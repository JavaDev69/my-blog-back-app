# my-blog-back-app

REST API блога позволяет создавать и редактировать посты, искать их по заголовку и тегам, добавлять изображения и
комментарии, ставить лайки.

## Стек

- **Java 21 и Spring Boot 4.2.0**. Spring MVC обрабатывает HTTP-запросы, Jackson читает и формирует JSON.
  Приложение запускается со встроенным сервером.
- **Spring Data JDBC и PostgreSQL** хранят посты, комментарии и изображения. При запуске приложение
  инициализирует таблицы по [schema.sql](src/main/resources/schema.sql).
  В [Docker Compose](docker-compose.yaml) используется PostgreSQL 19.0.
- **Jakarta Validation и Hibernate Validator** проверяют входные данные. **MapStruct 1.6.3** преобразует модели в DTO,
  **Lombok** генерирует конструкторы и методы доступа.
- **AspectJ** обеспечивает логирование вызовов методов; weaving выполняется при сборке Maven.
- **Spring Boot Actuator** предоставляет средства мониторинга приложения.
- **Maven Wrapper** собирает исполняемый JAR. Отдельная установка Maven и Apache Tomcat не требуется.
- **JUnit 5, Mockito и Spring Boot Test / MockMvc** используются для тестов. Тестовая база — **H2** в режиме
  совместимости с PostgreSQL.

## Локальный запуск

Понадобятся JDK 21 и работающий Docker с Docker Compose. Укажите путь к JDK в `JAVA_HOME`.
Все команды выполняются из корня проекта.

1. Запустите PostgreSQL:

   ```sh
   docker compose up -d --wait blog-db
   ```

2. Задайте параметры подключения в текущем терминале. Значения должны соответствовать настройкам сервиса
   `blog-db` в `docker-compose.yaml`:

   ```sh
   export DB_URL=jdbc:postgresql://localhost:5432/blog_db
   export DB_USER=dbuser
   export DB_DRIVER=org.postgresql.Driver
   export DB_PASSWORD="$(docker compose exec -T blog-db printenv POSTGRES_PASSWORD)"
   ```

3. Запустите приложение через Maven Wrapper:

   ```sh
   ./mvnw spring-boot:run
   ```

   В проект подключена интеграция Spring Boot с Docker Compose. Для явного управления контейнером используются
   команды `docker compose` выше.

4. В другом терминале запросите список постов. Для новой базы в JSON-ответе будет пустой массив `posts`:

   ```sh
   curl -fsS 'http://localhost:8080/api/posts'
   ```

## Конфигурация

Настройки приложения находятся в [application.yml](src/main/resources/application.yml).

| Переменная | Назначение |
| --- | --- |
| `DB_URL` | JDBC URL базы данных |
| `DB_USER` | Пользователь базы данных |
| `DB_PASSWORD` | Пароль базы данных |
| `DB_DRIVER` | JDBC-драйвер, для PostgreSQL — `org.postgresql.Driver` |

Приложение также настроено на необязательный импорт файла `.env` из рабочего каталога.
Максимальный размер загружаемого файла — **2 MB**, всего multipart-запроса — **8 MB**.

## Сборка и тесты

Запуск тестов без управления Docker Compose со стороны Spring Boot:

```sh
./mvnw -Dspring.docker.compose.enabled=false test
```

Тесты используют настройки из [src/test/resources/application.yml](src/test/resources/application.yml)
с базой H2 в памяти.

Полная проверка и сборка исполняемого JAR:

```sh
./mvnw -Dspring.docker.compose.enabled=false clean verify
```

Запуск собранного приложения с параметрами подключения из раздела выше и работающей PostgreSQL:

```sh
java -jar target/blog-0.0.1-SNAPSHOT.jar
```

Остановка локальной базы:

```sh
docker compose stop blog-db
```
