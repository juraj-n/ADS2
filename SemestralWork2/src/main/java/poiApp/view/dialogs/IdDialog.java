package poiApp.view.dialogs;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog that asks user for the ID to be found.
 *
 * @author Juraj Nižnanský
 * */
public class IdDialog extends FormDialog {
    private final JTextField idField = new JTextField(20);

    public IdDialog(JFrame frame) {
        super(frame, "Vyhľadať POI podľa názvu");

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 10));
        form.add(new JLabel("ID: "));
        form.add(this.idField);
        form.add(this.getCancelBtn());
        form.add(this.getSubmitBtn());

        this.addForm(form);
    }

    public String getId() {
        return this.idField.getText();
    }
}
