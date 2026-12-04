package org.app.spotifake_java.repository;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {

    Album findByName(String name);
    List<Album> findByPerson(Person person);

    List<Album> findAll();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Album a WHERE a.id = :id")
    Optional<Album> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT a FROM Album a " +
            "JOIN Song s ON s.album = a " +
            "WHERE s.genre = :genre")
    List<Album> findByGenre(@Param("genre") Genre genre);

}
