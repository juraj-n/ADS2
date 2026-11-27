package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.PoiModel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PoiMiscMethods {
    public static List<String> listEvidenceFiles() {
        File savedFiles = new File(AppConstants.SAVED_EVIDENCES_FILE);

        try (BufferedReader br = new BufferedReader(new FileReader(savedFiles))) {
            List<String> evidencesInfo = new ArrayList<>();

            String line;
            while((line = br.readLine()) != null) {
                evidencesInfo.add(line);
            }

            return evidencesInfo;
        } catch (IOException ioex) {
            return List.of();
        }
    }
}
