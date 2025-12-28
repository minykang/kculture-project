import React, { useState } from "react";
import api from "./api";

export default function UploadButton() {
  const [previewUrl, setPreviewUrl] = useState("");
  const [key, setKey] = useState("");

  async function handleFileChange(e) {
    const file = e.target.files?.[0];
    if (!file) return;

    // 1️⃣ 백엔드에서 presigned URL 발급
    const { data } = await api.post("/api/files/presign/upload", {
      folder: "images/beauty",
      extension: file.name.split(".").pop(),
      contentType: file.type || "application/octet-stream",
      ttlMinutes: 10
    });

    // 2️⃣ 발급받은 URL로 S3 직접 업로드
    const put = await fetch(data.url, {
      method: "PUT",
      headers: { "Content-Type": file.type || "application/octet-stream" },
      body: file
    });
    if (!put.ok) {
      alert("S3 업로드 실패!");
      return;
    }

    setKey(data.key);

    // 3️⃣ 읽기용 프리사인 URL로 미리보기
    const r = await api.get(`/api/files/presign/read?key=${encodeURIComponent(data.key)}&ttlMinutes=5`);
    setPreviewUrl(r.data.url);
  }

  return (
    <div style={{ marginTop: 20 }}>
      <input type="file" accept="image/*" onChange={handleFileChange} />
      {previewUrl && (
        <div style={{ marginTop: 10 }}>
          <img src={previewUrl} alt="preview" style={{ maxWidth: 250, borderRadius: 8 }} />
          <p style={{ fontSize: 12, color: "#666" }}>저장된 키: {key}</p>
        </div>
      )}
    </div>
  );
}
