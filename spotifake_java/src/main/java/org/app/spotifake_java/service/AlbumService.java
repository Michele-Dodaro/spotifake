package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.repository.AlbumRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlbumService {
    private final AlbumRepository albumRepository;

    public AlbumService(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

    @Transactional(readOnly = true)
    public List<Album> findAll() {
        return albumRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Album> findByPerson(Person person) {
        return albumRepository.findByPerson(person);
    }

    @Transactional(readOnly = true)
    public Album findByName(String name) {
        return albumRepository.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<Album> findByGenre(Genre genre) {
        return albumRepository.findByGenre(genre);
    }

    @Transactional
    public Album newAlbum(Album album) {
        return albumRepository.save(album);
    }
    @Transactional
    public void deleteAlbum(Album album) {
        albumRepository.delete(album);
    }
}