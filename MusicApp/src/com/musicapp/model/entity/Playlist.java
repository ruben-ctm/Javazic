package com.musicapp.model.entity;

import com.musicapp.model.enums.PlaylistVisibility;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import java.io.Serializable;
public class Playlist implements Serializable {
    private UUID id;
    private String name;
    private PlaylistVisibility visibility;
    private List<Song> songs;
    private StandardUser owner;

    public Playlist(String name, PlaylistVisibility visibility, StandardUser owner) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.visibility = visibility;
        this.owner = owner;
        this.songs = new ArrayList<>();
    }

    public UUID getId() { return id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public PlaylistVisibility getVisibility() { return visibility; }
    public void setVisibility(PlaylistVisibility visibility) { this.visibility = visibility; }

    public StandardUser getOwner() { return owner; }
    
    public List<Song> getSongs() { return songs; }

    public void addSong(Song song) {
        if (!this.songs.contains(song)) {
            this.songs.add(song);
        }
    }

    public void removeSong(Song song) {
        this.songs.remove(song);
    }

    public int getSongCount() {
        return this.songs.size();
    }

    public int getTotalDuration() {
        return this.songs.stream().mapToInt(Song::getDurationInSeconds).sum();
    }
}
