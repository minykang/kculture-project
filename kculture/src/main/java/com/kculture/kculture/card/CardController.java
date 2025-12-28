package com.kculture.kculture.card;

import com.kculture.kculture.card.dto.CardDetailDto;
import com.kculture.kculture.card.dto.CardDto;
import com.kculture.kculture.card.dto.CardSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    // ===== 카드 생성 =====
    @PostMapping
    public ResponseEntity<?> createCard(
            @RequestParam("userId") Long userId,
            @RequestBody CardDto dto
    ) {
        try {
            Card saved = cardService.createCard(userId, dto);
            CardDetailDto response = CardDetailDto.from(saved, userId, true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ===== 카드 리스트 조회 =====
    @GetMapping
    public ResponseEntity<List<CardSummaryDto>> listCards(
            @RequestParam("viewerId") Long viewerId
    ) {
        List<CardSummaryDto> cards = cardService.getCardsForViewer(viewerId);
        return ResponseEntity.ok(cards);
    }

    // ===== 카드 상세 조회 =====
    @GetMapping("/{cardId}")
    public ResponseEntity<CardDetailDto> getCard(
            @PathVariable Long cardId,
            @RequestParam("viewerId") Long viewerId
    ) {
        CardDetailDto dto = cardService.getCardDetail(viewerId, cardId);
        return ResponseEntity.ok(dto);
    }
}
