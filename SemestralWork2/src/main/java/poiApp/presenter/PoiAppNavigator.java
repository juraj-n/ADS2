package poiApp.presenter;

import poiApp.model.Poi;
import poiApp.model.PoiModel;
import poiApp.view.PoiAppWindow;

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
        this.miscMethods.loadFileToModel(fileName, this.model);
        this.showMainView();
    }
    public void onNewEvidenceChosen() {
        this.showMainView();
    }
    private void showMainView() {
        this.window.setContent(new MainPresenter(this.model, this).getView());
    }

    public JFrame getFrame() {
        return this.window.getFrame();
    }
}
