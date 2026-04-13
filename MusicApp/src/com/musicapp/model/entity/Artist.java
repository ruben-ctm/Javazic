package com.musicapp.model.entity;

import java.util.UUID;

import java.io.Serializable;
public abstract class Artist implements Serializable {
    private static final long serialVersionUID = -7562549826412169624L;
    protected UUID id;
    protected String name;
    protected String description = "Description de la carrière non disponible pour le moment...";

    public Artist(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
    }

    public UUID getId() { return id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description != null ? description : "Description de la carrière non disponible pour le moment..."; }
    public void setDescription(String description) { this.description = description; }
}
