import { useEffect, useState } from "react";
import api from "./api";

/** enabled = 로그인 여부. true일 때만 서버 호출 */
export default function useSurveyStatus(enabled = false) {
  const [status, setStatus] = useState({ travel: false, food: false, beauty: false });
  const [ready, setReady] = useState(false);

  useEffect(() => {
    if (!enabled) {           // ✅ 로그인 전에는 호출하지 않음
      setReady(true);
      return;
    }
    (async () => {
      try {
        const { data } = await api.get("/api/onboarding/status-by-cat");
        setStatus(data);
        localStorage.setItem("kculture_survey_status", JSON.stringify(data));
      } catch (e) {
        // 서버 호출 실패 시 로컬 캐시라도 사용
        const raw = localStorage.getItem("kculture_survey_status");
        if (raw) setStatus(JSON.parse(raw));
      } finally {
        setReady(true);
      }
    })();
  }, [enabled]);

  const setDone = (cat, v = true) => {
    const next = { ...status, [cat]: v };
    setStatus(next);
    localStorage.setItem("kculture_survey_status", JSON.stringify(next));
  };

  return { status, setDone, ready };
}
