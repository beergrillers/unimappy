package change.it.util;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Utility class for formatting tooltips for cities and points of interest.
 */
public class TooltipFormatter {
    /**
     * Functional interface for providing tooltips for a given location.
     */
    @FunctionalInterface
    public interface TooltipProvider {
        /**
         * Returns the tooltip text for the given location.
         *
         * @param loc the JsonNode representing the location
         * @return the tooltip text
         */
        String getTooltip(JsonNode loc);
    }

    /**
     * Builds the tooltip text for a city, including coordinates, connections, and
     * points of interest.
     *
     * @param node     the JsonNode representing the city/location
     * @param rootNode the root JsonNode containing map data
     * @return the formatted tooltip text
     */
    public static String buildTooltipText(JsonNode node, JsonNode rootNode) {
        StringBuilder sb = new StringBuilder();
        // Un POI ha un "type" come "Hotel", una location no.
        String nodeType = node.has("type") ? node.get("type").asText() : "Location";

        switch (nodeType) {
            case "Hotel":
                sb.append("Hotel: ").append(node.get("name").asText()).append("\n");
                sb.append("Descrizione: ").append(node.get("description").asText()).append("\n");
                if (node.has("prezzoMedio"))
                    sb.append("Prezzo medio: ").append(node.get("prezzoMedio").asDouble()).append(" €\n");
                if (node.has("numeroStelle"))
                    sb.append("Stelle: ").append("★".repeat(node.get("numeroStelle").asInt()));
                break;
            case "Restaurant":
                sb.append("Ristorante: ").append(node.get("name").asText()).append("\n");
                sb.append("Descrizione: ").append(node.get("description").asText()).append("\n");
                if (node.has("tipoCucina"))
                    sb.append("Tipo di cucina: ").append(node.get("tipoCucina").asText()).append("\n");
                if (node.has("orariApertura") && node.has("orariChiusura")) {
                    sb.append("Orari: ").append(node.get("orariApertura").asText()).append(" - ")
                            .append(node.get("orariChiusura").asText());
                }
                break;
            case "GasStation":
                sb.append("Stazione di servizio: ").append(node.get("name").asText()).append("\n");
                sb.append("Descrizione: ").append(node.get("description").asText()).append("\n");
                if (node.has("prezzoBenzina"))
                    sb.append("Prezzo Benzina: ").append(node.get("prezzoBenzina").asDouble()).append(" €/L\n");
                if (node.has("prezzoDiesel"))
                    sb.append("Prezzo Diesel: ").append(node.get("prezzoDiesel").asDouble()).append(" €/L");
                break;
            default: // Sarà una Location
                sb.append("Città: ").append(node.get("name").asText()).append("\n");
                JsonNode coords = node.get("coordinates");
                if (coords != null) {
                    sb.append("Latitudine: ").append(coords.get("latitude").asDouble()).append("\n");
                    sb.append("Longitudine: ").append(coords.get("longitude").asDouble()).append("\n");
                }
                // Mostra connessioni
                if (rootNode != null && rootNode.has("connections")) {
                    sb.append("\nConnessioni principali:\n");
                    for (JsonNode conn : rootNode.get("connections")) {
                        if (conn.get("start").asText().equals(node.get("name").asText())
                                || conn.get("end").asText().equals(node.get("name").asText())) {
                            sb.append("- ").append(conn.get("type").asText()).append(" ")
                                    .append(conn.get("name").asText())
                                    .append(" (da ").append(conn.get("start").asText()).append(" a ")
                                    .append(conn.get("end").asText()).append(", ")
                                    .append(conn.get("distance").asInt()).append(" km)")
                                    .append("\n");
                        }
                    }
                }
                // Mostra POI in modo sintetico
                if (rootNode != null && rootNode.has("pointsOfInterest")) {
                    sb.append("\nPunti di interesse:\n");
                    for (JsonNode poi : rootNode.get("pointsOfInterest")) {
                        if (poi.get("location").asText().equals(node.get("name").asText())) {
                            sb.append("- [").append(poi.get("type").asText()).append("] ")
                                    .append(poi.get("name").asText()).append("\n");
                        }
                    }
                }
                break;
        }

        return sb.toString();
    }
}
