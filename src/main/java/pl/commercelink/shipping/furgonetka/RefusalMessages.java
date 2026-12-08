package pl.commercelink.shipping.furgonetka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What Furgonetka said in a refusal ({@code errors[]: path, message}), with the place each message is about. The
 * message alone does not say it: the same "Imię i nazwisko może składać się tylko z liter" comes for the receiver,
 * the sender and the pickup address. In Polish, like Furgonetka's own messages.
 */
final class RefusalMessages {

    private static final ObjectMapper JSON = new ObjectMapper();

    private static final Map<String, String> PLACES = Map.of(
            "receiver", "Odbiorca",
            "sender", "Nadawca",
            "pickup", "Adres odbioru");

    private static final Map<String, String> FIELDS = Map.ofEntries(
            Map.entry("name", "imię i nazwisko"),
            Map.entry("company", "firma"),
            Map.entry("street", "ulica"),
            Map.entry("postcode", "kod pocztowy"),
            Map.entry("city", "miasto"),
            Map.entry("country_code", "kraj"),
            Map.entry("email", "e-mail"),
            Map.entry("phone", "telefon"),
            Map.entry("point", "punkt odbioru"),
            Map.entry("width", "szerokość"),
            Map.entry("height", "wysokość"),
            Map.entry("depth", "głębokość"),
            Map.entry("weight", "waga"),
            Map.entry("value", "wartość"),
            Map.entry("description", "opis"));

    private RefusalMessages() {
    }

    /** One entry per distinct message, in Furgonetka's order; empty when the body is not its list of errors. */
    static List<String> of(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return List.of();
        }
        JsonNode errors;
        try {
            errors = JSON.readTree(responseBody).path("errors");
        } catch (Exception e) {
            return List.of();
        }
        Map<String, Set<String>> placesByMessage = new LinkedHashMap<>();
        for (JsonNode error : errors) {
            String message = error.path("message").asText("").trim();
            if (message.isEmpty()) {
                continue;
            }
            Set<String> places = placesByMessage.computeIfAbsent(message, m -> new LinkedHashSet<>());
            String place = place(error.path("path").asText(""));
            if (place != null) {
                places.add(place);
            }
        }
        List<String> messages = new ArrayList<>();
        placesByMessage.forEach((message, places) ->
                messages.add(places.isEmpty() ? message : String.join(", ", places) + ": " + message));
        return messages;
    }

    /** "/receiver/name" → "Odbiorca – imię i nazwisko", "/parcels/0/width" → "Paczka 1 – szerokość"; null if unknown. */
    private static String place(String path) {
        String[] parts = path.replaceFirst("^/", "").split("/");
        String where;
        int next = 1;
        if (PLACES.containsKey(parts[0])) {
            where = PLACES.get(parts[0]);
        } else if (parts[0].equals("parcels") && parts.length > 1 && parts[1].matches("\\d{1,3}")) {
            where = "Paczka " + (Integer.parseInt(parts[1]) + 1);
            next = 2;
        } else {
            return null;
        }
        String field = parts.length > next ? FIELDS.get(parts[next]) : null;
        return field == null ? where : where + " – " + field;
    }
}
