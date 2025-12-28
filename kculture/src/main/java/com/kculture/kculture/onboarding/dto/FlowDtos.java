package com.kculture.kculture.onboarding.dto;

import java.util.List;

public class FlowDtos {

    // 질문 1개
    public record Question(
            String id,              // "food.q1"
            String namespace,       // food | travel | beauty
            String title,
            String prompt,
            List<Option> options,
            Integer order
    ) {}

    // 보기(옵션) 1개
    public record Option(
            String id,
            String label,
            String imageUrl,
            List<Effect> effects
    ) {}

    // 선호도 효과
    public record Effect(
            String namespace,
            String key,
            Double add,
            String setText
    ) {}

    // 전체 흐름
    public record FlowResponse(List<Question> questions) {}

    // 답변 요청/응답
    public record AnswerRequest(String questionId, String optionId) {}
    public record AnswerResponse(String status, String nextQuestionId) {}
}
