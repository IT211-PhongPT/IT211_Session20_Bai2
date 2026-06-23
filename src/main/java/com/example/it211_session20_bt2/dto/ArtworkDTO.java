package com.example.it211_session20_bt2.dto;

public class ArtworkDTO {

    private Long id;
    private String title;
    private String description;
    private boolean published;
    private String ownerUsername;

    public ArtworkDTO() {}

    public ArtworkDTO(Long id, String title, String description, boolean published, String ownerUsername) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.published = published;
        this.ownerUsername = ownerUsername;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }
}
