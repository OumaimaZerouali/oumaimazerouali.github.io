---
title: "MDC logging: ik had geen idee wat ik deed"
date: 2026-07-30 10:00:00 +0100
link: /nl/2026/07/30/mdc-logging/
topics: [Java, Groei]
image_path: "/assets/img/mdc-logging.png"
aliases:
  - /2026/07/30/mdc-logging/
---

Iemand van het team vroeg me om MDC logging toe te voegen aan het project.

"Geen probleem," zei ik.

Ik had absoluut geen idee wat MDC logging was.

Dus ging ik zoeken. De meeste uitleg die ik vond, gaat ervan uit dat je het al kent, of eindigt met "het is een krachtige tool!" en dan weet je nog niks. Alleen [hoofdstuk 8 van de Logback manual](https://logback.qos.ch/manual/mdc.html) heeft me echt geholpen. Ondertussen heb ik het op meerdere projecten gebouwd, dus hier is de uitleg die ik zelf had willen lezen.

## Het probleem

Je hebt een webapplicatie en er komen meerdere requests tegelijk binnen. Elk request draait op zijn eigen thread en logt wat het doet. Alleen komt alles in hetzelfde logbestand terecht:

```
INFO  Processing request
INFO  Processing request
INFO  Validation passed
INFO  Processing request
ERROR Something went wrong
INFO  Validation passed
INFO  Flow completed
```

Welk request is mislukt? Geen idee.

Je kunt de `userId` natuurlijk zelf in elke log zetten:

```java
log.info("Processing request for user {}", userId);
log.info("Validation passed for user {}", userId);
log.error("Something went wrong for user {}", userId, e);
```

Dat werkt, tot je het ergens vergeet. En je moet die `userId` door al je methodes meegeven, alleen maar om hem te kunnen loggen.

## Wat is MDC?

MDC staat voor Mapped Diagnostic Context en zit in SLF4J. Je kunt het je zo voorstellen:

```
ThreadLocal<Map<String, String>>
```

Een map met tekst, die aan de huidige thread hangt. Meer is het niet. Je hebt vier methodes nodig: `MDC.put()`, `MDC.get()`, `MDC.remove()` en `MDC.clear()`.

Elke thread heeft zijn eigen map. Draait elk request op zijn eigen thread, dan zitten de gegevens van request A dus nooit tussen die van request B.

In je Logback-pattern zeg je met `%X{key}` welke velden je wilt zien:

```xml
<pattern>%d{yyyy-MM-dd HH:mm:ss} [%X{userId}] [%X{requestId}] %-5level %logger - %msg%n</pattern>
```

Je zet `userId` en `requestId` één keer, en ze staan in elke log van die thread:

```
INFO  [userId=u-4821] [requestId=req-99x] Processing request
INFO  [userId=u-4821] [requestId=req-99x] Validation passed
ERROR [userId=u-4821] [requestId=req-99x] Something went wrong
INFO  [userId=u-1337] [requestId=req-01a] Processing request
INFO  [userId=u-1337] [requestId=req-01a] Flow completed
```

Nu zoek je op `req-99x` en zie je alles wat er met dat ene request gebeurd is, in volgorde.

## Ruim altijd op

Als je één ding onthoudt van deze post: **maak de MDC leeg als je klaar bent.**

Een webserver hergebruikt zijn threads. Als jouw request klaar is, gaat de thread terug naar de pool, met alles wat er nog in de MDC zit. Het volgende request op die thread logt dan met de `userId` van iemand anders.

Doe het in een `finally`, dan gebeurt het ook als er iets misloopt:

```java
try {
    MDC.put("userId", userId);
    MDC.put("requestId", requestId);
    // ... je logica
} finally {
    MDC.clear();
}
```

## Mijn eerste versie

De eerste keer hield ik het simpel. Velden zetten aan het begin, aanpassen onderweg, opruimen op het einde:

```java
try {
    MDC.put("version", "3.0");
    MDC.put("response", "102"); // in verwerking

    log.info("Flow gestart");

    var result = doHetEchteWerk();

    MDC.put("response", "201"); // success
    log.info("Flow afgerond");

    return result;

} catch (Exception e) {
    MDC.put("response", "500");
    MDC.put("error", e.getClass().getSimpleName());
    log.error("Flow mislukt", e);
    throw e;

} finally {
    MDC.clear();
}
```

De `response` verandert mee: 102 als het bezig is, 201 als het gelukt is, 500 als het misging. Zo zie je in Kibana meteen in welke staat een flow zat bij elke log. Ik was verrast hoeveel je daar al aan hebt.

## Mijn tweede versie

Het tweede project was complexer, met meer services en meer async werk. Overal losse `MDC.put()`-calls zetten werd een rommeltje. Dus maakte ik er een aparte klasse voor, met een `start()` en een `finish()`:

```java
public final class ProcessingMdcContext {

    public static final String STATUS_KEY   = "process.status";
    public static final String DURATION_KEY = "process.durationMs";
    public static final String ERROR_KEY    = "process.errorReason";

    private static final ThreadLocal<Long> START_NANOS = new ThreadLocal<>();

    public static void start() {
        START_NANOS.set(System.nanoTime());
        MDC.put(STATUS_KEY, "PROCESSING");
        MDC.remove(DURATION_KEY);
        MDC.remove(ERROR_KEY);
    }

    public static void finish(boolean success, Throwable cause) {
        MDC.put(STATUS_KEY, success ? "SUCCESS" : "FAILED");
        MDC.put(DURATION_KEY, String.valueOf(computeDurationMs()));
        if (!success) {
            MDC.put(ERROR_KEY, classifyError(cause));
        }
    }

    public static void clear() {
        START_NANOS.remove();
        MDC.remove(STATUS_KEY);
        MDC.remove(DURATION_KEY);
        MDC.remove(ERROR_KEY);
    }

    private static long computeDurationMs() {
        Long start = START_NANOS.get();
        return start == null ? 0 : TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
```

(`classifyError()` vertaalt de exception naar een vaste foutcode. Die schrijf je zelf, want die hangt af van je project.)

De namen van de velden zijn nu constanten, dus een typfout kan niet meer. En door de starttijd bij te houden, krijg je na `finish()` ook de duur in je logs. Dan kun je in Kibana zien welke operaties traag zijn.

## Let op met async

Hier waarschuwt niemand je voor tot je het al tegengekomen bent.

De MDC hangt aan één thread. Start je iets op een andere thread, dan gaan je velden niet mee. Je krijgt geen fout, je logs zijn gewoon leeg op de plek waar je een `requestId` verwachtte. Of er staat nog iets ouds in, en dat is erger.

De Logback manual raadt aan om een kopie te maken voor je de taak doorgeeft, en die op de andere thread terug te zetten. Ik doe dat met een `wrap()` in dezelfde klasse:

```java
public static Runnable wrap(Runnable runnable) {
    Map<String, String> capturedContext = MDC.getCopyOfContextMap();
    return () -> {
        Map<String, String> previous = MDC.getCopyOfContextMap();
        try {
            if (capturedContext == null) {
                MDC.clear();
            } else {
                MDC.setContextMap(capturedContext);
            }
            runnable.run();
        } finally {
            if (previous == null) {
                MDC.clear();
            } else {
                MDC.setContextMap(previous);
            }
        }
    };
}
```

En zo gebruik je het:

```java
executor.submit(ProcessingMdcContext.wrap(() -> doAsyncWork()));
```

Na de taak zet `wrap()` terug wat er eerst stond, zodat je ook hier niks achterlaat.

## Voor HTTP: een filter

Wil je bij elk request de methode, het pad en het IP-adres loggen, dan doe je dat één keer in een filter. Spring heeft daar `OncePerRequestFilter` voor, die per request maar één keer draait:

```java
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            MDC.put("request.method", request.getMethod());
            MDC.put("request.path",   request.getRequestURI());
            MDC.put("request.clientIp", request.getRemoteAddr());
            chain.doFilter(request, response);
        } finally {
            MDC.put("response.status", String.valueOf(response.getStatus()));
            log.info("Request afgehandeld");
            MDC.clear();
        }
    }
}
```

De status zet je pas na `chain.doFilter()`, want voordien is er nog geen antwoord. En je moet daarna nog iets loggen voor je opruimt, anders komt die status nergens terecht.

Logback heeft ook een kant-en-klare filter, de `MDCInsertingServletFilter`. Handig als je geen eigen velden nodig hebt.

## En dan open je Kibana

Met iets als logstash-logback-encoder worden je MDC-velden aparte velden in Elasticsearch. Hoe ze precies heten, hangt af van je configuratie. Je kunt dan bijvoorbeeld zoeken op:

- `structured.version : 3.0` om alles van één versie te zien
- `structured.process.status : FAILED`, gesorteerd op `structured.process.durationMs`, om te zien welke fouten het langst duurden
- `structured.process.errorReason` in een dashboard, om te zien welke fouten het vaakst voorkomen

Geen timestamps meer vergelijken. Je stelt een vraag en je krijgt een antwoord.

En de volgende keer dat iemand iets vraagt waar ik nog nooit van gehoord heb, zeg ik waarschijnlijk weer "geen probleem".

## Bronnen

- Logback Manual, [hoofdstuk 8: Mapped Diagnostic Context](https://logback.qos.ch/manual/mdc.html). De uitleg over threads, opruimen in een `finally`, de kopie voor async werk en de `MDCInsertingServletFilter` komt hiervan.
- Logback Manual, [hoofdstuk 6: Layouts](https://logback.qos.ch/manual/layouts.html), voor `%X{key}`.
- SLF4J, [documentatie van de MDC-klasse](https://www.slf4j.org/api/org/slf4j/MDC.html).
- Spring, [OncePerRequestFilter](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/filter/OncePerRequestFilter.html).
- [logstash-logback-encoder](https://github.com/logfellow/logstash-logback-encoder).
- Neil Harrison, "Patterns for Logging Diagnostic Messages", in *Pattern Languages of Program Design 3* (Addison-Wesley, 1997). Volgens de Logback manual komt het idee achter MDC hieruit.
