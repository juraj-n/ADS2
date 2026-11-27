package poiApp.presenter;

import poiApp.model.records.Poi;
import poiApp.model.PoiModel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class PoiMiscMethods {
    public List<String> listCsvFiles() {
        File folder = new File("saved_pois/");
        String[] names = folder.list((dir, name) -> name.endsWith(".csv"));

        return names == null ? List.of() : Arrays.asList(names);
    }
    public void loadFileToModel(String fileName, PoiModel model) {
        if (fileName != null) {
            // id;name;description;lat;lon;address;created_at;updated_at
            try (BufferedReader br = new BufferedReader(new FileReader("saved_pois/" + fileName))) {
                String line;
                br.readLine(); // Skips header
                while ((line = br.readLine()) != null) {
                    String[] split = line.split(";", -1);
                    if (split.length != 8)
                        continue;

                    String uuid = split[0];
                    String name = split[1];
                    String description = split[2];
                    double lat = Double.parseDouble(split[3]);
                    double lon = Double.parseDouble(split[4]);
                    String address = split[5];
                    LocalDateTime createdAt = LocalDateTime.parse(split[6]);
                    LocalDateTime updatedAt = LocalDateTime.parse(split[7]);

                    Poi poi = new Poi();

                    model.insert(poi);
                }
            } catch (IOException ioex) {
                System.out.println(ioex.getMessage());
            }
        }
    }
}
