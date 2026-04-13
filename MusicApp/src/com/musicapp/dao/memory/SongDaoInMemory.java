package com.musicapp.dao.memory;

import com.musicapp.dao.Dao;
import com.musicapp.model.entity.Song;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SongDaoInMemory implements Dao<Song, UUID> {
    private List<Song> songs;

    public SongDaoInMemory(List<Song> songs) {
        this.songs = songs;
    }

    @Override
    public Song create(Song entity) {
        songs.add(entity);
        return entity;
    }

    @Override
    public Optional<Song> findById(UUID id) {
        return songs.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    @Override
    public List<Song> findAll() {
        return new ArrayList<>(songs);
    }

    @Override
    public Song update(Song entity) {
        for (int i = 0; i < songs.size(); i++) {
            if (songs.get(i).getId().equals(entity.getId())) {
                songs.set(i, entity);
                break;
            }
        }
        return entity;
    }

    @Override
    public void delete(UUID id) {
        songs.removeIf(s -> s.getId().equals(id));
    }
}
