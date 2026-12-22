import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import com.google.gson.Gson;

public class Sl {

    public static void main(String[] args) throws Exception {
        System.out.print("Skriv hållplatsens id: ");

        // SL:s API för avgångar. siteId är den del du väljer och kan vara vilken hållplats som helst.
        Scanner scanner = new Scanner(System.in);
        String siteId = scanner.nextLine();

        // SL:s API för avgångar. "siteId" är den delen du väljer och kan var vilke station som helst.
        String url = "https://transport.integration.sl.se/v1/sites/" + siteId + "/departures";

        // skapar klienten som sköter kommunikationen över nätverket
        HttpClient client = HttpClient.newHttpClient();

        // Startar en "byggare" där vi bestämmer vad som skickas
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        // client.send(...) - tar din request och skickar ut den på nätverket samt pausar programmet tills servern har svarat
        // HttpResponse.BodyHandlers.ofString() - Talar om för Java hur svaret ska hanteras
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println(response.statusCode());               // statuskoden


        // Raden omvandlar JSON-texten från servern till ett vanligt Javaobjekt med hjälp av Gson
        Gson gson = new Gson();
        DeparturesResponse data =
                gson.fromJson(response.body(), DeparturesResponse.class);

        // Sätter standard för hur tiden ska visas
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        // Koden loopar igenom alla avgångar och skriver ut dem i ett läsbart format i konsolen. (bus 401 Älta 13:56)
        for (Departure d : data.departures()) {
            LocalDateTime time = LocalDateTime.parse(d.expected());
            String clock = time.format(formatter);

            System.out.println( d.line().transport_mode() + " " + d.line().designation() + " " + d.destination() + " " + clock);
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


