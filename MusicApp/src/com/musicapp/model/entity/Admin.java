package com.musicapp.model.entity;

import com.musicapp.model.enums.Role;
import java.io.Serializable;

public class Admin extends StandardUser implements Serializable {
    private static final long serialVersionUID = 1L;

    public Admin(String username, String password) {
        super(username, password);
        this.role = Role.ADMIN;
    }
}
