---
title: "Migratie naar Java 25 en Spring Boot 4: eerlijk, het was chaos"
date: 2026-01-22 12:00:00 +0100
link: /nl/2026/01/22/migration-to-java-25/
topics: [Java]
image_path: "/assets/img/migration-to-java-25.jpg"
aliases:
  - /2026/01/22/migration-to-java-25/
---

Iedereen zegt altijd dat upgraden van Spring makkelijk is, toch? Gewoon OpenRewrite draaien, een paar kleine dingen fixen en klaar.

Nou, laat me vertellen over onze migratie van **Java 17/21 naar Java 25** en van **Spring Boot 3 naar 4.0.1**.

Ondertussen kost het me maximaal een uur per service. Maar ik heb het al een paar keer gedaan bij de klant, en ik kom telkens dezelfde problemen tegen. Dus ik dacht: ik schrijf het op. Misschien helpt het iemand die er nog aan moet beginnen.

## Waarom we dit deden

Onze tech lead wilde naar Java 25, want hij wil altijd de nieuwste versie van alles. En ik was wel enthousiast om eens een migratie mee te maken.

Daarnaast moesten we naar Spring Boot 4 en Spring Framework 7, de Jakarta-migratie afronden en oude code opruimen voor er nieuwe features bij kwamen. Onze applicaties hebben allemaal ongeveer hetzelfde: REST API's, eigen HTTP clients, JWT security, file uploads, overal Jackson en heel veel tests met MockMvc.

## OpenRewrite helpt, maar niet met alles

We begonnen met [OpenRewrite](https://docs.openrewrite.org/recipes/java) en de Spring recipes. Dit deed het goed:

* `javax.*` naar `jakarta.*`
* Spring imports en deprecated API's aanpassen
* Config classes aanpassen
* Try-catch vereenvoudigen
* `MappingJackson2HttpMessageConverter` naar `JacksonJsonHttpMessageConverter`
* `.format(...)` naar `.formatted(...)`
* YAML splitsen per profiel

De eerste keer op Java 25 crashte het wel meteen:

```java
java.lang.LinkageError: loader constraint violation: com.sun.tools.javac.parser.Tokens$Comment$CommentStyle
```

De oorzaak: mijn JDK en JRE hadden niet dezelfde versie. Zet ze allebei op Java 25 en het is opgelost.

## Alles compileert, en dan komen de tests

Na OpenRewrite en alle compileerfouten startten we de tests. Alles faalde. Vooral MockMvc, JSON, de HTTP clients en de Jackson-config. Hieronder staat wat we tegenkwamen.

## Jackson

Met Spring Boot 4 krijg je Jackson 3, en die zit in een andere package. Dit was het:

```java
com.fasterxml.jackson.*
```

En dit wordt het:

```java
tools.jackson.*
```

In onze tests stonden de oude en nieuwe imports door elkaar, en constanten zoals `WRITE_DATES_AS_TIMESTAMPS` stonden niet meer waar ze stonden.

Het vervelendste was de `ObjectMapper`. Vroeger hadden we dit:

```java
@Bean
@Primary
ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
    return builder.dateFormat(...).build();
}
```

`Jackson2ObjectMapperBuilder` is nu deprecated, en Spring Boot maakt zelf al een primary `jacksonJsonMapper`. Dan heb je er twee:

```
NoUniqueBeanDefinitionException:
more than one 'primary' bean found: [objectMapper, jacksonJsonMapper]
```

Dit werkt wel:

```java
@Bean
public ObjectMapper objectMapper() {
    var dateFormat = new SimpleDateFormat("dd-MM-yyyy");

    return JsonMapper.builder()
            .defaultDateFormat(dateFormat)
            .findAndAddModules()
            .build();
}
```

Meer uitleg staat in [Introducing Jackson 3 support in Spring](https://spring.io/blog/2025/10/07/introducing-jackson-3-support-in-spring).

## RestTemplate en HTTP

`RestTemplateBuilder` is verhuisd. Van:

```java
org.springframework.web.client.RestTemplateBuilder
```

Naar:

```java
org.springframework.boot.restclient.RestTemplateBuilder
```

Moet je er toch aan zitten, bekijk dan ook eens `RestClient`. Daar gaat Spring naartoe.

De statuscode lees je anders uit. Oud:

```java
response.getStatusCodeValue()
```

Nieuw:

```java
response.getStatusCode().value()
```

De headers ook. Oud, met Apache:

```java
Header[] headers = response.getAllHeaders();
```

Nieuw, met Spring:

```java
HttpHeaders headers = response.getHeaders();
```

En timeouts stel je nu in met een builder:

```java
HttpComponentsClientHttpRequestFactory requestFactory =
    ClientHttpRequestFactoryBuilder.httpComponents()
        .withDefaultRequestConfigCustomizer(rc -> rc
            .setConnectTimeout(Timeout.ofSeconds(5))
            .setConnectionRequestTimeout(Timeout.ofSeconds(5))
            .setResponseTimeout(Timeout.ofSeconds(5))
        )
        .build();
```

Heb je een eigen HttpClient, dan voeg je die toe via `.withHttpClientCustomizer(...)`. Zie de [documentatie van Spring Framework 7](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html#rest-request-factories).

## Apache HttpClient 4 naar 5

Hier is zowat alles veranderd. `org.apache.http.*` wordt `org.apache.hc.*`, en timeouts, SSL, connection managers en request builders mag je herschrijven. Hou de [migratiegids](https://hc.apache.org/httpcomponents-client-5.6.x/migration-guide/preparation.html) erbij.

## Swagger en OpenAPI

Na de migratie waren onze OpenAPI-annotaties weg. Deze dependency lost dat op ([bron](https://github.com/swagger-api/swagger-core)):

```xml
<dependency>
    <groupId>io.swagger.core.v3</groupId>
    <artifactId>swagger-annotations-jakarta</artifactId>
</dependency>
```

## WebSockets in Spring Security 7

`AbstractSecurityWebSocketMessageBrokerConfigurer` bestaat niet meer. Voor ons werkte dit:

```java
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.messaging.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageAuthorizationContext;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

@Configuration
@EnableWebSocketSecurity
public class WebSocketSecurityConfig {

    @Bean
    public AuthorizationManager<Message<?>> messageAuthorizationManager(
            MessageMatcherDelegatingAuthorizationManager.Builder messages) {
        messages
                .nullDestMatcher().permitAll()
                .simpSubscribeDestMatchers("/**").permitAll()
                .simpDestMatchers("/**").permitAll()
                .anyMessage().permitAll();
        return messages.build();
    }

    @Bean
    public AuthorizationManager<MessageAuthorizationContext<?>> authorizationManager() {
        return (_, _) -> new AuthorizationDecision(true);
    }
}
```

Let op: dit voorbeeld laat alles toe. Het toont je de nieuwe structuur, maar vervang `permitAll()` door je eigen regels.

Meer info staat in de [release notes](https://newreleases.io/project/github/spring-projects/spring-security/release/7.0.0-M1) en in [deze pull request](https://github.com/spring-projects/spring-security/pull/17328).

## Wat ik zou aanraden

* Gebruik OpenRewrite, maar verwacht niet dat je daarna klaar bent.
* Reken extra tijd voor je tests. Dat het compileert, zegt weinig.
* Begin met Jackson, want daar zaten bij ons de meeste problemen.
* Draai al je tests vroeg en vaak.

Het was chaos, maar ik ben blij dat ik het zelf mocht doen. Door al dat zoeken en lezen snap ik nu veel beter wat Spring Boot allemaal voor mij regelt.

Wil je weten wat er nog nieuw is? Baeldung heeft een goed overzicht van [Spring Boot 4 en Spring Framework 7](https://www.baeldung.com/spring-boot-4-spring-framework-7).
