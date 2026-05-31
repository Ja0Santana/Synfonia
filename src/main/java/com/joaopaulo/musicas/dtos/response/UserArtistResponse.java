package com.joaopaulo.musicas.dtos.response;

import com.joaopaulo.musicas.enums.MusicSource;
import java.time.LocalDateTime;

public record UserArtistResponse(
        String id,
        Long userId,
        String artistId,
        String artistName,
        String capaUrl,
        MusicSource source,
        LocalDateTime dataAdicao
) {}
