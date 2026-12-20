import fs from 'node:fs';
import path from 'node:path';
import assert from 'node:assert/strict';
import {fileURLToPath} from 'node:url';
import {execFileSync} from 'node:child_process';
const here=path.dirname(fileURLToPath(import.meta.url)),root=path.resolve(here,'../../..');
const read=p=>fs.readFileSync(path.resolve(root,p),'utf8').replaceAll('\r\n','\n');
const m=JSON.parse(read('report/diagrams/rp08/manifest.json'));
const cov=JSON.parse(read('report/diagrams/rp08/coverage.json'));
const rendered=JSON.parse(read('report/diagrams/rp08/render-manifest.json'));
const ds=m.diagrams,ids=new Set(ds.map(d=>d.id));
assert.equal(ds.length,35);assert.equal(ids.size,35);
const expected={activity:11,sequence:11,state:9,domain:4};
for(const [kind,n] of Object.entries(expected))assert.equal(ds.filter(d=>d.kind===kind).length,n);
const uc={};
for(const match of read('report/research/rp07-use-cases.md').matchAll(/^- \*\*(UC\d+[a-z]?-[MAE]\d+):\*\* (.*?) \[([^\]]+)\]$/gm))uc[match[1]]=match[3].split(/\s+/);
assert.equal(Object.keys(uc).length,108);
const actual=Object.fromEntries(Object.keys(uc).map(s=>[s,[]]));
const tex=read('report/main.tex');
for(const d of ds){
 assert.equal(d.review_state,'pending',d.id+' unexpected automatic approval');
 const elems=[];
 if(d.kind==='sequence'){
  const lifelines=new Set(d.lifelines.map(l=>l.id));
  function visit(ss,p=''){
   ss.forEach((s,i)=>{
    const loc=p+(i+1);
    if(s.type==='frame'){
     assert.ok(['alt','opt'].includes(s.operator),d.id+' unsupported/fallthrough-prone fragment');
     assert.ok(s.operands.length>0);
     for(const [j,o] of s.operands.entries()){assert.ok(o.guard);visit(o.steps,loc+'.'+(j+1)+'.');}
    }else{
     elems.push([loc,s]);
     if(s.type==='message'){assert.ok(lifelines.has(s.from));assert.ok(lifelines.has(s.to));}
     if(s.type==='ref')assert.ok(/^SD\d+$/.test(s.target)&&ids.has(s.target),d.id+' invalid interaction ref');
    }
   });
  }visit(d.steps);
 }else{
  const ns=new Set(d.nodes.map(n=>n.id));assert.equal(ns.size,d.nodes.length);
  elems.push(...d.nodes.map(n=>[n.id,n]));
  d.edges.forEach((e,i)=>{assert.ok(ns.has(e.from)&&ns.has(e.to),d.id+' dangling edge');elems.push([`e${i+1}:${e.from}->${e.to}`,e]);});
  if(d.kind==='activity'){
   const starts=d.nodes.filter(n=>n.kind==='initial');assert.equal(starts.length,1);
   const reached=new Set([starts[0].id]);let size;
   do{size=reached.size;for(const e of d.edges)if(reached.has(e.from)&&e.kind!=='note')reached.add(e.to);}while(size!==reached.size);
   for(const n of d.nodes){
    if(n.kind!=='note')assert.ok(reached.has(n.id),d.id+' unreachable '+n.id);
    if(['action','decision'].includes(n.kind))assert.ok(d.edges.filter(e=>e.to===n.id&&e.kind!=='note').length<=1,d.id+' implicit join at '+n.id);
    if(n.kind==='action')assert.ok(d.edges.filter(e=>e.from===n.id&&e.kind!=='note').length<=1,d.id+' use an explicit decision/fork at '+n.id);
    if(n.kind==='decision')for(const e of d.edges.filter(e=>e.from===n.id))assert.ok(e.label?.startsWith('['),d.id+' missing decision guard');
   }
  }
  if(d.kind==='state'){
   const initial=d.nodes.filter(n=>n.kind==='initial');assert.equal(initial.length,1);
   const outgoing=d.edges.filter(e=>e.from===initial[0].id&&e.kind!=='note');assert.equal(outgoing.length,1,d.id+' initial pseudostate needs one outgoing transition');
   assert.ok(!outgoing[0].label,d.id+' initial transition cannot have trigger/guard');
  }
  if(d.kind==='domain')for(const e of d.edges.filter(e=>e.kind!=='note'&&e.kind!=='generalization')){
   assert.match(e.tail??'',/^(1|0\.\.1|0\.\.\*|1\.\.\*)$/);assert.match(e.head??'',/^(1|0\.\.1|0\.\.\*|1\.\.\*)$/);
  }
 }
 const refs=new Set();
 for(const [loc,e] of elems)for(const r of e.refs??[]){assert.ok(uc[r]||/^(N?FR\d+-AC\d+|BR\d+)$/.test(r),d.id+' unknown ref '+r);refs.add(r);if(uc[r])actual[r].push(d.id+':'+loc);}
 const steps=[...refs].filter(r=>uc[r]).sort();assert.deepEqual(d.uc_steps,steps,d.id+' stale step aggregate');
 for(const s of steps)for(const a of uc[s])refs.add(a);
 assert.deepEqual(d.refs,[...refs].sort(),d.id+' stale aggregate refs');
 const png=fs.readFileSync(path.join(root,'report/images/rp08',d.file+'.png'));
 assert.equal(png.subarray(0,8).toString('hex'),'89504e470d0a1a0a');assert.equal(png.readUInt32BE(16),2400);
 const r=rendered.diagrams.find(x=>x.id===d.id);assert.equal(r.height,png.readUInt32BE(20));assert.deepEqual(r.refs,d.refs);
 const svg=read('report/images/rp08/'+d.file+'.svg');assert.ok(svg.includes('<title>'+d.id));assert.ok(!/<script|<image\b|<foreignObject/i.test(svg));
 for(const color of svg.matchAll(/(?:fill|stroke)="([^"]+)"/g))assert.ok(['white','black','none','transparent','#000000','#ffffff'].includes(color[1].toLowerCase()),d.id+' non-monochrome '+color[1]);
 const panelFiles=d.kind==='activity'?r.pages.map(p=>p.file):[d.file];
 for(const file of panelFiles){
  const extension=d.kind==='activity'?'.pdf':'.png';
  assert.equal(tex.split('{images/rp08/'+file+extension+'}').length-1,1,d.id+' report panel missing/duplicated: '+file);
  if(d.kind==='activity')assert.equal(read('report/images/rp08/'+file+'.pdf').slice(0,5),'%PDF-');
 }
 if(d.kind==='activity'){
  assert.ok(d.lanes?.length>=2);const laneIds=new Set(d.lanes.map(l=>l.id));assert.equal(laneIds.size,d.lanes.length);
  for(const n of d.nodes)assert.ok(laneIds.has(n.lane),d.id+' unmapped responsibility '+n.id);
  for(let i=0;i<d.primary_path.length-1;i++)assert.ok(d.edges.some(e=>e.from===d.primary_path[i]&&e.to===d.primary_path[i+1]),d.id+' invalid primary path');
  const layout=JSON.parse(read('report/diagrams/rp08/layout/'+d.id.toLowerCase()+'.json'));
  assert.equal(layout.cuts.length-1,r.pages.length);
  const intersects=(a,b)=>a.x<b.x+b.w&&a.x+a.w>b.x&&a.y<b.y+b.h&&a.y+a.h>b.y;
  for(let i=0;i<layout.nodes.length;i++)for(let j=i+1;j<layout.nodes.length;j++)assert.ok(!intersects(layout.nodes[i],layout.nodes[j]),d.id+' overlapping nodes');
  for(const cut of layout.cuts.slice(1,-1)){
   for(const n of layout.nodes)assert.ok(!(cut>n.y&&cut<n.y+n.h),d.id+' node cut across pages');
   for(const edge of layout.routes)if(edge.label)assert.ok(!(cut>edge.label.y&&cut<edge.label.y+edge.label.h),d.id+' guard cut across pages');
  }
  const markers=new Map();
  for(const c of layout.crossing){const cut=c.boundary==='bottom'?c.page:c.page-1;const k=cut+':'+c.edge+':'+c.x;(markers.get(k)??markers.set(k,[]).get(k)).push(c);}
  for(const [k,a] of markers){assert.equal(a.length,2,d.id+' unpaired continuation '+k);assert.deepEqual(a.map(x=>x.boundary).sort(),['bottom','top']);}
  for(const edge of layout.routes){
   for(let i=1;i<edge.points.length;i++)assert.ok(edge.points[i][0]===edge.points[i-1][0]||edge.points[i][1]===edge.points[i-1][1],d.id+' nonorthogonal route');
   if(edge.label){const c=edge.label;let distance=Infinity;
    for(let i=1;i<edge.points.length;i++){
     const a=edge.points[i-1],b=edge.points[i],left=Math.min(a[0],b[0]),right=Math.max(a[0],b[0]),top=Math.min(a[1],b[1]),bottom=Math.max(a[1],b[1]);
     const dx=Math.max(0,c.x-right,left-(c.x+c.w)),dy=Math.max(0,c.y-bottom,top-(c.y+c.h));distance=Math.min(distance,dx+dy);
    }
    assert.ok(distance<=24.01,d.id+' guard detached from its own control edge');
   }
  }
  for(const page of r.pages)for(const boundary of ['top','bottom']){const mm=layout.crossing.filter(x=>x.page===page.page&&x.boundary===boundary);for(let i=0;i<mm.length;i++)for(let j=i+1;j<mm.length;j++)assert.ok(Math.hypot(mm[i].x-mm[j].x,mm[i].y-mm[j].y)>=38,d.id+' continuation labels overlap');}
  const arrowEdges=[];
  for(const page of r.pages){
   const png=fs.readFileSync(path.join(root,'report/images/rp08',page.file+'.png'));
   assert.equal(png.readUInt32BE(16),2400);assert.equal(png.readUInt32BE(20),page.height);
   const svg=read('report/images/rp08/'+page.file+'.svg');
   for(const lane of d.lanes)assert.ok(svg.includes(lane.title.split(' ').slice(0,2).join(' ')),d.id+' missing repeated lane heading');
   assert.ok(svg.includes('Phần '+page.page+'/'+page.total));
   assert.ok(!svg.includes('marker-end='));
   for(const [,edge,route,tip] of svg.matchAll(/<path data-edge="e(\d+)" d="([^"]+)"[^>]*\/><polygon data-arrow="e\1" points="([^"]+)"/g)){
    const points=[...route.matchAll(/[ML]([-\d.]+) ([-\d.]+)/g)].map(p=>p.slice(1).map(Number));
    const [x,y]=points.at(-1),[px,py]=points.at(-2);
    const [tx,ty,bx,by,cx,cy]=tip.split(/[ ,]+/).map(Number);
    assert.deepEqual([tx,ty],[x,y],d.id+' arrow tip detached from its endpoint');
    assert.ok((tx-(bx+cx)/2)*(x-px)+(ty-(by+cy)/2)*(y-py)>0,d.id+' arrow points away from its endpoint');
    arrowEdges.push(Number(edge));
   }
  }
  assert.deepEqual(arrowEdges.sort((a,b)=>a-b),layout.routes.map(route=>route.edge+1).sort((a,b)=>a-b),d.id+' needs one arrow per destination');
 }
}
assert.deepEqual(cov.uc_steps,actual,'Coverage paths stale');assert.ok(Object.values(actual).every(a=>a.length));
const fr={};for(const [s,acs] of Object.entries(uc))for(const ac of acs)(fr[ac]??=[]).push(s);
assert.equal(Object.keys(fr).length,82);assert.deepEqual(cov.fr_acs,fr);
let quality=[];
for(let i=1;i<=9;i++){
 const p='docs/requirements/quality/nfr'+String(i).padStart(2,'0')+'.md';
 quality.push(...[...read(p).matchAll(/^- \*\*(NFR\d+-AC\d+)\*\*/gm)].map(x=>x[1]));
}
assert.equal(quality.length,42);assert.deepEqual(cov.nfr_acs.map(x=>x.ac),quality);
for(const x of cov.nfr_acs){assert.ok(x.verification_obligation);for(const id of x.diagrams)assert.ok(ids.has(id));}
// Compare actual approved text with committed RP07 baseline, not with a generated copy.
const before=execFileSync('git',['show','HEAD:report/main.tex'],{cwd:root,encoding:'utf8'}).replaceAll('\r\n','\n');
const acLines=s=>s.split('\n').filter(l=>/^\\item \\textbf\{N?FR\d+-AC\d+\}/.test(l));
assert.equal(acLines(tex).length,124);assert.deepEqual(acLines(tex),acLines(before),'Approved report AC text changed');
for(const dir of ['docs/requirements/functional','docs/requirements/quality'])for(const file of fs.readdirSync(path.join(root,dir)).filter(f=>/^(n?fr)\d+\.md$/.test(f))){
 const p=dir+'/'+file;assert.equal(read(p),execFileSync('git',['show','HEAD:'+p],{cwd:root,encoding:'utf8'}).replaceAll('\r\n','\n'),p+' approved source changed');
}
const labels=[...tex.matchAll(/\\label\{([^}]+)\}/g)].map(x=>x[1]);assert.equal(new Set(labels).size,labels.length,'Duplicate LaTeX labels');
const bib=[...tex.matchAll(/\\bibitem(?:\[[^\]]*\])?\{([^}]+)\}/g)].map(x=>x[1]);assert.equal(new Set(bib).size,bib.length);
const cited=new Set([...tex.matchAll(/\\cite(?:p|t|alp)?(?:\[[^\]]*\])?\{([^}]+)\}/g)].flatMap(x=>x[1].split(',')));
for(const k of cited)assert.ok(bib.includes(k),'Missing bibliography '+k);for(const k of bib)assert.ok(cited.has(k),'Uncited bibliography '+k);
const env=[];for(const match of tex.matchAll(/\\(begin|end)\{([^}]+)\}/g)){if(match[1]==='begin')env.push(match[2]);else assert.equal(env.pop(),match[2],'LaTeX environment mismatch');}assert.equal(env.length,0);
const panels=rendered.diagrams.reduce((n,d)=>n+(d.pages?.length||0),0);
console.log(JSON.stringify({result:'passed',diagrams:expected,continuous_base_pairs:35,activity_report_panels:panels,rp08_report_figures:panels+24,uc_steps:108,fr_acs:82,nfr_acs:42,approved_ac_text:'124 report AC lines and canonical FR/NFR files unchanged versus HEAD',bibliography:bib.length,limits:'Source/image/geometry checks only: no LaTeX compilation, application/model execution or human approval.'},null,2));
