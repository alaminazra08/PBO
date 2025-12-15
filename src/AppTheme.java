import java.awt.*;

public class AppTheme {

    // SIMPAN MODE (true = gelap, false = terang)
    private static boolean darkMode = true;

    // CEK MODE
    public static boolean isDarkMode() {
        return darkMode;
    }

    // SET MODE
    public static void setDarkMode(boolean dark) {
        darkMode = dark;
    }

    // WARNA LATAR
    public static Color bgMain() {
        return darkMode
                ? new Color(18, 20, 24)   // gelap
                : new Color(245, 247, 250); // terang
    }

    // WARNA TEKS
    public static Color textPrimary() {
        return darkMode
                ? new Color(230, 225, 200)
                : new Color(40, 40, 40);
    }
}
