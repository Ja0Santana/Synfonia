package com.joaopaulo.musicas.entities;

import com.joaopaulo.musicas.enums.MusicSource;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "user_artists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserArtist {

    @Id
    private String id;

    @Indexed
    private Long userId;

    @Indexed
    private String artistId;

    @Indexed
    private String artistName;

    private String capaUrl;

    @Indexed
    private MusicSource source;

    private LocalDateTime dataAdicao;
}
