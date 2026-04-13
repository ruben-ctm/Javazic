package com.musicapp.model.service;

import com.musicapp.model.entity.Playlist;
import com.musicapp.model.entity.Song;
import com.musicapp.model.entity.StandardUser;
import com.musicapp.model.enums.PlaylistVisibility;
import java.util.List;
import java.util.stream.Collectors;

public class PlaylistService {

    public Playlist createPlaylist(String name, PlaylistVisibility visibility, StandardUser owner) {
        Playlist playlist = new Playlist(name, visibility, owner);
        owner.addPlaylist(playlist);
        return playlist;
    }

    public void addSongToPlaylist(Playlist playlist, Song song, StandardUser currentUser) {
        if (!playlist.getOwner().equals(currentUser)) {
            throw new SecurityException("Vous n'êtes pas le propriétaire de cette playlist.");
        }
        playlist.addSong(song);
    }

    public void removeSongFromPlaylist(Playlist playlist, Song song, StandardUser currentUser) {
        if (!playlist.getOwner().equals(currentUser)) {
            throw new SecurityException("Vous n'êtes pas le propriétaire de cette playlist.");
        }
        playlist.removeSong(song);
    }

    public List<Playlist> getPublicPlaylists(List<StandardUser> allUsers) {
        return allUsers.stream()
                .flatMap(u -> u.getPlaylists().stream())
                .filter(p -> p.getVisibility() == PlaylistVisibility.PUBLIC)
                .collect(Collectors.toList());
    }
}
