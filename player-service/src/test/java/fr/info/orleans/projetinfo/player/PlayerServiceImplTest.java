package fr.info.orleans.projetinfo.player;

import fr.info.orleans.projetinfo.player.config.CustomUserDetailsService;
import fr.info.orleans.projetinfo.player.dtos.LoginRequest;
import fr.info.orleans.projetinfo.player.dtos.LoginResponse;
import fr.info.orleans.projetinfo.player.dtos.PlayerDTO;
import fr.info.orleans.projetinfo.player.dtos.RegisterRequest;
import fr.info.orleans.projetinfo.player.jwt.JwtService;
import fr.info.orleans.projetinfo.player.model.Player;
import fr.info.orleans.projetinfo.player.repository.PlayerRepository;
import fr.info.orleans.projetinfo.player.services.impl.PlayerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PlayerServiceImplTest {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @InjectMocks
    private PlayerServiceImpl playerService;

    private Player joueurTest;

    @BeforeEach
    public void setUp() {
        joueurTest = new Player();
        joueurTest.setId(1L);
        joueurTest.setEmail("test@projet-skull.com");
        joueurTest.setMotDePasse("encodedPwd");
        joueurTest.setRole("USER");
        joueurTest.setBanni(false);
        joueurTest.setDateInscription(LocalDateTime.of(2026, 12, 1, 10, 0));
    }

    @Test
    // Doit retourner la liste des joueurs sous forme de DTO
    public void getAllPlayers_returnsList() {
        when(playerRepository.findAll()).thenReturn(List.of(joueurTest));

        List<PlayerDTO> result = playerService.getAllPlayers();

        assertEquals(1, result.size());
        assertEquals("test@projet-skull.com", result.get(0).getEmail());
    }

    @Test
    // Doit retourner le joueur correspondant à l'identifiant
    public void getPlayerById_found() {
        when(playerRepository.findById(1L)).thenReturn(Optional.of(joueurTest));

        PlayerDTO result = playerService.getPlayerById(1L);

        assertEquals(1L, result.getId());
        assertEquals("USER", result.getRole());
    }

    @Test
    // Doit lever une exception si le joueur est introuvable
    public void getPlayerById_notFound() {
        when(playerRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> playerService.getPlayerById(99L));
        assertTrue(ex.getMessage().contains("Joueur introuvable"));
    }

    @Test
    // Doit retourner le joueur correspondant à l'email
    public void getPlayerByEmail_found() {
        when(playerRepository.findByEmail("test@projet-skull.com")).thenReturn(Optional.of(joueurTest));

        PlayerDTO result = playerService.getPlayerByEmail("test@projet-skull.com");

        assertEquals(1L, result.getId());
    }

    @Test
    // Doit encoder le mot de passe et créer le joueur
    public void savePlayer_success() {
        RegisterRequest req = new RegisterRequest("test2@projet-skull.com", "secret123");
        when(playerRepository.existsByEmail("test2@projet-skull.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(playerRepository.save(any(Player.class))).thenAnswer(inv -> {
            Player p = inv.getArgument(0);
            p.setId(2L);
            return p;
        });

        PlayerDTO result = playerService.savePlayer(req);

        assertEquals(2L, result.getId());
        assertEquals("test2@projet-skull.com", result.getEmail());
        assertEquals("USER", result.getRole());
        assertFalse(result.getBanni());
        verify(passwordEncoder).encode("secret123");
    }

    @Test
    // Doit lever une exception si l'email existe déjà
    public void savePlayer_emailExists() {
        RegisterRequest req = new RegisterRequest("test@projet-skull.com", "secret123");
        when(playerRepository.existsByEmail("test@projet-skull.com")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> playerService.savePlayer(req));
        verify(playerRepository, never()).save(any());
    }

    @Test
    // Doit authentifier le joueur et retourner le token JWT
    public void loginPlayer_success() {
        LoginRequest req = new LoginRequest("test@projet-skull.com", "secret123");
        UserDetails userDetails = User.withUsername("test@projet-skull.com")
                .password("encodedPwd")
                .roles("USER")
                .build();

        when(customUserDetailsService.loadUserByUsername("test@projet-skull.com")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token-123");
        when(playerRepository.findByEmail("test@projet-skull.com")).thenReturn(Optional.of(joueurTest));

        LoginResponse response = playerService.loginPlayer(req);

        assertEquals("jwt-token-123", response.getToken());
        assertEquals("test@projet-skull.com", response.getPlayer().getEmail());
        verify(authenticationManager).authenticate(any());
    }

    @Test
    // Doit lever une exception si l'authentification échoue
    public void loginPlayer_invalidCredentials() {
        LoginRequest req = new LoginRequest("test@projet-skull.com", "mauvaisMdp");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new RuntimeException("Identifiants invalides"));

        assertThrows(RuntimeException.class, () -> playerService.loginPlayer(req));
        verifyNoInteractions(jwtService);
    }

    @Test
    // Doit passer le joueur en état banni
    public void banPlayer_success() {
        when(playerRepository.findById(1L)).thenReturn(Optional.of(joueurTest));

        playerService.banPlayer(1L);

        assertTrue(joueurTest.getBanni());
        verify(playerRepository).save(joueurTest);
    }

    @Test
    // Doit lever une exception si le joueur à bannir n'existe pas
    public void banPlayer_notFound() {
        when(playerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> playerService.banPlayer(99L));
        verify(playerRepository, never()).save(any());
    }

    @Test
    // Doit retirer le bannissement du joueur
    public void debanPlayer_success() {
        joueurTest.setBanni(true);
        when(playerRepository.findById(1L)).thenReturn(Optional.of(joueurTest));

        playerService.debanPlayer(1L);

        assertFalse(joueurTest.getBanni());
        verify(playerRepository).save(joueurTest);
    }

    @Test
    // Doit lever une exception si le joueur à débannir n'existe pas
    public void debanPlayer_notFound() {
        when(playerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> playerService.debanPlayer(99L));
        verify(playerRepository, never()).save(any());
    }
}