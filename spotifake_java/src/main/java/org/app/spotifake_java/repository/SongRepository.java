package org.app.spotifake_java.repository;

import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.lang.ScopedValue;
import java.util.List;
import java.util.UUID;

@Repository
public interface SongRepository extends JpaRepository<Song, String> {

    Song findByName(String name);

    List<Song> findAll();

    List<Song> findByGenre(Genre genre);

    Object findById(UUID id);
}
