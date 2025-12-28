package com.kculture.kculture.card.dto;

import com.kculture.kculture.card.Card;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CardAdminResponse {

    private Long id;
    private String type;       // PLACE / FOOD / BEAUTY
    private String title;
    private String teaser;
    private String body;
    private String skinType;   // DRY / OILY / ...
    private String imageUrl;

    private Long authorId;
    private String authorName;
    private String authorEmail;

    private LocalDateTime createdAt;

    public static CardAdminResponse from(Card card) {
        return CardAdminResponse.builder()
                .id(card.getId())
                .type(card.getType() != null ? card.getType().name() : null)
                .title(card.getTitle())
                .teaser(card.getTeaser())
                .body(card.getBody())
                .skinType(card.getSkinType() != null ? card.getSkinType().name() : null)
                .imageUrl(card.getImageUrl())
                .authorId(card.getAuthor() != null ? card.getAuthor().getId() : null)
                .authorName(card.getAuthor() != null ? card.getAuthor().getDisplayName() : null)
                .authorEmail(card.getAuthor() != null ? card.getAuthor().getEmail() : null)
                .createdAt(card.getCreatedAt())
                .build();
    }
}
