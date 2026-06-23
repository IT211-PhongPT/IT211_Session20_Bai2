package com.example.it211_session20_bt2.config;

import com.example.it211_session20_bt2.entity.Account;
import com.example.it211_session20_bt2.entity.Artwork;
import com.example.it211_session20_bt2.entity.Role;
import com.example.it211_session20_bt2.repository.AccountRepository;
import com.example.it211_session20_bt2.repository.ArtworkRepository;
import com.example.it211_session20_bt2.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ArtworkRepository artworkRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            Role adminRole = new Role("ROLE_ADMIN");
            roleRepository.save(adminRole);

            Role artistRole = new Role("ROLE_ARTIST");
            roleRepository.save(artistRole);

            Account admin = new Account();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setActive(true);
            admin.setRoles(Set.of(adminRole));
            accountRepository.save(admin);

            Account artist1 = new Account();
            artist1.setUsername("artist1");
            artist1.setPassword(passwordEncoder.encode("artist123"));
            artist1.setActive(true);
            artist1.setRoles(Set.of(artistRole));
            accountRepository.save(artist1);

            Account artist2 = new Account();
            artist2.setUsername("artist2");
            artist2.setPassword(passwordEncoder.encode("artist123"));
            artist2.setActive(true);
            artist2.setRoles(Set.of(artistRole));
            accountRepository.save(artist2);

            artworkRepository.save(new Artwork("Starry Night", "Classic painting", true, artist1));
            artworkRepository.save(new Artwork("Sunflowers", "Vibrant sunflower painting", false, artist1));
            artworkRepository.save(new Artwork("The Scream", "Expressionist masterpiece", true, artist2));
            artworkRepository.save(new Artwork("Mona Lisa", "Renowned portrait", false, artist2));
        }
    }
}
