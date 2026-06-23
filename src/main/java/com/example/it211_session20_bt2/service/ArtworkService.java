package com.example.it211_session20_bt2.service;

import com.example.it211_session20_bt2.dto.ArtworkDTO;
import com.example.it211_session20_bt2.entity.Artwork;
import com.example.it211_session20_bt2.repository.ArtworkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ArtworkService {

    @Autowired
    private ArtworkRepository artworkRepository;

    public List<ArtworkDTO> getArtworks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new SecurityException("Unauthorized");
        }

        String username = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isArtist = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ARTIST"));

        List<Artwork> allArtworks = artworkRepository.findAll();

        return allArtworks.stream()
                .filter(art -> {
                    if (isAdmin) {
                        return true;
                    }
                    if (isArtist) {
                        return art.isPublished() || art.getOwner().getUsername().equals(username);
                    }
                    return art.isPublished();
                })
                .map(art -> new ArtworkDTO(art.getId(), art.getTitle(), art.getDescription(), art.isPublished(), art.getOwner().getUsername()))
                .toList();
    }
}
