package com.joaopaulo.musicas.services;

import com.joaopaulo.musicas.entities.UserArtist;
import com.joaopaulo.musicas.dtos.request.ArtistSaveRequest;
import com.joaopaulo.musicas.dtos.response.UserArtistResponse;
import com.joaopaulo.musicas.exceptions.UnauthorizedException;
import com.joaopaulo.musicas.exceptions.UsuarioNaoEncontradoException;
import com.joaopaulo.musicas.repositories.UserArtistRepository;
import com.joaopaulo.musicas.repositories.UsuarioRepository;
import com.joaopaulo.musicas.security.UsuarioDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserArtistService {

    private final UserArtistRepository userArtistRepository;
    private final UsuarioRepository usuarioRepository;

    public UserArtist ResponseToEntity(UserArtistResponse response) {
        return UserArtist.builder()
                .id(response.id())
                .userId(response.userId())
                .artistId(response.artistId())
                .artistName(response.artistName())
                .capaUrl(response.capaUrl())
                .source(response.source())
                .dataAdicao(response.dataAdicao())
                .build();
    }

    public UserArtistResponse EntityToResponse(UserArtist entity) {
        return new UserArtistResponse(
                entity.getId(),
                entity.getUserId(),
                entity.getArtistId(),
                entity.getArtistName(),
                entity.getCapaUrl(),
                entity.getSource(),
                entity.getDataAdicao()
        );
    }

    public UserArtistResponse seguirArtista(ArtistSaveRequest request) {
        Long userId = getLoggedUserId();
        String artistId = request.getArtistId();

        if (artistId == null || artistId.isBlank() || artistId.equalsIgnoreCase("undefined")) {
            throw new IllegalArgumentException("ID do artista inválido");
        }

        if (!usuarioRepository.existsById(Objects.requireNonNull(userId))) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado");
        }

        Optional<UserArtist> existente = userArtistRepository.findByUserIdAndArtistId(userId, artistId);
        if (existente.isPresent()) {
            log.debug("Usuário {} já segue o artista {}", userId, artistId);
            return EntityToResponse(existente.get());
        }

        UserArtist userArtist = UserArtist.builder()
                .userId(userId)
                .artistId(artistId)
                .artistName(request.getArtistName())
                .capaUrl(request.getCapaUrl())
                .source(request.getSource())
                .dataAdicao(LocalDateTime.now())
                .build();

        UserArtist saved = userArtistRepository.save(userArtist);
        log.info("Usuário {} começou a seguir o artista {}", userId, request.getArtistName());
        return EntityToResponse(saved);
    }

    public void deixarDeSeguir(String artistId) {
        Long userId = getLoggedUserId();
        userArtistRepository.deleteByUserIdAndArtistId(userId, artistId);
        log.info("Usuário {} deixou de seguir o artista {}", userId, artistId);
    }

    public Page<UserArtistResponse> listarArtistas(Long userId, Pageable pageable) {
        if (!usuarioRepository.existsById(Objects.requireNonNull(userId))) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado");
        }

        Page<UserArtist> page = userArtistRepository.findByUserId(userId, pageable);
        return page.map(this::EntityToResponse);
    }

    public boolean verificarSeguimento(String artistId) {
        Long userId = getLoggedUserId();
        return userArtistRepository.existsByUserIdAndArtistId(userId, artistId);
    }

    public Long getLoggedUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioDetails details)) {
            throw new UnauthorizedException("Usuário não está autenticado");
        }
        return details.getId();
    }
}
