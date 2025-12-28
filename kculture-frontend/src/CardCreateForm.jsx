import React, { useState } from "react";
import api from "./api";

// 백엔드 기본 주소 (개발 환경용)
const API_BASE_URL =
  process.env.REACT_APP_API_BASE_URL || "http://localhost:8080";

export default function CardCreateForm({ userId, onCreated }) {
  const [imageKey, setImageKey] = useState("");
  const [previewUrl, setPreviewUrl] = useState("");
  const [title, setTitle] = useState("");
  const [body, setBody] = useState("");
  const [type, setType] = useState("PLACE"); // 기본값
  // 백엔드 Card.SkinType enum: dry, oily, combo, sensitive, unknown
  const [skinType, setSkinType] = useState("unknown");
  const [loading, setLoading] = useState(false);

  /** 1. 이미지 선택 → presign URL 발급 → S3 업로드 → preview */
  async function handleFileChange(e) {
    const file = e.target.files?.[0];
    if (!file) return;

    try {
      const { data } = await api.post("/api/files/presign/upload", {
        folder: `images/${type.toLowerCase()}`,
        extension: file.name.split(".").pop(),
        contentType: file.type || "image/jpeg",
        ttlMinutes: 10,
      });

      const put = await fetch(data.url, {
        method: "PUT",
        headers: { "Content-Type": file.type || "image/jpeg" },
        body: file,
      });

      if (!put.ok) {
        alert("이미지 업로드 실패!");
        return;
      }

      // DB에는 key만 저장
      setImageKey(data.key);

      // 프리뷰도 백엔드 프록시를 통해서 보기
      setPreviewUrl(
        `${API_BASE_URL}/api/file/read?key=${encodeURIComponent(data.key)}`
      );
    } catch (err) {
      console.error(err);
      alert("이미지 처리 중 오류 발생");
    }
  }

  /** 2. 카드 생성 */
  async function handleSubmit(e) {
    e.preventDefault();
    if (!title.trim() || !body.trim()) {
      alert("제목과 내용을 입력해주세요");
      return;
    }
    if (!userId) {
      alert("로그인 후 이용해주세요");
      return;
    }

    setLoading(true);
    try {
      const dto = {
        title: title.trim(),
        teaser: body.substring(0, 30),
        body: body.trim(),
        imageUrl: imageKey || null, // key만 넘김
        type, // PLACE/FOOD/BEAUTY
        skinType,
        lat: 37.5665,
        lng: 126.978,
      };

      const res = await api.post(`/api/cards?userId=${userId}`, dto);
      alert("카드가 생성되었습니다!");

      if (onCreated) onCreated(res.data);

      setTitle("");
      setBody("");
      setPreviewUrl("");
      setImageKey("");
    } catch (err) {
      console.error(err);
      alert("카드 생성 실패");
    } finally {
      setLoading(false);
    }
  }

  return (
    <form
      onSubmit={handleSubmit}
      style={{
        marginBottom: 24,
        padding: 16,
        border: "1px solid #ddd",
        borderRadius: 8,
        background: "#fafafa",
      }}
    >
      <h3 style={{ marginBottom: 12 }}>카드 작성</h3>

      <div style={{ marginBottom: 12 }}>
        <label>카테고리:</label>
        <select
          value={type}
          onChange={(e) => setType(e.target.value)}
          style={{ marginLeft: 8 }}
        >
          <option value="PLACE">PLACE</option>
          <option value="FOOD">FOOD</option>
          <option value="BEAUTY">BEAUTY</option>
        </select>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>피부 타입:</label>
        <select
          value={skinType}
          onChange={(e) => setSkinType(e.target.value)}
          style={{ marginLeft: 8 }}
        >
          <option value="unknown">선택 안 함</option>
          <option value="dry">건성 (dry)</option>
          <option value="oily">지성 (oily)</option>
          <option value="combo">복합성 (combo)</option>
          <option value="sensitive">민감성 (sensitive)</option>
        </select>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>제목:</label>
        <input
          type="text"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          style={{ width: "100%", padding: 8, marginTop: 4 }}
          placeholder="예: 건조한 피부용 추천 화장품"
        />
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>내용:</label>
        <textarea
          value={body}
          onChange={(e) => setBody(e.target.value)}
          style={{ width: "100%", minHeight: 80, padding: 8, marginTop: 4 }}
          placeholder="추천 이유, 사용 팁 등을 적어주세요."
        />
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>사진 업로드:</label>
        <br />
        <input type="file" accept="image/*" onChange={handleFileChange} />
        {previewUrl && (
          <img
            src={previewUrl}
            alt="preview"
            style={{ marginTop: 10, maxWidth: 200, borderRadius: 8 }}
          />
        )}
      </div>

      <button
        type="submit"
        disabled={loading}
        style={{
          padding: "8px 16px",
          background: "#4a90e2",
          color: "white",
          borderRadius: 6,
          border: "none",
          cursor: "pointer",
        }}
      >
        {loading ? "저장 중..." : "카드 생성"}
      </button>
    </form>
  );
}
