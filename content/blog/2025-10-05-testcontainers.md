---
title: "Testcontainers in Spring Boot: test tegen het echte werk"
date: 2025-10-05 08:00:00 +0100
link: /nl/2025/10/05/testcontainers/
topics: [Java]
image_path: "/assets/img/spongebob-testcontainers.png"
aliases:
  - /2025/10/05/testcontainers/
---

Als junior developer leer ik constant nieuwe tools. Eén les van mijn senioren is echt blijven hangen: mocking brengt je maar tot een bepaald punt. Op een gegeven moment moet je testen tegen het echte werk. Een echte database, een echte message broker, een echte service.

Toen ontdekte ik **Testcontainers**. Ik heb ermee geëxperimenteerd, mijn bevindingen gedeeld met collega's, en daarna wou ik alles op één plek hebben. Dat is deze post.

## Waarom ik integratietests vermeed

Ik geef het toe: als ik een integratietest kon vermijden, deed ik dat. Mocks waren mijn beste vrienden. Snel, voorspelbaar en makkelijk op te zetten.

Alleen kun je sommige dingen niet faken. Een mock van PostgreSQL gedraagt zich zoals jij denkt dat PostgreSQL zich gedraagt, en daar zit net het probleem.

Dus krijg je de klassiekers: tests die op jouw machine slagen en in CI falen, of collega's die uren bezig zijn om hun omgeving klaar te zetten. Stel dat je Spring Boot-app PostgreSQL gebruikt en mails verstuurt, dan heb je drie opties:

| Aanpak | Voordeel | Nadeel |
|---|---|---|
| **Alles lokaal installeren** | Je test tegen echte services | Iedereen heeft een andere versie, CI is een pijn, oude testdata blijft hangen |
| **Alles mocken** | Snel, niks nodig van buitenaf | Je test geen echte integratie |
| **Testcontainers** | Echte services in Docker, overal hetzelfde, proper bij elke run | Je hebt Docker nodig en het is iets trager dan mocks |

## Snel aan de slag

Je hebt Java 21 of hoger, Maven en een draaiende Docker nodig. En deze dependencies:

```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
```

De meeste tutorials tonen dan dit, en voor eenvoudige gevallen is dat prima:

```java
@Testcontainers
@DataJpaTest
class UserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    
    @Autowired
    UserRepository userRepository;
    
    @Test
    void givenNewUser_whenSaving_thenUserIsPersisted() {
        User user = new User("Spongebob");
        userRepository.save(user);
        assertEquals(1, userRepository.findAll().size());
    }
}
```

JUnit start een PostgreSQL-container, `@DynamicPropertySource` geeft de gegevens door aan Spring, je test draait tegen een echte database en daarna wordt alles opgeruimd.

Als je op "Run Test" klikt, gebeurt er ongeveer dit:

<p align="center">
    <img src="/assets/img/simplified.svg" alt="Stroomschema: je klikt op Run Test, Testcontainers haalt het Docker-image op, de container start, er wordt gewacht tot de health check slaagt, Spring verbindt met de container, je test draait en daarna stopt de container en ruimt op." style="height: 550px">
</p>

Het wachten is belangrijk. Testcontainers wacht tot de service klaar is, en niet alleen tot de container gestart is. Daardoor heb je geen tests die de ene keer slagen en de andere keer niet.

In echte projecten had ik al snel meer nodig: meerdere containers samen, een database die al gevuld is, wachten op een REST API, mails testen zonder echte mailserver.

## Meer controle met ApplicationContextInitializer

Spring Boot heeft daar iets voor: `ApplicationContextInitializer`. Die draait **voor** je applicatiecontext start. Je start er zelf je containers in, kiest waarop je wacht, en geeft de instellingen door aan Spring. En je kunt hem hergebruiken in al je testklassen.

<p align="center">
    <img src="/assets/img/testcontainers.svg" alt="Volgordediagram: Spring roept initialize() aan, de initializer start de containers via Testcontainers en Docker, wacht op de health checks, geeft spring.datasource.url, spring.mail.host en spring.mail.port door, Spring laadt de context, de tests draaien tegen de echte services en het opruimen gebeurt automatisch." style="height: 550px">
</p>

### Voorbeeld: mails testen

Mijn app verstuurt mails, en ik wou dat testen zonder echte inboxen te spammen. Daarvoor bestaan er fake SMTP-servers. Ze vangen je mails op, en via een REST API kun je nakijken wat er binnenkwam.

Ik gebruik hier **smtp4dev**. **Mailpit** is een moderner alternatief, geschreven in Go en een stuk lichter. Begin je aan een nieuw project, dan zou ik Mailpit eens bekijken. Heb je smtp4dev al draaien, dan is er geen reden om te wisselen.

```java
public class Smtp4devTestContainerInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    public static final GenericContainer<?> smtp4devContainer = new GenericContainer<>(DockerImageName.parse("rnwood/smtp4dev:3.10.3"))
        .withExposedPorts(80, 25)
        .waitingFor(Wait.forHttp("/api/messages")
        .forPort(80)
        .forStatusCode(200));
    
    @Override
    public void initialize(ConfigurableApplicationContext context) {
        smtp4devContainer.start();
        
        TestPropertyValues.of(
        "spring.mail.host=" + smtp4devContainer.getHost(),
        "spring.mail.port=" + smtp4devContainer.getMappedPort(25)
        ).applyTo(context.getEnvironment());
    }
}
```

En dan in je test:

```java
@SpringBootTest
@ContextConfiguration(initializers = Smtp4devTestContainerInitializer.class)
class KrustyKrabEmailServiceTest {

    @Autowired
    EmailService emailService;
    
    @Test
    void givenBikiniBottomCitizen_whenSendingWelcome_thenMessageSends() {
        emailService.sendWelcome("patrick.star@bikinibottom.com");
        
        RestTemplate rest = new RestTemplate();
        String messagesApi = "http://" +
        Smtp4devTestContainerInitializer.smtp4devContainer.getHost() + ":" +
        Smtp4devTestContainerInitializer.smtp4devContainer.getMappedPort(80) +
        "/api/messages";
        
        List<Map<String, Object>> messages = rest.getForObject(messagesApi, List.class);
        
        assertEquals(1, messages.size());
        assertThat(messages.get(0).get("subject").toString()).isEqualTo("Welcome");
    }
}
```

Drie dingen om te onthouden:

* `withExposedPorts(80, 25)` opent de poorten voor de web UI en voor SMTP.
* `waitingFor(Wait.forHttp(...))` wacht tot de API echt antwoordt.
* `TestPropertyValues` geeft de host en poort van de container door aan Spring.

Met Mailpit ziet de initializer er zo uit:

```java
public class MailpitTestContainerInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    public static final GenericContainer<?> mailpitContainer = new GenericContainer<>(DockerImageName.parse("axllent/mailpit:v1.27.8"))
        .withExposedPorts(8025, 1025)
        .waitingFor(Wait.forHttp("/api/v1/messages")
        .forPort(8025)
        .forStatusCode(200));
    
    @Override
    public void initialize(ConfigurableApplicationContext context) {
        mailpitContainer.start();
        
        TestPropertyValues.of(
        "spring.mail.host=" + mailpitContainer.getHost(),
        "spring.mail.port=" + mailpitContainer.getMappedPort(1025)
        ).applyTo(context.getEnvironment());
    }
}
```

De poorten zijn anders (8025 voor de web UI, 1025 voor SMTP) en het pad is `/api/v1/messages`. Let op: ook het antwoord van de API ziet er anders uit, dus het stuk van je test dat de mails uitleest moet je mee aanpassen.

### Voorbeeld: een database die al gevuld is

Soms wil ik geen lege database, maar een schema met wat data in:

```java
public class TestDatabaseInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("myapp")
        .withCopyFileToContainer(MountableFile.forClasspathResource("init_schema.sql"), "/docker-entrypoint-initdb.d/");
    
    @Override
    public void initialize(ConfigurableApplicationContext context) {
        postgres.start();
        
        TestPropertyValues.of(
        "spring.datasource.url=" + postgres.getJdbcUrl(),
        "spring.datasource.username=" + postgres.getUsername(),
        "spring.datasource.password=" + postgres.getPassword()
        ).applyTo(context.getEnvironment());
    }
}
```

De truc zit in `withCopyFileToContainer`. Alles wat je in `/docker-entrypoint-initdb.d/` zet, voert Postgres zelf uit bij het opstarten.

## Welke container gebruik je?

Bestaat er een specifieke container, zoals `PostgreSQLContainer`, `MongoDBContainer` of `KafkaContainer`, gebruik die dan. Die heeft al goede standaardinstellingen. Voor al de rest is er `GenericContainer`, die met elk Docker-image werkt.

## Wat ik onderweg geleerd heb

**Maak je containers `static`.** Anders start er voor elke testmethode een nieuwe.

```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.3");
```

Het verschil zie je hier:

<p align="center">
    <a href="/assets/img/static_1.svg"><img src="/assets/img/static_1.svg" alt="Zonder static: elke test start zijn eigen container (3 s), draait (0,5 s) en stopt hem (1 s). Drie tests samen: 13,5 seconden."></a>
    <a href="/assets/img/static_2.svg"><img src="/assets/img/static_2.svg" alt="Met static: de container start één keer (3 s), drie tests van 0,5 s gebruiken hem en hij stopt één keer (1 s). Samen: 5,5 seconden."></a>
</p>

**Zet je versies vast.** Met `latest` kan je test morgen falen zonder dat jij iets veranderd hebt.

```java
new PostgreSQLContainer<>("postgres:16-alpine"); // stabiel
new PostgreSQLContainer<>("postgres:latest"); // risicovol
```

**Deel je initializers** tussen je testklassen:

```java
@SpringBootTest
@ContextConfiguration(initializers = {
TestDatabaseInitializer.class,
Smtp4devTestContainerInitializer.class
})
class MyIntegrationTest { ... }
```

**Lees de logs** als een container raar doet:

```java
System.out.println(postgres.getLogs());
```

**En de snelheid?** Bij mij komen er met PostgreSQL en smtp4dev misschien 5 à 10 seconden bij. Dat heb ik er graag voor over.

## Zou ik het aanraden?

Ja. Begin met `@Container` en `@DynamicPropertySource`. Pas als dat te weinig is, neem je een `ApplicationContextInitializer`.

Mocks blijven handig. Maar als ik wil weten of iets echt werkt, dan test ik het tegen het echte werk.

## Bronnen

* [Testcontainers](https://www.testcontainers.org/) en [Testcontainers for Java](https://java.testcontainers.org/)
* [Testen met Spring Boot](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
* [PostgreSQL op Docker Hub](https://hub.docker.com/_/postgres)
* [smtp4dev](https://github.com/rnwood/smtp4dev) en [Mailpit](https://github.com/axllent/mailpit)
