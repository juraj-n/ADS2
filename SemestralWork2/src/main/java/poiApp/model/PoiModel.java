package poiApp.model;

import dynamicHashFile.file.DynHashFile;
import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.records.PoiPosition;

import java.text.Normalizer;
import java.util.List;

public class PoiModel {
    private final DynHashFile<Poi> idFile;
    private final DynHashFile<PoiPosition> posFile;
    public PoiModel(String fileName) {
        this.idFile = new DynHashFile<>(AppConstants.BLOCK_FACTOR, AppConstants.DATA_DIR + fileName, new Poi());
        this.posFile = new DynHashFile<>(AppConstants.BLOCK_FACTOR, AppConstants.DATA_DIR + fileName, new PoiPosition());

        this.idFile.open();
        this.posFile.open();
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

    public List<PoiDto> findDtosByPosition(double lat, double lon) {
        return List.of();
    }
    public boolean insert(Poi value) {
        return this.idFile.insert(value);
    }
    public boolean insert(PoiPosition value) {
        return this.posFile.insert(value);
    }
    public PoiPosition find(double lat, double lon) {
        return this.posFile.find(new PoiPosition(lat, lon));
    }
}
