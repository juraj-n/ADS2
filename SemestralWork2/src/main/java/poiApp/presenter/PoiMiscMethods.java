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
import java.util.List;

/**
 * Class provides static utility methods for managing evidence files, CSVs and IDs in the application.
 *
 * @author Juraj Nižnanský
 * */
public class PoiMiscMethods {
    public static String currentEvd;
    /**
     * Retrieves the list of all saved evidence names from the evidence registry file.
     *
     * @return List<String> the list of saved evidence names, empty list when none are saved
     * */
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
    /**
     * Delets existing metadata and data files based on the name.
     *
     * @param evdName the name of the evidence which files are to be deleted
     * @throws RuntimeException if an error occurs during file deletion
     * */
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
    /**
     * Loads POI records from the CSV file into the model.
     *
     * @param model the instance to load data into
     * @throws IllegalStateException if an error occurs or too many POIs have the same coordinates
     * */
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
                    posPoi = new PoiPosition(lat, lon, id, name, desc, crAt, upAt);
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
    /**
     * Registers a new evidence entry with an ID initialized to 0 if it does not exist.
     *
     * @param evdName the name of the new evidence to create
     * @return TRUE if the evidence was created, FALSE otherwise
     * @throws IllegalStateException if an error occurs while accessing the registry file
     * */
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
    /**
     * Appends the current evidence's CSV filename to the saved evidences.
     *
     * @throws IllegalStateException if an error occurs during writing
     * */
    public static void appendCsvFileName() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(AppConstants.SAVED_EVIDENCES_FILE, true))) {
            bw.write(currentEvd + ".csv");
            bw.newLine();
        } catch (IOException ioex) {
            throw new IllegalStateException("Error appending CSV. ", ioex);
        }
    }
    /**
     * Retrieves and increments the next unique ID for the currently active evidence.
     *
     * @return LONG the next available ID
     * @throws IllegalStateException if the evidence is not found in registry or an error occurs
     * */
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
