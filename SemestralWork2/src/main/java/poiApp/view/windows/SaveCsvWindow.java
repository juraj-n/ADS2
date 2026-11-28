package poiApp.view.windows;

import poiApp.view.dialogs.FormDialog;

import javax.swing.*;
import java.awt.*;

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
