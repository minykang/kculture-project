import React, { useEffect, useState } from "react";
import Login from "./Login";
import SignupForm from "./SignupForm";
import "./App.css";
import UploadButton from "./UploadButton";
import CategoryHome from "./CategoryHome";
import SurveyByCat from "./SurveyByCat";
import RecoByCat from "./RecoByCat";
import useSurveyStatus from "./useSurveyStatus";
import AdminCardPage from "./AdminCardPage";
import api from "./api";
import CardList from "./CardList";
import CardCreateForm from "./CardCreateForm";

function App() {
  // landing | login | signup | hub | survey | reco | admin
  const [page, setPage] = useState("landing");
  const [nickname, setNickname] = useState("");
  const [userId, setUserId] = useState(null);
  const [booted, setBooted] = useState(false);
  const [loggedIn, setLoggedIn] = useState(false);
  const [cat, setCat] = useState(null); // 'travel' | 'food' | 'beauty'
  const [isAdmin, setIsAdmin] = useState(false); // 🔥 관리자 여부

  // 카드가 새로 만들어질 때마다 숫자만 +1 해서 CardList에 내려주는 용도
  const [cardsVersion, setCardsVersion] = useState(0);

  // 로그인된 경우에만 설문 상태 조회
  const { status, setDone, ready } = useSurveyStatus(loggedIn);

  // 앱 부팅 시 로그인 상태 확인
  useEffect(() => {
    (async () => {
      try {
        const { data: me } = await api.get("/api/auth/me"); // 로그인 상태면 200
        setNickname(me.displayName || me.email);
        setUserId(me.id);
        setIsAdmin(me.role === "ADMIN"); // 🔥 백엔드에서 role 내려줘야 함
        setLoggedIn(true);
        setPage("hub");
      } catch {
        setLoggedIn(false);
        setUserId(null);
        setIsAdmin(false);
        setPage("landing");
      } finally {
        setBooted(true);
      }
    })();
  }, []);

  // 로그인 성공 시 호출 (user 객체를 받음)
  const handleLoginSuccess = async (user) => {
    setNickname(user.displayName || user.email);
    setUserId(user.id);
    setIsAdmin(user.role === "ADMIN"); // 🔥 로그인 응답에도 role 포함
    setLoggedIn(true);
    setPage("hub");
  };

  const handleLogout = async () => {
    try {
      await api.post("/api/auth/logout");
    } finally {
      setLoggedIn(false);
      setUserId(null);
      setIsAdmin(false);
      setPage("landing");
      setNickname("");
      localStorage.removeItem("kculture_survey_status");
    }
  };

  // 카테고리 클릭 시: 설문 완료면 바로 추천, 아니면 설문
  const goSurveyOrReco = (c) => {
    setCat(c);
    if (status[c]) setPage("reco");
    else setPage("survey");
  };

  // 설문 저장 완료 → 해당 카테고리 완료표시 → 추천
  const onSurveyDone = () => {
    setDone(cat, true);
    setPage("reco");
  };

  // 🔥 카드 생성 후 호출될 콜백
  const handleCardCreated = () => {
    setCardsVersion((v) => v + 1); // 숫자만 바뀌어도 CardList가 다시 로딩
  };

  if (!booted || !ready) return <div style={{ padding: 24 }}>Loading...</div>;

  return (
    <div className="App">
      {page === "landing" && (
        <div className="landing-home">
          <h1 className="landing-title">K-Culture 서비스</h1>
          <p className="landing-sub">회원가입 / 로그인 테스트</p>
          <div className="landing-btns">
            <button
              className="primary-button"
              onClick={() => setPage("login")}
            >
              로그인
            </button>
            <button
              className="secondary-button"
              onClick={() => setPage("signup")}
            >
              회원가입
            </button>
          </div>
        </div>
      )}

      {page === "login" && (
        <Login
          onLoginSuccess={handleLoginSuccess}
          showSignUp={() => setPage("signup")}
          showMain={() => setPage("landing")}
        />
      )}

      {page === "signup" && (
        <SignupForm
          showLogin={() => setPage("login")}
          showMain={() => setPage("landing")}
        />
      )}

      {page === "hub" && (
        <div className="p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h1>환영합니다, {nickname}님 👋</h1>
            <div className="flex gap-2">
              {isAdmin && (
                <button
                  onClick={() => setPage("admin")}
                  className="main-button"
                >
                  관리자 페이지
                </button>
              )}
              <button onClick={handleLogout} className="main-button-outline">
                로그아웃
              </button>
            </div>
          </div>

          <CategoryHome goSurveyOrReco={goSurveyOrReco} />

          {/* 🔥 카드 작성 + 생성되면 handleCardCreated 호출 */}
          <h2 className="text-lg font-semibold mt-6">카드 작성</h2>
          <CardCreateForm userId={userId} onCreated={handleCardCreated} />

          {/* 🔥 cardsVersion 바뀔 때마다 내부에서 다시 fetch */}
          <h2 className="text-lg font-semibold mt-6">카드 리스트</h2>
          <CardList userId={userId} reloadToken={cardsVersion} />

          {/* 예전 테스트용 업로드는 남겨두고 싶으면 유지 */}
          <h2 className="text-lg font-semibold mt-6">이미지 업로드 테스트</h2>
          <UploadButton />
        </div>
      )}

      {page === "admin" && (
        <AdminCardPage userId={userId} onBack={() => setPage("hub")} />
      )}

      {page === "survey" && cat && (
        <SurveyByCat cat={cat} onDone={onSurveyDone} />
      )}

      {page === "reco" && cat && (
        <RecoByCat cat={cat} onRedoSurvey={() => setPage("survey")} />
      )}
    </div>
  );
}

export default App;
