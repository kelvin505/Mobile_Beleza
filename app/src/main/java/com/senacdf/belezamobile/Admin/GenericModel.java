package com.senacdf.belezamobile.Admin;

import androidx.annotation.NonNull;

public class GenericModel {
    private int id;
    private String name;

    public GenericModel(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}