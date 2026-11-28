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
    public static void loadFromCsv(PoiModel model) {
        // TODO: loading from CSVs
        String pathMeta = AppConstants.DATA_DIR + currentEvd + ".meta";
        String pathData = AppConstants.DATA_DIR + currentEvd + ".data";
        try {
            Files.deleteIfExists(Path.of(pathMeta));
        } catch (IOException ioex) {
            throw new IllegalStateException("Error deleting old files. ", ioex);
        }
    }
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
    public static void appendCsvFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(AppConstants.SAVED_EVIDENCES_FILE, true))) {
            bw.write(currentEvd + ".csv");
            bw.newLine();
        } catch (IOException ioex) {
            throw new IllegalStateException("Error appending CSV. ", ioex);
        }
    }
    public static long getNextId() {
        try {
            long id = -1;

            List<String> lines = new ArrayList<>();
            try (BufferedReader br = new BufferedReader(new FileReader(AppConstants.SAVED_EVIDENCES_FILE))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] split = line.split(";");
                    if (split[0].equals(currentEvd)) {
                        id = Long.parseLong(split[1]);
                        line = currentEvd + ";" + (id + 1);
                    }
                    lines.add(line);
                }
            }

            if (id == -1)
                throw new IllegalStateException("Evidence not found: " + currentEvd);

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(AppConstants.SAVED_EVIDENCES_FILE))) {
                for (String l : lines) {
                    bw.write(l);
                    bw.newLine();
                }
            }

            return id;
        } catch (IOException ioex) {
            throw new IllegalStateException("Error getting next id. ", ioex);
        }
    }
}
