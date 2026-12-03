package poiApp.view.dialogs;

import javax.swing.*;
import java.awt.*;

/**
 * Modal dialog form for creating new evidence with new name.
 *
 * @author Juraj Nižnanský
 * */
public class NewEvidenceDialog extends FormDialog {
    private final JTextField nameField = new JTextField(10);

    public NewEvidenceDialog(JFrame frame) {
        super(frame, "Vytvoriť novú evidenciu");

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 10));
        form.add(new JLabel("Názov: "));
        form.add(this.nameField);
        form.add(this.getCancelBtn());
        form.add(this.getSubmitBtn());

        this.addForm(form);
    }

    public String getName() { return this.nameField.getText(); }
}
