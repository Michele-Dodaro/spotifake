package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GenreService {
    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Transactional(readOnly = true)
    public List<Genre> findAll() {
        return genreRepository.findAll();
    }
    @Transactional
    public Genre save(Genre genre) {
        return genreRepository.save(genre);
    }
    @Transactional
    public void deleteByName(String name) {
        genreRepository.deleteByName(name);
    }
}
