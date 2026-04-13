package com.musicapp.model.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Band extends Artist {
    private static final long serialVersionUID = 1L;
    private List<String> members;
    private LocalDate formationDate;

    public Band(String name, LocalDate formationDate) {
        super(name);
        this.members = new ArrayList<>();
        this.formationDate = formationDate;
    }

    public List<String> getMembers() { return members; }
    
    public void addMember(String memberName) {
        if (!this.members.contains(memberName)) {
            this.members.add(memberName);
        }
    }

    public void removeMember(String memberName) {
        this.members.remove(memberName);
    }

    public LocalDate getFormationDate() { return formationDate; }
    public void setFormationDate(LocalDate formationDate) { this.formationDate = formationDate; }
}
