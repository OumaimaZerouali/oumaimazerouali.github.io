# Oumaima

Blog van Oumaima Zerouali op [www.ozerouali.com](https://www.ozerouali.com), gebouwd met
[Quarkus Roq](https://docs.quarkiverse.io/quarkus-roq/dev/) in de stijl van jcast.dev.

## Nodig

- Java 25
- Google Chrome (voor de browsertests)
- Maven hoef je niet te installeren: `./mvnw` haalt de juiste versie op

## Werken aan de blog

```bash
./mvnw quarkus:dev       # bekijken op http://localhost:8080, ook posts met een datum in de toekomst
./mvnw clean verify      # alles testen; de site staat daarna in target/roq/
```

Gebruik je een andere browser dan Chrome: `./mvnw clean verify -Dchromium.path=/pad/naar/browser`.
Voor de tests moeten de poorten 9124 en 9125 vrij zijn.

## Een post schrijven

Maak `content/blog/JJJJ-MM-DD-slug.md`:

```markdown
---
title: "Titel van de post"
date: 2026-12-14 10:00:00 +0100
link: /nl/2026/12/14/slug/
topic: Java
extra_topic: Werk
image_path: /assets/img/naam.png
---
Tekst.
```

- `title`, `date`, `link` en `topic` zijn verplicht, de rest mag weg.
- Met `description:` (hoogstens 160 tekens) kies je zelf wat zoekmachines en gedeelde links tonen; anders is dat het begin van de tekst, na een openingsquote.
- Onderwerpen: Java, Security, Frontend, Werk, Groei, Team, JCast, Leven.
- De dag in `link` is dezelfde als in `date`.
- Gebruik in de tekst `##` en `###`, en sla geen niveau over. Vanaf drie `##`-titels komt er een inhoudstafel.
- Elke afbeelding krijgt een tekst die zegt wat erop staat.
- Afbeeldingen: hoogstens 1600 px breed en 300 kB, bijvoorbeeld via [squoosh.app](https://squoosh.app).
- Adres van een post veranderen? Zet het oude onder `aliases:` van die post.
- Adres bewust weghalen? Zet het in `src/test/resources/removed-addresses.txt`.

## Online zetten

Elke push naar `master` test, bouwt en publiceert (`.github/workflows/pages.yml`). Faalt er iets, dan blijft de
vorige versie online. De tests in GitHub vergelijken ook met de site die online staat, zodat er geen adres verdwijnt.

Een post met een datum in de toekomst gaat vanzelf online bij de runs rond 6u, 12u en 18u (een uur later in de
zomer). GitHub zet die runs uit na 60 dagen zonder commit; zet ze dan weer aan onder Actions.

Eenmalig in te stellen:

| Waar | Instelling |
|---|---|
| GitHub → Settings → Pages | Source: **GitHub Actions**, custom domain `www.ozerouali.com`, Enforce HTTPS |
| DNS, `@` | A-records `185.199.108.153`, `.109.153`, `.110.153`, `.111.153` |
| DNS, `www` | CNAME `oumaimazerouali.github.io.` |

Zet bij de DNS-provider geen URL-redirect op `@`: GitHub stuurt zelf door naar `www`.

## Waar staat wat

| Map | Inhoud |
|---|---|
| `content/` | posts, homepagina, 404, feed en sitemap |
| `templates/` | de opmaak (Qute) |
| `public/` | CSS, JavaScript (één bestand per taak) en afbeeldingen |
| `src/main/java/` | hulpjes voor de templates, zoals leestijd en samenvatting |
| `src/test/java/` | unit tests (`*Test`) en use case tests (`*IT`) |
| `config/` | instellingen van Quarkus en Roq |
| `docs/` | specificaties volgens [AI Unified Process](https://unifiedprocess.ai/) |

Externe diensten: reacties via [giscus](https://giscus.app) (`public/js/comments.js`, pas geladen na een klik) en
Google Analytics (`public/js/analytics.js`, pas geladen na toestemming).

## Afspraken

- Een wijziging in gedrag begint in een use case in `docs/use_cases/`; de test verwijst ernaar met `@UseCase`.
- Clean code: elke methode doet één ding, elke klasse en elk bestand heeft één verantwoordelijkheid.
- Testnamen: `givenX_whenMethodName_thenX`.
- Toegankelijkheid: WCAG 2.2 AA. De build controleert elke post automatisch, maar loop nieuwe onderdelen ook eens
  door met het toetsenbord en VoiceOver.
- Conventional commits.

## Versies bijwerken

Neem de nieuwste stabiele versie. Voor Quarkus is dat de LTS-lijn (nu 3.40, tot en met september 2027).

| Wat | Waar |
|---|---|
| Java | `maven.compiler.release` in `pom.xml` en `java-version` in de workflow |
| Quarkus, Roq, testbibliotheken, plugins | `pom.xml` |
| Maven | `.mvn/wrapper/maven-wrapper.properties`, met de bijhorende `distributionSha256Sum` |
| GitHub Actions | de workflow: altijd een vaste commit-hash, met de versie als commentaar |
