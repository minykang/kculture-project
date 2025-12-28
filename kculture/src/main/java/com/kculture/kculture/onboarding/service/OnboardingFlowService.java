package com.kculture.kculture.onboarding.service;

import com.kculture.kculture.onboarding.dto.FlowDtos.*;
import com.kculture.kculture.onboarding.model.UserPref;
import com.kculture.kculture.onboarding.repo.UserPrefRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class OnboardingFlowService {

    private final UserPrefRepository userPrefRepository;



    // 설문 질문 정의 (v1: 하드코딩)
    public List<Question> getFlow() {
        List<Question> qs = new ArrayList<>();

        // 음식
        qs.add(new Question("food.q1","food","음식 취향","어떤 풍미를 선호하나요?",
                List.of(
                        new Option("food.q1.opt1","매운맛","", List.of(new Effect("food","spicy",2.0,null))),
                        new Option("food.q1.opt2","고기","", List.of(new Effect("food","diet",null,"meat"))),
                        new Option("food.q1.opt3","해산물","", List.of(new Effect("food","diet",null,"seafood"))),
                        new Option("food.q1.opt4","비건","", List.of(new Effect("food","diet",null,"vegan")))
                ), 10));

        // 여행
        qs.add(new Question("travel.q1","travel","자연 타입","어디가 더 끌리나요?",
                List.of(
                        new Option("travel.q1.opt1","산","", List.of(new Effect("travel","mountain",2.0,null))),
                        new Option("travel.q1.opt2","바다","", List.of(new Effect("travel","sea",2.0,null))),
                        new Option("travel.q1.opt3","강","", List.of(new Effect("travel","river",2.0,null))),
                        new Option("travel.q1.opt4","호수","", List.of(new Effect("travel","lake",2.0,null)))
                ), 20));

        // 뷰티
        qs.add(new Question("beauty.q1","beauty","피부 타입","피부 타입을 골라주세요",
                List.of(
                        new Option("beauty.q1.opt1","건성","", List.of(new Effect("beauty","skin_type",null,"dry"))),
                        new Option("beauty.q1.opt2","지성","", List.of(new Effect("beauty","skin_type",null,"oily"))),
                        new Option("beauty.q1.opt3","복합성","", List.of(new Effect("beauty","skin_type",null,"combo"))),
                        new Option("beauty.q1.opt4","민감성","", List.of(new Effect("beauty","skin_type",null,"sensitive")))
                ), 30));

        qs.sort(Comparator.comparing(Question::order));
        return qs;
    }

    @Transactional
    public void applyEffects(Long userId, List<Effect> effects) {
        for (Effect e : effects) {
            var opt = userPrefRepository.findOne(userId, e.namespace(), e.key());
            if (opt.isPresent()) {
                UserPref up = opt.get();
                if (e.add() != null) {
                    double cur = up.getValueFloat() == null ? 0.0 : up.getValueFloat();
                    up.setValueFloat(cur + e.add());
                }
                if (e.setText() != null) {
                    up.setValueText(e.setText());
                }
                userPrefRepository.save(up);
            } else {
                userPrefRepository.save(UserPref.builder()
                        .userId(userId)
                        .namespace(e.namespace())
                        .key(e.key())
                        .valueFloat(e.add())
                        .valueText(e.setText())
                        .build());
            }

        }

    }
    public boolean isOnboarded(long userId) {
        boolean hasBeauty = userPrefRepository.countBeautySkinType(userId) > 0;
        boolean hasFood   = userPrefRepository.countFoodAnswers(userId) > 0;
        boolean hasTravel = userPrefRepository.countTravelAnswers(userId) > 0;
        return hasBeauty && hasFood && hasTravel;
    }

}
