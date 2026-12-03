package poiApp.view.dialogs;

import poiApp.model.PoiDto;

import javax.swing.*;
import java.awt.*;

/**
 * Modal dialog form for editing existring POI.
 *
 * @author Juraj Nižnanský
 * */
public class EditPoiDialog extends FormDialog {
    private final JTextField nameField = new JTextField(20);
    private final JTextField descField = new JTextField(50);

    public EditPoiDialog(JFrame frame, String title, PoiDto dto) {
        super(frame, title);

        this.nameField.setText(dto.getName());
        this.descField.setText(dto.getDescription());

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Názov: "));
        form.add(this.nameField);
        form.add(new JLabel("Popis: "));
        form.add(this.descField);
        form.add(this.getCancelBtn());
        form.add(this.getSubmitBtn());

        this.addForm(form);
    }

    public String getName() { return this.nameField.getText(); }
    public String getDescription() { return this.descField.getText(); }
}
