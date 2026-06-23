package com.example.it211_session20_bt2;

import com.example.it211_session20_bt2.controller.AuthController;
import com.example.it211_session20_bt2.dto.ArtworkDTO;
import com.example.it211_session20_bt2.entity.Account;
import com.example.it211_session20_bt2.entity.Artwork;
import com.example.it211_session20_bt2.entity.Role;
import com.example.it211_session20_bt2.repository.AccountRepository;
import com.example.it211_session20_bt2.repository.ArtworkRepository;
import com.example.it211_session20_bt2.repository.RoleRepository;
import com.example.it211_session20_bt2.service.ArtworkService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = It211Session20Bt2Application.class)
public class AuthIntegrationTest {

    @Autowired
    private AuthController authController;

    @Autowired
    private ArtworkService artworkService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ArtworkRepository artworkRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    @BeforeEach
    public void setup() {
        artworkRepository.deleteAll();
        accountRepository.deleteAll();
        roleRepository.deleteAll();

        Role adminRole = new Role("ROLE_ADMIN");
        adminRole = roleRepository.save(adminRole);

        Role artistRole = new Role("ROLE_ARTIST");
        artistRole = roleRepository.save(artistRole);

        Account admin = new Account();
        admin.setUsername("admintest");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setActive(true);
        admin.setRoles(Set.of(adminRole));
        accountRepository.save(admin);

        Account artist1 = new Account();
        artist1.setUsername("artist1test");
        artist1.setPassword(passwordEncoder.encode("artist123"));
        artist1.setActive(true);
        artist1.setRoles(Set.of(artistRole));
        accountRepository.save(artist1);

        Account artist2 = new Account();
        artist2.setUsername("artist2test");
        artist2.setPassword(passwordEncoder.encode("artist123"));
        artist2.setActive(true);
        artist2.setRoles(Set.of(artistRole));
        accountRepository.save(artist2);

        artworkRepository.save(new Artwork("Starry Night", "Classic painting", true, artist1));
        artworkRepository.save(new Artwork("Sunflowers", "Vibrant sunflower painting", false, artist1));
        artworkRepository.save(new Artwork("The Scream", "Expressionist masterpiece", true, artist2));
        artworkRepository.save(new Artwork("Mona Lisa", "Renowned portrait", false, artist2));
    }

    private void authenticateAs(String username) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testAuthenticationAndRoleBasedFiltering() {
        Map<String, String> loginRequest = Map.of(
                "username", "artist1test",
                "password", "artist123"
        );

        ResponseEntity<?> loginResponse = authController.login(loginRequest);
        assertEquals(200, loginResponse.getStatusCode().value());

        Map<String, String> tokens = (Map<String, String>) loginResponse.getBody();
        assertNotNull(tokens);
        String accessToken = tokens.get("accessToken");
        String refreshToken = tokens.get("refreshToken");
        assertNotNull(accessToken);
        assertNotNull(refreshToken);

        authenticateAs("admintest");
        List<ArtworkDTO> adminArtworks = artworkService.getArtworks();
        assertEquals(4, adminArtworks.size());

        authenticateAs("artist1test");
        List<ArtworkDTO> artist1Artworks = artworkService.getArtworks();
        assertEquals(3, artist1Artworks.size());
        boolean hasMonaLisa1 = artist1Artworks.stream().anyMatch(a -> a.getTitle().equals("Mona Lisa"));
        assertFalse(hasMonaLisa1);

        authenticateAs("artist2test");
        List<ArtworkDTO> artist2Artworks = artworkService.getArtworks();
        assertEquals(3, artist2Artworks.size());
        boolean hasSunflowers2 = artist2Artworks.stream().anyMatch(a -> a.getTitle().equals("Sunflowers"));
        assertFalse(hasSunflowers2);

        authenticateAs("artist1test");
        ResponseEntity<?> logoutResponse = authController.logout("Bearer " + accessToken);
        assertEquals(200, logoutResponse.getStatusCode().value());

        ResponseEntity<?> secondLogoutResponse = authController.logout("Bearer " + accessToken);
        assertEquals(400, secondLogoutResponse.getStatusCode().value());
    }
}
