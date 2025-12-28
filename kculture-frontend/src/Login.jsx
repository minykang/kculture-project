import React, { useState } from "react";
import "./SignupForm.css";
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080",
  withCredentials: true,
});

function Login({ onLoginSuccess, showSignUp, showMain }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const { data: user } = await api.post("/api/auth/login", {
        email: email.trim(),
        password,
      });
      // 🔥 수정 전: onLoginSuccess(user.displayName || user.email);
      onLoginSuccess(user);            // 전체 user 객체 전달
    } catch (err) {
      alert("❗ 로그인 실패: 이메일/비밀번호 확인");
    }
  };

  return (
    <div className="signup-container">
      <button onClick={showMain} className="back-button">← 홈으로</button>
      <h1 className="signup-title">로그인</h1>
      <form className="signup-form" onSubmit={handleSubmit}>
        <input type="email" placeholder="이메일" value={email} onChange={(e) => setEmail(e.target.value)} />
        <input type="password" placeholder="비밀번호" value={password} onChange={(e) => setPassword(e.target.value)} />
        <button type="submit" className="primary-button">로그인</button>
        <button type="button" onClick={showSignUp} className="secondary-button">회원가입</button>
      </form>
    </div>
  );
}

export default Login;
