---
title: "Exceptions zijn een noodrem, geen stuur"
date: 2025-08-05 08:00:00 +0100
link: /nl/2025/08/05/exceptions-should-be-exceptional/
topics: [Java]
image_path: "/assets/img/exceptions.png"
aliases:
  - /2025/08/05/exceptions-should-be-exceptional/
---

Een exception gooien is makkelijk. Je zit vast in je logica, je gooit iets en je bent ervan af. Ik heb het ook gedaan.

Maar als je exceptions gebruikt voor dingen die je gewoon kon verwachten, is dat alsof je bij elk rood licht aan de noodrem trekt. Je staat stil, dat wel. Alleen wil niemand nog met je meerijden.

Martin Fowler zegt het in [zijn artikel over validatie](https://martinfowler.com/articles/replaceThrowWithNotification.html) zo: als je verwacht dat iets kan mislukken, gebruik er dan geen exception voor.

## Wat is wel een exception?

Denk aan een brandalarm. Dat mag alleen afgaan als er echt iets mis is. Ik stel mezelf twee vragen:

- Hoort dit bij de normale businesslogica? Dan gooi ik niks.
- Kan de methode door deze fout onmogelijk haar werk doen? Dan is het een exception.

Dit is **wel** uitzonderlijk:

- De database ligt eruit.
- Het configuratiebestand ontbreekt of is niet leesbaar.
- Een API geeft ineens een 500 terug.

Dit is **niet** uitzonderlijk:

- Er is geen gebruiker gevonden bij een zoekopdracht.
- Iemand vult een ongeldig e-mailadres in.
- De lijst is leeg.

Een voorbeeld waar een exception klopt:

```java
public static double wortel(double getal) {
    if (getal < 0) {
        throw new IllegalArgumentException("Kan de wortel van een negatief getal niet berekenen.");
    }
    return Math.sqrt(getal);
}
```

Deze methode moet een wortel berekenen, en met een negatief getal kan ze dat niet. Ze kan ook niks zinnigs teruggeven. Dan gooi je dus.

## Validatie is geen noodgeval

Stel, iemand registreert zich met een fout e-mailadres én een te kort wachtwoord. Vaak zie je dan dit:

```java
if (!email.contains("@")) {
    throw new InvalidUserException("E-mail is ongeldig.");
}
if (password.length() < 8) {
    throw new InvalidUserException("Wachtwoord te kort.");
}
```

Dit stopt bij de eerste fout. De gebruiker past zijn e-mailadres aan, klikt opnieuw, en krijgt dan pas te horen dat zijn wachtwoord te kort is. Super irritant.

Beter is het Notification Pattern, dat ook in het artikel van Fowler staat. Je verzamelt eerst alle fouten en geeft ze dan samen terug:

```java
public class Notificatie {
    private final List<String> fouten = new ArrayList<>();

    public void voegFoutToe(String bericht) { fouten.add(bericht); }
    public boolean heeftFouten() { return !fouten.isEmpty(); }
    public List<String> getFouten() { return fouten; }
}

public Notificatie valideer(Gebruiker gebruiker) {
    Notificatie notificatie = new Notificatie();

    if (!gebruiker.getEmail().contains("@")) {
        notificatie.voegFoutToe("E-mail is ongeldig.");
    }
    if (gebruiker.getPassword().length() < 8) {
        notificatie.voegFoutToe("Wachtwoord moet minstens 8 tekens bevatten.");
    }

    return notificatie;
}
```

De gebruiker ziet alles in één keer, en er is geen enkele exception gegooid.

## Eigen exceptions

Een eigen exception is handig als ze iets specifieks betekent in je domein. Bij een bank bijvoorbeeld:

```java
public class OnvoldoendeSaldoException extends RuntimeException {
    public OnvoldoendeSaldoException(String message) {
        super(message);
    }
}
```

De naam zegt meteen wat er misging. En je kunt ze anders afhandelen dan een netwerkfout:

```java
try {
    rekeningService.opnemen(100);
} catch (OnvoldoendeSaldoException e) {
    toonFout("Je hebt niet genoeg saldo.");
} catch (NetworkException e) {
    toonFout("Verbindingsfout. Probeer opnieuw.");
}
```

## Wat het je kost

**Performance.** Bij elke exception legt de JVM standaard de volledige stacktrace vast. Eén keer merk je dat niet, in een drukke loop wel.

**Leesbaarheid.** Als je `try-catch` gebruikt voor dingen die geen fout zijn, moet je collega bij elk blok nadenken: is dit nu echt een probleem of niet?

**Je API.** Gooi je een exception voor foute input en vang je ze nergens op, dan krijgt de gebruiker een `500`. Maar je server heeft niks verkeerd gedaan. Stuur een `400 Bad Request` met een duidelijke uitleg over wat er mis is.

## Dus

Verwacht je het? Dan is het een `if`. Verwacht je het niet en kun je niet verder? Dan is het een exception.

Hou die noodrem voor als je hem echt nodig hebt.
