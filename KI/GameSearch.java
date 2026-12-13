import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/*
 * Freitextsuche über mehrere Felder eines Spiels.
 *
 * Gesucht wird zusätzlich in den Anzeigetexten der Kategorien: Der Benutzer sieht
 * 'PlayStation 5' und nicht die gespeicherte ID 'PLAYSTATION_5'. Ohne diese Auflösung
 * würde eine Suche nach dem sichtbaren Text nichts finden.
 */
public final class GameSearch {
    private GameSearch() {
    }

    // Prüft, ob ein Spiel den Suchtext in einem der Felder enthält.
    public static boolean matches(Game game, String query, GameCategories categories) {
        if (query == null || query.isBlank()) {
            return true;
        }

        StringJoiner searchable = new StringJoiner(" ");
        searchable.add(safe(game.getTitle()));
        searchable.add(safe(game.getDeveloper()));
        searchable.add(safe(game.getSeries()));
        searchable.add(game.getGenres() == null ? "" : String.join(" ", game.getGenres()));
        searchable.add(categories.label(GameCategories.Category.PLATFORM, game.getPlatform()));
        searchable.add(categories.label(
                GameCategories.Category.DISTRIBUTION_TYPE, game.getDistributionType()));
        searchable.add(categories.label(GameCategories.Category.STOREFRONT, game.getStorefront()));
        searchable.add(categories.label(GameCategories.Category.CONDITION, game.getCondition()));
        searchable.add(categories.label(GameCategories.Category.PLAY_STATUS, game.getStatus()));
        searchable.add(safe(game.getNotes()));
        searchable.add(Integer.toString(game.getReleaseYear()));
        if (game.getRating() > 0) {
            searchable.add(Integer.toString(game.getRating()));
        }

        // Locale.ROOT verhindert, dass die Kleinschreibung vom Betriebssystem abhängt
        // (im Türkischen würde 'I' sonst zu 'ı' werden und Treffer fehlen).
        return searchable.toString().toLowerCase(Locale.ROOT)
                .contains(query.trim().toLowerCase(Locale.ROOT));
    }

    // Liefert alle Spiele, die zum Suchtext passen.
    public static List<Game> filter(List<Game> games, String query, GameCategories categories) {
        return games.stream()
                .filter(game -> matches(game, query, categories))
                .toList();
    }

    // Entfernt Leerzeichen und wandelt Text in Kleinschreibung.
    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
