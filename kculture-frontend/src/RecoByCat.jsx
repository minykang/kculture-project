import React, { useEffect, useState } from "react";
import api from "./api";

export default function RecoByCat({ cat, onRedoSurvey }) {
  const [items, setItems] = useState([]);
  const [err, setErr] = useState("");

  useEffect(()=>{ (async()=>{
    try{
      let url = cat==="travel" ? "/api/reco/places?limit=5" :
                cat==="food"   ? "/api/reco/food?limit=5"   :
                                 "/api/reco/beauty?limit=5";
      if (cat==="travel" && navigator.geolocation) {
        await new Promise(res => navigator.geolocation.getCurrentPosition(
          pos => { url += `&lat=${pos.coords.latitude}&lng=${pos.coords.longitude}&km=20`; res(); },
          _ => res()
        ));
      }
      const { data } = await api.get(url);
      setItems(data);
    }catch(e){ setErr("추천을 불러오지 못했습니다."); }
  })(); }, [cat]);

  return (
    <div className="p-6 space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">
          {cat==="travel" ? "여행지 추천 Top 5" : cat==="food" ? "음식 추천 Top 5" : "K-뷰티 추천 Top 5"}
        </h1>
        <button className="px-3 py-2 rounded-lg border" onClick={onRedoSurvey}>
          설문 다시하기
        </button>
      </div>
      {err && <div className="text-red-600">{err}</div>}
      {!err && <Grid cat={cat} items={items}/>}
    </div>
  );
}

function Grid({cat, items}){
  if (!items?.length) return <div>추천 결과가 아직 없어요.</div>;
  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      {items.map((x)=> <Card key={`${cat}-${x.id}`} cat={cat} item={x}/>)}
    </div>
  );
}
function Card({cat, item}){
  const openMap = ()=> window.open(`https://www.google.com/maps/search/?api=1&query=${item.lat},${item.lng}`, "_blank");
  if (cat==="travel") {
    return (
      <div className="rounded-2xl shadow p-4">
        <div className="font-semibold">{item.name}</div>
        <div className="text-sm text-gray-500">{item.city} · {item.country} · {item.theme}</div>
        <div className="text-sm">평점 {Number(item.rating_avg).toFixed(1)} · 인기 {item.popularity}</div>
        {item.lat && item.lng && <button className="mt-2 text-blue-600 hover:underline" onClick={openMap}>지도에서 보기</button>}
      </div>
    );
  }
  if (cat==="food") {
    return (
      <div className="rounded-2xl shadow p-4">
        <div className="font-semibold">{item.name}</div>
        <div className="text-sm text-gray-500">{item.cuisine} · 매운맛 {item.spicy_level ?? "-"}</div>
        <div className="text-sm">평점 {Number(item.rating_avg).toFixed(1)} · 인기 {item.popularity}</div>
      </div>
    );
  }
  return (
    <div className="rounded-2xl shadow p-4">
      <div className="font-semibold">{item.brand} {item.name}</div>
      <div className="text-sm text-gray-500">{item.category} · {item.for_skin_type}</div>
      <div className="text-sm">₩{item.price_krw?.toLocaleString?.() ?? "-"} · 평점 {Number(item.rating_avg).toFixed(1)}</div>
    </div>
  );
}
