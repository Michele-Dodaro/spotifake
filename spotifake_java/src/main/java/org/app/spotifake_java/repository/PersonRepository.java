package org.app.spotifake_java.repository;

import org.app.spotifake_java.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    Person findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT p FROM Person p " +
            "LEFT JOIN Album a ON a.person = p " +
            "GROUP BY p " +
            "ORDER BY COUNT(a) DESC")
    List<Person> findAllByAlbums();
}

