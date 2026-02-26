package app.views;

import app.db.entities.Person;
import app.utils.PersonValueFactory;
import app.service.PersonService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList; // Import important
import java.util.function.UnaryOperator;

public class PersonController {

    @FXML private TableView<Person> personTable;
    @FXML private TableColumn<Person, String> personColumn;
    @FXML private Pane formPane;
    @FXML private TextField searchField; // Nouveau champ

    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField nicknameField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private TextField emailField;
    @FXML private TextField birthField;

    private Person currentPerson;
    private FilteredList<Person> filteredData; // Liste pour la recherche

    @FXML
    public void initialize() {
        personColumn.setCellValueFactory(new PersonValueFactory());
        
        // --- LOGIQUE DE RECHERCHE ---
        ObservableList<Person> allPersons = PersonService.getPersons();
        filteredData = new FilteredList<>(allPersons, p -> true);

        // On écoute chaque lettre tapée dans le champ de recherche
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(person -> {
                // Si la barre est vide, on affiche tout
                if (newValue == null || newValue.isEmpty()) return true;

                String lowerCaseFilter = newValue.toLowerCase();

                // On cherche dans le nom, le prénom ou le surnom
                if (person.getLastName().toLowerCase().contains(lowerCaseFilter)) return true;
                if (person.getFirstName().toLowerCase().contains(lowerCaseFilter)) return true;
                if (person.getNickname().toLowerCase().contains(lowerCaseFilter)) return true;

                return false; // Pas de match
            });
        });

        // On lie la liste filtrée à la table
        personTable.setItems(filteredData);

        // --- TES FILTRES EXISTANTS ---
        UnaryOperator<TextFormatter.Change> nameFilter = change -> 
            change.getControlNewText().matches("[a-zA-Z\\s\\-']*") ? change : null;
        lastNameField.setTextFormatter(new TextFormatter<>(nameFilter));
        firstNameField.setTextFormatter(new TextFormatter<>(nameFilter));

        UnaryOperator<TextFormatter.Change> phoneFilter = change -> 
            change.getControlNewText().matches("\\d*") ? change : null;
        phoneField.setTextFormatter(new TextFormatter<>(phoneFilter));

        UnaryOperator<TextFormatter.Change> birthFilter = change -> 
            change.getControlNewText().matches("[\\d\\-]*") ? change : null;
        birthField.setTextFormatter(new TextFormatter<>(birthFilter));

        personTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showQuestionDetails(newValue)
        );
    }

    // Plus besoin de setItems dans refreshList carFilteredList reste liée à PersonService.getPersons()
    public void refreshList() {
        personTable.refresh();
        personTable.getSelectionModel().clearSelection();
    }

    public void populateList() {
        // Déjà géré dans initialize via filteredData
    }

    public void showQuestionDetails(Person personToShow){
        if (personToShow != null) {
            formPane.setVisible(true);
            currentPerson = personToShow;
            lastNameField.setText(currentPerson.getLastName());
            firstNameField.setText(currentPerson.getFirstName());
            nicknameField.setText(currentPerson.getNickname());
            phoneField.setText(currentPerson.getPhoneNumber());
            addressField.setText(currentPerson.getAddress());
            emailField.setText(currentPerson.getEmailAddress());
            birthField.setText(currentPerson.getBirthDate());
        } else {
            formPane.setVisible(false);
        }
    }

    @FXML
    public void handleSaveButton(ActionEvent actionEvent) {
        if (currentPerson != null) {
            currentPerson.setLastName(lastNameField.getText());
            currentPerson.setFirstName(firstNameField.getText());
            currentPerson.setNickname(nicknameField.getText());
            currentPerson.setPhoneNumber(phoneField.getText());
            currentPerson.setAddress(addressField.getText());
            currentPerson.setEmailAddress(emailField.getText());
            currentPerson.setBirthDate(birthField.getText());
            
            PersonService.updatePerson(currentPerson);
        } else { 
            Person newPerson = new Person(lastNameField.getText(), firstNameField.getText(),
                    nicknameField.getText(), phoneField.getText(), addressField.getText(),
                    emailField.getText(), birthField.getText());
            PersonService.addPerson(newPerson);
        }
        
        refreshList();
        formPane.setVisible(false);
        currentPerson = null;
    }

    @FXML
    public void handleDeleteButton(ActionEvent actionEvent) {
        if (currentPerson != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer " + currentPerson.getLastName() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    PersonService.deletePerson(currentPerson);
                    refreshList();
                    formPane.setVisible(false);
                    currentPerson = null;
                }
            });
        }
    }

    @FXML
    public void handleNewButton(ActionEvent actionEvent) {
        formPane.setVisible(true);
        lastNameField.clear();
        firstNameField.clear();
        nicknameField.clear();
        phoneField.clear();
        addressField.clear();
        emailField.clear();
        birthField.clear();
        currentPerson = null; 
    }
}