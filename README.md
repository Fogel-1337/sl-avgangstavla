# SL-avgångstavla

## Vad gör programmet?
Du söker på en del av en hållplats namn, väljer i en lista och ser avgångarna
med transportmedel, linje, destination och tid. Datan kommer från SL:s API.

## Vad behövs för att köra det?
- Java 16 eller nyare (jag använde Java 27)
- Biblioteket Gson 2.13.2
- Internet

## Hur fungerar det?
1. `Scanner` läser in det du skriver.
2. `HttpClient` hämtar SL:s lista med alla hållplatser.
3. Gson gör om JSON-texten till Java-objekt.
4. En loop samlar alla hållplatser vars namn innehåller din sökning.
5. Du väljer ett nummer, och programmet hämtar avgångarna för den hållplatsen.
6. Programmet visar SL:s egen display-text för när avgången går.

## Vad har jag lärt mig?
- Ett API är som en brygga som gör att program kan prata med varandra.
- JSON är ett format för data som både program och människor kan läsa.
- Det svåraste var records. Nu vet jag att en record kan innehålla en annan,
  till exempel `Departure` som har en `Line`.
- Jag kan ändra hur tiden visas med en mall.
- Jag kan samla sökträffar i en lista och låta användaren välja.