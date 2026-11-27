package poiApp.presenter;

import poiApp.view.dialogs.NewEvidenceDialog;
import poiApp.view.views.SelectFileView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class SelectFilePresenter {
    private final PoiAppNavigator navigator;
    private final SelectFileView view = new SelectFileView();

    public SelectFilePresenter(List<String> files, PoiAppNavigator navigator) {
        this.navigator = navigator;

        this.view.setFiles(files, this.navigator::onFileChosen);
        //view.getNewBtn().addActionListener(e -> navigator.onNewEvidenceChosen());
        this.view.getNewBtn().addActionListener(e -> this.onNewEvidenceBtn());
    }

    private void onNewEvidenceBtn() {
        NewEvidenceDialog dialog = new NewEvidenceDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onNewEvidenceForm(
                dialog,
                dialog.getName()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onNewEvidenceForm(NewEvidenceDialog dialog, String name) {
        if (name == null || name.isBlank()) {
            dialog.showError("Názov súboru nesmie byť prázdny!");
            return;
        }
        if (name.length() > 10) {
            dialog.showError("Dlhý názov súboru!");
            return;
        }

        dialog.close();
        this.navigator.onNewEvidenceChosen(name);
    }

    public JPanel getView() {
        return this.view.getView();
    }
}
