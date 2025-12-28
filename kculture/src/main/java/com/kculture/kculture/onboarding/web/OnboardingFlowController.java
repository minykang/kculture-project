package com.kculture.kculture.onboarding.web;

import com.kculture.kculture.onboarding.dto.FlowDtos.*;
import com.kculture.kculture.onboarding.service.OnboardingFlowService;
import com.kculture.kculture.user.User;
import com.kculture.kculture.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/onboarding/v2")
public class OnboardingFlowController {

    private final OnboardingFlowService service;
    private final UserRepository userRepository;

    @GetMapping("/flow")
    public ResponseEntity<FlowResponse> flow() {
        return ResponseEntity.ok(new FlowResponse(service.getFlow()));
    }
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(Authentication auth) {
        Long userId = extractUserId(auth);
        boolean onboarded = service.isOnboarded(userId);
        return ResponseEntity.ok(Map.of("onboarded", onboarded));
    }
    @PostMapping("/answer")
    public ResponseEntity<AnswerResponse> answer(@RequestBody AnswerRequest req, Authentication auth) {
        Long userId = extractUserId(auth);
        var flow = service.getFlow();

        var q = flow.stream().filter(it -> it.id().equals(req.questionId()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("invalid questionId"));
        var opt = q.options().stream().filter(o -> o.id().equals(req.optionId()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("invalid optionId"));

        service.applyEffects(userId, opt.effects());

        String next = nextQuestionId(flow, q.id());
        // 선택: 마지막이거나 요건 충족 시 completed로 내려주면 프론트에서 자동 스킵 가능
        boolean completed = (next == null) || service.isOnboarded(userId);
        return ResponseEntity.ok(new AnswerResponse(completed ? "completed" : "ok", next));
    }


    private String nextQuestionId(List<Question> flow, String currentId) {
        for (int i = 0; i < flow.size(); i++) {
            if (flow.get(i).id().equals(currentId)) {
                return (i + 1 < flow.size()) ? flow.get(i + 1).id() : null;
            }
        }
        return null;
    }

    private Long extractUserId(Authentication auth) {
        String email = auth.getName(); // JwtAuthFilter가 principal로 email을 넣었다고 가정
        return userRepository.findByEmail(email)
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }
}
