package com.joaopaulo.musicas.dtos.request;

import com.joaopaulo.musicas.enums.MusicSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtistSaveRequest {
    private String artistId;
    private String artistName;
    private String capaUrl;
    private MusicSource source;
}
