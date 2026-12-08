package com.cliagenda.note.repository;

import com.cliagenda.common.config.DatabaseConnection;

public class NoteRepository {

    private final DatabaseConnection database;

    public NoteRepository (DatabaseConnection database){
        this.database = database;
    }
}
