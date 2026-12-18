import javax.swing.SwingUtilities;
import persistence.FileManager;
import service.CinemaSystem;
import ui.CinemaGUI;

public class Main {

    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        CinemaSystem cinemaSystem = fileManager.loadData();
        SwingUtilities.invokeLater(() -> new CinemaGUI(cinemaSystem).setVisible(true));
    }
}