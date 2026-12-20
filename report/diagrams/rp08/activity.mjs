/** Responsibility-partitioned activity rendering. Pure SVG; no TeX or server.
 * Semantic nodes/edges stay in manifest. Pagination splits presentation only.
 */
import assert from 'node:assert/strict';
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const snap=n=>Math.ceil(n/20)*20;
function wrap(s,n){const out=[];for(const line of String(s).split('\n')){let row='';for(const w of line.split(/\s+/)){if(row&&row.length+w.length+1>n){out.push(row);row=w;}else row+=(row?' ':'')+w;}out.push(row);}return out;}
function text(s,x,y,{size=22,limit=36,bold=false,anchor='middle'}={}){const rows=wrap(s,limit);return rows.map((r,i)=>`<text x="${x}" y="${y+i*(size+5)}" text-anchor="${anchor}" font-family="Arial,DejaVu Sans,sans-serif" font-size="${size}"${bold?' font-weight="bold"':''}>${esc(r)}</text>`).join('');}
function rectHit(a,b,pad=0){return a.x+a.w>b.x-pad&&a.x<b.x+b.w+pad&&a.y+a.h>b.y-pad&&a.y<b.y+b.h+pad;}
function labelHit(c,o){
 if(o.kind==='decision'||o.kind==='merge'){
  const dx=Math.max(0,Math.abs(c.x+c.w/2-o.cx)-c.w/2),dy=Math.max(0,Math.abs(c.y+c.h/2-o.cy)-c.h/2);
  return dx/(o.w/2+10)+dy/(o.h/2+10)<=1;
 }
 return rectHit(c,o,o.text?4:26);
}
class Heap{
 constructor(){this.a=[];}
 push(v){let i=this.a.length;this.a.push(v);while(i){const p=(i-1)>>1;if(this.a[p].f<=v.f)break;this.a[i]=this.a[p];i=p;}this.a[i]=v;}
 pop(){const first=this.a[0],v=this.a.pop();if(this.a.length){let i=0;while(i*2+1<this.a.length){let c=i*2+1;if(c+1<this.a.length&&this.a[c+1].f<this.a[c].f)c++;if(this.a[c].f>=v.f)break;this.a[i]=this.a[c];i=c;}this.a[i]=v;}return first;}
}
function route(start,end,obstacles,W,H,usage,dividers){
 const key=(x,y,dir)=>x+','+y+','+dir,grid=20;
 const s={x:Math.round(start.x/grid),y:Math.round(start.y/grid)},t={x:Math.round(end.x/grid),y:Math.round(end.y/grid)};
 const blocked=(x,y)=>obstacles.some(o=>x*grid>o.x-8&&x*grid<o.x+o.w+8&&y*grid>o.y-8&&y*grid<o.y+o.h+8);
 const heap=new Heap(),dist=new Map(),prev=new Map();const sk=key(s.x,s.y,-1);dist.set(sk,0);heap.push({...s,dir:-1,g:0,f:0});let found;
 while(heap.a.length){const cur=heap.pop(),k=key(cur.x,cur.y,cur.dir);if(cur.g!==dist.get(k))continue;if(cur.x===t.x&&cur.y===t.y){found=k;break;}
  for(const [dir,[dx,dy]] of [[0,1],[1,0],[-1,0],[0,-1]].entries()){const x=cur.x+dx,y=cur.y+dy,nk=key(x,y,dir);if(x<2||x>W/grid-2||y<12||y>H/grid-2||blocked(x,y)||(dy&&dividers.includes(x*grid)))continue;
   const cost=cur.g+1+(usage.get(x+','+y)||0)*.6+(cur.dir!==-1&&cur.dir!==dir?9:0)+(dy<0&&t.y>=s.y?.4:0);
   if(cost<(dist.get(nk)??Infinity)){dist.set(nk,cost);prev.set(nk,k);heap.push({x,y,dir,g:cost,f:cost+Math.abs(t.x-x)+Math.abs(t.y-y)});}
  }
 }
 assert.ok(found,'No unobstructed orthogonal route');let points=[];for(let k=found;k;k=prev.get(k)){const [x,y]=k.split(',').map(Number);points.push([x*grid,y*grid]);const pos=x+','+y;usage.set(pos,(usage.get(pos)||0)+1);}points.reverse();
 return points.filter((p,i,a)=>i===0||i===a.length-1||((p[0]-a[i-1][0])*(a[i+1][1]-p[1])!==(p[1]-a[i-1][1])*(a[i+1][0]-p[0])));
}
function path(points){return points.map((p,i)=>(i?'L':'M')+p.join(' ')).join(' ');}
function shape(n){const x=n.x,y=n.y,w=n.w,h=n.h;let s='';
 if(n.kind==='initial')return `<circle cx="${n.cx}" cy="${n.cy}" r="12" fill="black" data-node="${esc(n.id)}"/>`;
 if(n.kind==='final')return `<g data-node="${esc(n.id)}"><circle cx="${n.cx}" cy="${n.cy}" r="16" fill="white" stroke="black" stroke-width="2"/><circle cx="${n.cx}" cy="${n.cy}" r="10" fill="black"/></g>`;
 if(n.kind==='decision'||n.kind==='merge')s=`<path d="M ${n.cx} ${y} L ${x+w} ${n.cy} L ${n.cx} ${y+h} L ${x} ${n.cy} Z" fill="white" stroke="black" stroke-width="1.8"/>`;
 else s=`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="16" fill="white" stroke="black" stroke-width="1.8"/>`;
 if(n.label){const rows=wrap(n.label,n.limit);s+=text(n.label,n.cx,n.cy-(rows.length-1)*(n.font+5)/2+n.font*.35,{size:n.font,limit:n.limit});}
 return `<g data-node="${esc(n.id)}">${s}</g>`;
}
export function activity(d){
 const lanes=d.lanes;assert.ok(lanes?.length>=2,d.id+' missing named responsibility lanes');
 let left=20;const positions=new Map();for(const l of lanes){positions.set(l.id,{...l,x:left,cx:left+l.width/2});left+=l.width;}
 const W=left+20,font=lanes.length===3?24:22,byid=new Map(d.nodes.map(n=>[n.id,n]));
 const finals=new Set(d.nodes.filter(n=>n.kind==='final').map(n=>n.id));
 const real=d.nodes.filter(n=>!finals.has(n.id)&&n.kind!=='note');
 const edges=d.edges.filter(e=>e.kind!=='note');
 const spine=new Set((d.primary_path||[]).slice(0,-1).map((id,i)=>id+'>'+d.primary_path[i+1]));
 const back=new Set(edges.filter(e=>e.constraint===false&&!finals.has(e.to)).map(e=>e.from+'>'+e.to));
 const forward=edges.filter(e=>!back.has(e.from+'>'+e.to)&&!finals.has(e.to));
 // Topological schedule; branch nodes in the same lane are staggered to avoid
 // overlapping actions. Ordering constraints are layout only, never new flows.
 const remaining=new Set(real.map(n=>n.id)),order=[];const primary=d.primary_path||[];
 while(remaining.size){const ready=[...remaining].filter(id=>!forward.some(e=>e.to===id&&remaining.has(e.from)));
  assert.ok(ready.length,d.id+' cycle must be explicitly designated as a return edge');
  ready.sort((a,b)=>(primary.includes(a)?primary.indexOf(a):100+real.findIndex(n=>n.id===a))-(primary.includes(b)?primary.indexOf(b):100+real.findIndex(n=>n.id===b)));
  const id=ready[0];order.push(id);remaining.delete(id);
 }
 const ranks=new Map(),occupied=new Set();for(const id of order){const n=byid.get(id);assert.ok(positions.has(n.lane),d.id+': missing responsibility '+id);
  let rank=Math.max(-1,...forward.filter(e=>e.to===id).map(e=>ranks.get(e.from)??-1))+1;
  while(occupied.has(n.lane+':'+rank))rank++;
  ranks.set(id,rank);occupied.add(n.lane+':'+rank);
 }
 let nodes=[];for(const n of real){const lane=positions.get(n.lane),nodeFont=n.kind==='decision'?font-2:font,limit=n.kind==='decision'?24:Math.floor((lane.width-150)/(font*.5));
  const rows=wrap(n.label,limit);let h,w;
  if(n.kind==='initial'||n.kind==='merge'){h=40;w=n.kind==='merge'?32:24;}
  else if(n.kind==='decision'){w=lane.width-80;const tw=Math.max(...rows.map(s=>s.length))*nodeFont*.5,th=rows.length*(nodeFont+5)+16;h=Math.ceil(Math.max(120,th/(1-tw/w))/40)*40;}
  else{h=Math.ceil(Math.max(80,rows.length*(font+5)+26)/40)*40;w=lane.width-120;}
  nodes.push({...n,rank:ranks.get(n.id),cx:lane.cx,w,h,font:nodeFont,limit});
 }
 const rows=[];let y=260;for(let r=0;r<=Math.max(...ranks.values());r++){
  const group=nodes.filter(n=>n.rank===r);if(!group.length)continue;
  const h=Math.max(...group.map(n=>n.h));for(const n of group){n.cy=y+h/2;n.y=n.cy-n.h/2;n.x=n.cx-n.w/2;}
  const guardHeights=group.flatMap(n=>edges.filter(e=>e.from===n.id&&e.label).map(e=>wrap(e.label,20).length*((lanes.length===3?20:18)+4)+10));
  const gap=h<=40?60:guardHeights.length?snap(Math.max(140,guardHeights.reduce((a,b)=>a+b,0)+90)):100;
  rows.push({rank:r,top:y,bottom:y+h});y+=h+gap;
 }
 // Local final glyphs end each terminating branch, as in conventional swimlane
 // diagrams. They are view aliases of the source final, not hidden extra steps.
 const routes=[],usage=new Map(),obstacles=nodes.map(n=>({x:n.x,y:n.y,w:n.w,h:n.h,cx:n.cx,cy:n.cy,kind:n.kind}));
 const aliases=[];for(const [i,e] of edges.entries())if(finals.has(e.to)){
  const src=nodes.find(n=>n.id===e.from),lane=positions.get(src.lane);
  const a={id:e.to,alias:'e'+(i+1),kind:'final',lane:src.lane,cx:lane.x+lane.width-40,cy:src.y+src.h+80,w:32,h:32};a.x=a.cx-16;a.y=a.cy-16;
  aliases.push({edge:i,node:a});obstacles.push({x:a.x,y:a.y,w:a.w,h:a.h});
 }
 const H=y+50,labels=[];
 // Primary flow routes first; alternatives take the remaining gutters.
 const edgeOrder=edges.map((e,i)=>({e,i})).sort((a,b)=>Number(spine.has(b.e.from+'>'+b.e.to))-Number(spine.has(a.e.from+'>'+a.e.to)));
 for(const {e,i} of edgeOrder){
  const a=nodes.find(n=>n.id===e.from),b=finals.has(e.to)?aliases.find(a=>a.edge===i).node:nodes.find(n=>n.id===e.to);
  let start,end,points,portA;
  const alternative=a.kind==='decision'&&!spine.has(e.from+'>'+e.to);
  if(alternative){const direction=b.cx<a.cx?-1:b.cx>a.cx?1:-1;portA=[direction>0?a.x+a.w:a.x,a.cy];start={x:portA[0]+direction*20,y:portA[1]};}
  else if(b.cy>a.cy){portA=[a.cx,a.kind==='initial'?a.cy+12:a.y+a.h];start={x:a.cx,y:a.y+a.h+20};}
  else{portA=[a.x+a.w,a.cy];start={x:a.x+a.w+20,y:a.cy};}
  end=b.cy>a.cy?{x:b.cx,y:b.y-20}:{x:b.x+b.w+20,y:b.cy};
  const routeObstacles=obstacles;
  let middle;
  try{middle=route(start,end,routeObstacles,W,H,usage,[...positions.values()].slice(1).map(l=>l.x));}
  catch(error){throw new Error(d.id+' e'+(i+1)+' '+e.from+'>'+e.to+' '+JSON.stringify({start,end,near:labels.filter(l=>rectHit(l,{x:end.x-20,y:end.y-20,w:40,h:40})||rectHit(l,{x:start.x-20,y:start.y-20,w:40,h:40}))}),{cause:error});}
  const portB=b.cy>a.cy?[b.cx,b.y]:[b.x+b.w,b.cy];
  points=[portA,...middle,portB];
  // Place guards alongside the source in its outgoing free band; fallback to a
  // route segment that has room. Guard boxes become obstacles for later edges.
  let label;
  if(e.label){const str=e.label;const size=lanes.length===3?20:18,limit=20,lines=wrap(str,limit),lh=lines.length*(size+4)+10,lw=Math.max(...lines.map(s=>s.length))*size*.49+18;
   let candidates=[];
   for(let j=0;j<points.length-1;j++){const p=points[j],q=points[j+1];
    if(p[0]===q[0]&&Math.abs(q[1]-p[1])>=lh+12){
     const low=Math.min(p[1],q[1]),high=Math.max(p[1],q[1]);let ys=[];for(let yy=low+12;yy+lh<=high-8;yy+=20)ys.push(yy);if(q[1]<p[1])ys.reverse();
     for(const yy of ys)candidates.push({x:p[0]+12,y:yy,w:lw,h:lh},{x:p[0]-lw-12,y:yy,w:lw,h:lh});
    }else if(p[1]===q[1]&&Math.abs(q[0]-p[0])>=lw+10){
     const low=Math.min(p[0],q[0]),high=Math.max(p[0],q[0]);for(let xx=low+5;xx+lw<=high-5;xx+=20)candidates.push({x:xx,y:p[1]-lh-8,w:lw,h:lh},{x:xx,y:p[1]+8,w:lw,h:lh});
    }
   }
   // A short dogleg can still carry a nearby guard; anchor the text to its
   // actual bend, never to an arbitrary side of the source decision.
   for(const p of points.slice(2,-1))for(const xx of [p[0]+12,p[0]-lw-12])for(const yy of [p[1]+12,p[1]-lh-12])candidates.push({x:xx,y:yy,w:lw,h:lh});
   label=candidates.find(c=>c.x>=26&&c.x+c.w<=W-26&&c.y>=220&&![...positions.values()].slice(1).some(l=>c.x<l.x+6&&c.x+c.w>l.x-6)&&!obstacles.some(o=>labelHit(c,o)));
   assert.ok(label,d.id+' guard needs explicit space at e'+(i+1));
   label={...label,text:str,size,limit};labels.push(label);obstacles.push(label);
  }
  routes.push({edge:i,from:e.from,to:e.to,points,label,return:back.has(e.from+'>'+e.to)});
 }
 const allNodes=[...nodes,...aliases.map(a=>a.node)];
 const header=(page,total)=>{
  let s=`<rect x="20" y="20" width="${W-40}" height="${H-40}" fill="none" stroke="black" stroke-width="1.6"/>`;
  s+=text(d.id+' — '+d.title,W/2,55,{bold:true,size:24,limit:W>1200?90:68});
  s+=text(page?`Sơ đồ hoạt động · Phần ${page}/${total}`:'Sơ đồ hoạt động · Luồng từ trên xuống',W/2,118,{size:18,limit:100});
  s+=`<line x1="20" y1="145" x2="${W-20}" y2="145" stroke="black"/><line x1="20" y1="215" x2="${W-20}" y2="215" stroke="black"/>`;
  for(const lane of positions.values()){s+=text(lane.title,lane.cx,174,{bold:true,size:20,limit:Math.floor(lane.width/11)});if(lane.x>20)s+=`<line x1="${lane.x}" y1="145" x2="${lane.x}" y2="${H-20}" stroke="black" stroke-width="1.2"/>`;}
  return s;
 };
 const lineSvg=(r, points=r.points, terminal=true)=>{
  const line=`<path data-edge="e${r.edge+1}" d="${path(points)}" fill="none" stroke="black" stroke-width="1.7"/>`;
  if(!terminal)return line;
  const [x,y]=points.at(-1);
  const [px,py]=points.at(-2);
  const dx=Math.sign(x-px),dy=Math.sign(y-py);
  const bx=x-12*dx,by=y-12*dy;
  return line+`<polygon data-arrow="e${r.edge+1}" points="${x},${y} ${bx+5*dy},${by-5*dx} ${bx-5*dy},${by+5*dx}" fill="black"/>`;
 };
 const labelSvg=l=>`<rect x="${l.x}" y="${l.y}" width="${l.w}" height="${l.h}" fill="white"/>`+text(l.text,l.x+l.w/2,l.y+l.size+3,{size:l.size,limit:l.limit});
 const scene=routes.map(route=>lineSvg(route)).join('')+labels.map(labelSvg).join('')+allNodes.map(shape).join('');
 const svg=(h,content)=>`<svg xmlns="http://www.w3.org/2000/svg" width="${W}" height="${h}" viewBox="0 0 ${W} ${h}"><rect width="100%" height="100%" fill="white"/>${content}</svg>`;
 // Pick page boundaries in whitespace. No action, decision, final or guard label
 // may be cut. A pair of labelled Cxx marks every edge crossing a page boundary.
 const cuts=[220];let last=220;
 while(H-30-last>1200){let boundary=Math.min(last+1180,H-30),found=false;
  for(let c=boundary;c>last+300;c-=10){if(!allNodes.some(o=>c>o.y-12&&c<o.y+o.h+12)&&!labels.some(o=>c>o.y-2&&c<o.y+o.h+2)&&!routes.some(r=>r.points.some(p=>Math.abs(p[1]-c)<4))){boundary=c;found=true;break;}}
  assert.ok(found,d.id+' no safe page break');cuts.push(boundary);last=boundary;
 }cuts.push(H-25);
 const pages=[];const crossing=[];
 const atCut=cuts.map((cut,ci)=>{
  if(ci===0||ci===cuts.length-1)return [];
  const markers=[];for(const r of routes)for(let j=0;j<r.points.length-1;j++){const a=r.points[j],b=r.points[j+1];if(a[0]===b[0]&&Math.min(a[1],b[1])<cut&&Math.max(a[1],b[1])>cut)markers.push({edge:r.edge+1,code:'C'+String(r.edge+1).padStart(2,'0'),x:a[0]});}
  markers.sort((a,b)=>a.x-b.x);for(const marker of markers){let level=0;while(markers.some(other=>other!==marker&&other.level===level&&Math.abs(other.x-marker.x)<44))level++;marker.level=level;}
  return markers;
 });
 for(let page=0;page<cuts.length-1;page++){
  const top=atCut[page],bottom=atCut[page+1];
  const bodyStart=top.length?280+Math.max(...top.map(m=>m.level))*44:260;
  const from=cuts[page],to=cuts[page+1],shift=bodyStart-from,height=to+shift+120+(bottom.length?Math.max(...bottom.map(m=>m.level))*44:0);
  let content=header(page+1,cuts.length-1).replaceAll(`y2="${H-20}"`,`y2="${height-30}"`).replace(`height="${H-40}"`,`height="${height-50}"`);
  // Clip orthogonal line segments numerically, not a raster/viewport crop. Only
  // complete shapes/labels are emitted, avoiding hidden elements and marker bugs.
  for(const r of routes){let pieces=[],piece=[];
   for(let j=0;j<r.points.length-1;j++){
    let a=[...r.points[j]],b=[...r.points[j+1]];
    if(a[0]===b[0]){if(Math.max(a[1],b[1])<from||Math.min(a[1],b[1])>to)continue;a[1]=Math.max(from,Math.min(to,a[1]));b[1]=Math.max(from,Math.min(to,b[1]));}
    else if(a[1]<from||a[1]>to)continue;
    if(a[0]===b[0]&&a[1]===b[1])continue;
    if(piece.length&&piece.at(-1)[0]===a[0]&&piece.at(-1)[1]===a[1])piece.push(b);else{if(piece.length)pieces.push(piece);piece=[a,b];}
   }if(piece.length)pieces.push(piece);
   for(const pp of pieces){const last=pp.at(-1),dest=r.points.at(-1),isTarget=last[0]===dest[0]&&last[1]===dest[1];content+=lineSvg(r,pp.map(([x,y])=>[x,y+shift]),isTarget);}
  }
  for(const l of labels.filter(l=>l.y>=from&&l.y+l.h<=to))content+=labelSvg({...l,y:l.y+shift});
  for(const n of allNodes.filter(n=>n.y>=from&&n.y+n.h<=to))content+=shape({...n,y:n.y+shift,cy:n.cy+shift});
  let markerLines='',markerGlyphs='';
  for(const [which,boundary,markers] of [['top',from,top],['bottom',to,bottom]]){
   for(const marker of markers){
    const {code,x:xx,edge,level}=marker,edgeY=boundary+shift,yy=which==='top'?240+level*44:edgeY+28+level*44;
    markerLines+=`<line x1="${xx}" y1="${edgeY}" x2="${xx}" y2="${yy}" stroke="black" stroke-width="1.7"/>`;
    markerGlyphs+=`<circle cx="${xx}" cy="${yy}" r="19" fill="white" stroke="black" stroke-width="1.5"/>`+text(code,xx,yy+5,{size:13,limit:8});
    crossing.push({page:page+1,boundary:which,edge,code,x:xx,y:yy,level});
   }
  }
  content+=markerLines+markerGlyphs;
  content+=text('Cxx: cùng đường chuyển tiếp ở phần liền kề; không phải bước xử lý.',W/2,height-40,{size:16,limit:110});
  pages.push({file:d.file+'-p'+String(page+1).padStart(2,'0'),svg:svg(height,content),page:page+1,total:cuts.length-1});
 }
 return {svg:svg(H,header()+scene),pages,layout:{width:W,height:H,nodes:allNodes.map(({id,alias,lane,x,y,w,h})=>({id,alias,lane,x,y,w,h})),routes,cuts,crossing}};
}
