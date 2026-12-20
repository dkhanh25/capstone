/** Prepare a source-only upload copy; never compile or zip the report. */
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {createHash} from 'node:crypto';
import assert from 'node:assert/strict';
const here=path.dirname(fileURLToPath(import.meta.url)),root=path.resolve(here,'../../..');
const report=path.join(root,'report'),bundle=path.join(root,'exports/prism-report');
assert.ok(bundle.startsWith(root+path.sep));
const source=fs.readFileSync(path.join(report,'main.tex'),'utf8');
const staticImages=[...source.matchAll(/\\includegraphics(?:\[[^\]]*\])?\{([^}]+)\}/g)]
 .map(match=>match[1]).filter(relative=>relative!=='images/eterate/#1.png');
const optionalFrames=[...source.matchAll(/\\EterateFrame\{([a-z0-9-]+)\}/g)]
 .map(match=>'images/eterate/'+match[1]+'.png')
 .filter(relative=>fs.existsSync(path.join(report,relative)));
const images=[...new Set([...staticImages,...optionalFrames])];
fs.mkdirSync(bundle,{recursive:true});const records=[];
for(const relative of ['main.tex',...images]){
 const from=path.resolve(report,relative),to=path.resolve(bundle,relative);
 assert.ok(from.startsWith(report+path.sep)&&to.startsWith(bundle+path.sep),'Unsafe upload path');
 const bytes=fs.readFileSync(from);fs.mkdirSync(path.dirname(to),{recursive:true});fs.writeFileSync(to,bytes);
 records.push({path:relative,sha256:createHash('sha256').update(bytes).digest('hex'),bytes:bytes.length});
}
const readme=path.join(report,'PRISM-README.md');if(fs.existsSync(readme))fs.copyFileSync(readme,path.join(bundle,'README.md'));
fs.writeFileSync(path.join(bundle,'source-manifest.json'),JSON.stringify({root_document:'main.tex',compiled:false,files:records},null,2)+'\n');
console.log(JSON.stringify({bundle,root_document:'main.tex',images:images.length,vector_pdfs:images.filter(file=>file.endsWith('.pdf')).length,compiled:false},null,2));
