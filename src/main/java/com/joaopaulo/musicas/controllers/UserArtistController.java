package com.joaopaulo.musicas.controllers;

import com.joaopaulo.musicas.dtos.request.ArtistSaveRequest;
import com.joaopaulo.musicas.dtos.response.UserArtistResponse;
import com.joaopaulo.musicas.services.UserArtistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me/artists")
@RequiredArgsConstructor
@Tag(name = "Gerenciamento de Artistas Salvos", description = "Endpoints para seguir e listar artistas no perfil")
public class UserArtistController {

    private final UserArtistService userArtistService;

    @Operation(summary = "Seguir um artista no perfil do usuário logado")
    @PostMapping
    public ResponseEntity<UserArtistResponse> seguirArtista(@RequestBody ArtistSaveRequest request) {
        UserArtistResponse response = userArtistService.seguirArtista(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Deixar de seguir um artista no perfil do usuário logado")
    @DeleteMapping("/{artistId}")
    public ResponseEntity<Void> deixarDeSeguir(@PathVariable("artistId") String artistId) {
        userArtistService.deixarDeSeguir(artistId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar artistas seguidos pelo usuário logado")
    @GetMapping
    public ResponseEntity<Page<UserArtistResponse>> listarArtistas(
            @PageableDefault(size = 50, sort = "dataAdicao", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        Long userId = userArtistService.getLoggedUserId();
        Page<UserArtistResponse> artistas = userArtistService.listarArtistas(userId, pageable);
        return ResponseEntity.ok(artistas);
    }

    @Operation(summary = "Verificar se um artista específico está sendo seguido")
    @GetMapping("/{artistId}/status")
    public ResponseEntity<Boolean> verificarSeguimento(@PathVariable("artistId") String artistId) {
        boolean seguindo = userArtistService.verificarSeguimento(artistId);
        return ResponseEntity.ok(seguindo);
    }
}
