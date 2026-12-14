---
title: "Maarten verhuisde jcast.dev. Ik deed het in het klein"
date: 2026-12-14 18:00:00 +0100
link: /nl/2026/12/14/quarkus-roq-in-het-klein/
topics: [Java, JCast]
---

Maarten schreef hoe [jcast.dev van Hugo naar Quarkus Roq verhuisde](https://jcast.dev/blog/2026-12-15-jcast-dev-draait-op-quarkus-roq/).
Ik las dat en dacht: dat wil ik ook. Alleen is mijn blog geen podcastwebsite: geen seizoenen, geen gasten, geen luisterplatformen. Dus hoe pak je het aan als het allemaal veel kleiner is?

Een reden om te verhuizen had ik al. Mijn oude site draaide op Jekyll, en sommige browsers vertrouwden ze niet. Ik had een nieuwe look nodig én een nieuwe manier van hosten. En als je co-host bent van een Java-podcast, dan ligt Java wel voor de hand.

## Een site die toont wie ik ben

Maar voor ik iets verhuisde, ging er vooral veel weg. Het portfolio, de Engelse versies, de gallery, de about-pagina, dark mode. Het voelde toen al te veel, dus ik dacht: ik ga terug naar de kern, een blog met posts en een feed. Dat bleek meteen de beste beslissing, want minder pagina's betekenen minder templates, minder tests en minder dingen die stuk kunnen.

Schrappen was nog het makkelijke deel. Het moeilijkste aan deze verhuis was niet de verhuis. Het was de zoektocht naar een website die toont wie ik ben.

Ik wist vooral wat ik niet wilde. Geen paars, blauw of groen. Geen cliché tech blog, niet te serieus, maar ook niet te creatief. Wel iets deftigs, met kleuren die wat specialer zijn, maar niet té. Er zijn heel wat ontwerpen de revue gepasseerd voor er eentje bleef hangen: een soort magazine met een coververhaal. Creatief, maar met genoeg structuur, en dat heb je nodig voor een blog.

Ook daarna bleef ik schuiven. De letters waren te groot, je moest te lang scrollen voor je bij de posts was, en op een bepaald moment voelde het niet meer als een voorpagina. Het zit in kleine dingen.

Voor de stijl keek ik naar JCast. Ik had die site gedesignd en samen met Maarten gecodeerd, en dat is een voordeel: ik hoefde niet te leren hoe het moest, ik kon gewoon kopiëren wat werkte. De kunst was om er familie van te zijn zonder een kopie te worden.

## Roq is gewoon Java

Over Roq kan ik kort zijn: dat is chill. Het is allemaal Java, dus ik begrijp alles.

Je posts zijn Markdown, je templates zijn Qute, en wat een beetje nadenken vraagt, schrijf je in een Java-klasse. De leestijd bovenaan een post is bijvoorbeeld niet meer dan dit:

```java
static int minutesFor(String text) {
    return Math.max(1, countWords(text) / WORDS_PER_MINUTE);
}
```

In de template staat dan alleen nog `{=page.readingMinutes}`. Geen logica verstopt tussen de HTML.

## AIUP in de praktijk

Nadat Maarten het meermaals had aanbevolen, gebruikte ik ook [AI Unified Process](https://unifiedprocess.ai/) van Simon Martinelli. Voor een blog klinkt dat misschien als veel, maar het bleven vijf use cases: posts bekijken, een post lezen, toestemming voor analytics, een post publiceren en de feed volgen.

In een use case beschrijf je in gewone taal wat iemand doet en welke regels daarbij gelden. Bij "een post lezen" staat bijvoorbeeld deze:

```markdown
### BR-005: Comments On Request

Nothing of the Comment Service is loaded before the reader asks for the comments.
```

Met andere woorden: zolang je niet op "Toon reacties" klikt, wordt er niets van de reactiedienst geladen. En die regel heeft een test die ernaar verwijst:

```java
@Test
@UseCase(id = "UC-002", businessRules = "BR-005")
void givenReaderWhoAsksNothing_whenOpenPost_thenContactsNoOtherSite() {
    visit(TestPosts.address(10));

    assertThat(page.getByText("Toon reacties")).isVisible();
    page.waitForLoadState(LoadState.NETWORKIDLE);
    assertThat(externalRequests()).isEmpty();
}
```

Dat vind ik het coole eraan. Je leest de regel, je vindt de test, en als iemand (of ik, over zes maanden) dat per ongeluk stukmaakt, dan weet je het meteen.

## Wat ik niet zag

Een site die er goed uitziet, is nog niet klaar. Toegankelijkheid vroeg meer werk dan de eerste versie deed vermoeden. Sommige kleuren hadden te weinig contrast, de cookiebanner kon de focus bedekken, in hoogcontrastmodus zag je niet meer welke filter gekozen was, en codeblokken kon je niet scrollen met je toetsenbord. Nu controleert de build dat bij elke wijziging mee, tegen WCAG 2.2 AA.

Met SEO had ik iets gelijkaardigs. Lighthouse gaf 100, dus alles goed, toch? Niet helemaal. Alle pagina's hadden exact dezelfde beschrijving, waardoor elke gedeelde link hetzelfde vertelde. Een mooie score zegt niet alles.

En dan waren er nog de klassiekers: een doorverwijzing in mijn DNS die verstopt zat achter "Show more", en een eerste deploy die faalde omdat Maven niet gedownload raakte.

## Kleiner dan jcast.dev

Niet alles van jcast.dev had ik nodig. Waar Maarten zelf code schreef om kleinere versies van afbeeldingen te maken, weigert mijn build gewoon alles wat breder is dan 1600 pixels of zwaarder dan 300 kB. En waar JCast op AWS staat, staat mijn blog op GitHub Pages en kost hij me alleen de domeinnaam.

Een post publiceren is een Markdown-bestand maken en pushen. Gaat er iets mis, dan stopt de build en blijft de vorige versie gewoon staan.

## Zou ik het aanraden?

Ja. Roq omdat je niets nieuws moet leren als je Java kent, en AIUP omdat de use cases je dwingen om te zeggen wat je eigenlijk wil.

Heb je zelf een kleine blog? Begin met schrappen. Dan pas verhuizen.
