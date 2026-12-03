package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.PoiModel;
import poiApp.view.windows.PoiAppWindow;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Class that represents the application startup, screen navigation logic inside the application.
 *
 * @author Juraj Nižnanský
 * */
public class PoiAppNavigator {
    private final PoiAppWindow window = new PoiAppWindow();
    private PoiModel model;

    /**
     * Ensures the data directory exists and displays the initial view.
     *
     * @throws IOException if an error occurs while creating the directory
     * */
    public void startApp() throws IOException {
        Files.createDirectories(Path.of(AppConstants.DATA_DIR));

        showSelectFileView(PoiMiscMethods.listEvidenceFiles());
    }
    private void showSelectFileView(List<String> fileNames) {
        this.window.setContent(new SelectFilePresenter(fileNames, this).getView());
    }
    /**
     * Handles the selection of an existing evidence or CSV file.
     *
     * @param fileName the name of the selected evidence or file
     * */
    public void onFileChosen(String fileName) {
        if (fileName.toLowerCase().endsWith(".csv")) {
            String evdName = fileName.substring(0, fileName.length() - 4);

            PoiMiscMethods.deleteOldEvd(evdName);
            this.setNameOfEvd(evdName);
            PoiMiscMethods.loadFromCsv(this.model);
        } else {
            this.setNameOfEvd(fileName);
        }

        this.showMainView();
    }
    /**
     * Handles the selection of creating new evidence.
     *
     * @param evidenceName the name of the new evidence
     * */
    public void onNewEvidenceChosen(String evidenceName) {
        this.setNameOfEvd(evidenceName);
        this.showMainView();
    }
    private void showMainView() {
        this.window.setContent(new MainPresenter(this.model, this).getView());
    }
    /**
     * Releases the current model and navigates back to the initial view.
     * */
    public void onSaveAndExit() {
        this.model = null;
        showSelectFileView(PoiMiscMethods.listEvidenceFiles());
    }


    public JFrame getFrame() {
        return this.window.getFrame();
    }
    private void setNameOfEvd(String fileName) {
        PoiMiscMethods.currentEvd = fileName;
        this.model = new PoiModel(fileName);
        this.window.setAppName(fileName);
    }
}
