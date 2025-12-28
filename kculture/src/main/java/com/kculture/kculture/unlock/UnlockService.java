package com.kculture.kculture.unlock;

import com.kculture.kculture.card.Card;
import com.kculture.kculture.card.CardRepository;
import com.kculture.kculture.point.PointService;
import com.kculture.kculture.user.User;
import com.kculture.kculture.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UnlockService {

    private final UnlockRepository unlockRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final PointService pointService;

    /** 카드 잠금 해제: 포인트 차감 후 unlock 기록 */
    @Transactional
    public void unlockCard(Long userId, Long cardId, int cost) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));

        // 이미 해제된 카드인지 체크
        if (unlockRepository.existsByUserAndCard(user, card)) {
            throw new IllegalStateException("이미 잠금 해제된 카드입니다.");
        }

        // 포인트 차감
        pointService.deductPoints(userId, cost, "CARD_UNLOCK", "CARD", cardId);

        // 해제 기록 저장
        Unlock unlock = Unlock.builder()
                .id(new UnlockId(userId, cardId))
                .user(user)
                .card(card)
                .build();

        unlockRepository.save(unlock);
    }

    /** 특정 유저가 카드를 해제했는지 여부 */
    public boolean isUnlocked(Long userId, Long cardId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        return unlockRepository.existsByUserAndCard(user, card);
    }

    public void deleteAllByCardId(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        unlockRepository.deleteByCard(card);
    }
}
