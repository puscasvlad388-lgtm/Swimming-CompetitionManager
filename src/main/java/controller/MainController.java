package controller;

import dto.ParticipantDTO;
import dto.ProbaDTO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Angajat;
import model.Participant;
import model.Proba;
import service.ConcursService;
import service.IConcursObserver;
import service.IConcursServices;
import validator.ValidationException;

import java.util.List;
import java.util.stream.Collectors;

// Implementeaza IConcursObserver in loc de Observer
public class MainController implements IConcursObserver {
    private IConcursServices service;
    private Angajat angajatLogat;

    @FXML private TableView<ProbaDTO> probeleTable;
    @FXML private TableColumn<ProbaDTO, Integer> colDistanta;
    @FXML private TableColumn<ProbaDTO, String> colStil;
    @FXML private TableColumn<ProbaDTO, Integer> colNrParticipanti;

    @FXML private TableView<ParticipantDTO> participantiTable;
    @FXML private TableColumn<ParticipantDTO, String> colNumePart;
    @FXML private TableColumn<ParticipantDTO, Integer> colVarstaPart;
    @FXML private TableColumn<ParticipantDTO, Integer> colNrProbePart;

    @FXML private TextField numeField, varstaField;
    @FXML private ListView<ProbaDTO> probiListView;

    private ObservableList<ProbaDTO> modelProbe = FXCollections.observableArrayList();
    private ObservableList<ParticipantDTO> modelParticipanti = FXCollections.observableArrayList();

    public void setService(IConcursServices service, Angajat angajat) {
        this.service = service;
        this.angajatLogat = angajat;
        initData();
    }

    @FXML
    public void initialize() {
        colDistanta.setCellValueFactory(new PropertyValueFactory<>("distanta"));
        colStil.setCellValueFactory(new PropertyValueFactory<>("stil"));
        colNrParticipanti.setCellValueFactory(new PropertyValueFactory<>("numarParticipanti"));
        probeleTable.setItems(modelProbe);

        colNumePart.setCellValueFactory(new PropertyValueFactory<>("nume"));
        colVarstaPart.setCellValueFactory(new PropertyValueFactory<>("varsta"));
        colNrProbePart.setCellValueFactory(new PropertyValueFactory<>("numarProbe"));
        participantiTable.setItems(modelParticipanti);

        probeleTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) loadParticipanti(newSel.getIdProba());
        });

        participantiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) incarcaDateParticipant(newSel);
        });
        probiListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    private void initData() {
        try {
            modelProbe.setAll(service.getToateProbeleDTO());
            probiListView.setItems(modelProbe);
        } catch (Exception e) {
            showError("Eroare la incarcarea probelor: " + e.getMessage());
        }
    }

    private void loadParticipanti(Long idProba) {
        try {
            modelParticipanti.setAll(service.getParticipantiDTO(idProba));
        } catch (Exception e) {
            showError("Eroare la incarcarea participantilor: " + e.getMessage());
        }
    }

    private void incarcaDateParticipant(ParticipantDTO dto) {
        numeField.setText(dto.getNume());
        varstaField.setText(String.valueOf(dto.getVarsta()));
        try {
            List<Long> idsProbeInscris = service.getIdsProbePentruParticipant(dto.getIdParticipant());
            probiListView.getSelectionModel().clearSelection();
            for (int i = 0; i < modelProbe.size(); i++) {
                if (idsProbeInscris.contains(modelProbe.get(i).getIdProba())) {
                    probiListView.getSelectionModel().select(i);
                }
            }
        } catch (Exception e) {
            showError("Eroare la incarcarea datelor participantului: " + e.getMessage());
        }
    }

    @FXML
    public void handleInscriere() {
        try {
            String nume = numeField.getText();
            Integer varsta = Integer.parseInt(varstaField.getText());
            List<ProbaDTO> selectateDTO = probiListView.getSelectionModel().getSelectedItems();
            List<Proba> selectate = selectateDTO.stream()
                    .map(dto -> new Proba(dto.getIdProba(), dto.getDistanta(), dto.getStil()))
                    .collect(Collectors.toList());

            service.inscrieParticipant(nume, varsta, selectate);
            handleClear();
        } catch (NumberFormatException e) {
            showError("Varsta trebuie sa fie un numar!");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    public void handleModifica() {
        ParticipantDTO selected = participantiTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Selectati un participant din tabelul din dreapta pentru a-l modifica!");
            return;
        }
        try {
            String nume = numeField.getText();
            Integer varsta = Integer.parseInt(varstaField.getText());
            List<ProbaDTO> selectateDTO = probiListView.getSelectionModel().getSelectedItems();
            List<Proba> probeNoi = selectateDTO.stream()
                    .map(dto -> new Proba(dto.getIdProba(), dto.getDistanta(), dto.getStil()))
                    .collect(Collectors.toList());

            service.modificaParticipant(selected.getIdParticipant(), nume, varsta, probeNoi);
            handleClear();
        } catch (NumberFormatException e) {
            showError("Varsta trebuie sa fie un numar!");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    @Override
    public void probaUpdated() throws Exception {

        Platform.runLater(() -> {
            ProbaDTO selected = probeleTable.getSelectionModel().getSelectedItem();
            initData();
            if (selected != null) {
                loadParticipanti(selected.getIdProba());
                for (ProbaDTO p : modelProbe) {
                    if (p.getIdProba().equals(selected.getIdProba())) {
                        probeleTable.getSelectionModel().select(p);
                        break;
                    }
                }
            }
        });
    }

    @FXML
    public void handleLogout() {
        try {
            service.logout(angajatLogat, this);
            probeleTable.getScene().getWindow().hide();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login-view.fxml"));
            javafx.scene.Parent root = loader.load();

            LoginController loginCtrl = loader.getController();
            loginCtrl.setService((ConcursService) service);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setScene(new javafx.scene.Scene(root));
            stage.setTitle("Concurs Inot - Autentificare");
            stage.show();
        } catch (Exception e) {
            showError("Eroare la logout: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).show();
    }

    @FXML
    public void handleClear() {
        numeField.clear();
        varstaField.clear();
        probiListView.getSelectionModel().clearSelection();
        participantiTable.getSelectionModel().clearSelection();
    }
}