package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.PoiModel;
import poiApp.view.PoiAppWindow;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PoiAppNavigator {
    private final PoiAppWindow window = new PoiAppWindow();
    private PoiModel model;
    private final PoiMiscMethods miscMethods = new PoiMiscMethods(); // TODO: remove when not needed

    public void startApp() throws IOException {
        Files.createDirectories(Path.of(AppConstants.DATA_DIR));

        showSelectFileView(PoiMiscMethods.listEvidenceFiles()); // TODO: add file with saved files information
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
