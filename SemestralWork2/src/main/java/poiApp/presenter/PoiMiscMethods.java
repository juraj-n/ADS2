package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.PoiModel;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PoiMiscMethods {
    public static String currentEvd;
    public static boolean createNewEvidence(String evdName) {
        try {
            if (Files.exists(Path.of(AppConstants.SAVED_EVIDENCES_FILE))) {
                try (BufferedReader br = new BufferedReader(new FileReader(AppConstants.SAVED_EVIDENCES_FILE))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (line.split(";")[0].equals(evdName))
                            return false;
                    }
                }
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(AppConstants.SAVED_EVIDENCES_FILE, true))) {
                bw.write(evdName);
                bw.write(";");
                bw.write("0");
                bw.newLine();
            }

            return true;
        } catch (IOException ioex) {
            throw new IllegalStateException("Error creating new evidence. ", ioex);
        }
    }
    public static List<String> listEvidenceFiles() {
        File savedFiles = new File(AppConstants.SAVED_EVIDENCES_FILE);

        try (BufferedReader br = new BufferedReader(new FileReader(savedFiles))) {
            List<String> evidencesInfo = new ArrayList<>();

            String line;
            while((line = br.readLine()) != null) {
                String[] evdName = line.split(";");
                evidencesInfo.add(evdName[0]);
            }

            return evidencesInfo;
        } catch (IOException ioex) {
            return List.of();
        }
    }
}
