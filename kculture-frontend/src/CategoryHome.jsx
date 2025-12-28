import React from "react";

export default function CategoryHome({ goSurveyOrReco }) {
  return (
    <div className="p-6 space-y-6">
      <h1 className="text-2xl font-bold">무엇부터 맞춤 추천받을까요?</h1>
      <div className="flex flex-wrap gap-4">
        <Card title="여행(관광)" desc="취향 설문 후 주변/대표 명소 추천"
          onClick={()=>goSurveyOrReco("travel")} />
        <Card title="음식" desc="매운맛·식단 설문 후 K-맛집 추천"
          onClick={()=>goSurveyOrReco("food")} />
        <Card title="화장품" desc="피부타입·예산 설문 후 K-뷰티 추천"
          onClick={()=>goSurveyOrReco("beauty")} />
      </div>
    </div>
  );
}

function Card({title, desc, onClick}) {
  return (
    <button onClick={onClick}
      className="w-full md:w-80 p-6 rounded-2xl shadow hover:shadow-lg text-left">
      <div className="text-xl font-semibold">{title}</div>
      <div className="text-gray-500 mt-2">{desc}</div>
    </button>
  );
}
