import {predict} from "./predict.mjs";
// RailGrid prototype: only ingest observations from authorized sources.
// Set INGEST_KEY as a Worker secret. DB is the existing D1 binding.
const json=(data,status=200)=>Response.json(data,{status,headers:{"Cache-Control":"no-store"}});
const station=s=>typeof s==="string"&&/^[A-Z0-9]{1,6}$/.test(s);
const date=s=>typeof s==="string"&&/^\d{4}-\d{2}-\d{2}$/.test(s);
export default {async fetch(req,env){
 const u=new URL(req.url),now=Math.floor(Date.now()/1000),cutoff=now-300;
 try{
 if(req.method==="GET"&&u.pathname==="/api/prediction"){
 const a=u.searchParams.get("from"),b=u.searchParams.get("to");if(!station(a)||!station(b)||a===b)return json({error:"Invalid stations"},400);
 if(!env.TIMETABLE)return json({error:"Timetable binding not configured"},503);
 const asset=await env.TIMETABLE.fetch(new Request("https://assets.local/trains.json"));if(!asset.ok)return json({error:"Timetable unavailable"},503);
 const trains=await asset.json();if(!Array.isArray(trains))return json({error:"Invalid timetable"},503);
 return json(predict(trains,a,b));
 }
 if(req.method==="GET"&&u.pathname==="/api/health")return json({service:"RailGrid",version:1,collector:"not_connected"});
 if(req.method==="POST"&&u.pathname==="/api/observations"){
 if(!env.INGEST_KEY||req.headers.get("Authorization")!=="Bearer "+env.INGEST_KEY)return json({error:"Unauthorized"},401);
 if(Number(req.headers.get("Content-Length"))>8192)return json({error:"Too large"},413);
 const raw=await req.text();if(raw.length>8192)return json({error:"Too large"},413);
 let o;try{o=JSON.parse(raw)}catch{return json({error:"Invalid JSON"},400)}
 if(!o||!/^\d{5}$/.test(o.train)||!date(o.run_date)||!station(o.from_station)||!station(o.to_station)||o.from_station===o.to_station||!["moving","stopped","unknown"].includes(o.state)||!Number.isInteger(o.observed_at)||o.observed_at>now+30||o.observed_at<now-86400||typeof o.source!=="string"||!o.source.trim()||o.source.length>80)return json({error:"Invalid observation"},400);
 await (env.DB || env['rail-tracker-db']).prepare("INSERT INTO railgrid_observations VALUES(?,?,?,?,?,?,?) ON CONFLICT(train,run_date) DO UPDATE SET from_station=excluded.from_station,to_station=excluded.to_station,state=excluded.state,observed_at=excluded.observed_at,source=excluded.source WHERE excluded.observed_at>railgrid_observations.observed_at").bind(o.train,o.run_date,o.from_station,o.to_station,o.state,o.observed_at,o.source).run();
 return json({accepted:true});
 }
 if(req.method==="GET"&&u.pathname==="/api/section"){
 const a=u.searchParams.get("from"),b=u.searchParams.get("to");if(!station(a)||!station(b)||a===b)return json({error:"Two different adjacent station codes required"},400);
 const {results}=await (env.DB || env['rail-tracker-db']).prepare("SELECT * FROM railgrid_observations WHERE ((from_station=? AND to_station=?) OR (from_station=? AND to_station=?)) AND observed_at>=? ORDER BY observed_at DESC LIMIT 501").bind(a,b,b,a,cutoff).all();
 const truncated=results.length>500,rows=results.slice(0,500);
 return json({from:a,to:b,coverage:"unknown",scope:"exact reported section only",freshness_seconds:300,observed_count:rows.length,moving:rows.filter(r=>r.state==="moving").length,stopped:rows.filter(r=>r.state==="stopped").length,unknown:rows.filter(r=>r.state==="unknown").length,waiting_for_signal:null,truncated,trains:rows,notice:"Counts are recent observations, not total railway traffic. Stopped does not establish signal waiting."});
 }
 if(req.method==="GET"&&u.pathname==="/api/train"){
 const n=u.searchParams.get("number"),d=u.searchParams.get("date");if(!/^\d{5}$/.test(n)||!date(d))return json({error:"Invalid train or run date"},400);
 const row=await (env.DB || env['rail-tracker-db']).prepare("SELECT * FROM railgrid_observations WHERE train=? AND run_date=?").bind(n,d).first();return json({status:!row?"unavailable":row.observed_at<cutoff?"stale":"recent_observation",observation:row||null});
 }
 return json({error:"Not found"},404);
 }catch{return json({error:"Service unavailable"},503)}
}};
