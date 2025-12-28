import React, { useEffect, useState } from "react";
import api, { fetchCards, fetchPointBalance, unlockCard } from "./api";

function CardList({ userId, reloadToken }) {
  const [cards, setCards] = useState([]);
  const [point, setPoint] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [flippedIds, setFlippedIds] = useState(new Set());

  useEffect(() => {
    if (!userId) return;
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId, reloadToken]);

  async function loadData() {
    try {
      setLoading(true);
      setError("");

      const [cardList, balance] = await Promise.all([
        fetchCards(userId),
        fetchPointBalance(userId),
      ]);

      // imageUrl이 S3 key인 카드들에 대해 presign-read 호출해서 실제 URL로 치환
      const cardsWithResolvedImages = await Promise.all(
        cardList.map(async (card) => {
          if (!card.imageUrl) return card;

          // 예전 카드처럼 이미 전체 URL이면 그대로 사용
          if (card.imageUrl.startsWith("http")) {
            return card;
          }

          try {
            const { data } = await api.get(
              `/api/files/presign/read?key=${encodeURIComponent(
                card.imageUrl
              )}&ttlMinutes=10`
            );
            return {
              ...card,
              resolvedImageUrl: data.url,
            };
          } catch (e) {
            console.error("이미지 URL 변환 실패:", e);
            // 실패해도 카드 내용은 보여야 하니까 그냥 원본 유지
            return card;
          }
        })
      );

      setCards(cardsWithResolvedImages);
      setPoint(balance);
    } catch (e) {
      console.error(e);
      setError(e.message || "데이터 로딩 실패");
    } finally {
      setLoading(false);
    }
  }

  const toggleFlip = (cardId) => {
    setFlippedIds((prev) => {
      const next = new Set(prev);
      if (next.has(cardId)) next.delete(cardId);
      else next.add(cardId);
      return next;
    });
  };

  const handleCardClick = async (card) => {
    if (!userId) {
      alert("로그인 후 이용해주세요.");
      return;
    }

    // 이미 내 카드거나, 잠금 해제된 카드면 바로 뒤집기
    if (card.unlocked || card.mine) {
      toggleFlip(card.id);
      return;
    }

    const cost = 3;
    if (point < cost) {
      alert("포인트가 부족합니다.");
      return;
    }

    const ok = window.confirm(
      `이 카드를 열람하려면 포인트 ${cost}점을 사용합니다.\n현재 보유 포인트: ${point}점`
    );
    if (!ok) return;

    try {
      await unlockCard(userId, card.id, cost);
      await loadData();
      toggleFlip(card.id);
    } catch (e) {
      console.error(e);
      alert(e.message || "카드 잠금 해제 실패");
    }
  };

  if (!userId) return <div>로그인 후 카드를 열람할 수 있습니다.</div>;
  if (loading) return <div>카드 불러오는 중...</div>;
  if (error) return <div style={{ color: "red" }}>에러: {error}</div>;

  if (!cards.length) {
    return (
      <div>
        아직 등록된 카드가 없습니다. <br />
        위에서 이미지를 업로드하고 카드를 생성해보세요.
      </div>
    );
  }

  return (
    <div>
      <div style={{ marginBottom: 8 }}>내 포인트: {point}점</div>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fill, minmax(220px, 1fr))",
          gap: 12,
        }}
      >
        {cards.map((card) => {
          const isFlipped = flippedIds.has(card.id);
          const isLocked = !card.unlocked && !card.mine;

          // presign-read로 받은 URL이 있으면 그거, 아니면 원래 값
          const imageSrc = card.resolvedImageUrl || card.imageUrl || null;

          return (
            <div
              key={card.id}
              onClick={() => handleCardClick(card)}
              style={{
                border: "1px solid #ddd",
                borderRadius: 8,
                padding: 12,
                position: "relative",
                cursor: "pointer",
                backgroundColor: "#fff",
                minHeight: 200,
                boxShadow: "0 3px 6px rgba(0,0,0,0.05)",
              }}
            >
              {isLocked && (
                <div
                  style={{
                    position: "absolute",
                    top: 8,
                    right: 8,
                    backgroundColor: "#ffcc00",
                    padding: "2px 6px",
                    borderRadius: 999,
                    fontSize: 11,
                  }}
                >
                  🔒 3P
                </div>
              )}

              {!isFlipped ? (
                <>
                  <div style={{ fontSize: 12, color: "#777" }}>
                    {card.type} · {card.skinType}
                  </div>
                  <div
                    style={{ fontWeight: 600, fontSize: 15, marginTop: 4 }}
                  >
                    {card.title}
                  </div>
                  <div style={{ fontSize: 13, color: "#555" }}>
                    {card.previewBody}
                  </div>

                  {imageSrc && (
                    <img
                      src={imageSrc}
                      alt={card.title}
                      style={{
                        marginTop: 10,
                        width: "100%",
                        height: 140,
                        objectFit: "cover",
                        borderRadius: 8,
                        filter: isLocked ? "blur(3px)" : "none",
                      }}
                    />
                  )}
                </>
              ) : (
                <>
                  <div style={{ fontSize: 12, color: "#777" }}>
                    {card.type} · {card.skinType}
                  </div>
                  <div
                    style={{ fontWeight: 600, fontSize: 15, marginTop: 4 }}
                  >
                    {card.title}
                  </div>
                  <p style={{ fontSize: 13, whiteSpace: "pre-wrap" }}>
                    {card.previewBody}
                  </p>
                </>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default CardList;
