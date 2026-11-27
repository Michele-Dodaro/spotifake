package org.app.spotifake_java.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "person")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(name = "username")
        private String username;

     @Column(name = "password")
        private String password;

     @Enumerated(EnumType.STRING)
        @Column(name = "role")
            private Role role;
}
