import React, { useEffect, useState } from "react";
import api from "./api"; // src/api.js

export default function Onboarding({ onDone }) {
  const [flow, setFlow] = useState([]);
  const [idx, setIdx] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const { data } = await api.get("/api/onboarding/v2/flow");
        setFlow(data.questions || []);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const selectOption = async (optId) => {
    const q = flow[idx];
    await api.post("/api/onboarding/v2/answer", {
      questionId: q.id,
      optionId: optId,
    });
    if (idx + 1 < flow.length) {
      setIdx(idx + 1);
    } else {
      onDone(); // 마지막 질문 끝 → 부모(App.js)에 알림
    }
  };

  if (loading) return <div className="flex items-center justify-center min-h-screen">로딩중...</div>;
  if (!flow.length) return <div className="flex items-center justify-center min-h-screen">질문 없음</div>;

  const q = flow[idx];

  return (
    <div className="w-full h-screen flex flex-col bg-white">
      {/* 질문 영역 */}
      <div className="p-6">
        <h1 className="text-2xl font-bold">{q.title}</h1>
        <p className="text-gray-600 mt-1">{q.prompt}</p>
        <div className="text-sm text-gray-400 mt-1">{idx + 1} / {flow.length}</div>
      </div>

      {/* 4분할 옵션 영역 */}
      <div className="flex-1 grid grid-cols-2 grid-rows-2 gap-4 p-6">
        {q.options.map((opt) => (
          <button
            key={opt.id}
            onClick={() => selectOption(opt.id)}
            className="relative rounded-xl border border-gray-300 bg-gray-100 flex items-center justify-center text-xl font-semibold hover:bg-gray-200 focus:outline-none focus:ring-4 focus:ring-indigo-400"
          >
            {opt.imageUrl ? (
              <img src={opt.imageUrl} alt={opt.label} className="absolute inset-0 w-full h-full object-cover rounded-xl opacity-70" />
            ) : null}
            <span className="z-10">{opt.label}</span>
          </button>
        ))}
      </div>
    </div>
  );
}
