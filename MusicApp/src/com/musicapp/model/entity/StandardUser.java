package com.musicapp.model.entity;

import com.musicapp.model.enums.Role;
import java.util.ArrayList;
import java.util.List;

public class StandardUser extends User {
    private static final long serialVersionUID = 1L;
    private List<Playlist> playlists;

    public StandardUser(String username, String password) {
        super(username, password, Role.STANDARD);
        this.playlists = new ArrayList<>();
    }

    public List<Playlist> getPlaylists() {
        return playlists;
    }

    public void addPlaylist(Playlist playlist) {
        if (!this.playlists.contains(playlist)) {
            this.playlists.add(playlist);
        }
    }

    public void removePlaylist(Playlist playlist) {
        this.playlists.remove(playlist);
    }
}
