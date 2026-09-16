package com.senacdf.belezamobile.Admin;

import androidx.annotation.NonNull;

public class GenericModel {
    private int id;
    private String name;
    private String address;
    private String status;

    public GenericModel(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public GenericModel(int id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public GenericModel(int id, String name, String address, String status) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
