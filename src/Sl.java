import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.Gson;


public class Sl {

    public static void main(String[] args) throws Exception {

        // Scanner tar emot det användaren skriver, så att man kan välja vilken data man vill ha.
        try (Scanner scanner = new Scanner(System.in)) {

            // skapar klienten som sköter kommunikationen över nätverket
            HttpClient client = HttpClient.newHttpClient();

            // SL:s API för stationer.
            String sitesUrl = "https://transport.integration.sl.se/v1/sites";
            HttpRequest sitesRequest = HttpRequest.newBuilder()
                    .uri(URI.create(sitesUrl))
                    .build();
            HttpResponse<String> sitesResponse =
                    client.send(sitesRequest, HttpResponse.BodyHandlers.ofString());


            Gson gson = new Gson();

            Site[] sites = gson.fromJson(sitesResponse.body(), Site[].class);

            // Upprepar programmet
            while (true) {

                System.out.print("Skriv hållplatsens namn (tom rad avslutar): ");
                String name = scanner.nextLine();


                if (name.isBlank()) {
                    System.out.println("Du angav ingen hållplats, hej då!");
                    return;
                }

                // Samlar alla hållplatser som matchar sökningen
                List<Site> matches = new ArrayList<>();


                for (Site s : sites) {
                    if (s.name().toLowerCase().contains(name.toLowerCase())) {
                        matches.add(s);      // lägg hållplatsen i listan
                    }
                }
                if (matches.isEmpty()) {
                    System.out.println("Hållplatsen hittades inte");
                    continue;
                }
                System.out.println("Hållplatser: ");
                for (int i = 0; i < matches.size(); i++) {
                    System.out.println((i + 1) + ". " + matches.get(i).name());
                }

                int choice;

                // loop som får dig att stanna i välj nummer tills du valt ett riktigt nummer.
                while (true) {
                    // Listan räknar från 0, men användaren ser nummer från 1
                    System.out.print("Välj nummer: ");
                    try {
                        choice = Integer.parseInt(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Du måste ange en siffra");
                        continue;
                    }
                    if (choice < 1 || choice > matches.size()) {
                        System.out.println("Det numret finns inte");
                        continue;
                    }
                    break;
                }

                int siteId = matches.get(choice - 1).id();

                // SL:s API för avgångar. siteId kommer från hållplatsen som hittades ovanför.
                String url = "https://transport.integration.sl.se/v1/sites/" + siteId + "/departures";

                // Startar en "byggare" där vi bestämmer vad som skickas
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .build();

                // client.send(...) - tar din request och skickar ut den på nätverket samt pausar programmet tills servern har svarat
                // HttpResponse.BodyHandlers.ofString() - Talar om för Java hur svaret ska hanteras
                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());


                // Raden omvandlar JSON-texten från servern till ett vanligt Javaobjekt med hjälp av Gson
                DeparturesResponse data =
                        gson.fromJson(response.body(), DeparturesResponse.class);

                if (data.departures() == null) {
                    System.out.println("Kunde inte hämta avgångar, försök igen");
                    continue;
                }

                // Koden loopar igenom alla avgångar och skriver ut dem i ett läsbart format i konsolen. (bus 401 Älta 9 min)
                for (Departure d : data.departures()) {

                    System.out.printf("%-6s %-5s %-25s %s%n",
                            d.line().transport_mode(), d.line().designation(), d.destination(), d.display());
                }
            }
        }
    }
}

// Beskriver hur datan från SL ser ut, så att Gson kan fylla i den
record Departure(String destination, String expected, Line line, String display) {

}

record Line(String designation, String transport_mode) {

}

record DeparturesResponse(List<Departure> departures) {

}

record Site(String name, int id) {

}


