package com.kculture.kculture.card.dto;

import com.kculture.kculture.card.Card;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CardDetailDto {

    private Long id;
    private String title;
    private String body;
    private String imageUrl;
    private String type;          // PLACE / FOOD / BEAUTY (enum name)
    private String skinType;      // enum name
    private BigDecimal latitude;  // Card.lat
    private BigDecimal longitude; // Card.lng
    private boolean mine;
    private boolean unlocked;
    private Long authorId;
    private String authorNickname;   // User.displayName
    private LocalDateTime createdAt;

    public CardDetailDto() {}

    public CardDetailDto(Long id, String title, String body, String imageUrl,
                         String type, String skinType,
                         BigDecimal latitude, BigDecimal longitude,
                         boolean mine, boolean unlocked,
                         Long authorId, String authorNickname,
                         LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.imageUrl = imageUrl;
        this.type = type;
        this.skinType = skinType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.mine = mine;
        this.unlocked = unlocked;
        this.authorId = authorId;
        this.authorNickname = authorNickname;
        this.createdAt = createdAt;
    }

    public static CardDetailDto from(Card card, Long viewerId, boolean unlocked) {
        boolean mine = card.getAuthor() != null
                && card.getAuthor().getId().equals(viewerId);

        Long authorId = card.getAuthor() != null ? card.getAuthor().getId() : null;
        String nick = card.getAuthor() != null ? card.getAuthor().getDisplayName() : null;

        return new CardDetailDto(
                card.getId(),
                card.getTitle(),
                card.getBody(),
                card.getImageUrl(),
                card.getType() != null ? card.getType().name() : null,
                card.getSkinType() != null ? card.getSkinType().name() : null,
                card.getLat(),
                card.getLng(),
                mine,
                unlocked || mine,
                authorId,
                nick,
                card.getCreatedAt()
        );
    }

    // ===== getter / setter =====

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getType() {
        return type;
    }

    public String getSkinType() {
        return skinType;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public boolean isMine() {
        return mine;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public String getAuthorNickname() {
        return authorNickname;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setSkinType(String skinType) {
        this.skinType = skinType;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public void setMine(boolean mine) {
        this.mine = mine;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public void setAuthorNickname(String authorNickname) {
        this.authorNickname = authorNickname;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
