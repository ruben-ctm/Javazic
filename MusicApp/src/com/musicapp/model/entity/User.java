package com.musicapp.model.entity;

import com.musicapp.model.enums.Role;
import java.util.UUID;

import java.io.Serializable;
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    protected UUID id;
    protected String username;
    protected String password;
    protected Role role;
    protected long totalPlayCount = 0;

    public User(String username, String password, Role role) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public UUID getId() { return id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public Role getRole() { return role; }
    
    public String getPassword() { return password; }
    
    public void setPassword(String password) { this.password = password; }

    public long getTotalPlayCount() { return totalPlayCount; }
    public void setTotalPlayCount(long totalPlayCount) { this.totalPlayCount = totalPlayCount; }

    public boolean checkPassword(String plainPassword) {
        // Dans une vraie application, on utiliserait un hash de mot de passe (ex: BCrypt)
        return this.password.equals(plainPassword); 
    }
}
