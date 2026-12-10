# my-blog-back-app

REST API блога позволяет создавать и редактировать посты, искать их по заголовку и тегам, добавлять изображения и
комментарии, ставить лайки.

## Стек

- Приложение написано на **Java 21**. **Spring MVC** направляет HTTP-запросы в контроллеры, а Jackson читает и формирует
  JSON.
- **Spring Data JDBC и PostgreSQL** отвечают за хранение постов, комментариев и изображений. При запуске приложение
  создаёт таблицы по [schema.sql](src/main/resources/schema.sql).
- **Jakarta Validation и Hibernate Validator** проверяют входные данные. MapStruct преобразует модели в DTO, а Lombok
  генерирует конструкторы и методы доступа.
- **Gradle Wrapper** собирает приложение в WAR для развёртывания в Apache Tomcat.

## Локальный запуск в Tomcat

Понадобятся JDK 21, Docker Compose и отдельный экземпляр Apache Tomcat 11. Укажите путь к JDK в `JAVA_HOME`, а к
каталогу Tomcat — в `CATALINA_HOME`. Выполните команды из корня проекта в одном терминале.

1. Запустите PostgreSQL и задайте параметры подключения для Tomcat.

   ```sh
   docker compose up -d --wait blog-db
   export DB_URL=jdbc:postgresql://localhost:5432/blog_db
   export DB_USER=dbuser DB_DRIVER=org.postgresql.Driver
   export DB_PASSWORD="$(docker compose exec -T blog-db printenv POSTGRES_PASSWORD)"
   ```

2. Соберите приложение и запустите Tomcat. Имя `ROOT.war` делает API доступным по пути `/api/posts`.

   ```sh
   ./gradlew war
   cp build/libs/my-blog-back-app-0.0.1-SNAPSHOT.war "$CATALINA_HOME/webapps/ROOT.war"
   "$CATALINA_HOME/bin/catalina.sh" run
   ```

3. В другом терминале запросите список постов. Для новой базы в JSON-ответе будет пустой массив `posts`.

   ```sh
   curl -fsS 'http://localhost:8080/api/posts'
   ```
