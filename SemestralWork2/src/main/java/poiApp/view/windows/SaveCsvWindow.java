package poiApp.view.windows;

import javax.swing.*;

/**
 * Class represents the window with an information whether the CSV file was saved or not.
 *
 * @author Juraj Nižnanský
 * */
public class SaveCsvWindow {
    public SaveCsvWindow(JFrame frame, boolean saved) {
        if (saved) {
            JOptionPane.showMessageDialog(
                    frame,
                    "CSV súbor bol uložený.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    frame,
                    "CSV súbor sa nepodarilo uložiť.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
