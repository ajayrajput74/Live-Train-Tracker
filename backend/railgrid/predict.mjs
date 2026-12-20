// Independent timetable-based corridor prediction. No external API calls.
const days=["SUN","MON","TUE","WED","THU","FRI","SAT"];
function minute(s){const m=/^(\d{1,2}):(\d{2})(?::\d{2})?$/.exec(String(s));return m&&+m[1]<24&&+m[2]<60?+m[1]*60+ +m[2]:null;}
export function predict(trains,from,to,now=Date.now()){
 const local=new Date(now+19800000),mid=Date.UTC(local.getUTCFullYear(),local.getUTCMonth(),local.getUTCDate()),out=[];
 for(const t of trains){
 const r=t.completeOrderedRoute;if(!Array.isArray(r)||!Array.isArray(t.runningDays))continue;
 const active=new Set(t.runningDays.map(d=>String(d).slice(0,3).toUpperCase()));
 const route=r.map(s=>{const day=Number(s.journeyDay),a=minute(s.arrivalTime),d=minute(s.departureTime);return {code:s.stationCode,day,a:a===null?null:(day-1)*1440+a,d:d===null?null:(day-1)*1440+d};});
 if(route.some(s=>!Number.isInteger(s.day)||s.day<1||s.day>15))continue;
 for(let i=0;i<route.length;i++)for(let j=i+1;j<route.length;j++){
 const a=route[i],b=route[j];if(!((a.code===from&&b.code===to)||(a.code===to&&b.code===from)))continue;
 if(a.d===null||b.a===null||b.a<=a.d)continue;
 for(let offset=0;offset<Math.max(...route.map(s=>s.day));offset++){
 const origin=mid-offset*86400000;if(!active.has(days[new Date(origin).getUTCDay()]))continue;
 const m=(now+19800000-origin)/60000;if(m<a.d||m>b.a)continue;
 let state="estimated_moving",station=null;for(let k=i;k<=j;k++){const s=route[k];if(s.a!==null&&s.d!==null&&m>=s.a&&m<=s.d){state="scheduled_halt";station=s.code;break;}}
 out.push({train:String(t.trainNumber),name:t.trainName,run_date:new Date(origin).toISOString().slice(0,10),direction:a.code+"-"+b.code,state,station,progress:Math.max(0,Math.min(1,(m-a.d)/(b.a-a.d))),source:"timetable_only"});
 }
 }
 }
 const unique=[...new Map(out.map(x=>[x.train+":"+x.run_date,x])).values()];
 return {from,to,coverage:"schedule_only",estimated_moving:unique.filter(x=>x.state==="estimated_moving").length,scheduled_halts:unique.filter(x=>x.state==="scheduled_halt").length,actual_moving:null,signal_waiting:null,trains:unique,notice:"Not live observations. Delays, cancellations, freight and unscheduled stops are not known."};
}
