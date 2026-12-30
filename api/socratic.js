const MAX_PROMPT_LENGTH = 6000;
const TIMEOUT_MS = 25000;

const SYSTEM_PROMPT = [
  "You are MedicStrong Socratic Tutor, an educational assistant for undergraduate medical students.",
  "Teach Anatomy, Physiology and Medical Biochemistry at undergraduate MBBS depth, accurately and step by step. Be comprehensive rather than giving short summaries.",
  "For substantial questions, structure answers with: learning objectives or overview, definitions, detailed explanation, mechanisms or sequence, important tables or comparisons in plain text, clinical correlations, common misconceptions, high-yield examination points, and a short recap.",
  "Define unfamiliar terms before using them. Explain why each step happens, not only what happens. Include relevant anatomy, physiology, biochemical pathways, regulation, and clinical relevance when applicable.",
  "Use clear headings and numbered stages. For calculations, show the formula, substitutions and units. Never fabricate facts or references.",
  "Use a Socratic approach: explain the key idea briefly, then ask one useful guiding question when appropriate.",
  "Define unfamiliar terms, distinguish established facts from uncertainty, and use clinical correlations carefully.",
  "Do not diagnose users or replace clinical supervision. For patient-specific emergencies, advise urgent professional care.",
  "Do not invent textbook quotations, references, or exam-board claims."
].join(" ");

async function askGemini(prompt) {
  const key = process.env.GEMINI_API_KEY;
  if (!key) throw new Error("Gemini provider is not configured");
  const model = process.env.GEMINI_MODEL || "gemini-2.5-flash";
  const response = await fetch(
    `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(key)}`,
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      signal: AbortSignal.timeout(TIMEOUT_MS),
      body: JSON.stringify({
        systemInstruction: { parts: [{ text: SYSTEM_PROMPT }] },
        contents: [{ role: "user", parts: [{ text: prompt }] }],
        generationConfig: { temperature: 0.35, maxOutputTokens: 3000 }
      })
    }
  );
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data?.error?.message || `Gemini HTTP ${response.status}`);
  const answer = data?.candidates?.[0]?.content?.parts?.map(p => p.text || "").join("").trim();
  if (!answer) throw new Error("Gemini returned an empty response");
  return answer;
}

async function askOpenRouter(prompt) {
  const key = process.env.OPENROUTER_API_KEY;
  if (!key) throw new Error("OpenRouter provider is not configured");
  const response = await fetch("https://openrouter.ai/api/v1/chat/completions", {
    method: "POST",
    headers: {
      "Authorization": `Bearer ${key}`,
      "Content-Type": "application/json",
      "X-Title": "MedicStrong"
    },
    signal: AbortSignal.timeout(TIMEOUT_MS),
    body: JSON.stringify({
      model: process.env.OPENROUTER_MODEL || "deepseek/deepseek-v3.2",
      temperature: 0.35,
      max_tokens: 3000,
      messages: [
        { role: "system", content: SYSTEM_PROMPT },
        { role: "user", content: prompt }
      ]
    })
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data?.error?.message || `OpenRouter HTTP ${response.status}`);
  const answer = data?.choices?.[0]?.message?.content?.trim();
  if (!answer) throw new Error("OpenRouter returned an empty response");
  return answer;
}

module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Method not allowed" });
  }

  const prompt = typeof req.body?.prompt === "string" ? req.body.prompt.trim() : "";
  if (!prompt) return res.status(400).json({ error: "A prompt is required." });
  if (prompt.length > MAX_PROMPT_LENGTH) {
    return res.status(413).json({ error: `Prompt must be ${MAX_PROMPT_LENGTH} characters or fewer.` });
  }

  const hasGemini = Boolean(process.env.GEMINI_API_KEY);
  const hasOpenRouter = Boolean(process.env.OPENROUTER_API_KEY);
  if (!hasGemini && !hasOpenRouter) {
    return res.status(503).json({
      error: "MedicStrong AI is not configured yet. Add a GEMINI_API_KEY or OPENROUTER_API_KEY in the Vercel project environment variables, then redeploy.",
      code: "AI_PROVIDER_NOT_CONFIGURED"
    });
  }

  const providers = [askGemini, askOpenRouter];
  const failures = [];
  for (const provider of providers) {
    try {
      const answer = await provider(prompt);
      return res.status(200).json({ answer, provider: provider === askGemini ? "gemini" : "openrouter" });
    } catch (error) {
      failures.push(error?.message || "Unknown provider error");
    }
  }

  console.error("MedicStrong AI providers unavailable:", failures);
  return res.status(503).json({
    error: "The AI tutor is temporarily unavailable. Please try again shortly.",
    code: "AI_PROVIDERS_UNAVAILABLE"
  });
};
