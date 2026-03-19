package com.toyfactory.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.toyfactory.model.Note;
import com.toyfactory.service.NoteService;

public class NotesController {

    @FXML
    private TextField titleField;

    @FXML
    private TextArea contentArea;

    @FXML
    private ListView<Note> notesList;

    @FXML
    private Label selectedNoteContent;

    private NoteService noteService = NoteService.getInstance();

    @FXML
    public void initialize() {
        loadNotes();
    }

    private void loadNotes() {
        ObservableList<Note> notes = FXCollections.observableArrayList(noteService.getAllNotes());
        notesList.setItems(notes);

        // Set cell factory to display note titles
        notesList.setCellFactory(param -> new ListCell<Note>() {
            @Override
            protected void updateItem(Note item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitle());
                }
            }
        });
    }

    @FXML
    private void addNote() {
        try {
            String title = titleField.getText();
            String content = contentArea.getText();

            if (title.isEmpty() || content.isEmpty()) {
                showAlert("Validation Error", "Both title and content are required");
                return;
            }

            Note note = new Note(title, content);
            noteService.addNote(note);

            clearFields();
            loadNotes();
            showAlert("Success", "Note added successfully");
        } catch (Exception e) {
            showAlert("Error", "Failed to add note");
        }
    }

    @FXML
    private void deleteNote() {
        Note selected = notesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            noteService.deleteNote(selected.getId());
            loadNotes();
            clearFields();
            showAlert("Success", "Note deleted");
        } else {
            showAlert("Warning", "Select a note first");
        }
    }

    @FXML
    private void selectNote() {
        Note selected = notesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            titleField.setText(selected.getTitle());
            contentArea.setText(selected.getContent());
            selectedNoteContent.setText("Created: " + selected.getCreatedAt());
        }
    }

    private void clearFields() {
        titleField.clear();
        contentArea.clear();
        selectedNoteContent.setText("");
        notesList.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
