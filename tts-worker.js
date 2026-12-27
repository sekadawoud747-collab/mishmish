// Cloudflare Worker. Variables: AZURE_KEY (Secret), AZURE_REGION, FIREBASE_API_KEY, ORIGIN (https://NAME.github.io)
export default { async fetch(req, env) {
  const cors = { "Access-Control-Allow-Origin": env.ORIGIN, "Access-Control-Allow-Headers": "content-type,authorization", "Vary": "Origin" };
  if (req.method === "OPTIONS") return new Response(null, { headers: cors });
  const no = (s) => new Response("no", { status: s, headers: cors });
  if (req.method !== "POST" || req.headers.get("Origin") !== env.ORIGIN) return no(403);
  const idToken = (req.headers.get("Authorization") || "").slice(7);
  const who = await fetch("https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=" + env.FIREBASE_API_KEY,
    { method: "POST", headers: { "content-type": "application/json", referer: env.ORIGIN + "/" }, body: JSON.stringify({ idToken }) });
  if (!who.ok) return no(401);
  const { text = "", voice } = await req.json();
  const name = voice === "ar-EG-ShakirNeural" ? voice : "ar-EG-SalmaNeural";
  const safe = String(text).slice(0, 600).replace(/[<>&]/g, " ");
  const res = await fetch(`https://${env.AZURE_REGION}.tts.speech.microsoft.com/cognitiveservices/v1`, {
    method: "POST",
    headers: { "Ocp-Apim-Subscription-Key": env.AZURE_KEY, "Content-Type": "application/ssml+xml", "X-Microsoft-OutputFormat": "audio-24khz-48kbitrate-mono-mp3", "User-Agent": "beit" },
    body: `<speak version="1.0" xml:lang="ar-EG"><voice name="${name}"><prosody rate="0%">${safe}</prosody></voice></speak>`,
  });
  return res.ok ? new Response(res.body, { headers: { ...cors, "content-type": "audio/mpeg" } }) : no(502);
} };
