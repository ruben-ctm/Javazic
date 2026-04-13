package com.musicapp.model.entity;

import com.musicapp.model.enums.Role;

public class Visitor extends User {
    private static final long serialVersionUID = 1L;

    public Visitor() {
        super("Visiteur", "", Role.VISITOR);
    }
}
