/** Synchronize provenance after intentional semantic source edits; never invent refs. */
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import assert from 'node:assert/strict';
const here=path.dirname(fileURLToPath(import.meta.url)),root=path.resolve(here,'../../..');
const p=path.join(here,'manifest.json'),m=JSON.parse(fs.readFileSync(p,'utf8'));
const uc=fs.readFileSync(path.join(root,'report/research/rp07-use-cases.md'),'utf8');
const source=Object.fromEntries([...uc.matchAll(/^- \*\*(UC\d+[a-z]?-[MAE]\d+):\*\* (.*?) \[([^\]]+)\]$/gm)].map(x=>[x[1],x[3].split(/\s+/)]));
assert.equal(Object.keys(source).length,108);
const stepmap=Object.fromEntries(Object.keys(source).map(s=>[s,[]]));
for(const d of m.diagrams){let elems=[];
 if(d.kind==='sequence'){
  function visit(ss,p=''){ss.forEach((s,i)=>{const loc=p+(i+1);if(s.type==='frame')s.operands.forEach((o,j)=>visit(o.steps,loc+'.'+(j+1)+'.'));else elems.push([loc,s]);});}visit(d.steps);
 }else{elems.push(...d.nodes.map(n=>[n.id,n]),...d.edges.map((e,i)=>[`e${i+1}:${e.from}->${e.to}`,e]));}
 const refs=new Set();
 for(const [loc,e] of elems)for(const s of e.refs??[]){refs.add(s);if(source[s])stepmap[s].push(d.id+':'+loc);}
 d.uc_steps=[...refs].filter(s=>source[s]).sort();for(const s of d.uc_steps)for(const ac of source[s])refs.add(ac);d.refs=[...refs].sort();
}
assert.ok(Object.values(stepmap).every(s=>s.length));
fs.writeFileSync(p,JSON.stringify(m,null,2)+'\n');
const cp=path.join(here,'coverage.json'),c=JSON.parse(fs.readFileSync(cp,'utf8'));c.uc_steps=stepmap;fs.writeFileSync(cp,JSON.stringify(c,null,2)+'\n');
const md=path.join(root,'report/research/rp08-coverage.md');let text=fs.readFileSync(md,'utf8');
text=text.split('\n').map(line=>{const x=/^\| (UC\d+[a-z]?-[MAE]\d+) \| ([^|]+) \|/.exec(line);return x?'| '+x[1]+' | '+x[2].trim()+' | '+stepmap[x[1]].join('; ')+' |':line;}).join('\n');fs.writeFileSync(md,text);
console.log('Synchronized 35 model aggregates and 108 element-level UC mappings; all AC definitions untouched.');
