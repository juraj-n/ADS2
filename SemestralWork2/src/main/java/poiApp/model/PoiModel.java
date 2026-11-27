package poiApp.model;

import dynamicHashFile.file.DynHashFile;
import poiApp.model.records.Poi;

import java.text.Normalizer;

public class PoiModel {
    private final DynHashFile<Poi> file;
    public PoiModel(DynHashFile<Poi> file) {
        this.file = file;
    }

    private PoiDto convertToDto(Poi poi) {
        // TODO: converter Poi -> PoiDto
        return null;
    }
    private String removeDiacriticsAndLowerCase(String s) {
        // TODO: check needed
        if (s == null)
            return null;

        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }


    public boolean insert(Poi value) {
        return file.insert(value);
    }
}
