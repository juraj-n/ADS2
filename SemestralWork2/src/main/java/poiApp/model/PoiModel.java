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
        String idFilePath = AppConstants.DATA_DIR + fileName + "_Id";
        String posFilePath = AppConstants.DATA_DIR + fileName + "_Pos";

        this.idFile = new DynHashFile<>(AppConstants.BLOCK_FACTOR, idFilePath, new Poi());
        this.posFile = new DynHashFile<>(AppConstants.BLOCK_FACTOR, posFilePath, new PoiPosition());

        this.idFile.open();
        this.posFile.open();
    }
    public DynHashFile<Poi> getIdFile() { return this.idFile; }
    public DynHashFile<PoiPosition> getPosFile() { return this.posFile; }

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
    } // TODO: remove


    public boolean insert(Poi value) {
        return this.idFile.insert(value);
    }
    public boolean insert(PoiPosition value) {
        return this.posFile.insert(value);
    }

    public Poi find(long id) {
        return this.idFile.find(new Poi(id));
    }
    public PoiPosition find(double lat, double lon) {
        return this.posFile.find(new PoiPosition(lat, lon));
    }

    public boolean delete(long id) {
        return this.idFile.delete(new Poi(id));
    }
    public boolean delete(double lat, double lon) {
        return this.posFile.delete(new PoiPosition(lat, lon));
    }
}
