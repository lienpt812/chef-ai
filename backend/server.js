const express = require("express");
const cors = require("cors");
const dotenv = require("dotenv");

dotenv.config();

const app = express();
const PORT = Number(process.env.PORT || 3000);
const GEMINI_API_KEY = process.env.GEMINI_API_KEY || "";
const GEMINI_MODEL = process.env.GEMINI_MODEL || "gemini-1.5-flash";
const GEMINI_MODELS = buildModelPriority(
  process.env.GEMINI_MODELS,
  GEMINI_MODEL,
  ["gemini-1.5-flash", "gemini-1.5-flash-001", "gemini-1.5-flash-latest", "gemini-1.5-pro-latest"]
);
const MODEL_CACHE_TTL_MS = 5 * 60 * 1000;
let modelCache = { at: 0, models: null };

app.use(cors());
app.use(express.json({ limit: "1mb" }));

app.get("/health", (_req, res) => {
  res.json({
    ok: true,
    service: "chefai-backend",
    modelPriority: GEMINI_MODELS
  });
});

app.post("/ai/recipes", async (req, res) => {
  try {
    if (!GEMINI_API_KEY) {
      return res.status(500).json({ error: "Missing GEMINI_API_KEY on backend" });
    }

    const ingredients = Array.isArray(req.body?.ingredients) ? req.body.ingredients : [];
    const dishName = toStringSafe(req.body?.dishName, "");
    const dietary = Array.isArray(req.body?.dietary) ? req.body.dietary : [];
    const countRaw = Number(req.body?.count || (dishName ? 1 : 3));
    const count = Number.isFinite(countRaw) ? Math.max(1, Math.min(5, countRaw)) : 3;
    const language = (req.body?.language || "vi").toString();

    if (ingredients.length === 0 && !dishName) {
      return res.status(400).json({ error: "dishName or ingredients is required" });
    }

    const prompt = buildPrompt({ dishName, ingredients, dietary, count, language });

    const geminiResult = await generateWithFallback(prompt);
    if (!geminiResult.ok) {
      return res.status(502).json({
        error: "Gemini request failed",
        detail: geminiResult.error,
        attemptedModels: geminiResult.attemptedModels
      });
    }

    const data = geminiResult.data;

    const text =
      data?.candidates?.[0]?.content?.parts?.[0]?.text ||
      "";

    const parsed = safeParseRecipeJson(text);
    const recipesRaw = extractRecipesArray(parsed);
    if (!recipesRaw || recipesRaw.length === 0) {
      return res.status(502).json({ error: "Gemini returned invalid recipe schema", raw: text });
    }

    const recipes = recipesRaw.map(normalizeRecipe).filter(Boolean);

    if (recipes.length === 0) {
      return res.status(502).json({ error: "No valid recipes after normalization", raw: text });
    }

    return res.json({ recipes });
  } catch (error) {
    return res.status(500).json({
      error: "Internal server error",
      detail: error?.message || String(error)
    });
  }
});

function buildPrompt({ dishName, ingredients, dietary, count, language }) {
  const dietaryText = dietary.length > 0 ? `\nDietary: ${dietary.join(", ")}` : "";
  const sourceLine = dishName
    ? `Dish name: ${dishName}.`
    : `Ingredients: ${ingredients.join(", ")}.`;
  return `You are a cooking assistant. Generate exactly ${count} recipes in ${language === "vi" ? "Vietnamese" : "English"}.
${sourceLine}${dietaryText}

Return ONLY valid JSON with this exact schema:
{
  "recipes": [
    {
      "title": "string",
      "description": "string",
      "ingredients": [
        { "name": "string", "amount": "string" }
      ],
      "steps": [
        { "step": 1, "instruction": "string", "durationMinutes": 5 }
      ],
      "cookTime": 20,
      "prepTime": 10,
      "servings": 2,
      "difficulty": "Dễ|Trung bình|Khó",
      "category": "string"
    }
  ]
}

Return valid JSON only.`;
}

function safeParseRecipeJson(text) {
  if (!text || typeof text !== "string") return null;
  let cleaned = text.trim();
  if (cleaned.startsWith("```")) {
    cleaned = cleaned
      .replace(/^```json/i, "")
      .replace(/^```/, "")
      .replace(/```$/, "")
      .trim();
  }

  // Try direct JSON parsing first.
  try {
    return JSON.parse(cleaned);
  } catch (_e) {
    // If model adds prose, attempt to parse the first JSON object block.
    const firstBrace = cleaned.indexOf("{");
    const lastBrace = cleaned.lastIndexOf("}");
    if (firstBrace !== -1 && lastBrace !== -1 && lastBrace > firstBrace) {
      const jsonSlice = cleaned.slice(firstBrace, lastBrace + 1);
      try {
        return JSON.parse(jsonSlice);
      } catch (_e2) {
        return null;
      }
    }
    return null;
  }
}

function extractRecipesArray(parsed) {
  if (!parsed) return null;
  if (Array.isArray(parsed)) return parsed;
  if (Array.isArray(parsed.recipes)) return parsed.recipes;
  if (parsed.data && Array.isArray(parsed.data.recipes)) return parsed.data.recipes;
  if (parsed.result && Array.isArray(parsed.result)) return parsed.result;
  if (parsed.recipe && typeof parsed.recipe === "object") return [parsed.recipe];
  return null;
}

function normalizeRecipe(input) {
  if (!input || typeof input !== "object") return null;

  const title = toStringSafe(input.title, "Công thức AI");
  const description = toStringSafe(input.description, "Công thức do AI gợi ý");
  const cookTime = toPositiveInt(input.cookTime, 20);
  const prepTime = toPositiveInt(input.prepTime, 10);
  const servings = toPositiveInt(input.servings, 2);
  const difficulty = normalizeDifficulty(toStringSafe(input.difficulty, "Trung bình"));
  const category = toStringSafe(input.category, "Món AI");

  const ingredientsIn = Array.isArray(input.ingredients) ? input.ingredients : [];
  const ingredients = ingredientsIn
    .map((ing) => ({
      name: toStringSafe(ing?.name, "Nguyên liệu"),
      amount: toStringSafe(ing?.amount, "")
    }))
    .slice(0, 30);

  const stepsIn = Array.isArray(input.steps) ? input.steps : [];
  const steps = stepsIn
    .map((step, idx) => ({
      step: toPositiveInt(step?.step, idx + 1),
      instruction: toStringSafe(step?.instruction, "Thực hiện bước nấu."),
      durationMinutes: toPositiveInt(step?.durationMinutes, 0)
    }))
    .slice(0, 30);

  return {
    title,
    description,
    ingredients,
    steps,
    cookTime,
    prepTime,
    servings,
    difficulty,
    category
  };
}

function toStringSafe(value, fallback) {
  if (typeof value === "string" && value.trim()) return value.trim();
  return fallback;
}

function toPositiveInt(value, fallback) {
  const n = Number(value);
  if (!Number.isFinite(n)) return fallback;
  return Math.max(0, Math.round(n));
}

function normalizeDifficulty(raw) {
  const d = raw.toLowerCase();
  if (d.includes("dễ") || d.includes("easy")) return "Dễ";
  if (d.includes("khó") || d.includes("hard")) return "Khó";
  return "Trung bình";
}

function buildModelPriority(csv, primary, defaults) {
  const fromCsv = (csv || "")
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);

  return [...new Set([primary, ...fromCsv, ...defaults].filter(Boolean))];
}

async function generateWithFallback(prompt) {
  let lastError = null;
  const attemptedModels = [];
  const runtimeModels = await resolveRuntimeModels();

  for (const model of runtimeModels) {
    attemptedModels.push(model);

    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(GEMINI_API_KEY)}`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          contents: [{ parts: [{ text: prompt }] }],
          generationConfig: {
            temperature: 0.6,
            responseMimeType: "application/json"
          }
        })
      }
    );

    const data = await response.json();
    if (response.ok) {
      return { ok: true, data, model, attemptedModels };
    }

    console.error("Gemini API Error Detail:", JSON.stringify({
      status: response.status,
      model,
      data
    }, null, 2));

    lastError = {
      status: response.status,
      model,
      data
    };

    // Some projects still use deprecated model IDs; try next model on 404.
    if (response.status === 404) {
      continue;
    }

    // For non-404 errors (auth/quota/permission), fail fast.
    break;
  }

  return {
    ok: false,
    error: lastError || { message: "Unknown Gemini error" },
    attemptedModels
  };
}

async function resolveRuntimeModels() {
  const now = Date.now();
  if (modelCache.models && now - modelCache.at < MODEL_CACHE_TTL_MS) {
    return modelCache.models;
  }

  try {
    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models?key=${encodeURIComponent(GEMINI_API_KEY)}`,
      { method: "GET" }
    );

    const data = await response.json();
    if (!response.ok) {
      console.error("Gemini ListModels error:", JSON.stringify(data, null, 2));
      return GEMINI_MODELS;
    }

    const models = Array.isArray(data?.models) ? data.models : [];
    const available = models
      .filter((m) => Array.isArray(m.supportedGenerationMethods)
        && m.supportedGenerationMethods.includes("generateContent"))
      .map((m) => String(m.name || "").replace(/^models\//, ""))
      .filter(Boolean);

    if (available.length === 0) {
      return GEMINI_MODELS;
    }

    const priority = [];
    for (const preferred of GEMINI_MODELS) {
      if (available.includes(preferred)) {
        priority.push(preferred);
      }
    }
    for (const discovered of available) {
      if (!priority.includes(discovered)) {
        priority.push(discovered);
      }
    }

    modelCache = { at: now, models: priority };
    return priority;
  } catch (error) {
    console.error("Gemini ListModels exception:", error?.message || error);
    return GEMINI_MODELS;
  }
}

app.listen(PORT, () => {
  console.log(`Chef AI backend listening at http://localhost:${PORT}`);
});
