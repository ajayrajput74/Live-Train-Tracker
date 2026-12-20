# Free-tier deployment
Use a separate Worker named railgrid-api. Existing Rail Mesh remains unchanged.
In D1 rail-tracker-db Console execute schema.sql. In Worker settings bind D1 as DB. Set INGEST_KEY as a secret, never commit its value.
For deployment with Wrangler, replace the database_id placeholder in wrangler.toml, create assets directory, and place a licensed compatible trains.json dataset there. Preserve its license. Run npx wrangler deploy from backend/railgrid. Set secret with npx wrangler secret put INGEST_KEY.
Dashboard-only alternative: create a Worker, use worker.js with the predict.mjs import removed and its contents prepended (remove export from export function predict). Bind DB and add secret. Prediction endpoint returns 503 until TIMETABLE assets are configured.
Check /api/health and /api/section?from=KTE&to=NKJ. Empty observations do not mean no trains. No upstream live collector is configured. Do not enable paid services. Deployment and runtime tests remain pending.
