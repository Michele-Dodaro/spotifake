package org.app.spotifake_java.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Duration;
import java.util.UUID;

@Entity
@Table(name = "song")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "song_url")
    private String songUrl;

    @Column(name = "duration", columnDefinition = "interval")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.INTERVAL_SECOND)
    private Duration duration;

    @ManyToOne
    @JoinColumn(name = "id_album")
    private Album album;

    @ManyToOne
    @JoinColumn(name = "id_genre")
    private Genre genre;
}

