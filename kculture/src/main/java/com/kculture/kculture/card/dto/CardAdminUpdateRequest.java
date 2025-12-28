package com.kculture.kculture.card.dto;

import lombok.Data;

/** 관리자 카드 수정 요청 DTO (null인 필드는 수정 안 함) */
@Data
public class CardAdminUpdateRequest {

    private String title;
    private String teaser;
    private String body;
    private String type;       // "PLACE" / "FOOD" / "BEAUTY"
    private String skinType;   // "DRY" / "OILY" / ...
    private String imageUrl;
}
