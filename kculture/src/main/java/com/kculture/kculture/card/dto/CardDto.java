package com.kculture.kculture.card.dto;

import com.kculture.kculture.card.Card;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardDto {

    private String type;        // PLACE, FOOD, BEAUTY
    private String title;
    private String teaser;
    private String body;
    private BigDecimal lat;
    private BigDecimal lng;
    private String skinType;    // dry, oily, combo, sensitive, unknown
    private String imageUrl;

    public Card toEntity() {
        return Card.builder()
                .type(Card.CardType.valueOf(type))
                .title(title)
                .teaser(teaser)
                .body(body)
                .lat(lat)
                .lng(lng)
                .skinType(
                        (skinType != null && !skinType.isEmpty())
                                ? Card.SkinType.valueOf(skinType)
                                : null
                )
                .imageUrl(imageUrl)
                .build();
    }
}
