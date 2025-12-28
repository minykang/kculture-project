package com.kculture.kculture.point;

import com.kculture.kculture.user.User;
import com.kculture.kculture.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointService {

    private final PointLedgerRepository pointLedgerRepository;
    private final UserRepository userRepository;

    /** 포인트 적립 (양수 delta) */
    @Transactional
    public void addPoints(Long userId, int delta, String reason, String refType, Long refId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        PointLedger ledger = PointLedger.builder()
                .user(user)
                .delta(delta)
                .reason(reason)
                .refType(refType)
                .refId(refId)
                .build();

        pointLedgerRepository.save(ledger);
    }

    /** 포인트 차감 (음수 delta) */
    @Transactional
    public void deductPoints(Long userId, int delta, String reason, String refType, Long refId) {
        if (delta <= 0) throw new IllegalArgumentException("delta must be positive");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Long current = pointLedgerRepository.getUserBalance(user);
        if (current < delta) {
            throw new IllegalStateException("Insufficient points");
        }

        PointLedger ledger = PointLedger.builder()
                .user(user)
                .delta(-delta)
                .reason(reason)
                .refType(refType)
                .refId(refId)
                .build();

        pointLedgerRepository.save(ledger);
    }

    /** 현재 포인트 잔액 조회 */
    public Long getBalance(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return pointLedgerRepository.getUserBalance(user);
    }
}
