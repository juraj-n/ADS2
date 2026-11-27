package poiApp.view.dialogs;

import poiApp.model.PoiDto;

import javax.swing.*;
import java.awt.*;

public class CreateOrEditPoiDialog extends FormDialog {
    private final JTextField nameField = new JTextField(20);
    private final JTextField descField = new JTextField(50);
    private final JTextField latField = new JTextField(10);
    private final JTextField lonField = new JTextField(10);

    public CreateOrEditPoiDialog(JFrame frame, String title, PoiDto dto) {
        super(frame, title);

        if (dto != null) {
            /*
            this.nameField.setText(dto.getName());
            this.descField.setText(dto.getDescription());
            this.addressField.setText(dto.getAddress());
            this.latField.setText(String.valueOf(dto.getLatitude()));
            this.lonField.setText(String.valueOf(dto.getLongitude()));
            */
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Názov: "));
        form.add(this.nameField);
        form.add(new JLabel("Popis: "));
        form.add(this.descField);
        form.add(new JLabel("Geo. Šírka: "));
        form.add(this.latField);
        form.add(new JLabel("Geo. Dĺžka: "));
        form.add(this.lonField);
        form.add(this.getCancelBtn());
        form.add(this.getSubmitBtn());

        this.addForm(form);
    }

    public String getName() {
        return this.nameField.getText();
    }
    public String getDescription() {
        return this.descField.getText();
    }
    public String getLatitude() {
        return this.latField.getText();
    }
    public String getLongitude() {
        return this.lonField.getText();
    }
}
