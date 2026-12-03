package poiApp.model;

import dynamicHashFile.file.DynHashFile;
import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.records.PoiPosition;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * Model manages Dynamic Hash Files for storing POIs.
 *
 * @author Juraj Nižnanský
 * */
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

    /**
     * Closes the files and saves the current state by that action.
     * */
    public void save() {
        this.idFile.close();
        this.posFile.close();
    }
    /**
     * Converts all POIs from PoiPosition into List of DTOs.
     *
     * @param poiPos to be converted; containing one or more POIs
     * @return List<PoiDto> representing POIs at the position
     * */
    public List<PoiDto> convertToDtos(PoiPosition poiPos) {
        List<PoiDto> dtos = new ArrayList<>();

        for (int i = 0; i < poiPos.getPoiCount(); i++) {
            dtos.add(new PoiDto(
                poiPos.getId(i),
                    poiPos.getName(i),
                    poiPos.getDesc(i),
                    poiPos.getLatitude(),
                    poiPos.getLongitude(),
                    poiPos.getCreatedAt(i),
                    poiPos.getUpdatedAt(i)
            ));
        }

        return dtos;
    }
    /**
     * Converts POI into List of DTO.
     *
     * @param poi to be converted
     * @return List<PoiDto> representing one POI
     * */
    public List<PoiDto> convertToDtos(Poi poi) {
        List<PoiDto> dtos = new ArrayList<>();

        dtos.add(new PoiDto(
                poi.getId(),
                poi.getName(),
                poi.getDesc(),
                poi.getLatitude(),
                poi.getLongitude(),
                poi.getCreatedAt(),
                poi.getUpdatedAt()
        ));

        return dtos;
    }


    /**
     * Inserts POI into ID-indexed Dynamic Hash File.
     *
     * @param value POI to be inserted
     * @return TRUE if it was inserted, FALSE otherwise
     * */
    public boolean insert(Poi value) {
        return this.idFile.insert(value);
    }
    /**
     * Inserts PoiPosition into Position-indexed Dynamic Hash File.
     *
     * @param value PoiPosition to be inserted
     * @return TRUE if it was inserted, FALSE otherwise
     * */
    public boolean insert(PoiPosition value) {
        return this.posFile.insert(value);
    }


    /**
     * Finds the POI based on the id.
     *
     * @param id determines the Poi
     * @return Poi found
     * */
    public Poi find(long id) {
        return this.idFile.find(new Poi(id));
    }
    /**
     * Finds the PoiPosition based on the coordinates.
     *
     * @param lat latitude
     * @param lon longitude
     * @return PoiPosition found
     * */
    public PoiPosition find(double lat, double lon) {
        return this.posFile.find(new PoiPosition(lat, lon));
    }

    /**
     * Deletes the POI based on the id.
     *
     * @param id determines the Poi
     * @return TRUE if the Poi was deleted, FALSE otherwise
     * */
    public boolean delete(long id) {
        return this.idFile.delete(new Poi(id));
    }
    /**
     * Deletes the PoiPosition based on the coordinates.
     *
     * @param lat latitude
     * @param lon longitude
     * @return TRUE if the PoiPosition was deleted, FALSE otherwise
     * */
    public boolean delete(double lat, double lon) {
        return this.posFile.delete(new PoiPosition(lat, lon));
    }


    /**
     * Updates the Poi item.
     *
     * @param updated an updated Poi to replace the old one
     * @return TRUE if the Poi was updated, FALSE otherwise
     * */
    public boolean update(Poi updated) {
        return this.idFile.update(updated);
    }
    /**
     * Updates the PoiPosition item.
     *
     * @param updated an updated PoiPosition to replace the old one
     * @return TRUE if the PoiPosition was updated, FALSE otherwise
     * */
    public boolean update(PoiPosition updated) {
        return this.posFile.update(updated);
    }
}
