package com.kculture.kculture.card;

import com.kculture.kculture.card.dto.CardDetailDto;
import com.kculture.kculture.card.dto.CardDto;
import com.kculture.kculture.card.dto.CardSummaryDto;
import com.kculture.kculture.point.PointLedger;
import com.kculture.kculture.point.PointLedgerRepository;
import com.kculture.kculture.unlock.UnlockService;
import com.kculture.kculture.user.User;
import com.kculture.kculture.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.kculture.kculture.card.dto.CardAdminResponse;
import com.kculture.kculture.card.dto.CardAdminUpdateRequest;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final PointLedgerRepository pointLedgerRepository;
    private final UnlockService unlockService;

    /**
     * 카드 생성 + 이미지 여부에 따른 포인트 적립
     */
    @Transactional
    public Card createCard(Long userId, CardDto dto) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // 카드 엔티티 생성
        Card card = dto.toEntity();
        card.setAuthor(author);

        // 저장
        Card saved = cardRepository.save(card);

        // 포인트 계산 (이미지 있으면 5, 없으면 1)
        int delta = (dto.getImageUrl() != null && !dto.getImageUrl().isEmpty()) ? 5 : 1;

        // 포인트 적립
        PointLedger ledger = PointLedger.builder()
                .user(author)
                .delta(delta)
                .reason("CARD_CREATE")
                .refType("CARD")
                .refId(saved.getId())
                .build();

        pointLedgerRepository.save(ledger);

        return saved;
    }

    /**
     * 카드 리스트 조회
     * - createdAt 기준 내림차순 정렬
     * - viewerId 기준으로 mine / unlocked 여부 계산
     */
    @Transactional
    public List<CardSummaryDto> getCardsForViewer(Long viewerId) {
        List<Card> cards = cardRepository.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return cards.stream()
                .map(card -> {
                    boolean mine = card.getAuthor() != null
                            && card.getAuthor().getId().equals(viewerId);

                    boolean unlocked = mine
                            || unlockService.isUnlocked(viewerId, card.getId());

                    return CardSummaryDto.from(card, viewerId, unlocked);
                })
                .collect(Collectors.toList());
    }

    /**
     * 카드 상세 조회
     * - 내 카드거나 이미 unlock 한 카드만 전체 내용 조회 가능
     * - 아니면 403 에러
     */
    @Transactional
    public CardDetailDto getCardDetail(Long viewerId, Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));

        boolean mine = card.getAuthor() != null
                && card.getAuthor().getId().equals(viewerId);

        boolean unlocked = mine || unlockService.isUnlocked(viewerId, cardId);

        if (!unlocked) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "이 카드는 잠금 상태입니다. 포인트를 사용해 열람하세요."
            );
        }

        return CardDetailDto.from(card, viewerId, true);
    }
    /** adminUserId가 진짜 관리자 계정인지 검증 */
    private User getAdminOrThrow(Long adminUserId) {
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "관리자 정보를 찾을 수 없습니다."
                ));

        if (!admin.isAdmin()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "관리자 권한이 없습니다."
            );
        }
        return admin;
    }

    /** 관리자용 카드 전체 목록 조회 */
    public java.util.List<CardAdminResponse> getCardsForAdmin(Long adminUserId) {
        // 권한 체크
        getAdminOrThrow(adminUserId);

        java.util.List<Card> cards = cardRepository.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return cards.stream()
                .map(CardAdminResponse::from)
                .toList();
    }

    /** 관리자용 카드 수정 */
    @Transactional
    public CardAdminResponse updateCardByAdmin(Long adminUserId,
                                               Long cardId,
                                               CardAdminUpdateRequest req) {
        // 권한 체크
        getAdminOrThrow(adminUserId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "카드를 찾을 수 없습니다."
                ));

        if (req.getTitle() != null) {
            card.setTitle(req.getTitle());
        }
        if (req.getTeaser() != null) {
            card.setTeaser(req.getTeaser());
        }
        if (req.getBody() != null) {
            card.setBody(req.getBody());
        }
        if (req.getType() != null) {
            card.setType(Card.CardType.valueOf(req.getType()));
        }
        if (req.getSkinType() != null) {
            card.setSkinType(Card.SkinType.valueOf(req.getSkinType()));
        }
        if (req.getImageUrl() != null) {
            card.setImageUrl(req.getImageUrl());
        }

        Card saved = cardRepository.save(card);
        return CardAdminResponse.from(saved);
    }

    /** 관리자용 카드 삭제 */
    @Transactional
    public void deleteCardByAdmin(Long adminUserId, Long cardId) {
        // 1) 관리자 체크
        getAdminOrThrow(adminUserId);

        // 2) 카드 조회
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // 3) 이 카드에 대한 unlock 기록 먼저 삭제
        unlockService.deleteAllByCardId(cardId);

        // 4) 마지막으로 카드 삭제
        cardRepository.delete(card);
    }

}
