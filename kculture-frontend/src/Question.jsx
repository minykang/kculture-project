import React from "react";

export default function Question({ question, selection, onSelect }) {
  const { id: questionId, title, type, options } = question;

  const isSelected = (optionId) => {
    if (type === "multi-select") {
      return selection?.includes(optionId);
    }
    return selection === optionId;
  };

  return (
    <div className="space-y-3">
      <h2 className="text-lg font-semibold">{title}</h2>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        {options.map((opt) => (
          <button
            key={opt.id}
            type="button"
            onClick={() => onSelect(questionId, opt.id)}
            className={`p-4 rounded-lg border-2 text-left transition-colors
              ${
                isSelected(opt.id)
                  ? "bg-indigo-100 border-indigo-500 font-semibold"
                  : "bg-white border-gray-300 hover:border-gray-400"
              }
            `}
          >
            {opt.label}
          </button>
        ))}
      </div>
    </div>
  );
}