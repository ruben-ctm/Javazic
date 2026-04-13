package com.musicapp.model.entity;

import java.time.LocalDate;

public class SoloArtist extends Artist {
    private String firstName;
    private String lastName;
    private LocalDate birthDate;

    public SoloArtist(String name, String firstName, String lastName, LocalDate birthDate) {
        super(name);
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
}
