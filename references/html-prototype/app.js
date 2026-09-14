const units = [
  { id: "cup", label: "xicara", type: "volume", toBase: 240 },
  { id: "tbsp", label: "colher de sopa", type: "volume", toBase: 15 },
  { id: "tsp", label: "colher de cha", type: "volume", toBase: 5 },
  { id: "ml", label: "ml", type: "volume", toBase: 1 },
  { id: "l", label: "litro", type: "volume", toBase: 1000 },
  { id: "g", label: "grama", type: "mass", toBase: 1 },
  { id: "kg", label: "kg", type: "mass", toBase: 1000 },
  { id: "oz", label: "oz", type: "mass", toBase: 28.3495 },
  { id: "c", label: "°C", type: "temp" },
  { id: "f", label: "°F", type: "temp" },
];

const ingredients = [
  { id: "flour", label: "farinha de trigo", gramsPerMl: 0.53 },
  { id: "sugar", label: "acucar", gramsPerMl: 0.85 },
  { id: "butter", label: "manteiga", gramsPerMl: 0.96 },
  { id: "milk", label: "leite", gramsPerMl: 1.03 },
  { id: "water", label: "agua", gramsPerMl: 1 },
  { id: "oil", label: "oleo", gramsPerMl: 0.92 },
  { id: "cocoa", label: "cacau em po", gramsPerMl: 0.45 },
];

const panAreas = {
  "round-20": Math.PI * 10 * 10,
  "round-24": Math.PI * 12 * 12,
  "rect-20x30": 20 * 30,
};

const state = {
  activeScreen: "home",
  history: JSON.parse(localStorage.getItem("conversionHistory") || "[]"),
  recipeItems: [],
  adaptedText: "",
};

const screenTitles = {
  home: "Inicio",
  converter: "Converter",
  "add-recipe": "Adicionar receita",
  "review-recipe": "Conferir receita",
  "adapt-recipe": "Adaptar receita",
  "adapted-recipe": "Receita adaptada",
  settings: "Configuracoes",
};

const els = {
  backButton: document.querySelector("#backButton"),
  screenTitle: document.querySelector("#screenTitle"),
  quantityInput: document.querySelector("#quantityInput"),
  fromUnit: document.querySelector("#fromUnit"),
  toUnit: document.querySelector("#toUnit"),
  ingredientField: document.querySelector("#ingredientField"),
  ingredientSelect: document.querySelector("#ingredientSelect"),
  conversionResult: document.querySelector("#conversionResult"),
  historyList: document.querySelector("#historyList"),
  emptyHistory: document.querySelector("#emptyHistory"),
  clearHistoryButton: document.querySelector("#clearHistoryButton"),
  recipeText: document.querySelector("#recipeText"),
  parseRecipeButton: document.querySelector("#parseRecipeButton"),
  ingredientList: document.querySelector("#ingredientList"),
  addLineButton: document.querySelector("#addLineButton"),
  metricToggle: document.querySelector("#metricToggle"),
  originalServings: document.querySelector("#originalServings"),
  targetServings: document.querySelector("#targetServings"),
  panToggle: document.querySelector("#panToggle"),
  panFields: document.querySelector("#panFields"),
  originalPan: document.querySelector("#originalPan"),
  targetPan: document.querySelector("#targetPan"),
  adaptRecipeButton: document.querySelector("#adaptRecipeButton"),
  adaptedList: document.querySelector("#adaptedList"),
  adaptedNote: document.querySelector("#adaptedNote"),
  copyRecipeButton: document.querySelector("#copyRecipeButton"),
};

function byId(id) {
  return units.find((unit) => unit.id === id);
}

function formatNumber(value) {
  if (!Number.isFinite(value)) return "";
  return new Intl.NumberFormat("pt-BR", {
    maximumFractionDigits: value < 10 ? 2 : 1,
  }).format(value);
}

function needsIngredient(from, to) {
  return from.type !== to.type && [from.type, to.type].includes("volume") && [from.type, to.type].includes("mass");
}

function convertTemperature(quantity, fromId, toId) {
  if (fromId === toId) return quantity;
  if (fromId === "f" && toId === "c") return (quantity - 32) * (5 / 9);
  if (fromId === "c" && toId === "f") return quantity * (9 / 5) + 32;
  return null;
}

function convert(quantity, fromId, toId, ingredientId) {
  const from = byId(fromId);
  const to = byId(toId);

  if (!from || !to || !Number.isFinite(quantity)) {
    return { ok: false, reason: "Informe uma quantidade valida." };
  }

  if (from.type === "temp" || to.type === "temp") {
    if (from.type !== "temp" || to.type !== "temp") {
      return { ok: false, reason: "Temperatura so converte para temperatura." };
    }
    return { ok: true, value: convertTemperature(quantity, fromId, toId), note: "Temperatura nao depende de ingrediente." };
  }

  if (from.type === to.type) {
    const value = (quantity * from.toBase) / to.toBase;
    return { ok: true, value, note: "Nenhum ingrediente necessario." };
  }

  const ingredient = ingredients.find((item) => item.id === ingredientId);
  if (!ingredient) {
    return { ok: false, reason: "Escolha um ingrediente para converter volume em peso." };
  }

  if (from.type === "volume" && to.type === "mass") {
    const ml = quantity * from.toBase;
    return { ok: true, value: (ml * ingredient.gramsPerMl) / to.toBase, note: `Usando equivalencia de ${ingredient.label}.` };
  }

  if (from.type === "mass" && to.type === "volume") {
    const grams = quantity * from.toBase;
    return { ok: true, value: grams / ingredient.gramsPerMl / to.toBase, note: `Usando equivalencia de ${ingredient.label}.` };
  }

  return { ok: false, reason: "Conversao nao suportada ainda." };
}

function populateSelects() {
  const unitOptions = units.map((unit) => `<option value="${unit.id}">${unit.label}</option>`).join("");
  els.fromUnit.innerHTML = unitOptions;
  els.toUnit.innerHTML = unitOptions;
  els.fromUnit.value = "cup";
  els.toUnit.value = "ml";
  els.ingredientSelect.innerHTML = ingredients.map((item) => `<option value="${item.id}">${item.label}</option>`).join("");
}

function updateConverter(saveHistory = false) {
  const quantity = Number(els.quantityInput.value);
  const from = byId(els.fromUnit.value);
  const to = byId(els.toUnit.value);
  const ingredientRequired = needsIngredient(from, to);
  els.ingredientField.classList.toggle("is-hidden", !ingredientRequired);

  const result = convert(quantity, from.id, to.id, els.ingredientSelect.value);
  const expression = `${formatNumber(quantity)} ${from.label} =`;

  if (result.ok) {
    els.conversionResult.innerHTML = `
      <span>${expression}</span>
      <strong>${formatNumber(result.value)} ${to.label}</strong>
      <small>${result.note}</small>
    `;
    if (saveHistory) {
      addHistory(`${formatNumber(quantity)} ${from.label}`, `${formatNumber(result.value)} ${to.label}`);
    }
  } else {
    els.conversionResult.innerHTML = `
      <span>${expression}</span>
      <strong>Sem resultado</strong>
      <small>${result.reason}</small>
    `;
  }
}

function addHistory(input, output) {
  const item = { input, output };
  state.history = [item, ...state.history.filter((old) => old.input !== input || old.output !== output)].slice(0, 5);
  localStorage.setItem("conversionHistory", JSON.stringify(state.history));
  renderHistory();
}

function renderHistory() {
  els.emptyHistory.style.display = state.history.length ? "none" : "block";
  els.historyList.innerHTML = state.history
    .map((item) => `<li><span>${item.input}</span><strong>${item.output}</strong></li>`)
    .join("");
}

function navigate(screenId) {
  document.querySelectorAll(".screen").forEach((screen) => {
    screen.classList.toggle("is-active", screen.id === screenId);
  });
  state.activeScreen = screenId;
  els.screenTitle.textContent = screenTitles[screenId] || "Receita na Medida";
  els.backButton.classList.toggle("is-hidden", screenId === "home");
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function parseRecipe(text) {
  const lines = text
    .split("\n")
    .map((line) => line.trim())
    .filter(Boolean);

  return lines.map((line) => {
    const quantityMatch = line.match(/^(\d+(?:[,.]\d+)?|\d+\/\d+)/);
    const quantity = quantityMatch ? parseQuantity(quantityMatch[1]) : null;
    const lower = line.toLowerCase();
    const unit = detectUnit(lower);
    const name = lower
      .replace(/^(\d+(?:[,.]\d+)?|\d+\/\d+)\s*/, "")
      .replace(unit?.pattern || "", "")
      .replace(/\bde\b/g, "")
      .trim();

    return {
      quantity,
      unitId: unit?.id || "",
      name: name || line,
      original: line,
      confidence: quantity && unit ? "ok" : "review",
    };
  });
}

function parseQuantity(value) {
  if (value.includes("/")) {
    const [top, bottom] = value.split("/").map(Number);
    return bottom ? top / bottom : null;
  }
  return Number(value.replace(",", "."));
}

function detectUnit(line) {
  const aliases = [
    { id: "cup", pattern: /\b(xicara|xicaras|cup|cups)\b/ },
    { id: "tbsp", pattern: /\b(colheres de sopa|colher de sopa|tablespoon|tablespoons|tbsp)\b/ },
    { id: "tsp", pattern: /\b(colheres de cha|colher de cha|teaspoon|teaspoons|tsp)\b/ },
    { id: "ml", pattern: /\b(ml|mililitros|mililitro)\b/ },
    { id: "l", pattern: /\b(litro|litros|l)\b/ },
    { id: "g", pattern: /\b(g|grama|gramas)\b/ },
    { id: "kg", pattern: /\b(kg|quilo|quilos)\b/ },
    { id: "oz", pattern: /\b(oz|onca|oncas)\b/ },
    { id: "f", pattern: /\b(f|°f|fahrenheit)\b/ },
    { id: "c", pattern: /\b(c|°c|celsius)\b/ },
  ];
  return aliases.find((alias) => alias.pattern.test(line));
}

function renderRecipeItems() {
  els.ingredientList.innerHTML = state.recipeItems
    .map((item, index) => {
      const unitOptions = [`<option value="">sem unidade</option>`]
        .concat(units.map((unit) => `<option value="${unit.id}" ${unit.id === item.unitId ? "selected" : ""}>${unit.label}</option>`))
        .join("");
      return `
        <div class="ingredient-row" data-index="${index}">
          <input aria-label="Quantidade" value="${item.quantity ?? ""}" inputmode="decimal" />
          <select aria-label="Unidade">${unitOptions}</select>
          <input aria-label="Item" value="${escapeHtml(item.name)}" />
        </div>
      `;
    })
    .join("");
}

function syncRecipeItemsFromDom() {
  state.recipeItems = [...els.ingredientList.querySelectorAll(".ingredient-row")].map((row) => {
    const [quantityInput, unitSelect, nameInput] = row.querySelectorAll("input, select");
    return {
      quantity: quantityInput.value ? Number(quantityInput.value.replace(",", ".")) : null,
      unitId: unitSelect.value,
      name: nameInput.value.trim(),
      original: nameInput.value.trim(),
      confidence: quantityInput.value && unitSelect.value ? "ok" : "review",
    };
  });
}

function findIngredientByName(name) {
  const normalized = name.toLowerCase();
  if (normalized.includes("farinha")) return "flour";
  if (normalized.includes("acucar")) return "sugar";
  if (normalized.includes("manteiga")) return "butter";
  if (normalized.includes("leite")) return "milk";
  if (normalized.includes("agua")) return "water";
  if (normalized.includes("oleo")) return "oil";
  if (normalized.includes("cacau")) return "cocoa";
  return null;
}

function adaptationFactor() {
  const originalServings = Math.max(Number(els.originalServings.value) || 1, 1);
  const targetServings = Math.max(Number(els.targetServings.value) || originalServings, 1);
  let factor = targetServings / originalServings;

  if (els.panToggle.checked) {
    factor *= panAreas[els.targetPan.value] / panAreas[els.originalPan.value];
  }

  return factor;
}

function adaptRecipe() {
  syncRecipeItemsFromDom();
  const factor = adaptationFactor();
  const metric = els.metricToggle.checked;
  const warnings = [];

  const rows = state.recipeItems.map((item) => {
    if (!item.quantity || !item.unitId) {
      warnings.push(`Mantive "${item.name}" como estava porque faltava quantidade ou unidade.`);
      return { title: item.name, detail: "Manter medida original" };
    }

    const scaledQuantity = item.quantity * factor;
    let targetUnit = item.unitId;
    let value = scaledQuantity;
    let detail = "Quantidade ajustada";

    if (metric) {
      const sourceUnit = byId(item.unitId);
      if (sourceUnit?.type === "volume") {
        targetUnit = "ml";
      }
      if (sourceUnit?.type === "mass") {
        targetUnit = "g";
      }
      if (sourceUnit?.type === "temp") {
        targetUnit = "c";
      }

      if (sourceUnit?.type === "volume" && shouldPreferGrams(item.name)) {
        const ingredientId = findIngredientByName(item.name);
        if (ingredientId) {
          const result = convert(scaledQuantity, item.unitId, "g", ingredientId);
          if (result.ok) {
            value = result.value;
            targetUnit = "g";
            detail = "Convertido por ingrediente";
          }
        } else {
          warnings.push(`Mantive ${byId(item.unitId).label} em "${item.name}" porque o ingrediente nao tem equivalencia confiavel.`);
        }
      } else if (item.unitId !== targetUnit) {
        const result = convert(scaledQuantity, item.unitId, targetUnit, findIngredientByName(item.name));
        if (result.ok) {
          value = result.value;
        }
      }
    }

    return {
      title: `${formatNumber(value)} ${byId(targetUnit)?.label || ""} de ${item.name}`.trim(),
      detail,
    };
  });

  els.adaptedList.innerHTML = rows
    .map((row) => `<div class="result-row"><strong>${escapeHtml(row.title)}</strong><small>${escapeHtml(row.detail)}</small></div>`)
    .join("");

  const factorText = `Fator aplicado: ${formatNumber(factor)}x.`;
  els.adaptedNote.textContent = warnings.length ? `${factorText} ${warnings.join(" ")}` : `${factorText} Nenhuma pendencia encontrada.`;
  state.adaptedText = rows.map((row) => row.title).join("\n");
  navigate("adapted-recipe");
}

function shouldPreferGrams(name) {
  const normalized = name.toLowerCase();
  return ["farinha", "acucar", "manteiga", "cacau"].some((term) => normalized.includes(term));
}

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

document.addEventListener("click", (event) => {
  const target = event.target.closest("[data-screen]");
  if (target) {
    navigate(target.dataset.screen);
  }
});

els.backButton.addEventListener("click", () => {
  if (state.activeScreen === "review-recipe") navigate("add-recipe");
  else if (state.activeScreen === "adapt-recipe") navigate("review-recipe");
  else if (state.activeScreen === "adapted-recipe") navigate("adapt-recipe");
  else navigate("home");
});

["input", "change"].forEach((eventName) => {
  [els.quantityInput, els.fromUnit, els.toUnit, els.ingredientSelect].forEach((el) => {
    el.addEventListener(eventName, () => updateConverter(eventName === "change"));
  });
});

document.querySelector("#converterForm").addEventListener("submit", (event) => {
  event.preventDefault();
  updateConverter(true);
});

document.querySelector("#swapUnits").addEventListener("click", () => {
  const oldFrom = els.fromUnit.value;
  els.fromUnit.value = els.toUnit.value;
  els.toUnit.value = oldFrom;
  updateConverter(true);
});

els.clearHistoryButton.addEventListener("click", () => {
  state.history = [];
  localStorage.removeItem("conversionHistory");
  renderHistory();
});

els.parseRecipeButton.addEventListener("click", () => {
  state.recipeItems = parseRecipe(els.recipeText.value);
  renderRecipeItems();
  navigate("review-recipe");
});

els.addLineButton.addEventListener("click", () => {
  syncRecipeItemsFromDom();
  state.recipeItems.push({ quantity: null, unitId: "", name: "", original: "", confidence: "review" });
  renderRecipeItems();
});

els.panToggle.addEventListener("change", () => {
  els.panFields.classList.toggle("is-open", els.panToggle.checked);
});

els.adaptRecipeButton.addEventListener("click", adaptRecipe);

els.copyRecipeButton.addEventListener("click", async () => {
  if (!state.adaptedText) return;
  await navigator.clipboard.writeText(state.adaptedText);
  els.copyRecipeButton.textContent = "Copiado";
  setTimeout(() => {
    els.copyRecipeButton.textContent = "Copiar";
  }, 1400);
});

populateSelects();
renderHistory();
updateConverter(false);
