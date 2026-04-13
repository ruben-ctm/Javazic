package com.musicapp.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import java.io.Serializable;
public class Album implements Serializable {
    private static final long serialVersionUID = -3727586403314253811L;
    private UUID id;
    private String title;
    private int releaseYear;
    private Artist artist; // For backward compatibility during deserialization
    private List<Artist> artists;
    private List<Song> tracklist;

    // Used by Java Serialization after reading the object to migrate old data
    protected Object readResolve() {
        if (this.artists == null) {
            this.artists = new ArrayList<>();
            if (this.artist != null) {
                this.artists.add(this.artist);
            }
        }

        // Fix for already loaded and saved databases where artists weren't split
        if (this.artists != null) {
            List<Artist> splitArtists = new ArrayList<>();
            for (Artist a : this.artists) {
                String name = a.getName();
                if (name != null && name.contains(" & ")) {
                    for (String part : name.split(" & ")) {
                        Band b = new Band(part.trim(), null);
                        b.setDescription(a.getDescription());
                        splitArtists.add(b);
                    }
                } else {
                    splitArtists.add(a);
                }
            }
            this.artists = splitArtists;
        }

        return this;
    }

    public Album(String title, int releaseYear, List<Artist> artists) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.releaseYear = releaseYear;
        this.artists = artists != null ? artists : new ArrayList<>();
        this.tracklist = new ArrayList<>();
    }

    public Album(String title, int releaseYear, Artist artist) {
        this(title, releaseYear, artist != null ? java.util.Arrays.asList(artist) : new ArrayList<>());
    }

    public UUID getId() { return id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public List<Artist> getArtists() { return artists; }
    public void setArtists(List<Artist> artists) { this.artists = artists; }

    public Artist getArtist() {
        if (artists == null || artists.isEmpty()) return new Band("Artiste Inconnu", null);
        if (artists.size() == 1) return artists.get(0);
        String combinedName = artists.stream().map(Artist::getName).collect(java.util.stream.Collectors.joining(" & "));
        return new Band(combinedName, null);
    }

    public void setArtist(Artist artist) {
        this.artists = artist != null ? java.util.Arrays.asList(artist) : new ArrayList<>();
    }

    public List<Song> getTracklist() { return tracklist; }

    public void addSong(Song song) {
        if (!this.tracklist.contains(song)) {
            this.tracklist.add(song);
            song.setAlbum(this); // Maintains bidirectional consistency
        }
    }

    public void removeSong(Song song) {
        if (this.tracklist.remove(song)) {
            song.setAlbum(null);
        }
    }

    public int getTotalDuration() {
        return tracklist.stream().mapToInt(Song::getDurationInSeconds).sum();
    }
}
