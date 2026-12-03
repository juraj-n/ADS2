package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.PoiModel;
import poiApp.model.records.PoiPosition;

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
    public static void deleteOldEvd(String evdName) {
        String pathId = AppConstants.DATA_DIR + evdName + "_Id";
        String pathPos = AppConstants.DATA_DIR + evdName + "_Pos";

        try {
            Files.deleteIfExists(Path.of(pathId + ".meta"));
            Files.deleteIfExists(Path.of(pathId + ".data"));
            Files.deleteIfExists(Path.of(pathPos + ".meta"));
            Files.deleteIfExists(Path.of(pathPos + ".data"));
        } catch (IOException ioex) {
            throw new RuntimeException(ioex);
        }
    }
    public static void loadFromCsv(PoiModel model) {
        String csvPath = AppConstants.DATA_DIR + currentEvd + ".csv";
        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String line;
            line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] split = line.split(";");
                long id = Long.parseLong(split[0]);
                String name = split[1];
                String desc = split[2];
                double lat = Double.parseDouble(split[3]);
                double lon = Double.parseDouble(split[4]);
                LocalDateTime crAt = LocalDateTime.parse(split[5]);
                LocalDateTime upAt = LocalDateTime.parse(split[6]);

                PoiPosition posPoi = model.find(lat, lon);
                if (posPoi != null) {
                    if (posPoi.isFull()) {
                        throw new IllegalStateException("Too many POIs on the same position!");
                    }
                    posPoi.insert(id, name, desc, crAt, upAt);
                    model.update(posPoi);
                } else {
                    posPoi = new PoiPosition(lat, lon, id, name, desc);
                    model.insert(posPoi);
                }
                Poi poi = new Poi();
                poi.setId(id);
                poi.setName(name);
                poi.setDesc(desc);
                poi.setLatitude(lat);
                poi.setLongitude(lon);
                poi.setCreatedAt(crAt);
                poi.setUpdatedAt(upAt);

                model.insert(poi);
            }

        } catch (IOException ioex) {
            throw new IllegalStateException("Error loading from CSV. ", ioex);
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
