package com.musicapp.dao.memory;

import com.musicapp.dao.Dao;
import com.musicapp.model.entity.Artist;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ArtistDaoInMemory implements Dao<Artist, UUID> {
    private List<Artist> artists;

    public ArtistDaoInMemory(List<Artist> artists) {
        this.artists = artists;
    }

    @Override
    public Artist create(Artist entity) {
        artists.add(entity);
        return entity;
    }

    @Override
    public Optional<Artist> findById(UUID id) {
        return artists.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public List<Artist> findAll() {
        return new ArrayList<>(artists);
    }

    @Override
    public Artist update(Artist entity) {
        return entity;
    }

    @Override
    public void delete(UUID id) {
        artists.removeIf(a -> a.getId().equals(id));
    }
}
