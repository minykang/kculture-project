package com.kculture.kculture.point;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;

    /** GET /api/points/{userId} → 현재 잔액 조회 */
    @GetMapping("/{userId}")
    public ResponseEntity<?> getBalance(@PathVariable Long userId) {
        Long balance = pointService.getBalance(userId);
        return ResponseEntity.ok(balance);
    }

    /** POST /api/points/add → 강제 포인트 적립 (테스트용) */
    @PostMapping("/add")
    public ResponseEntity<?> addPoints(
            @RequestParam Long userId,
            @RequestParam int delta,
            @RequestParam String reason
    ) {
        pointService.addPoints(userId, delta, reason, "MANUAL", null);
        return ResponseEntity.ok("포인트 적립 완료");
    }

    /** POST /api/points/deduct → 포인트 차감 (테스트용) */
    @PostMapping("/deduct")
    public ResponseEntity<?> deductPoints(
            @RequestParam Long userId,
            @RequestParam int delta,
            @RequestParam String reason
    ) {
        try {
            pointService.deductPoints(userId, delta, reason, "MANUAL", null);
            return ResponseEntity.ok("포인트 차감 완료");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
