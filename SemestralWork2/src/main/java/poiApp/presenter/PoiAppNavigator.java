package poiApp.presenter;

import poiApp.model.PoiModel;
import poiApp.view.PoiAppWindow;
import poiApp.view.dialogs.NewEvidenceDialog;

import javax.swing.*;
import java.util.List;

public class PoiAppNavigator {
    private final PoiAppWindow window = new PoiAppWindow();
    private final PoiMiscMethods miscMethods = new PoiMiscMethods();
    private PoiModel model;

    public void startApp() {
        showSelectFileView(List.of()); // TODO: add file with saved files information
    }

    private void showSelectFileView(List<String> fileNames) {
        this.window.setContent(new SelectFilePresenter(fileNames, this).getView());
    }
    public void onFileChosen(String fileName) {
        this.setModel(fileName);
        this.showMainView();
    }
    public void onNewEvidenceChosen(String evidenceName) {
        this.setModel(evidenceName);
        this.showMainView();
    }
    private void showMainView() {
        this.window.setContent(new MainPresenter(this.model, this).getView());
    }

    public JFrame getFrame() {
        return this.window.getFrame();
    }
    private void setModel(String fileName) {
        this.model = new PoiModel(fileName);
    }
}
