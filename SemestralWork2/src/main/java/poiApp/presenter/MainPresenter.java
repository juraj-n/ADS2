package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.PoiDto;
import poiApp.model.PoiModel;
import poiApp.model.records.PoiPosition;
import poiApp.view.dialogs.*;
import poiApp.view.views.MainView;
import poiApp.view.windows.PrintFileWindow;
import poiApp.view.windows.SaveCsvWindow;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * Presenter that manages user interactions and validation in the main view of the application.
 *
 * @author Juraj Nižnanský
 * */
public class MainPresenter {
    private final PoiAppNavigator navigator;
    private final MainView view = new MainView();
    private final PoiModel model;
    private List<PoiDto> currentDtos;

    public MainPresenter(PoiModel model, PoiAppNavigator navigator) {
        this.navigator = navigator;
        this.model = model;

        this.view.getSearchPosBtn().addActionListener(e -> this.onSearchPosBtn());
        this.view.getCreateNewBtn().addActionListener(e -> this.onCreateBtn());
        this.view.getSearchIdBtn().addActionListener(e -> this.onSearchIdBtn());
        this.view.getDeleteIdBtn().addActionListener(e -> this.onDeleteIdBtn());

        this.view.getPrintFileBtn().addActionListener(e -> this.onPrintFileBtn());
        this.view.getGenerateBtn().addActionListener(e -> this.onGenerateBtn());
        this.view.getSaveCsvBtn().addActionListener(e -> this.onSaveCsvBtn());
        this.view.getSaveAndExitBtn().addActionListener(e -> this.onSaveAndExitBtn());
    }

    public JPanel getView() {
        return this.view.getView();
    }
    private void updateMainbar() {
        this.view.setPois(this.currentDtos, this::onEditDtoBtn);
    }

    // Mainbar Edit
    /**
     * When user click an EDIT button for corresponding DTO.
     * */
    private void onEditDtoBtn(PoiDto dto) {
        EditPoiDialog dialog = new EditPoiDialog(this.navigator.getFrame(), "Upraviť POI", dto);
        dialog.getSubmitBtn().addActionListener(e -> this.onEditForm(
                dialog,
                dto,
                dialog.getName(),
                dialog.getDescription()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onEditForm(EditPoiDialog dialog, PoiDto dto, String name, String desc) {
        if(name == null || name.isBlank()) {
            dialog.showError("Názov nesmie byť prázdny!");
            return;
        }
        if(name.length() > AppConstants.NAME_LENGTH) {
            dialog.showError("Dlhý názov (Max " + AppConstants.NAME_LENGTH + " znakov)!");
            return;
        }
        if(desc == null || desc.isBlank()) {
            dialog.showError("Popis nesmie byť prázdny");
            return;
        }
        if(desc.length() > AppConstants.DESC_LENGTH) {
            dialog.showError("Dlhý popis (Max " + AppConstants.DESC_LENGTH + " znakov)!");
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        Poi poi = this.model.find(dto.getId());
        PoiPosition posPoi = this.model.find(dto.getLatitude(), dto.getLongitude());
        if (poi == null || posPoi == null) {
            dialog.showError("Nepodarilo sa upraviť POI!");
            return;
        }

        poi.setName(name);
        poi.setDesc(desc);
        poi.setUpdatedAt(now);

        PoiPosition updatedPoiPos = new PoiPosition(posPoi.getLatitude(), posPoi.getLongitude());
        for (int i = 0; i < posPoi.getPoiCount(); i++) {
            boolean edited = posPoi.getId(i) == poi.getId();
            updatedPoiPos.insert(
                    posPoi.getId(i),
                    edited ? name : posPoi.getName(i),
                    edited ? desc : posPoi.getDesc(i),
                    posPoi.getCreatedAt(i),
                    edited ? now : posPoi.getUpdatedAt(i)
            );
        }

        if (!this.model.update(poi) || !this.model.update(updatedPoiPos)) {
            dialog.showError("Nepodarilo sa upraviť POI!");
            return;
        }

        PoiDto updated = this.model.convertToDtos(poi).getFirst();
        this.currentDtos.replaceAll(d -> d.getId() == updated.getId() ? updated : d);

        dialog.close();
        this.updateMainbar();
    }


    // Topbar Buttons
    /**
     * When user searches saved POIs by the position (lat/lon coordinates)
     * */
    private void onSearchPosBtn() {
        SearchPosDialog dialog = new SearchPosDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onSearchPosForm(
                dialog,
                dialog.getLatitude(),
                dialog.getLongitude()));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onSearchPosForm(SearchPosDialog dialog, String latitude, String longitude) {
        try {
            double lat = Double.parseDouble(latitude);
            double lon = Double.parseDouble(longitude);

            PoiPosition poiPos = this.model.find(lat, lon);
            if (poiPos != null)
                this.currentDtos = this.model.convertToDtos(poiPos);
            else {
                dialog.showError("Na pozícii sa nič nenachádza!");
                return;
            }

            dialog.close();
            this.updateMainbar();
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát [123.456789]");
        }
    }

    /**
     * When user creates new POI.
     * */
    private void onCreateBtn() {
        CreatePoiDialog dialog = new CreatePoiDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onCreateForm(
                dialog,
                dialog.getName(),
                dialog.getDescription(),
                dialog.getLatitude(),
                dialog.getLongitude()));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onCreateForm(CreatePoiDialog dialog, String name, String desc, String lat, String lon) {
        if(name == null || name.isBlank()) {
            dialog.showError("Názov nesmie byť prázdny!");
            return;
        }
        if(name.length() > AppConstants.NAME_LENGTH) {
            dialog.showError("Dlhý názov (Max " + AppConstants.NAME_LENGTH + " znakov)!");
            return;
        }
        if(desc == null || desc.isBlank()) {
            dialog.showError("Popis nesmie byť prázdny");
            return;
        }
        if(desc.length() > AppConstants.DESC_LENGTH) {
            dialog.showError("Dlhý popis (Max " + AppConstants.DESC_LENGTH + " znakov)!");
            return;
        }
        if((lat.length() - lat.indexOf(".") - 1) > 5 ||
                (lon.length() - lon.indexOf(".") - 1) > 5) {
            dialog.showError("Maximálny počet desatinných miest je 5!");
            return;
        }
        double latitude, longitude;
        try {
            latitude = Double.parseDouble(lat);
            longitude = Double.parseDouble(lon);
        } catch(NumberFormatException nfex) {
            dialog.showError("Nesprávny formát [123.12345]!");
            return;
        }
        if(latitude < -90 || latitude > 90) {
            dialog.showError("Geo. šírka musí byť v rozmedzí <-90, 90>!");
            return;
        }
        if(longitude < -180 || longitude > 180) {
            dialog.showError("Geo. dĺžka musí byť v rozmedzí <-180, 180>!");
            return;
        }
        long id;
        try {
            id = PoiMiscMethods.getNextId();
        } catch (IllegalStateException isex) {
            dialog.showError("Nepodarilo sa vytvoriť POI!");
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        PoiPosition posPoi = this.model.find(latitude, longitude);
        if (posPoi != null) {
            if (posPoi.isFull()) {
                dialog.showError("Na pozícii sa už nachádzajú 2 POI!");
                return;
            }
            posPoi.insert(id, name, desc, now, now);
            if (!this.model.update(posPoi)) {
                dialog.showError("Nepodarilo sa vytvoriť POI!");
                return;
            }
        } else {
            posPoi = new PoiPosition(latitude, longitude, id, name, desc, now, now);
            if (!this.model.insert(posPoi)) {
                dialog.showError("Nepodarilo sa vytvoriť POI!");
                return;
            }
        }

        Poi poi = new Poi();
        poi.setId(id);
        poi.setName(name);
        poi.setDesc(desc);
        poi.setLatitude(latitude);
        poi.setLongitude(longitude);
        poi.setCreatedAt(now);
        poi.setUpdatedAt(now);

        this.model.insert(poi);

        dialog.close();
    }


    /**
     * When user searches saved POIs by the ID.
     * */
    private void onSearchIdBtn() {
        IdDialog dialog = new IdDialog(this.navigator.getFrame(), "Vyhľadať podľa ID");
        dialog.getSubmitBtn().addActionListener(e -> this.onSearchIdForm(
                dialog,
                dialog.getId()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onSearchIdForm(IdDialog dialog, String id) {
        if (id == null || id.isBlank()) {
            dialog.showError("ID nesmie byť prázdne!");
            return;
        }
        long idLong;
        try {
            idLong = Long.parseLong(id);
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát!");
            return;
        }

        Poi poi = this.model.find(idLong);
        if (poi != null)
            this.currentDtos = this.model.convertToDtos(poi);
        else {
            dialog.showError("POI so zadaným ID neexistuje!");
            return;
        }

        dialog.close();
        this.updateMainbar();
    }


    /**
     * When user deletes saved POI by the ID.
     * */
    private void onDeleteIdBtn() {
        IdDialog dialog = new IdDialog(this.navigator.getFrame(), "Vyradiť podľa ID");
        dialog.getSubmitBtn().addActionListener(e -> this.onDeleteIdFrom(
                dialog,
                dialog.getId()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onDeleteIdFrom(IdDialog dialog, String id) {
        if (id == null || id.isBlank()) {
            dialog.showError("ID nesmie byť prázdne!");
            return;
        }
        long idLong;
        try {
            idLong = Long.parseLong(id);
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát!");
            return;
        }

        // Find in ID File
        Poi poi = this.model.find(idLong);
        if (poi == null) {
            dialog.showError("POI so zadaným ID neexistuje!");
            return;
        }
        // Find in Pos File
        PoiPosition poiPos = this.model.find(poi.getLatitude(), poi.getLongitude());

        // Remove from ID File
        this.model.delete(poi.getId());

        // Remove from Pos File
        poiPos.remove(idLong);
        if (poiPos.getPoiCount() == 0) {
            this.model.delete(poiPos.getLatitude(), poiPos.getLongitude());
        } else {
            this.model.update(poiPos);
        }

        if (this.currentDtos != null)
            this.currentDtos.removeIf(dto -> dto.getId() == poi.getId());

        dialog.close();
        this.updateMainbar();
    }


    /**
     * When user generates the number of new POIs with random information.
     * */
    private void onGenerateBtn() {
        GenerateDialog dialog = new GenerateDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onGenerateForm(
                dialog,
                dialog.getCount()
                ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onGenerateForm(GenerateDialog dialog, String count) {
        int num = 0;
        try {
            num = Integer.parseInt(count);
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát čísla!");
            return;
        }

        String[] names = {"Hrad", "Rozhľadňa", "Jaskyňa", "Vodopád", "Kaviareň"};
        String[] descs = {"Super", "Pekný výhľad", "Tiché miesto", "Vstup Zdarma", "Nič Moc"};

        Random generator = new Random();
        int created = 0;
        while (created < num) {
            long id = PoiMiscMethods.getNextId();
            String name = names[generator.nextInt(names.length)];
            String desc = descs[generator.nextInt(descs.length)];
            double latitude = generator.nextLong(-9_000_000, 9_000_001) / 100_000.0;
            double longitude = generator.nextLong(-18_000_000, 18_000_001) / 100_000.0;

            LocalDateTime now = LocalDateTime.now();

            PoiPosition poiPos = new PoiPosition(latitude, longitude, id, name, desc, now, now);
            if (!this.model.insert(poiPos))
                continue;

            Poi poi = new Poi();
            poi.setId(id);
            poi.setName(name);
            poi.setDesc(desc);
            poi.setLatitude(latitude);
            poi.setLongitude(longitude);

            this.model.insert(poi);

            created++;
        }
        dialog.close();
    }

    /**
     * When user views the content of the files used for storing the POIs.
     * */
    private void onPrintFileBtn() {
       PrintFileWindow printFileWindow = new PrintFileWindow(this.navigator.getFrame());
        printFileWindow.setContent(this.model.getIdFile().printFile(), this.model.getPosFile().printFile());
        printFileWindow.show();
    }

    /**
     * When user saves the evidence into CSV file.
     * */
    private void onSaveCsvBtn() {
        boolean success;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(AppConstants.DATA_DIR + PoiMiscMethods.currentEvd + ".csv"))) {
            PoiMiscMethods.appendCsvFileName();

            bw.write("id;name;description;lat;lon;created_at;updated_at");
            bw.newLine();

            long maxId = PoiMiscMethods.getNextId();
            for (int i = 0; i < maxId; i++) {
                Poi poi = this.model.find(i);
                if (poi != null) {
                    bw.write(poi.toCsv());
                }
            }
            success = true;
        } catch (IOException | IllegalStateException ex) {
            success = false;
        }

        SaveCsvWindow window = new SaveCsvWindow(this.navigator.getFrame(), success);
    }

    /**
     * When user saves the evidence with all it metadata and closes the evidence.
     * */
    private void onSaveAndExitBtn() {
        this.model.save();
        this.navigator.onSaveAndExit();
    }
}
