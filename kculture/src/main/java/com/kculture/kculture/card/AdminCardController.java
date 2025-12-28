package com.kculture.kculture.card;

import com.kculture.kculture.card.dto.CardAdminResponse;
import com.kculture.kculture.card.dto.CardAdminUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 관리자 전용 카드 관리 API
 * - URL: /api/admin/cards
 */
@RestController
@RequestMapping("/api/admin/cards")
@RequiredArgsConstructor
public class AdminCardController {

    private final CardService cardService;

    /**
     * 카드 전체 목록 (관리자용)
     */
    @GetMapping
    public ResponseEntity<List<CardAdminResponse>> listCardsForAdmin(
            @RequestParam("adminUserId") Long adminUserId
    ) {
        List<CardAdminResponse> cards = cardService.getCardsForAdmin(adminUserId);
        return ResponseEntity.ok(cards);
    }

    /**
     * 카드 수정 (관리자용)
     */
    @PutMapping("/{cardId}")
    public ResponseEntity<CardAdminResponse> updateCard(
            @PathVariable Long cardId,
            @RequestParam("adminUserId") Long adminUserId,
            @RequestBody CardAdminUpdateRequest request
    ) {
        CardAdminResponse updated =
                cardService.updateCardByAdmin(adminUserId, cardId, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * 카드 삭제 (관리자용)
     */
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long cardId,
            @RequestParam("adminUserId") Long adminUserId
    ) {
        cardService.deleteCardByAdmin(adminUserId, cardId);
        return ResponseEntity.noContent().build();
    }
}
