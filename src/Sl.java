import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.Gson;


public class Sl {

    public static void main(String[] args) throws Exception {
        System.out.print("Skriv hållplatsens namn: ");

        // Scanner tar emot det användaren skriver, så att man kan välja vilken data man vill ha.
        try (Scanner scanner = new Scanner(System.in)) {
            String name = scanner.nextLine();

            if (name.isBlank()) {
                System.out.println("Du angav ingen hållplats");
                return;
            }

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

            // Samlar alla hållplatser som matchar sökningen
            List<Site> matches = new ArrayList<>();


            for (Site s : sites) {
                if (s.name().toLowerCase().contains(name.toLowerCase())) {
                    matches.add(s);      // lägg hållplatsen i listan
                }
            }
            for (int i = 0; i < matches.size(); i++) {

                System.out.println((i + 1) + ". " + matches.get(i).name());
            }
            if (matches.isEmpty()) {
                System.out.println("Hållplatsen hittades inte");
                return;
            }

            // Listan räknar från 0, men användaren ser nummer från 1
            System.out.print("Välj nummer: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Du måste ange en siffra");
                return;
            }

            if (choice < 1 || choice > matches.size()) {
                System.out.println("Det numret finns inte");
                return;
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

            // Sätter standard för hur tiden ska visas
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

            // Koden loopar igenom alla avgångar och skriver ut dem i ett läsbart format i konsolen. (bus 401 Älta 13:56)
            for (Departure d : data.departures()) {
                LocalDateTime time = LocalDateTime.parse(d.expected());
                String clock = time.format(formatter);

                System.out.println(d.line().transport_mode() + " " + d.line().designation() + " " + d.destination() + " " + clock);
            }
        }
    }
}

// Beskriver hur datan från SL ser ut, så att Gson kan fylla i den
record Departure(String destination, String expected, Line line) {

}

record Line(String designation, String transport_mode) {

}

record DeparturesResponse(List<Departure> departures) {

}

record Site(String name, int id) {

}


