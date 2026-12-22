---
title: "Het is echt zo makkelijk: AI-chatbots bouwen met Java"
date: 2026-02-25 14:00:00 +0100
link: /nl/2026/02/25/its-really-that-easy/
topics: [Java]
image_path: "/assets/img/its-really-that-easy.png"
aliases:
  - /2026/02/25/its-really-that-easy/
---

Een paar weken geleden gaven Gabriel en ik een talk met een duidelijke stelling: als Java-developer moet je geen Python leren om serieuze AI-toepassingen te bouwen.

De titel was *It's Really That Easy: Building AI Chatbots with Java*. In deze post vertel ik wat we gebouwd hebben en hoe.

## Waarom Java?

Zoek vijf minuten op "build a chatbot" en je krijgt Python, FastAPI, LangChain en nog meer Python. Dat is ook verdiend, Python is daar goed in.

Maar er zijn heel veel developers die elke dag met Spring Boot werken. Die hebben hun services, hun architectuur en hun pipelines al. Waarom zouden zij een compleet nieuwe stack moeten leren om eens iets met een LLM te doen?

Daar wilden we een antwoord op, en liefst niet met slides vol theorie. We wilden draaiende code tonen.

## Wat we gebruikten

* **Backend:** Spring Boot 3.5 en Java 21
* **Frontend:** React 19, TypeScript en Tailwind CSS
* **AI:** Spring AI
* **Vector database:** Qdrant
* **Lokale modellen:** Ollama

Zelfs onze slides waren geen PowerPoint. Elke slide was een React-component, dus we konden zonder te wisselen van een slide naar een live demo gaan.

De talk zelf bestond uit drie stappen: laat het praten, laat het slim worden, laat het iets doen.

## Stap 1: laat het praten

We begonnen simpel. Een system prompt, een geheugen voor het gesprek en een call naar het model. Daarmee bouwden we twee dingen.

De **Duck Debugger** is een sarcastische rubber duck. Hij onthoudt dertig berichten en stelt vragen terug in plaats van het antwoord te geven, met net genoeg attitude om je aan jezelf te laten twijfelen. Heel zijn persoonlijkheid zit in de system prompt.

**Test Genie** krijgt een Java-methode en schrijft er JUnit 5-tests voor, met AssertJ en Given-When-Then-namen. Geef je hem Python of JavaScript, dan weigert hij. Hij schrijft de boilerplate, jij denkt na over de edge cases.

In Spring AI is dit alles wat je nodig hebt:

```java
ChatClient.create(chatModel)
    .prompt()
    .advisors(new MessageChatMemoryAdvisor(chatMemory))
    .system(DUCK_SYSTEM_PROMPT)
    .user(request.requestMessage())
    .call()
    .content();
```

Het geheugen is een advisor, de persoonlijkheid is een system prompt. Dat is het.

## Stap 2: laat het slim worden

Een model kent jouw documenten niet. Daarvoor gebruik je **Retrieval-Augmented Generation (RAG)**, en dat toonden we met de **Bot Factory**. Je kiest een persoonlijkheid, een doel en wat de bot niet mag, en je uploadt documenten (PDF, TXT of DOCX).

Achter de schermen gebeurt dit:

1. Spring AI knipt je documenten in stukken met de `TokenTextSplitter`.
2. Ollama maakt van elk stuk een embedding.
3. Die embeddings gaan in een aparte Qdrant-collectie per bot.
4. Je vraag wordt ook een embedding.
5. De stukken die er het best bij passen, gaan mee in de prompt.

Omdat elke bot zijn eigen collectie heeft, weet de HR-bot niks van je technische documentatie.

Wat veel mensen verkeerd begrijpen: je traint het model dus niet opnieuw. Je geeft het gewoon de juiste info mee.

## Stap 3: laat het iets doen

Praten is leuk, maar we wilden ook dat de bot iets kon doen. Met Spring AI zet je een annotatie op een gewone service-methode, en dan kan het model die aanroepen als tool. Met het **Model Context Protocol (MCP)** kun je zulke tools ook delen.

Onze demo was een afspraakplanner voor een fictieve garage. De bot haalt de nummerplaat en de datum uit je bericht, roept de methode aan en slaat de afspraak op.

## Je architectuur blijft dezelfde

We gebruikten gewoon Clean Architecture: domain, usecase en adapter, met dependencies die alleen naar binnen wijzen. De LLM zit aan de rand, net zoals een database. Je domein weet niet eens dat er AI in het spel is.

## En dan laat je het spreken

Als afsluiter gaven we de Duck Debugger een stem. Je neemt je vraag op in de browser, die wordt omgezet naar tekst, het model antwoordt en je hoort het antwoord terug.

Je bug hardop uitleggen en dan een sarcastische reactie krijgen van een eend is chaotisch, maar je leert er wel van.

## Wat is er dan wel moeilijk?

Het model aanroepen is het probleem niet, dat regelt Spring AI. Moeilijker is een goede persoonlijkheid schrijven, je documenten slim opknippen en zorgen dat de bot niks verzint. Maar dat is in Python net zo moeilijk.

Dus als je nog aan de zijlijn staat omdat AI "een Python-ding" is: probeer het gewoon eens in Java.

Het is echt zo makkelijk.
