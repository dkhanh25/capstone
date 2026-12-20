/** Documentation renderer only: explicit semantic manifest -> Graphviz/SVG -> PNG.
 * No application code, browser, TeX compiler or remote rendering service.
 */
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {instance} from '@viz-js/viz';
import {Resvg} from '@resvg/resvg-js';
import {activity} from './activity.mjs';

const here=path.dirname(fileURLToPath(import.meta.url));
const manifest=JSON.parse(fs.readFileSync(path.join(here,'manifest.json'),'utf8'));
const out=path.resolve(here,'../../images/rp08');
fs.mkdirSync(out,{recursive:true});fs.mkdirSync(path.join(here,'dot'),{recursive:true});
const viz=await instance();
const fontFile=process.env.RP08_FONT || (process.platform==='win32'?'C:/Windows/Fonts/arial.ttf':undefined);
const fontConfig={loadSystemFonts:true,defaultFontFamily:'Arial',...(fontFile&&fs.existsSync(fontFile)?{fontFiles:[fontFile]}:{})};
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const q=s=>JSON.stringify(String(s));
function wrap(s,limit=33){return String(s).split('\n').map(line=>{
 let lines=[],current='';for(const w of line.split(/\s+/)){
  if(current && current.length+w.length+1>limit){lines.push(current);current=w;}else current+=(current?' ':'')+w;
 }lines.push(current);return lines.join('\n');}).join('\n');}
function graph(d){
 const domain=d.kind==='domain';
 // Viz's WASM font metrics cover ASCII reliably. Measure accentless glyph bases,
 // then restore the exact Unicode strings in SVG before rasterizing with a real
 // Unicode font. Vietnamese accents retain the base glyph advance widths.
 const labels=new Map();
 function layoutText(s){
  return String(s).split('\n').map(original=>{
   const ascii=original.normalize('NFD').replace(/[\u0300-\u036f]/g,'').replaceAll('đ','d').replaceAll('Đ','D').replaceAll('≤','<=').replaceAll('≥','>=').replaceAll('→','->').replaceAll('×','x').replaceAll('∈','in').replaceAll('«','<<').replaceAll('»','>>').replaceAll('–','-').replaceAll('—','-');
   if(labels.has(ascii)&&labels.get(ascii)!==original)throw new Error(d.id+': ambiguous transliterated label '+ascii);
   labels.set(ascii,original);return ascii;
  }).join('\n');
 }
 const qt=s=>q(layoutText(s));
 let lines=[`digraph ${d.id} {`,
 `graph [rankdir=${d.rankdir||'TB'},compound=true,bgcolor="white",fontname="Arial",fontsize=15,pad=.25,nodesep=${domain?'.65':'.40'},ranksep=${domain?'.7':d.kind==='activity'?'.22':'.48'},splines=polyline,outputorder=edgesfirst];`,
 `node [fontname="Arial",fontsize=14,color="black",fontcolor="black",penwidth=1.25,margin="${d.kind==='activity'?'.10,.05':'.15,.09'}"];`,
 'edge [fontname="Arial",fontsize=11,color="black",fontcolor="black",arrowsize=.7,penwidth=1.1];'];
 function node(n){
  let attrs=[];
  if(n.kind==='initial')attrs=['shape=point','width=.13','label=""'];
  else if(n.kind==='final')attrs=['shape=doublecircle','width=.16','height=.16','fixedsize=true','label=""','style=filled','fillcolor=black'];
  else if(n.kind==='decision'||n.kind==='choice')attrs=['shape=diamond',`label=${qt(wrap(n.label,20))}`,'margin=".06,.04"'];
  else if(n.kind==='merge')attrs=['shape=diamond','fixedsize=true','width=.19','height=.19','label=""'];
  else if(n.kind==='note')attrs=['shape=note',`label=${qt(wrap(n.label,46))}`,'fontsize=11','margin=".12,.10"'];
  else if(domain){
   const rows=(n.attrs||[]).map(a=>`<TR><TD ALIGN="LEFT">${esc(layoutText(a))}</TD></TR>`).join('');
   const name=esc(layoutText(n.label));
   attrs=['shape=plain',`label=<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="8"><TR><TD BORDER="1"><B>${n.abstract?'<I>'+name+'</I>':name}</B></TD></TR>${rows}</TABLE>>`];
  }else attrs=['shape=box','style=rounded',`label=${qt(wrap((n.actor?n.actor+': ':'')+n.label,d.kind==='state'?28:38))}`];
  return `${q(n.id)} [${attrs.join(',')}];`;
 }
 const grouped=new Set();
 for(const c of d.clusters||[]){lines.push(`subgraph cluster_${c.id} { label=${qt(c.label)};color=black;style=rounded;`);
  for(const id of c.nodes){const n=d.nodes.find(n=>n.id===id);lines.push(node(n));grouped.add(id);}lines.push('}');}
 for(const n of d.nodes)if(!grouped.has(n.id))lines.push(node(n));
 for(const r of d.ranks||[])lines.push('{rank=same;'+r.map(q).join(';')+';}');
 for(const e of d.edges){
  let attrs=[];
  if(e.kind==='note')attrs.push('style=dashed','arrowhead=none','constraint=false');
  else if(domain)attrs.push(`dir=${e.kind==='generalization'?'forward':'none'}`,...(e.kind==='generalization'?['arrowhead=empty']:[]));
  else attrs.push('arrowhead=vee');
  if(e.label)attrs.push(`label=${qt(wrap(e.label,domain?24:30))}`);
  if(e.tail)attrs.push(`taillabel=${q(e.tail)}`,'labeldistance=1.9','labelangle=25');
  if(e.head)attrs.push(`headlabel=${q(e.head)}`,'labeldistance=1.9','labelangle=25');
  if(e.constraint===false)attrs.push('constraint=false');
  if(e.minlen)attrs.push('minlen='+e.minlen);
  if(e.style)attrs.push('style='+e.style);
  if(e.fromCluster)attrs.push('ltail='+q('cluster_'+e.fromCluster));
  if(e.toCluster)attrs.push('lhead='+q('cluster_'+e.toCluster));
  const from=q(e.from)+(e.fromPort?':'+e.fromPort:'');const to=q(e.to)+(e.toPort?':'+e.toPort:'');
  lines.push(`${from} -> ${to} [${attrs.join(',')}];`);
 }
 lines.push('}');return {dot:lines.join('\n')+'\n',labels};
}

/** UML system sequence diagrams. Fragments are real nested interaction operands,
 * not notes pretending to control execution; refs identify a separate interaction.
 */
function sequence(d){
 const W=d.lifelines.length===2?1120:1420;
 const xs=d.lifelines.length===2?[230,845]:[180,710,1250];
 const x=Object.fromEntries(d.lifelines.map((l,i)=>[l.id,xs[i]]));
 const body=[];let y=170;
 const line=(x1,y1,x2,y2,{dash=false,arrow=false,open=false}={})=>{
  body.push(`<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="black" stroke-width="1.6"${dash?' stroke-dasharray="6 5"':''}/>`);
  if(arrow){const dir=x2>=x1?1:-1;body.push(open?`<path d="M ${x2-dir*11} ${y2-5} L ${x2} ${y2} L ${x2-dir*11} ${y2+5}" fill="none" stroke="black" stroke-width="1.6"/>`:`<path d="M ${x2} ${y2} L ${x2-dir*11} ${y2-5} L ${x2-dir*11} ${y2+5} Z" fill="black"/>`);}
 };
 function text(t,xx,yy,{size=17,align='middle',limit=53}={}){
  const rows=wrap(t,limit).split('\n');rows.forEach((r,i)=>body.push(`<text x="${xx}" y="${yy+i*(size+4)}" text-anchor="${align}" font-size="${size}" font-family="Arial,DejaVu Sans,sans-serif">${esc(r)}</text>`));
  return rows.length*(size+4);
 }
 function message(m){
  if(m.type==='note'||m.type==='ref'){
   const h=wrap(m.text,Math.floor(W/11)).split('\n').length*23+(m.type==='ref'?58:25);
   body.push(`<rect x="80" y="${y}" width="${W-160}" height="${h}" fill="white" stroke="black" stroke-width="1.2"${m.type==='note'?' stroke-dasharray="4 3"':''}/>`);
   if(m.type==='ref'){
    body.push(`<path d="M 80 ${y+25} L 130 ${y+25} L 142 ${y+13} L 142 ${y}" fill="white" stroke="black"/><text x="88" y="${y+18}" font-family="Arial" font-size="16">ref</text>`);
    text(m.target, W/2,y+27,{size:18});
   }
   text(m.text,95,y+(m.type==='ref'?53:25),{align:'start',limit:Math.floor(W/11),size:17});y+=h+22;return;
  }
  const self=m.from===m.to;const a=x[m.from],b=x[m.to];
  const rows=wrap(m.text,self?50:Math.floor(Math.abs(b-a)/9)).split('\n');
  const h=rows.length*21+30;
  if(self){
   text(m.text,a-25,y+16,{align:'end',limit:50});const yy=y+h-12;
   line(a,yy,a+65,yy);line(a+65,yy,a+65,yy+20);line(a+65,yy+20,a,yy+20,{arrow:true});
   y+=h+35;
  }else{
   text(m.text,(a+b)/2,y+15,{limit:Math.floor(Math.abs(b-a)/9)});
   const yy=y+h;line(a,yy,b,yy,{dash:m.kind==='reply',arrow:true,open:m.kind==='async'||m.kind==='reply'});y+=h+24;
  }
 }
 function emitSteps(list,depth=0){
  for(const s of list){
   if(s.type==='frame'){
    const top=y;const at=body.length;const inset=45+depth*10;const fw=W-2*inset;
    y+=28;
    for(let i=0;i<s.operands.length;i++){
     const op=s.operands[i];
     if(i>0){line(inset,y,W-inset,y,{dash:true});y+=10;}
     y+=text('['+op.guard+']',inset+15,y+17,{align:'start',size:16,limit:Math.floor(fw/10)})+14;
     emitSteps(op.steps,depth+1);
    }
    body.splice(at,0,`<rect x="${inset}" y="${top}" width="${fw}" height="${y-top+5}" fill="none" stroke="black" stroke-width="1.4"/>`,`<path d="M ${inset} ${top+26} L ${inset+62} ${top+26} L ${inset+75} ${top+13} L ${inset+75} ${top}" fill="white" stroke="black"/>`,`<text x="${inset+8}" y="${top+18}" font-family="Arial" font-size="17">${esc(s.operator)}</text>`);
    y+=27;
   }else message(s);
  }
 }
 emitSteps(d.steps);const H=y+55;
 const headers=[];
 for(const [i,l] of d.lifelines.entries()){
  const xx=xs[i];headers.push(`<rect x="${xx-112}" y="65" width="224" height="70" fill="white" stroke="black" stroke-width="1.4"/>`);
  wrap(l.label,24).split('\n').forEach((r,j)=>headers.push(`<text x="${xx}" y="${94+j*23}" text-anchor="middle" font-family="Arial" font-size="18">${esc(r)}</text>`));
  headers.push(`<line x1="${xx}" y1="135" x2="${xx}" y2="${H-20}" stroke="black" stroke-dasharray="7 6"/>`);
 }
 return `<svg xmlns="http://www.w3.org/2000/svg" width="${W}" height="${H}" viewBox="0 0 ${W} ${H}"><rect width="100%" height="100%" fill="white"/><rect x="8" y="8" width="${W-16}" height="${H-16}" fill="none" stroke="black"/><path d="M 8 45 L 135 45 L 150 30 L 150 8" fill="none" stroke="black"/><text x="20" y="33" font-family="Arial" font-size="20">sd ${esc(d.id)}</text>${headers.join('')}${body.join('')}</svg>`;
}

let rendered=[];
const only=process.argv.find(a=>a.startsWith('--only='))?.slice(7).split(',');
const svgOnly=process.argv.includes('--svg-only');
const previous=fs.existsSync(path.join(here,'render-manifest.json'))?JSON.parse(fs.readFileSync(path.join(here,'render-manifest.json'),'utf8')).diagrams:[];
function emit(d,svg,file){
 svg=svg.replace('<svg ','<svg role="img" aria-label="'+esc(d.id+' '+d.title)+'" ');
 svg=svg.replace(/(<svg[^>]*>)/,`$1<title>${esc(d.id+' — '+d.title)}</title><desc>${esc(d.focus)}</desc>`);
 fs.writeFileSync(path.join(out,file+'.svg'),svg);
 if(svgOnly){
  const png=fs.readFileSync(path.join(out,file+'.png'));
  return {file,width:png.readUInt32BE(16),height:png.readUInt32BE(20)};
 }
 const image=new Resvg(svg,{background:'white',font:fontConfig,fitTo:{mode:'width',value:2400}}).render();
 fs.writeFileSync(path.join(out,file+'.png'),image.asPng());
 return {file,width:image.width,height:image.height};
}
for(const d of manifest.diagrams){
 if(only&&!only.includes(d.id)){const prior=previous.find(p=>p.id===d.id);if(prior)rendered.push(prior);continue;}
 if(d.kind==='activity'){
  const result=activity(d),overview=emit(d,result.svg,d.file);
  const pages=result.pages.map(p=>({...emit(d,p.svg,p.file),page:p.page,total:p.total}));
  fs.mkdirSync(path.join(here,'layout'),{recursive:true});fs.writeFileSync(path.join(here,'layout',d.id.toLowerCase()+'.json'),JSON.stringify(result.layout,null,2)+'\n');
  rendered.push({id:d.id,kind:d.kind,...overview,refs:d.refs,pages});
  console.log(d.id+' swimlanes: '+pages.length+' report pages');continue;
 }
 let svg;
 if(d.kind==='sequence')svg=sequence(d);
 else{
  const {dot,labels}=graph(d);fs.writeFileSync(path.join(here,'dot',d.id.toLowerCase()+'.dot'),dot);
  const result=viz.render(dot,{format:'svg',engine:'dot'});
  if(result.status!=='success')throw new Error(d.id+': '+JSON.stringify(result.errors));
  if(result.errors?.length)console.error(d.id+': '+JSON.stringify(result.errors));
  svg=result.output.replace(/<\?xml[^>]*\?>/,'').replace(/<!DOCTYPE[\s\S]*?>/,'');
  const decode=s=>s.replace(/&#(x[0-9a-f]+|[0-9]+);/gi,(_,n)=>String.fromCodePoint(n[0].toLowerCase()==='x'?parseInt(n.slice(1),16):parseInt(n,10))).replaceAll('&quot;','"').replaceAll('&apos;',"'").replaceAll('&gt;','>').replaceAll('&lt;','<').replaceAll('&amp;','&');
  svg=svg.replace(/(<text\b[^>]*>)([\s\S]*?)(<\/text>)/g,(_,a,t,b)=>a+esc(labels.get(decode(t))??decode(t))+b);
 }
 const asset=emit(d,svg,d.file);rendered.push({id:d.id,kind:d.kind,...asset,refs:d.refs});
 console.log(d.id+' '+asset.width+'x'+asset.height);
}
fs.writeFileSync(path.join(here,'render-manifest.json'),JSON.stringify({graphviz:viz.graphvizVersion,renderer:'@resvg/resvg-js 2.6.2',diagrams:rendered},null,2)+'\n');
