---
title: "Maarten verhuisde jcast.dev. Ik deed het in het klein"
date: 2026-12-14 18:00:00 +0100
link: /nl/2026/12/14/quarkus-roq-in-het-klein/
topic: Java
extra_topic: JCast
---

Maarten schreef hoe [jcast.dev van Hugo naar Quarkus Roq verhuisde](https://jcast.dev/blog/2026-12-15-jcast-dev-draait-op-quarkus-roq/).
Ik las dat en dacht: dat wil ik ook. Alleen is mijn blog geen podcastwebsite; geen seizoenen, geen gasten, geen luisterplatformen. Dus hoe pak je het aan als het allemaal veel kleiner is?

Een reden om te verhuizen had ik al. Mijn oude site draaide op Jekyll, en sommige browsers vertrouwden ze niet. Ik had een nieuwe look nodig én een nieuwe manier van hosten. En als je co-host bent van een Java-podcast, dan ligt Java wel voor de hand.

## Eerst opruimen

Maar voor ik iets verhuisde, ging er vooral veel weg. Het portfolio, de Engelse versies, de gallery, de about-pagina, dark mode. Het voelde toen al te veel, dus ik dacht: ik ga terug naar de kern, een blog met posts en een feed. Dat bleek meteen de beste beslissing, want minder pagina's betekent minder templates, minder tests en minder dingen die stuk kunnen.

## Afkijken bij JCast

Wat overbleef, moest er wel goed uitzien. Voor de stijl keek ik naar JCast. Ik had die site gedesignd en samen met Maarten gecodeerd, en dat is een voordeel: ik hoefde niet te leren hoe het moest, ik kon gewoon kopiëren wat werkte.

Ook de aanpak nam ik mee. Nadat Maarten het meermaals had aanbevolen, gebruikte ik [AI Unified Process](https://unifiedprocess.ai/) van Simon Martinelli. Voor een blog klinkt dat misschien als veel, maar het bleven vijf use cases: posts bekijken, een post lezen, toestemming voor analytics, een post publiceren en de feed volgen. Elke test verwijst naar de use case die hij bewaakt, en oude adressen blijven dankzij de aliases van Roq gewoon werken.

Niet alles heb ik overgenomen. Waar Maarten zelf code schreef om kleinere versies van afbeeldingen te maken, weigert mijn build gewoon alles wat breder is dan 1600 pixels of zwaarder dan 300 kB. En waar JCast op AWS staat, staat mijn blog op GitHub Pages en kost hij me alleen de domeinnaam.

## Klein is niet vanzelf makkelijk

Dat klinkt allemaal vlot, maar onderweg liep het niet altijd zo. Mijn DNS had nog een doorverwijzing staan die verstopt zat achter "Show more". De eerste deploy faalde omdat Maven niet gedownload raakte. En toegankelijkheid vroeg meer werk dan de eerste versie deed vermoeden: contrast, toetsenbord, een cookiebanner die in de weg zat.

Nu dat achter de rug is, is een post schrijven niet meer dan een Markdown-bestand maken en pushen. Voor de site online gaat, lopen eerst de tests. Een kapotte link, een te zware afbeelding of ontbrekende front matter? Dan stopt de build en blijft de vorige versie gewoon staan. Ook een post met een datum in de toekomst verschijnt vanzelf. Zo kan ik me bezighouden met wat ik wil vertellen, en niet met de vraag of ik ergens iets stukgemaakt heb.

Heb je zelf een kleine blog en ken je Java? Dan heb je veel minder nodig dan jcast.dev: Markdown, een paar Qute-templates en wat Java voor de dingen die je anders in je templates zou proppen. Begin met schrappen. Dan pas verhuizen.
