package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.view.dialogs.NewEvidenceDialog;
import poiApp.view.views.SelectFileView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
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
        try {
            if (!PoiMiscMethods.createNewEvidence(name.strip())) {
                dialog.showError("Názov sa používa!");
                return;
            }
        } catch (IllegalStateException isex) {
            dialog.showError("Nebolo možné vytvoriť evidenciu!");
            return;
        }

        dialog.close();
        this.navigator.onNewEvidenceChosen(name);
    }

    public JPanel getView() {
        return this.view.getView();
    }
}
