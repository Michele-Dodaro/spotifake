package org.app.spotifake_java.repository;

import org.app.spotifake_java.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GenreRepository extends JpaRepository<Genre, String> {
    List<Genre> findAll();
    List<Genre> findByName(String name);

    void deleteByName(String name);
}
