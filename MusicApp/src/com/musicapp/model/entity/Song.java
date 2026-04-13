package com.musicapp.model.entity;

import com.musicapp.model.enums.Genre;
import java.util.UUID;

import java.io.Serializable;
public class Song implements Serializable {
    private static final long serialVersionUID = 9178833969186448824L;
    private UUID id;
    private String title;
    private int durationInSeconds;
    private Genre genre;
    private Album album; 
    private String filePath;
    private long playCount = 0;

    public Song(String title, int durationInSeconds, Genre genre, Album album, String filePath) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.durationInSeconds = durationInSeconds;
        this.genre = genre;
        this.album = album;
        this.filePath = filePath;
    }

    public UUID getId() { return id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getDurationInSeconds() { return durationInSeconds; }
    public void setDurationInSeconds(int durationInSeconds) { this.durationInSeconds = durationInSeconds; }

    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }

    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public long getPlayCount() { return playCount; }
    public void setPlayCount(long playCount) { this.playCount = playCount; }
}
