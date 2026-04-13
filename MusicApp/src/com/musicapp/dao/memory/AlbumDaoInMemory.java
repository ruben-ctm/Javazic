package com.musicapp.dao.memory;

import com.musicapp.dao.Dao;
import com.musicapp.model.entity.Album;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AlbumDaoInMemory implements Dao<Album, UUID> {
    private List<Album> albums;

    public AlbumDaoInMemory(List<Album> albums) {
        this.albums = albums;
    }

    @Override
    public Album create(Album entity) {
        albums.add(entity);
        return entity;
    }

    @Override
    public Optional<Album> findById(UUID id) {
        return albums.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public List<Album> findAll() {
        return new ArrayList<>(albums);
    }

    @Override
    public Album update(Album entity) {
        return entity;
    }

    @Override
    public void delete(UUID id) {
        albums.removeIf(a -> a.getId().equals(id));
    }
}
