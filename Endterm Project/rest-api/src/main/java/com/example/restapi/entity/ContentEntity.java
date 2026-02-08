package com.example.restapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "content")
public class ContentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private String author;
    private String text;
    private String mediaUrl;
    private String mediaType;
    private int likes = 0;

    public ContentEntity() {}
    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
}