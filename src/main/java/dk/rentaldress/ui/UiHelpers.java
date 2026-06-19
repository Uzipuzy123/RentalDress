package dk.rentaldress.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Small helper methods shared by the UI views: formatting money and showing
 * pop-up dialogs. Keeping them in one place avoids repeating the same code in
 * every view.
 */
final class UiHelpers {

    // Format like "2,500 kr" with a thousands separator and no decimals when whole.
    private static final DecimalFormat MONEY_FORMAT =
            new DecimalFormat("#,##0.##", new DecimalFormatSymbols(Locale.UK));

    private UiHelpers() {
        // utility class - no instances
    }

    /** Formats an amount of money for display, e.g. {@code 800 kr}. */
    static String money(BigDecimal amount) {
        if (amount == null) {
            return "-";
        }
        return MONEY_FORMAT.format(amount) + " kr";
    }

    /** Shows a simple information dialog. */
    static void showInfo(String header, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("RentalDress");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /** Shows a warning dialog (used for invalid input / broken business rules). */
    static void showWarning(String header, String content) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("RentalDress");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Shows an error dialog for an exception. Used when something unexpected
     * happens, most often a database problem - the message then includes a hint
     * to check {@code db.properties}.
     */
    static void showError(String header, Throwable error) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("RentalDress");
        alert.setHeaderText(header);
        String message = error.getMessage();
        alert.setContentText(message == null ? error.toString() : message);
        alert.showAndWait();
    }
}
