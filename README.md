# SL-avgångstavla

## Vad gör programmet?
Programmet hämtar avgångar från SL:s API för den hållplats du skriver namnet på, och visar transportmedel,
linje, destination och tid. Det är samma sorts information som på avgångsskyltarna.
## Vad behövs för att köra det?
- Java 16 eller nyare (jag använde Java 27)
- Biblioteket Gson 2.13.2
- Internet

## Hur fungerar det?
1. `Scanner` läser in namnet, och en loop letar upp hållplatsens siteId i SL:s lista.
2. `HttpClient` sköter kommunikationen mellan Java och SL.
3. `HttpRequest` är förfrågan, alltså vad vi vill hämta.
4. `client.send(...)` skickar förfrågan och väntar på svaret.
5. Gson gör om JSON-texten till Java-objekt, så att Java kan arbeta med datan.
6. `DateTimeFormatter` bestämmer att tiden visas som timmar och minuter.
7. En loop skriver ut varje avgång, till exempel `BUS 401 Älta 13:56`.
   `d` är den avgång som loopen är på just nu.

Längst ner finns records som beskriver hur datan ser ut.
Gson fyller bara i de fält som finns där, så onödig data inte följer med.

## Vad har jag lärt mig?
- Ett API är som en brygga som gör att program kan prata med varandra.
- JSON är ett format för data som både program och människor kan läsa.
- Det svåraste var records. Nu vet jag att en record kan innehålla en annan,
  till exempel `Departure` som har en `Line`.
- Jag kan ändra hur tiden visas med en mall.