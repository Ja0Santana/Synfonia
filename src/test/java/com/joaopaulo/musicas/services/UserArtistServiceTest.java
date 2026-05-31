package com.joaopaulo.musicas.services;

import com.joaopaulo.musicas.entities.UserArtist;
import com.joaopaulo.musicas.dtos.request.ArtistSaveRequest;
import com.joaopaulo.musicas.dtos.response.UserArtistResponse;
import com.joaopaulo.musicas.enums.MusicSource;
import com.joaopaulo.musicas.exceptions.UnauthorizedException;
import com.joaopaulo.musicas.exceptions.UsuarioNaoEncontradoException;
import com.joaopaulo.musicas.repositories.UserArtistRepository;
import com.joaopaulo.musicas.repositories.UsuarioRepository;
import com.joaopaulo.musicas.security.UsuarioDetails;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserArtistServiceTest {

    @Mock
    private UserArtistRepository userArtistRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UserArtistService userArtistService;

    private UserArtist userArtist;
    private ArtistSaveRequest artistSaveRequest;

    @BeforeEach
    void setUp() {
        userArtist = UserArtist.builder()
                .id("mongo-id")
                .userId(1L)
                .artistId("spotify-id")
                .artistName("Artist Name")
                .capaUrl("http://image.com")
                .source(MusicSource.SPOTIFY)
                .dataAdicao(LocalDateTime.now())
                .build();

        artistSaveRequest = ArtistSaveRequest.builder()
                .artistId("spotify-id")
                .artistName("Artist Name")
                .capaUrl("http://image.com")
                .source(MusicSource.SPOTIFY)
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockSecurityContext(Long userId) {
        Authentication auth = mock(Authentication.class);
        UsuarioDetails details = mock(UsuarioDetails.class);
        lenient().when(details.getId()).thenReturn(userId);
        lenient().when(auth.getPrincipal()).thenReturn(details);

        SecurityContext securityContext = mock(SecurityContext.class);
        lenient().when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Deve seguir um artista com sucesso")
    void deveSeguirArtistaComSucesso() {
        mockSecurityContext(1L);
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(userArtistRepository.findByUserIdAndArtistId(1L, "spotify-id")).thenReturn(Optional.empty());
        when(userArtistRepository.save(any(UserArtist.class))).thenReturn(userArtist);

        UserArtistResponse response = userArtistService.seguirArtista(artistSaveRequest);

        assertThat(response).isNotNull();
        assertThat(response.artistName()).isEqualTo("Artist Name");
        assertThat(response.artistId()).isEqualTo("spotify-id");
        verify(userArtistRepository, times(1)).save(any(UserArtist.class));
    }

    @Test
    @DisplayName("Deve retornar existente se o usuário já estiver seguindo o artista")
    void deveRetornarExistenteSeJaSeguindo() {
        mockSecurityContext(1L);
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(userArtistRepository.findByUserIdAndArtistId(1L, "spotify-id")).thenReturn(Optional.of(userArtist));

        UserArtistResponse response = userArtistService.seguirArtista(artistSaveRequest);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo("mongo-id");
        verify(userArtistRepository, never()).save(any(UserArtist.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao seguir artista se o usuário não for encontrado")
    void deveLancarExcecaoQuandoUsuarioNaoExiste() {
        mockSecurityContext(1L);
        when(usuarioRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> userArtistService.seguirArtista(artistSaveRequest))
                .isInstanceOf(UsuarioNaoEncontradoException.class)
                .hasMessage("Usuário não encontrado");

        verify(userArtistRepository, never()).save(any(UserArtist.class));
    }

    @Test
    @DisplayName("Deve lançar exceção se tentar seguir com ID de artista inválido")
    void deveLancarExcecaoComArtistIdInvalido() {
        mockSecurityContext(1L);
        artistSaveRequest.setArtistId(null);

        assertThatThrownBy(() -> userArtistService.seguirArtista(artistSaveRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ID do artista inválido");
    }

    @Test
    @DisplayName("Deve deixar de seguir um artista com sucesso")
    void deveDeixarDeSeguirComSucesso() {
        mockSecurityContext(1L);

        userArtistService.deixarDeSeguir("spotify-id");

        verify(userArtistRepository, times(1)).deleteByUserIdAndArtistId(1L, "spotify-id");
    }

    @Test
    @DisplayName("Deve listar os artistas seguidos com paginação")
    void deveListarArtistasComSucesso() {
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        Pageable pageable = PageRequest.of(0, 10);
        Page<UserArtist> page = new PageImpl<>(List.of(userArtist));
        when(userArtistRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<UserArtistResponse> result = userArtistService.listarArtistas(1L, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).artistName()).isEqualTo("Artist Name");
    }

    @Test
    @DisplayName("Deve verificar se está seguindo um artista retornando verdadeiro")
    void deveRetornarVerdadeiroAoVerificarSeguimento() {
        mockSecurityContext(1L);
        when(userArtistRepository.existsByUserIdAndArtistId(1L, "spotify-id")).thenReturn(true);

        boolean result = userArtistService.verificarSeguimento("spotify-id");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Deve lançar exceção de autorização se o Security Context estiver nulo")
    void deveLancarExcecaoDeAutorizacao() {
        assertThatThrownBy(() -> userArtistService.verificarSeguimento("spotify-id"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Usuário não está autenticado");
    }
}
