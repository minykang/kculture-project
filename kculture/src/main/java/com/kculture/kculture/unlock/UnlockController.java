package com.kculture.kculture.unlock;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/unlocks")
@RequiredArgsConstructor
public class UnlockController {

    private final UnlockService unlockService;

    /** POST /api/unlocks?userId=1&cardId=10&cost=3 */
    @PostMapping
    public ResponseEntity<?> unlockCard(
            @RequestParam Long userId,
            @RequestParam Long cardId,
            @RequestParam(defaultValue = "3") int cost
    ) {
        try {
            unlockService.unlockCard(userId, cardId, cost);
            return ResponseEntity.ok("카드 잠금 해제 완료 (" + cost + " 포인트 차감)");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    /** GET /api/unlocks/check?userId=1&cardId=10 */
    @GetMapping("/check")
    public ResponseEntity<?> checkUnlocked(
            @RequestParam Long userId,
            @RequestParam Long cardId
    ) {
        boolean unlocked = unlockService.isUnlocked(userId, cardId);
        return ResponseEntity.ok(unlocked);
    }
}
