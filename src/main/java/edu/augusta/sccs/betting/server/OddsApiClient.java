package edu.augusta.sccs.betting.server;

import edu.augusta.sccs.betting.OddsUpdate;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Very simple client for The Odds API.
 * For now, it:
 *   - Calls the API (if ODDS_API_KEY is set)
 *   - Returns an OddsUpdate with reasonable static odds
 *     (you can enhance this later to parse real values from JSON).
 */
public class OddsApiClient {

    // Using NFL as our example sport
    private static final String BASE_URL =
            "https://api.the-odds-api.com/v4/sports/americanfootball_nfl/odds" +
                    "?regions=us&markets=h2h&oddsFormat=decimal";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    /**
     * Fetch odds for the given eventId.
     * For now we:
     *   - Hit the API (if key is present)
     *   - Ignore the JSON content
     *   - Return a static odds line, just to keep the project simple.
     *
     * Later you can parse the JSON and map a real game/event.
     */
    public OddsUpdate fetchOddsForEvent(String eventId) {
        String apiKey = System.getenv("ODDS_API_KEY");

        // If no key set, just return static odds immediately
        if (apiKey == null || apiKey.isBlank()) {
            return buildStaticOdds(eventId);
        }

        try {
            URI uri = URI.create(BASE_URL + "&apiKey=" + apiKey);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            String body = response.body();

            // You can log this for debugging / proof of external call:
            System.out.println("[OddsApiClient] HTTP " + status +
                    " from The Odds API, body length=" + body.length());

            // TODO: parse JSON and derive real odds.
            // For now, we just return static odds.
            return buildStaticOdds(eventId);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            // On error, still return some odds so the app keeps working.
            return buildStaticOdds(eventId);
        }
    }

    private OddsUpdate buildStaticOdds(String eventId) {
        long now = System.currentTimeMillis();

        return OddsUpdate.newBuilder()
                .setEventId(eventId)
                .setHomeOdds(1.9)
                .setAwayOdds(1.9)
                .setDrawOdds(3.2)
                .build();
    }
}
