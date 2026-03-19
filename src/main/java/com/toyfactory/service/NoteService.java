package com.toyfactory.service;

import com.toyfactory.model.Note;
import java.util.ArrayList;
import java.util.List;

public class NoteService {
    private static NoteService instance;
    private List<Note> notes;

    private NoteService() {
        this.notes = new ArrayList<>();
    }

    public static NoteService getInstance() {
        if (instance == null) {
            instance = new NoteService();
        }
        return instance;
    }

    public List<Note> getAllNotes() {
        return new ArrayList<>(notes);
    }

    public void addNote(Note note) {
        notes.add(note);
    }

    public void deleteNote(int noteId) {
        notes.removeIf(n -> n.getId() == noteId);
    }

    public Note getNoteById(int noteId) {
        return notes.stream()
                .filter(n -> n.getId() == noteId)
                .findFirst()
                .orElse(null);
    }

    public void updateNote(int noteId, String title, String content) {
        Note note = getNoteById(noteId);
        if (note != null) {
            note.setTitle(title);
            note.setContent(content);
        }
    }
}
