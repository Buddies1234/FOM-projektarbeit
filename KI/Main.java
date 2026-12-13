import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/*
 * Startpunkt der Anwendung: lädt Kategorien und Spiele und öffnet das Hauptfenster.
 */
public class Main {
    // Liest die Dateien ein und startet die Oberfläche im Event Dispatch Thread.
    // Das Lesen passiert außerhalb des EDT, damit das Fenster nicht hängt;
    // das Aufbauen der Oberfläche muss dagegen im EDT laufen (Swing-Regel).
    // Gefangen wird nur IOException: Ein Programmierfehler soll sichtbar bleiben
    // und nicht als 'Datei kaputt' getarnt werden.
    public static void main(String[] args) {
        String filePath = "spielebibliothek.json";
        GameJsonStorage storage = new GameJsonStorage(filePath);
        GameCategoryStorage categoryStorage =
                new GameCategoryStorage("spielekategorien.properties");

        try {
            List<Game> games = storage.load();
            GameCategories categories = categoryStorage.load();
            SwingUtilities.invokeLater(() -> new GameLibraryFrame(
                    games, storage, categories, categoryStorage).setVisible(true));
        } catch (IOException e) {
            System.err.println("Fehler beim Lesen der Bibliothek oder Kategorien: " + e.getMessage());
            e.printStackTrace();
            showMessage("Fehler beim Lesen der Bibliothek oder Kategorien:\n" + e.getMessage(),
                    "Lesefehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Zeigt eine Meldung an; dient auch der Fehlermeldung beim Start.
    private static void showMessage(String message, String title, int messageType) {
        SwingUtilities.invokeLater(
                () -> JOptionPane.showMessageDialog(null, message, title, messageType));
    }
}
