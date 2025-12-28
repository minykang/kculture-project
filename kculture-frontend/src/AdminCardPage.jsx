import React, { useEffect, useState } from "react";
import api from "./api";

/**
 * 관리자 카드 관리 페이지
 * props:
 *  - userId: 현재 로그인 유저 id (관리자)
 *  - onBack: 뒤로가기 콜백 (예: hub로 돌아가기)
 */
function AdminCardPage({ userId, onBack }) {
  const [cards, setCards] = useState([]);
  const [loading, setLoading] = useState(false);
  const [editTarget, setEditTarget] = useState(null); // 수정 중인 카드

  const loadCards = async () => {
    if (!userId) return;

    try {
      setLoading(true);
      const { data } = await api.get("/api/admin/cards", {
        params: { adminUserId: userId },
      });
      setCards(data);
    } catch (e) {
      console.error(e);
      alert("카드 목록을 불러오는 데 실패했습니다.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCards();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  const handleDelete = async (cardId) => {
    if (!window.confirm(`카드 #${cardId} 를 삭제할까요?`)) return;

    try {
      await api.delete(`/api/admin/cards/${cardId}`, {
        params: { adminUserId: userId },
      });
      await loadCards();
    } catch (e) {
      console.error(e);
      alert("삭제 실패");
    }
  };

  const openEdit = (card) => {
    setEditTarget({ ...card });
  };

  const closeEdit = () => {
    setEditTarget(null);
  };

  const handleEditChange = (field, value) => {
    setEditTarget((prev) => ({
      ...prev,
      [field]: value,
    }));
  };

  const handleEditSave = async () => {
    if (!editTarget) return;

    const payload = {
      title: editTarget.title,
      teaser: editTarget.teaser,
      body: editTarget.body,
      type: editTarget.type,
      skinType: editTarget.skinType,
      imageUrl: editTarget.imageUrl,
    };

    try {
      await api.put(`/api/admin/cards/${editTarget.id}`, payload, {
        params: { adminUserId: userId },
      });
      alert("수정되었습니다.");
      closeEdit();
      await loadCards();
    } catch (e) {
      console.error(e);
      alert("수정 실패");
    }
  };

  return (
    <div className="p-6 space-y-4">
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-bold">관리자 카드 관리</h1>
        <button onClick={onBack} className="main-button-outline">
          ← 돌아가기
        </button>
      </div>

      {loading && <p>로딩 중...</p>}

      <table
        style={{
          width: "100%",
          borderCollapse: "collapse",
        }}
      >
        <thead>
          <tr>
            <th>ID</th>
            <th>이미지</th>
            <th>제목</th>
            <th>타입</th>
            <th>피부타입</th>
            <th>작성자</th>
            <th>작성일</th>
            <th>관리</th>
          </tr>
        </thead>
        <tbody>
          {cards.map((card) => (
            <tr key={card.id}>
              <td>{card.id}</td>
              <td>
                {card.imageUrl && (
                  <img
                    src={card.imageUrl}
                    alt={card.title}
                    style={{
                      width: 60,
                      height: 60,
                      objectFit: "cover",
                    }}
                    onError={(e) => (e.target.style.display = "none")}
                  />
                )}
              </td>
              <td>{card.title}</td>
              <td>{card.type}</td>
              <td>{card.skinType}</td>
              <td>
                {card.authorName}
                <br />
                <small>{card.authorEmail}</small>
              </td>
              <td>
                {card.createdAt
                  ? new Date(card.createdAt).toLocaleString()
                  : "-"}
              </td>
              <td>
                <button onClick={() => openEdit(card)}>수정</button>
                <button onClick={() => handleDelete(card.id)}>삭제</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {/* 간단 수정 모달 */}
      {editTarget && (
        <div
          style={{
            position: "fixed",
            inset: 0,
            background: "rgba(0,0,0,0.4)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
          onClick={closeEdit}
        >
          <div
            style={{
              background: "white",
              padding: 20,
              borderRadius: 8,
              width: 400,
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <h2 className="text-lg font-semibold mb-2">
              카드 수정 (ID: {editTarget.id})
            </h2>

            <div className="space-y-2">
              <input
                className="w-full border p-1"
                placeholder="제목"
                value={editTarget.title || ""}
                onChange={(e) => handleEditChange("title", e.target.value)}
              />
              <input
                className="w-full border p-1"
                placeholder="티저"
                value={editTarget.teaser || ""}
                onChange={(e) => handleEditChange("teaser", e.target.value)}
              />
              <input
                className="w-full border p-1"
                placeholder="타입 (PLACE/FOOD/BEAUTY)"
                value={editTarget.type || ""}
                onChange={(e) => handleEditChange("type", e.target.value)}
              />
              <input
                className="w-full border p-1"
                placeholder="피부타입 (dry/oily/combo/...)"
                value={editTarget.skinType || ""}
                onChange={(e) => handleEditChange("skinType", e.target.value)}
              />
              <input
                className="w-full border p-1"
                placeholder="이미지 URL"
                value={editTarget.imageUrl || ""}
                onChange={(e) => handleEditChange("imageUrl", e.target.value)}
              />
              <textarea
                className="w-full border p-1"
                rows={4}
                placeholder="본문"
                value={editTarget.body || ""}
                onChange={(e) => handleEditChange("body", e.target.value)}
              />
            </div>

            <div className="flex justify-end mt-3 gap-2">
              <button onClick={closeEdit}>취소</button>
              <button onClick={handleEditSave}>저장</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminCardPage;
