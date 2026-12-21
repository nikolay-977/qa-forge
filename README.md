<div align="center">

# 🧪 QA Forge

**Декларативная Page Object фабрика для Playwright (Java)**

_Куй надёжные локаторы и действия — описывай страницы аннотациями, а не кодом._

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Playwright](https://img.shields.io/badge/Playwright-1.48-blue)
![Allure](https://img.shields.io/badge/Allure-%40Step-yellowgreen)
![JUnit 5](https://img.shields.io/badge/JUnit-5-green)
![Owner](https://img.shields.io/badge/config-Owner-blue)
![Kafka](https://img.shields.io/badge/Kafka-Apache-black)
![JDBI](https://img.shields.io/badge/DB-JDBI-blue)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)
![License](https://img.shields.io/badge/license-MIT-brightgreen)

</div>

`QA Forge` — это платформа для UI-, API-, Kafka- и БД-автотестов. В её основе
лежит PlaywrightForge — декларативная фабрика Page Object и API-клиент поверх
[Playwright for Java](https://playwright.dev/java/). Поля страницы описываются
аннотациями (`@FindBy*`, `@ElementTitle`), фабрика автоматически создаёт
ленивые локаторы, fluent-элемент-обёртку и человекочитаемые шаги теста. В проект
также входят API-слой на `APIRequestContext`, конфигурация Owner для стендов
`test`/`preprod`, watcher падений с артефактами Allure и параллельный запуск
JUnit 5.

## Возможности

- **Декларативные локаторы** — все `@FindBy*` стратегии Playwright (`XPath`, `Role`,
  `Label`, `Placeholder`, `Text`, `AltText`, `Title`, `TestId`).
- **Вложенные локаторы** — `parent` для построения дерева элементов без кода.
- **Обёртка `UiElement`** — fluent-методы действий и проверок с авто-шагами
  Allure `@Step`.
- **Типобезопасные наследники** — `Button`, `Input` и т.п. сохраняют свой тип
  в fluent-цепочках.
- **Мгновенная интеграция** — фабрика инжектирует `Locator`, `Page` и наследников
  `UiElement` одним вызовом.
- **API-тестирование** — `ApiClient`, `ApiRequest`, `ApiResponse` на Playwright
  `APIRequestContext`, fluent-проверки JSON, обмены для отчётности.
- **Kafka-клиент** — Apache Kafka clients (`Admin`, `Producer`, `Consumer`) с
  поддержкой нескольких кластеров через `KafkaClients`.
- **БД-клиент (JDBI)** — `DatabaseClients` / `DatabaseClient` поверх JDBI 3 с
  поддержкой нескольких баз данных, запросов, обновлений и транзакций.
- **Конфигурация Owner** — настройки, URL и учётные данные в
  `src/test/resources/config`, переключение стендов `test`/`preprod` через `-Dstand`.
- **Watcher падений** — при ошибке теста в Allure прикрепляются лог, текущий URL,
  скриншот, API-запрос/ответ, видео и Playwright trace.
- **Логирование** — SLF4J/Logback: DEBUG для `src/main`, INFO для `src/test`.
- **Параллельный запуск** — JUnit 5 parallel execution с потокобезопасными
  базовыми классами и корректными отчётами Surefire.

## Аннотации

| Аннотация          | Описание                                                 |
|--------------------|----------------------------------------------------------|
| `@PageObject`      | Маркирует класс как Page Object                          |
| `@FindByXpath`     | Локатор по XPath-выражению                               |
| `@FindByRole`      | Локатор по ARIA-роли (как `getByRole`)                   |
| `@FindByLabel`     | Локатор по label (как `getByLabel`)                      |
| `@FindByPlaceholder`| Локатор по placeholder (как `getByPlaceholder`)         |
| `@FindByText`      | Локатор по тексту (как `getByText`)                      |
| `@FindByAltText`   | Локатор по alt-тексту (как `getByAltText`)               |
| `@FindByTitle`     | Локатор по title-атрибуту (как `getByTitle`)             |
| `@FindByTestId`    | Локатор по `data-testid` (как `getByTestId`)             |
| `@ElementTitle`    | Человекочитаемое название элемента                       |
| `@Frame`           | Локатор фрейма (iframe) через `FrameLocator`             |

## Быстрый старт

```java
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import ru.bankforge.annotation.ElementTitle;
import ru.bankforge.annotation.FindByLabel;
import ru.bankforge.annotation.FindByRole;
import ru.bankforge.annotation.PageObject;
import ru.bankforge.core.AbstractPage;
import ru.bankforge.element.Button;

@PageObject(name = "Страница входа")
public class LoginPage extends AbstractPage {

  @FindByLabel("Username or email")
  public Locator username;

  @FindByLabel("Password")
  public Locator password;

  @FindByRole(role = AriaRole.BUTTON, name = "Sign in")
  @ElementTitle("Кнопка «Войти»")
  public Button signInButton;
}
```

Создание и использование:

```java
LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);

loginPage.username.fill("user");
loginPage.password.fill("pass");

// fluent-цепочка: действие + проверка, шаги генерируются через @Step (Allure)
loginPage.signInButton
        .assertIsVisible()
        .click();
```

## Базовый класс `AbstractPage`

Все Page Object наследуются от `AbstractPage`. Он предоставляет:

- **поле `page`** — Playwright `Page`, инжектируется фабрикой;
- **поле `name`** — уникальное человекочитаемое имя страницы из аннотации
  `@PageObject(name = "...")`;
- **fluent-обёртки** методов `Page` с авто-шагами `@Step` (Allure).

```java
@PageObject(name = "Страница входа")
public class LoginPage extends AbstractPage {
    // ...
}
```

Пример fluent-шагов страницы (шаблон `{this.name}` подставляется автоматически):

```java
@Step("Открываю {this.name} по адресу '{0}'")
public <T extends AbstractPage> T open(String url) {
    page.navigate(url);
    return self();
}
```

Цепочка на уровне страницы:

```java
LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);
loginPage.open("https://example.com/login")
        .fill("#username", "user")
        .fill("#password", "pass")
        .click("#submit");
```

## Родительский локатор (`parent`)

Каждая аннотация `@FindBy*` поддерживает необязательное поле `parent` — имя
поля-локатора в том же Page Object, относительно которого резолвится локатор.
Позволяет строить вложенные локаторы в декларативном стиле.

```java
@FindByTestId("product-card-42")
public Locator productCard;

@FindByText(value = "Add to cart", parent = "productCard")
public Locator addToCart;   // ищет текст внутри productCard
```

Поля с `parent` резолвятся после полей без него, поэтому порядок объявления
не имеет значения.

## Фреймы (`@Frame`)

`@Frame` задаёт переход в отдельный документ (iframe). Фабрика создаёт
`FrameLocator`, а локаторы внутри фрейма указывают это поле как `parent`.

```java
@Frame("#payment-iframe")
public PaymentFrame paymentFrame;   // FrameLocator по #payment-iframe

@FindByTestId(value = "card-number", parent = "paymentFrame")
public Locator cardNumber;          // ищется ВНУТРИ фрейма
```

`parent` (вложенность в одном документе) и `@Frame` (другой документ)
дополняют друг друга и используются вместе. Поддерживаются как поля типа
`FrameLocator`, так и наследники обёртки `UiFrame`.

## Обёртка `UiElement`

`UiElement<T extends UiElement<T>>` — обёртка над Playwright `Locator`, добавляющая
человекочитаемое название элемента и авто-описание действий через аннотацию
Allure `@Step`. Проверки вынесены в интерфейс `Assertable<T>` (реализация по
умолчанию через `default`-методы).

### Поля

- `locator` — исходный локатор
- `elementTitle` — название элемента в формате `Класс:Название`

### Значение `elementTitle`

Задаётся аннотацией `@ElementTitle`:

- на поле — задаёт название конкретного элемента;
- на классе-наследнике `UiElement` — задаёт название типа по умолчанию.

### `@Step` (Allure) действий и проверок

На методах обёртки стоит аннотация Allure `@Step`. Allure подставляет в строку шага:

- `{this.elementTitle}` — название элемента (поле обёртки);
- `{0}`, `{1}`, … — значения параметров метода.

Пример шага действия:

```java
@Step("Пользователь выполняет 'клик' по [{this.elementTitle}]")
public T click() {
    locator.click();
    return self();
}
```

При вызове `signInButton.click()` шаг будет:
`Пользователь выполняет 'клик' по [Button:Кнопка «Войти»]`.

Пример проверки (`Assertable`):

```java
@Step("Проверка: элемент [{this.elementTitle}] видим")
default T assertIsVisible() {
    PlaywrightAssertions.assertThat(getLocator()).isVisible();
    return self();
}
```

Доступны fluent-проверки на базе `PlaywrightAssertions`: `assertIsVisible`,
`assertIsEnabled`, `assertHasText`, `assertHasValue`, `assertContainsText`,
`assertHasCount`, `assertHasAttribute`, `assertHasRole` и др.

> Для отображения шагов `@Step` в отчёте подключите `aspectjweaver` javaagent
> (`-javaagent:aspectjweaver.jar`) при запуске тестов и зависимости
> `io.qameta.allure:allure-java-commons` / `allure-junit5`.

### Наследники и `@FindBy*`

Наследник обёртки объявляется так:

```java
@ElementTitle("Кнопка")
public class Button extends UiElement<Button> { }
```

и используется в Page Object с любой аннотацией `@FindBy*`:

```java
@FindByRole(role = AriaRole.BUTTON, name = "Sign in")
@ElementTitle("Кнопка «Войти»")
public Button signInButton;
```

Фабрика резолвит локатор по `@FindBy*`, создаёт инстанс `Button` и заполняет
поля `locator` и `elementTitle`. Если `@ElementTitle` на поле нет, берётся
значение с класса наследника. `parent` работает и с обёрткой (родитель-`UiElement`
разрешается автоматически).

## Готовые веб-элементы

PlaywrightForge поставляется с набором типизированных элементов, наследующих
`UiElement`. Фабрика поддерживает их автоматически — достаточно указать тип поля
и `@FindBy*`.

| Элемент        | Назначение                          | Типичные методы                                |
|----------------|-------------------------------------|------------------------------------------------|
| `Button`       | Кнопка                              | `clickButton()`, `doubleClick()`              |
| `Input`        | Однострочное поле                   | `fillSequentially()`, `fill()`, `fillMasked()`, `pressKey()` |
| `TextArea`     | Многострочное поле                  | `setText()`, `getValue()`                     |
| `Select`       | `<select>`                          | `selectByValue()`, `selectByLabelText()`      |
| `CheckBox`     | Чекбокс                             | `check()`, `uncheck()`, `isChecked()`         |
| `RadioButton`  | Радиокнопка                         | `select()`, `isSelected()`                    |
| `Link`         | Ссылка                              | `clickLink()`, `clickInNewTab()`, `getHref()` |
| `Label`        | Текстовая метка                     | `getText()`                                   |
| `Image`        | Изображение                         | `getSrc()`, `getAlt()`                        |
| `Div`          | Блочный контейнер                   | `getText()`                                   |
| `ItemList`     | `<ul>/<ol>`                         | `getItemTexts()`, `getItemCount()`, `assertItemCount()` |
| `Item`         | `<li>`                              | `getText()`                                   |
| `Table`        | `<table>`                           | `getRowCount()`, `getCellText()`, `assertRowCount()` |
| `FileInput`    | `<input type="file">`               | `uploadFile()`, `uploadFiles()`, `clearFiles()` |
| `DownloadLink` | Ссылка на скачивание                | `download()`, `downloadTo()`, `downloadAndDo()` |

Пример:

```java

import ru.bankforge.annotation.*;
import ru.bankforge.core.AbstractPage;
import ru.bankforge.element.Button;
import ru.bankforge.element.CheckBox;
import ru.bankforge.element.Input;

@PageObject(name = "Форма регистрации")
public class RegisterPage extends AbstractPage {

  @FindByLabel("Email")
  public Input email;

  @FindByRole(role = AriaRole.BUTTON, name = "Submit")
  @ElementTitle("Кнопка отправки")
  public Button submit;

  @FindByTestId("agree-terms")
  public CheckBox agreeTerms;
}
```

Использование:

```java
RegisterPage page = PlaywrightPageFactory.create(browserPage, RegisterPage.class);
page.email.fill("user@example.com");
page.agreeTerms.check();
page.submit.clickButton();
```

#### Загрузка и скачивание файлов

```java
// Загрузка файла через <input type="file">
page.avatarUpload.uploadFile(Path.of("src/test/resources/avatar.png"));
page.avatarUpload.uploadFiles(Path.of("a.pdf"), Path.of("b.pdf"));

// Скачивание файла — сохранить в путь
page.reportDownload.downloadTo(Path.of("build/reports/report.xlsx"));

// Скачивание — получить объект Download и обработать вручную
Download download = page.reportDownload.download();
System.out.println(download.suggestedFilename());
download.saveAs(Path.of("build/" + download.suggestedFilename()));
```

## API-тестирование

Пакет `ru.bankforge.api` построен на Playwright `APIRequestContext`:

- `ApiClient.create(playwright, baseUrl)` — контекст с `Accept: application/json`,
  таймаутом и повторами при сетевых ошибках; методы `get/post/put/patch/delete/request`;
- `ApiRequest` — fluent-сборка запроса: `header()`, `query()`, `cookie()`,
  `body()`, `json()`, `send()`; для секретов — `headerMasked(name, @Param(mode = MASKED) value)`
  и `bodyMasked(@Param(mode = MASKED) payload)` (значения скрываются как `***` в шагах Allure),
  значения cookie маскируются по умолчанию;
- `ApiResponse` — чтение JSON и fluent-проверки: `assertStatus`,
  `assertHeaderContains`, `assertBodyContains`, `assertJsonPath`,
  `assertJsonPathExists`, `assertJsonStringNotEmpty`, `assertJsonArraySize`,
  `assertJsonArrayAllFieldEqual`, `assertJsonArrayFieldContains` и др.;
- вложения HTTP-запросов/ответов и сообщения проверок маскируют заголовки
  `Authorization`/`Cookie`/`*token*` и JSON-поля `password`, `token`, `secret` и т.п.;
- `ApiExchange` и `client.exchanges()` — история запросов/ответов для watcher-а.

Пример доменного клиента:

```java
public final class ExampleClient implements AutoCloseable {

    private final TestConfig config = TestConfigProvider.get();
    private final ApiClient api;

    public ExampleClient(Playwright playwright) {
        this.api = ApiClient.create(playwright, config.restfulBookerUrl(),
                config.apiTimeoutMs(), config.apiMaxAttempts());
    }

    @Step("Получаю ресурс по id={0}")
    public ApiResponse getItem(int id) {
        return api.get("/items/" + id).send();
    }

    @Override
    public void close() {
        api.close();
    }
}
```

В проекте есть готовые примеры API-тестов: `restfulbooker` (CRUD, авторизация,
токены, очистка созданных данных) и `jsonplaceholder` (ресурсы, фильтры,
вложенные коллекции, параметризованные тесты).

## Kafka-клиент

Пакет `ru.bankforge.kafka` построен на Apache Kafka clients и управляет
несколькими кластерами одновременно:

- `KafkaClusterConfig` — настройки кластера (`bootstrap.servers`, `client.id`,
  `security.protocol`, SASL, произвольные свойства);
- `KafkaClient` — операции одного кластера: `listTopics()`, `topicExists()`,
  `createTopic()`, `deleteTopic()`, `send()`, `poll()` (с начала топика),
  `pollLatest()` (последние N сообщений — удобно на накопившихся топиках);
- `KafkaClients` — реестр кластеров: `fromProperties(...)`/`fromConfigs(...)`,
  `cluster(name)`, `clusterNames()`, `close()`.

Конфигурация кластеров задаётся в properties стенда:

```properties
kafka.clusters=primary,analytics
kafka.primary.bootstrap.servers=localhost:9092
kafka.primary.client.id=qa-forge-primary
kafka.primary.security.protocol=PLAINTEXT
kafka.analytics.bootstrap.servers=localhost:9094
kafka.analytics.client.id=qa-forge-analytics
kafka.analytics.security.protocol=PLAINTEXT
```

Пример использования:

```java
try (KafkaClients kafka = KafkaClients.fromProperties(TestConfigProvider.allProperties())) {
    KafkaClient primary = kafka.cluster("primary");
    KafkaClient analytics = kafka.cluster("analytics");

    primary.createTopic("qa-events", 1, (short) 1);
    primary.send("qa-events", "key", "payload");
    var records = primary.poll("qa-events", "qa-group", 1, Duration.ofSeconds(10));
    analytics.listTopics();
}
```

Любые дополнительные свойства кластера (например `sasl.mechanism`,
`sasl.jaas.config`, `ssl.*`) передаются через ключи
`kafka.<cluster>.<kafka-property>`.

## БД-клиент (JDBI)

Пакет `ru.bankforge.db` работает с несколькими базами данных через JDBI 3:

- `DatabaseConfig` — настройки БД (`url`, `username`, `password`, `driver`);
- `DatabaseClient` — `update(sql[, params])`, `query(sql[, params])`,
  `queryOne(sql, params, rowMapper)`, `inTransaction(action)`, `jdbi()`,
  `queries()` — история выполненных SQL-запросов для вложений Allure;
- `DatabaseClients` — реестр БД: `fromProperties(...)`/`fromConfigs(...)`,
  `database(name)`, `db(name)`, `databaseNames()`, `close()`.

Конфигурация БД в properties стенда:

```properties
db.databases=primary,analytics
db.primary.url=jdbc:h2:mem:qa_forge_primary;DB_CLOSE_DELAY=-1
db.primary.driver=org.h2.Driver
db.analytics.url=jdbc:h2:mem:qa_forge_analytics;DB_CLOSE_DELAY=-1
db.analytics.driver=org.h2.Driver
```

Логины и пароли БД (`db.<name>.username`, `db.<name>.password`) хранятся в `.env`.

Пример использования:

```java
try (DatabaseClients databases = DatabaseClients.fromProperties(TestConfigProvider.allProperties())) {
    DatabaseClient primary = databases.database("primary");
    DatabaseClient analytics = databases.database("analytics");

    primary.update("CREATE TABLE events (id INT PRIMARY KEY, name VARCHAR(100))");
    primary.update("INSERT INTO events (id, name) VALUES (:id, :name)",
            Map.of("id", 1, "name", "created"));

    var rows = primary.query("SELECT name FROM events WHERE id = :id", Map.of("id", 1));
    analytics.update("CREATE TABLE audit_log (message VARCHAR(200))");
    analytics.update("INSERT INTO audit_log (message) VALUES (:message)",
            Map.of("message", "event created"));
}
```

В проект добавлены JDBC-драйверы H2 (для локальных тестов) и PostgreSQL (для
реальных стендов); подключение других драйверов настраивается ключом
`db.<name>.driver`.

## Конфигурация (Owner и .env)

Несекретные настройки (URL, таймауты, топология Kafka/БД, драйверы) лежат в
`src/test/resources/config` и читаются через Owner (`TestConfig` / `TestConfigProvider`):

- `common.properties` — браузер, `headless`, viewport, таймауты, параметры API,
  флаги видео/трассы и каталог артефактов;
- `test.properties` — URL и инфраструктура стенда `test`;
- `preprod.properties` — URL и инфраструктура стенда `preprod`.

Все секреты (логины, пароли, токены) вынесены из properties в файл **`.env`** в корне
`qa-platform` (он в `.gitignore`; шаблон ключей — `.env.example`). Формат ключей —
UPPER_SNAKE_CASE, при загрузке они мапятся в обычные свойства:
`BANKFORGE_BUYER_PASSWORD` → `bankforge.buyer.password`,
`DB_PRIMARY_USERNAME` → `db.primary.username`, `BANKFORGE_DB_BUYER_PASSWORD` →
`bankforge.db.buyer.password` и т.д.

Ключи в `.env`: `HEROKUAPP_BASIC_USERNAME/PASSWORD`, `HEROKUAPP_LOGIN_USERNAME/PASSWORD`,
`RESTFULBOOKER_USERNAME/PASSWORD`, `RESTFULBOOKER_INVALID_USERNAME/PASSWORD`,
`SAUCEDEMO_STANDARD_USERNAME/PASSWORD`, `SAUCEDEMO_LOCKED_USERNAME/PASSWORD`,
`DB_PRIMARY_USERNAME/PASSWORD`, `DB_ANALYTICS_USERNAME/PASSWORD`,
`BANKFORGE_BUYER_USERNAME/PASSWORD`, `BANKFORGE_SELLER_USERNAME/PASSWORD`,
`BANKFORGE_MANAGER_USERNAME/PASSWORD`, `BANKFORGE_DB_BUYER_USERNAME/PASSWORD`,
`BANKFORGE_DB_SELLER_USERNAME/PASSWORD`, `BANKFORGE_DB_MANAGER_USERNAME/PASSWORD`.

Путь к файлу можно переопределить: `-Denv.file=/path/to/.env` (или переменная окружения
`ENV_FILE`). Если `.env` не найден, в лог пишется предупреждение, а свойства без значений
остаются пустыми. Приоритет: `common.properties` → `<stand>.properties` → `.env` →
`-D` системные свойства.

Запуск на нужном стенде:

```bash
mvn -o test -Dstand=test
mvn -o test -Dstand=preprod
mvn -o test -Denv.file=/path/to/.env
```

Основные ключи: `herokuapp.url`, `saucedemo.url`, `restfulbooker.url`,
`jsonplaceholder.url`, `herokuapp.basic.*`, `herokuapp.login.*`,
`restfulbooker.*`, `saucedemo.*`, `kafka.clusters`, `kafka.<cluster>.bootstrap.servers`,
`kafka.<cluster>.*`, `db.databases`, `db.<db>.url`, `db.<db>.username`,
`db.<db>.password`, `db.<db>.driver`, а также ключи приложения QA Forge:
`bankforge.url`, `bankforge.kafka.*`, `bankforge.db.*`. Секретные ключи
(`*.username`, `*.password`, `*.token`) задаются только через `.env`.
Пароли в Page Object-ах передаются через `fillMasked()`/`@Param(mode = MASKED)`
и не попадают в отчёт Allure.

## Watcher падений

`listener.ru.bankforge.TestFailureWatcher` — JUnit 5 extension,
подключённый к `BaseUiTest`, `restfulbooker.base.BaseApiTest`,
`jsonplaceholder.base.BaseApiTest` и `bankforge.base.BaseQaForgeApiTest`. При падении теста в Allure прикрепляются:

- `Лог теста` — ошибка, стектрейс и логи теста;
- кликабельная ссылка `Ссылка: <URL>` в разделе Links (Allure
  `link` типа `url`) на URL страницы, где упал UI-тест;
- `Скриншот`;
- `API запрос` и `API ответ` (для API-тестов, из `ApiClient.exchanges()`);
- `SQL запрос` (для БД-тестов, из `DatabaseClient.queries()` — запрос прикрепляется
  даже если он упал при выполнении);
- `Видео` (WebM);
- `Playwright trace` (ZIP) и вложение `Как открыть Playwright trace` — пошаговая
  инструкция с командами: скачать zip из отчёта, распаковать
  (`unzip <file>.zip -d trace-<file>`) и открыть
  (`npx playwright show-trace <file>.zip` или https://trace.playwright.dev),
  а также абсолютный путь к файлу трассы на машине запуска теста.

UI-базовый класс `ru.bankforge.ui.BaseUiTest` записывает видео и
трассу для контекста, сохраняет их при падении и удаляет временные артефакты
после успешных тестов. Новый UI-базовый класс наследуется от `BaseUiTest`;
API-базовый реализует `FailureArtifactProvider` и возвращает
`FailureArtifacts.apiOnly(client.api().exchanges())`.

## Логирование

Логи пишутся через SLF4J + Logback (`src/test/resources/logback-test.xml`):

- классы `src/main` (`ru.bankforge.api`, `core`, `element`,
  `annotation`, `listener`) — уровень `DEBUG`;
- классы `src/test` (`herokuapp`, `saucelabs`, `restfulbooker`,
  `jsonplaceholder`, `bankforge`, `ru.bankforge.ui/config/logging`) — уровень `INFO`.

Логи выводятся в консоль и попадают в `TestLogCollector`, поэтому при падении
теста лог прикрепляется к Allure watcher-ом. Пароли и токены в логи не пишутся.

## Параллельный запуск

JUnit 5 parallel execution настроен в `src/test/resources/junit-platform.properties`:
классы выполняются параллельно, методы внутри класса — последовательно, размер
пула задаётся параметром `junit.jupiter.execution.parallel.config.fixed.parallelism`.
Базовые классы используют `@TestInstance(PER_CLASS)` и собственные
`Playwright`/`Browser`/контекст на тестовый класс, поэтому тесты не делят
состояние между потоками.

## Приложение QA Forge (демонстрационное ипотечное приложение)

Рядом с фреймворком лежит учебное банковское приложение QA Forge
(`../qa-forge`): Spring Boot + PostgreSQL + Kafka + JavaScript-фронтенд с тремя
кабинетами (покупатель, продавец, менеджер) и скоринг-сервисом. Для него написаны
автотесты на возможностях фреймворка:

- `src/test/java/bankforge/api` — `QaForgeClient` (эндпоинты авторизации, покупателя,
  продавца, менеджера, документов и скоринга, шаги в Allure; автоматически получает
  токены ролей `BUYER`/`SELLER`/`MANAGER` и передаёт `Authorization: Bearer <token>`);
- `src/test/java/bankforge/support` — `QaForgeWorkflow` (сценарии полного цикла
  оформления ипотеки) и `QaForgeTestSupport` (проверка доступности приложения,
  PostgreSQL и Kafka, проброс ключей `bankforge.*` в клиенты);
- `src/test/java/bankforge/base` — `BaseQaForgeApiTest`;
- `src/test/java/bankforge/pages` — Page Object-ы (`LoginPage`, `BuyerCabinetPage`,
  `SellerCabinetPage`, `ManagerCabinetPage`) на `@FindByTestId`;
- `src/test/java/bankforge/tests/api` — API-тесты авторизации и ролей (`AuthApiTest`),
  кабинетов и скоринга (`HealthAndCabinetsApiTest`, `BuyerApiTest`, `ManagerApiTest`,
  `SellerApiTest`, `ScoringApiTest`, `FullFlowApiTest`), загрузки документов покупателем
  и продавцом и их скачивания менеджером (`DocumentsApiTest`);
- `src/test/java/bankforge/tests/ui` — UI-тесты входа и ролевой модели (`AuthUiTest`),
  трёх кабинетов (`BuyerCabinetUiTest`, `SellerCabinetUiTest`, `ManagerCabinetUiTest`),
  включая загрузку документов покупателем/продавцом и скачивание документов менеджером;
- `src/test/java/bankforge/tests/kafka` — `QaForgeKafkaTest`: два кластера
  (`primary`, `audit`), проверка событий в `mortgage-events` и `audit-events`
  и изоляции кластеров;
- `src/test/java/bankforge/tests/db` — `QaForgeDatabaseTest`: три БД
  (`buyer`, `seller`, `manager`), проверка распределения данных по таблицам,
  документов продавца (`seller_documents`) и учётных записей ролей;
- `src/test/java/bankforge/tests/platform` — `QaForgePlatformConfigTest`: проверка
  загрузки `KafkaClients` и `DatabaseClients` из ключей `bankforge.*`.

Ключи стенда qa-forge в `test.properties` / `preprod.properties`:

```properties
bankforge.url=http://localhost:8080
bankforge.kafka.clusters=primary,audit
bankforge.kafka.primary.bootstrap.servers=localhost:19092
bankforge.kafka.audit.bootstrap.servers=localhost:19094
bankforge.db.databases=buyer,seller,manager
bankforge.db.buyer.url=jdbc:postgresql://localhost:5432/mortgage_buyer
bankforge.db.seller.url=jdbc:postgresql://localhost:5432/mortgage_seller
bankforge.db.manager.url=jdbc:postgresql://localhost:5432/mortgage_manager
```

Учётные данные ролей QA Forge и БД PostgreSQL задаются в `.env`:
`BANKFORGE_BUYER_USERNAME/PASSWORD`, `BANKFORGE_SELLER_USERNAME/PASSWORD`,
`BANKFORGE_MANAGER_USERNAME/PASSWORD`, `BANKFORGE_DB_BUYER_USERNAME/PASSWORD`,
`BANKFORGE_DB_SELLER_USERNAME/PASSWORD`, `BANKFORGE_DB_MANAGER_USERNAME/PASSWORD`.

PostgreSQL и Kafka-тесты qa-forge автоматически пропускаются, если стенд
не поднят (`Assumptions.assumeTrue`). API- и UI-тесты требуют запущенного
приложения (локально H2-профиль `--spring.profiles.active=local` или
`docker compose up` в `../qa-forge`).

## Тестовые наборы

- `src/test/java/herokuapp` — UI-тесты `the-internet.herokuapp.com`;
- `src/test/java/saucelabs` — UI-тесты Sauce Demo;
- `src/test/java/restfulbooker` — API-тесты Restful Booker;
- `src/test/java/jsonplaceholder` — API-тесты JSONPlaceholder;
- `src/test/java/bankforge` — API/UI/Kafka/PostgreSQL-тесты приложения ипотечной платформы;
- `src/test/java/bankforge/tests/demo` — демо-кейсы, намеренно падающие на дефектах
  (по одному на UI, API, Kafka и PostgreSQL), для показа вложений Allure.
  Управляются флагом `defect.demo` (в `pom.xml` по умолчанию `true`;
  `-Ddefect.demo=false` отключает и пропускает их):
  - `DefectDemoUiTest` — падение проверки статуса заявки в UI (ссылка, скриншот, видео, trace);
  - `DefectDemoApiTest` — падение проверки ответа скоринга (API запрос/ответ);
  - `DefectDemoDatabaseTest` — падение при выполнении SQL-запроса к несуществующей
    колонке, запрос прикрепляется вложением «SQL запрос»;
  - `DefectDemoKafkaTest` — падение проверки Kafka: сообщение с ожидаемым `eventType`
    не найдено в топике `mortgage-events`;
- `src/test/java/ru/bankforge/kafka` — тесты Kafka-клиента с несколькими кластерами;
- `src/test/java/ru/bankforge/db` — тесты JDBI-клиента с несколькими БД.

## Требования

- Java 21+ (кодировка UTF-8: `project.build.sourceEncoding=UTF-8`, `maven.compiler.release=21`, `.mvn/jvm.config` и Surefire `-Dfile.encoding=UTF-8`)
- Playwright for Java 1.48 (`com.microsoft.playwright:playwright`)
- Apache Kafka clients 3.8.1 (`org.apache.kafka:kafka-clients`)
- JDBI 3.45.1 (`org.jdbi:jdbi3-core`) + JDBC-драйверы H2 / PostgreSQL
- JUnit Jupiter 5.11 (`junit-jupiter-api`, `junit-jupiter-engine`, `junit-jupiter-params`)
- Allure 2.29 (`allure-java-commons`, `allure-junit5`) и `aspectjweaver` javaagent
  для перехвата `@Step`
- Owner 1.0.12 — конфигурация стендов
- SLF4J 2.0 + Logback 1.5 — логирование
- Maven 3.9+
- Установленные браузеры Playwright (`npx playwright install`)

## Сборка и запуск

```bash
mvn -o -q test-compile
mvn -o test
mvn -o test -Dstand=preprod
mvn -o test -Dtest='herokuapp.tests.AuthPagesTest'
mvn -o test -Dtest='bankforge.tests.api.*Test,bankforge.tests.ui.*Test'
mvn -o test -Dtest='bankforge.tests.kafka.QaForgeKafkaTest,bankforge.tests.db.QaForgeDatabaseTest'
mvn -o test -Dtest='bankforge.tests.demo.*Test' -Ddefect.demo=true
mvn -o test -Dtest='bankforge.tests.**.*Test' -Ddefect.demo=false
mvn -o allure:serve
mvn -DskipTests compile
```

## Автор

**Kostin Nikolay Alexandrovich**

- Telegram: [@nikolay_977](https://t.me/nikolay_977)
- E-mail: [nikolay-2708@yandex.ru](mailto:nikolay-2708@yandex.ru)

## Лицензия

[MIT](LICENSE)
