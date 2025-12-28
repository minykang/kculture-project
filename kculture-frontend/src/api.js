// src/api.js
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080",
  withCredentials: true, // 쿠키 동봉
});

export default api;

// 카드 리스트 조회
export async function fetchCards(viewerId) {
  const res = await api.get("/api/cards", { params: { viewerId } });
  return res.data; // CardSummaryDto[]
}

// 카드 상세 조회 (필요하면 사용)
export async function fetchCardDetail(viewerId, cardId) {
  const res = await api.get(`/api/cards/${cardId}`, {
    params: { viewerId },
  });
  return res.data; // CardDetailDto
}

// 포인트 잔액 조회
export async function fetchPointBalance(userId) {
  const res = await api.get(`/api/points/${userId}`);
  return res.data; // number
}

// 카드 언락 (포인트 사용)
export async function unlockCard(userId, cardId, cost = 3) {
  const res = await api.post("/api/unlocks", null, {
    params: { userId, cardId, cost },
  });
  return res.data;
}