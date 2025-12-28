import { useState } from "react";
import "./SignupForm.css";
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080",
  withCredentials: true,
});

function SignupForm({ showLogin, showMain }) {
  const [email, setEmail] = useState("");
  const [name, setName] = useState("");
  const [password, setPassword] = useState("");
  const [passwordConfirm, setPasswordConfirm] = useState("");

  const handleSignup = async (e) => {
    e.preventDefault();
    if (password !== passwordConfirm) {
      alert("비밀번호가 일치하지 않습니다!");
      return;
    }
    try {
      await api.post("/api/auth/register", {
        email,
        password,
        displayName: name,
      });
      alert("✅ 회원가입 완료! 로그인 해주세요.");
      showLogin();
    } catch (err) {
      if (err.response?.status === 409) {
        alert("❗ 이미 존재하는 이메일입니다.");
      } else {
        alert("❗ 서버 오류 발생");
      }
    }
  };

  return (
    <div className="signup-container">
      <button onClick={showMain} className="back-button">← 홈으로</button>
      <h1 className="signup-title">회원가입</h1>
      <form className="signup-form" onSubmit={handleSignup}>
        <input type="email" placeholder="이메일" value={email} onChange={(e) => setEmail(e.target.value)} />
        <input type="text" placeholder="닉네임" value={name} onChange={(e) => setName(e.target.value)} />
        <input type="password" placeholder="비밀번호" value={password} onChange={(e) => setPassword(e.target.value)} />
        <input type="password" placeholder="비밀번호 확인" value={passwordConfirm} onChange={(e) => setPasswordConfirm(e.target.value)} />
        <button type="submit" className="primary-button">가입하기</button>
        <button type="button" onClick={showLogin} className="secondary-button">로그인으로</button>
      </form>
    </div>
  );
}

export default SignupForm;
