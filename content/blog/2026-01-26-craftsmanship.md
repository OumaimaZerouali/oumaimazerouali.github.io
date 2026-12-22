---
title: "De training die ik niet begreep (tot ik het wel deed)"
date: 2026-01-26 14:00:00 +0100
link: /nl/2026/01/26/craftsmanship/
topics: [Werk, Groei]
image_path: "/assets/img/software_craftsmanship.jpg"
aliases:
  - /2026/01/26/craftsmanship/
---

Drie jaar geleden, in mijn allereerste weken als developer, zat ik in een lokaal te luisteren naar Maarten en Bjorn. Ze spraken over software craftsmanship. Clean Code, SOLID, TDD, katas, ethiek.

Het klonk indrukwekkend, maar ik begreep er bijna niks van.

Ik kwam net van school. Ik had amper tests geschreven en was al trots als mijn code compileerde. En daar stond iemand uit te leggen dat softwareontwikkeling een ethisch beroep is en dat naming één van de moeilijkste problemen is. Ik ging naar buiten en dacht: interessant, maar ik heb geen idee wat hier net gebeurd is.

## Ik was vooral bezig met niet panikeren

We deden die dag ook strikte mob programming. Voor het eerst in mijn leven moest ik programmeren voor een groep ervaren developers, met alle aandacht op mij. Mijn handen trilden en mijn hoofd blokkeerde.

*Wat als ze zien dat ik niet goed genoeg ben? Wat als ze me ontslaan?*

Ik was zo hard bezig met mezelf niet belachelijk te maken dat er van de les zelf niks meer binnenkwam. Ik denk dat veel juniors dat herkennen.

## Drie jaar later

Vorige week volgde ik bijna dezelfde training opnieuw. Dezelfde trainer, dezelfde thema's, soms zelfs dezelfde slides.

Alleen zat ik nu de hele tijd te denken: ah, dus dát bedoelden ze toen.

De training was nauwelijks veranderd. Ik wel. Mob programming schrikt me niet meer af. Ik zeg wat ik denk, ook als het fout kan zijn. Ik stelde vragen en ging in discussie. Drie jaar geleden had ik dat nooit gedurfd.

## Wat ik er deze keer uithaalde

**Eerst het probleem snappen.** We deden de Bowling Kata, en ik zat vast op een spare. Ik wist gewoon niet wat dat was. Dus zocht ik de regels op en probeerde ik een online bowlingsimulator, en pas daarna ging het vooruit. Op het werk doen we dat vaak omgekeerd: er komt een ticket binnen, we lezen het snel en we beginnen te typen.

**Test de randen.** Het happy path testen is niet genoeg. Wat gebeurt er bij nul, bij het maximum, bij input die je niet verwacht?

**SOLID voelen in plaats van kennen.** Ik wist waar de S voor staat. Maar je begrijpt het pas echt als je een klasse moet testen die vijf dingen tegelijk doet.

**Pull requests tegenover de Boy Scout Rule.** Dit vond ik de leukste discussie. Maarten zegt dat een PR één ding moet doen. De Boy Scout Rule zegt dat je code properder achterlaat dan je ze vond. Wat doe je dan als je tijdens een feature iets lelijks tegenkomt? In dezelfde PR of apart? Er is geen perfect antwoord, maar het is wel goed om er met je team over te praten.

## Waarom het de eerste keer niet werkte

Als je net begint, heb je nog niks om die ideeën aan vast te hangen. Iemand zegt "test gedrag, niet implementatie", en jij knikt en schrijft het op. Maar je bent het probleem erachter zelf nog nooit tegengekomen.

Je bent bezig met je ticket, met de build die groen moet blijven en met bewijzen dat je iets kunt. Dat is ook normaal.

Ondertussen ben ik dit allemaal wel eens tegengekomen:

* Tests waarin zoveel gemockt was dat ze slaagden terwijl de feature kapot was.
* Code waar niemand aan durfde te komen, want de developer was weg en er waren geen tests of documentatie.
* Klassen met vijf verantwoordelijkheden.
* Methodes met namen als `processData()` en `handleStuff()`.
* Snelle fixes die "tijdelijk" waren en jaren later nog in productie stonden.

Als Maarten nu over feedback loops of Single Responsibility begint, dan denk ik meteen aan een project waar het misging. Dat maakt het verschil.

## Dezelfde les, op het juiste moment

Toch was die eerste keer niet voor niks. Er is iets blijven hangen, ook al wist ik dat toen niet. Ik kijk anders naar code, ik zie tests niet meer als een last, en ik besef dat iemand anders later verder moet met wat ik vandaag schrijf.

Dit was nog maar deel 1. Deel 2 komt eraan, en ik kijk ernaar uit.

Dankjewel, Maarten, voor de training en om me aan te moedigen ze opnieuw te volgen. Je had gelijk: timing is alles.
