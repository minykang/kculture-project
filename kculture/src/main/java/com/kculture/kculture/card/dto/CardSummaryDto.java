package com.kculture.kculture.card.dto;

import com.kculture.kculture.card.Card;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CardSummaryDto {

    private Long id;
    private String title;
    private String imageUrl;
    private String type;      // PLACE / FOOD / BEAUTY (enum name)
    private String skinType;  // enum name
    private BigDecimal lat;
    private BigDecimal lng;
    private boolean mine;      // 내가 쓴 카드인지
    private boolean unlocked;  // 내가 볼 수 있는 카드인지 (언락 or 내 카드)
    private String previewBody; // 본문 일부 (락 걸려도 살짝 보여줄 용도)
    private LocalDateTime createdAt;

    public CardSummaryDto() {}

    public CardSummaryDto(Long id, String title, String imageUrl,
                          String type, String skinType,
                          BigDecimal lat, BigDecimal lng,
                          boolean mine, boolean unlocked,
                          String previewBody, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.type = type;
        this.skinType = skinType;
        this.lat = lat;
        this.lng = lng;
        this.mine = mine;
        this.unlocked = unlocked;
        this.previewBody = previewBody;
        this.createdAt = createdAt;
    }

    public static CardSummaryDto from(Card card, Long viewerId, boolean unlocked) {
        boolean mine = card.getAuthor() != null
                && card.getAuthor().getId().equals(viewerId);

        String body = card.getBody();
        String preview = (body == null) ? "" :
                (body.length() > 50 ? body.substring(0, 50) + "..." : body);

        return new CardSummaryDto(
                card.getId(),
                card.getTitle(),
                card.getImageUrl(),
                card.getType() != null ? card.getType().name() : null,
                card.getSkinType() != null ? card.getSkinType().name() : null,
                card.getLat(),
                card.getLng(),
                mine,
                unlocked || mine,
                preview,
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

    public String getImageUrl() {
        return imageUrl;
    }

    public String getType() {
        return type;
    }

    public String getSkinType() {
        return skinType;
    }

    public BigDecimal getLat() {
        return lat;
    }

    public BigDecimal getLng() {
        return lng;
    }

    public boolean isMine() {
        return mine;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public String getPreviewBody() {
        return previewBody;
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

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setSkinType(String skinType) {
        this.skinType = skinType;
    }

    public void setLat(BigDecimal lat) {
        this.lat = lat;
    }

    public void setLng(BigDecimal lng) {
        this.lng = lng;
    }

    public void setMine(boolean mine) {
        this.mine = mine;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public void setPreviewBody(String previewBody) {
        this.previewBody = previewBody;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
