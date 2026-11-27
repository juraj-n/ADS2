package poiApp.model;

import dynamicHashFile.file.DynHashFile;
import poiApp.AppConstants;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
