import React, { useState } from "react";
import api from "./api";
import Question from "./Question"; // 새로 만든 질문 컴포넌트 임포트

// 각 카테고리별 질문 데이터
const surveyData = {
  travel: [
    {
      id: "themes",
      title: "이번 한국 여행의 테마는 무엇인가요? (2개 선택)",
      type: "multi-select",
      maxSelection: 2,
      options: [
        { id: "nature", label: "🏞️ 자연과 힐링" },
        { id: "city", label: "🏙️ 도시와 야경" },
        { id: "history", label: "🏛️ 역사와 전통" },
        { id: "shopping", label: "🛍️ 쇼핑과 트렌드" },
      ],
    },
    {
      id: "activity",
      title: "선호하는 여행 활동 강도는 어떤가요?",
      type: "single-select",
      options: [
        { id: "low", label: "편안히 즐기는 관광" },
        { id: "mid", label: "적당히 걷는 활동" },
        { id: "high", label: "하이킹 등 활동적인 체험" },
      ],
    },
  ],
  food: [
    {
      id: "spicy_level",
      title: "어느 정도의 매운맛을 즐길 수 있나요?",
      type: "single-select",
      options: [
        { id: 1, label: "🌶️ Mild (신라면 정도)" },
        { id: 2, label: "🌶️🌶️ Spicy (불닭볶음면 정도)" },
        { id: 3, label: "🌶️🌶️🌶️ Very Spicy (엽기떡볶이 이상)" },
        { id: 0, label: " 전혀 못 먹어요" },
      ],
    },
    {
      id: "must_try",
      title: "꼭 먹어보고 싶은 음식을 모두 골라주세요!",
      type: "multi-select",
      options: [
        { id: "samgyeopsal", label: "삽겹살 (Korean BBQ)" },
        { id: "bibimbap", label: "비빔밥 (Bibimbap)" },
        { id: "chimaek", label: "치맥 (Chicken & Beer)" },
        { id: "tteokbokki", label: "떡볶이 (Tteokbokki)" },
        { id: "gukbap", label: "국밥 (Gukbap)"},
        { id: "jjigae", label: "김치찌개 (Kimchi Jjigae)"}
      ],
    },
  ],
  beauty: [
    {
      id: "skin_type",
      title: "당신의 피부 타입은 무엇인가요?",
      type: "single-select",
      options: [
        { id: "dry", label: "건성" },
        { id: "oily", label: "지성" },
        { id: "combo", label: "복합성" },
        { id: "sensitive", label: "민감성" },
      ],
    },
    {
      id: "budget",
      title: "선호하는 화장품 예산대를 알려주세요.",
      type: "single-select",
      options: [
        { id: "low", label: "≤ 15,000원" },
        { id: "mid", label: "15,001 ~ 35,000원" },
        { id: "high", label: "≥ 35,001원" },
      ],
    },
  ],
};

export default function SurveyByCat({ cat, onDone }) {
  const [answers, setAnswers] = useState({});
  const questions = surveyData[cat] || [];

  const handleSelect = (questionId, optionId) => {
    setAnswers((prev) => {
      const currentSelection = prev[questionId];
      const question = questions.find(q => q.id === questionId);

      if (question.type === "single-select") {
        return { ...prev, [questionId]: optionId };
      }

      // multi-select 로직
      const newSelection = new Set(currentSelection || []);
      if (newSelection.has(optionId)) {
        newSelection.delete(optionId);
      } else {
        if (question.maxSelection && newSelection.size >= question.maxSelection) {
           // 최대 선택 개수 초과 시 경고 또는 무시 (여기서는 무시)
           return prev;
        }
        newSelection.add(optionId);
      }
      return { ...prev, [questionId]: Array.from(newSelection) };
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const rows = [];

    // 답변들을 백엔드 API 형식에 맞게 변환
    Object.entries(answers).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        // 배열인 경우(multi-select), 쉼표로 구분된 문자열로 변환
        rows.push({ namespace: cat, pref_key: key, value_text: value.join(",") });
      } else if (typeof value === 'number') {
        // 숫자인 경우(spicy_level), value_float에 저장
        rows.push({ namespace: cat, pref_key: key, value_float: value });
      } else {
        // 그 외 문자열인 경우, value_text에 저장
        rows.push({ namespace: cat, pref_key: key, value_text: String(value) });
      }
    });

    if (rows.length > 0) {
      await api.post("/api/onboarding/save", { rows });
    }
    onDone(); // 저장 완료 → 부모가 추천 화면으로 넘김
  };

  const isSubmitDisabled = questions.some(q => !answers[q.id] || (Array.isArray(answers[q.id]) && answers[q.id].length === 0));

  return (
    <form onSubmit={handleSubmit} className="p-6 space-y-8">
      <h1 className="text-2xl font-bold">
        {cat === "travel" ? "여행 취향 설문" : cat === "food" ? "음식 취향 설문" : "K-뷰티 선호도 설문"}
      </h1>

      {questions.map((q) => (
        <Question
          key={q.id}
          question={q}
          selection={answers[q.id]}
          onSelect={handleSelect}
        />
      ))}

      <button
        type="submit"
        disabled={isSubmitDisabled}
        className="w-full px-4 py-3 rounded-xl bg-black text-white font-bold disabled:bg-gray-300"
      >
        설문 제출하고 추천 보기
      </button>
    </form>
  );
}