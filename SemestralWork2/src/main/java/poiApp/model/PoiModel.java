package poiApp.model;

import dynamicHashFile.file.DynHashFile;
import poiApp.model.records.Poi;
import poiApp.model.records.PoiPosition;

import java.text.Normalizer;

public class PoiModel {
    private final DynHashFile<Poi> idFile;
    private final DynHashFile<PoiPosition> posFile;
    public PoiModel(DynHashFile<Poi> idFile, DynHashFile<PoiPosition> posFile) {
        this.idFile = idFile;
        this.posFile = posFile;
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
        return this.idFile.insert(value);
    }
    public boolean insert(PoiPosition value) {
        return this.posFile.insert(value);
    }
}
