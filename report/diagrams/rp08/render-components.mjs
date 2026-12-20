import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import assert from 'node:assert/strict';
import {Resvg} from '@resvg/resvg-js';

const here = path.dirname(fileURLToPath(import.meta.url));
const out = path.resolve(here, '../../images/component-sequences');
const names = {
  U: 'Người dùng', O: 'Operator', W: 'Web UI', B: 'Spring Boot API',
  D: 'PostgreSQL', J: 'Xử lý nền', I: 'Adapter model', L: 'Model provider',
  E: 'Email provider', K: 'Kho backup', R: 'Người vận hành',
};
const escape = text => text.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;');
const diagrams = [];
let current;
for (const row of fs.readFileSync(path.join(here, 'component-sequences.txt'), 'utf8').split(/\r?\n/)) {
  if (!row || row.startsWith('#')) continue;
  if (row.startsWith('@')) {
    const [id, title, columns] = row.slice(1).split(' | ');
    current = {id, title, columns: columns.split(' '), rows: []};
    diagrams.push(current);
  } else {
    current.rows.push(row);
  }
}

const message = /^([A-Z]) ([><~]) ([A-Z]) : (.+)$/;
const call = /^(GET|POST|PUT|PATCH|DELETE) \/\S+$/;
const ids = new Set(diagrams.map(d => d.id));
assert.equal(ids.size, diagrams.length);

function render({id, title, columns, rows}) {
  const size = 21;
  // A conservative estimate reserves one unbroken line for each message.
  const labelWidth = value => [...value].reduce((width, char) =>
    width + (/[WMmĐ]/.test(char) ? 18 : /[ilI.,/ :]/.test(char) ? 7 : 13), 0);
  const gaps = columns.slice(1).map(() => 200);
  for (const row of rows) {
    const match = row.match(message);
    if (!match) continue;
    const [, from, kind, to, label] = match;
    assert.ok(columns.includes(from) && columns.includes(to) && from !== to, row);
    if (from === 'W' && to === 'B') assert.match(label, call);
    const a = columns.indexOf(from);
    const b = columns.indexOf(to);
    const left = Math.min(a, b);
    const right = Math.max(a, b);
    const span = gaps.slice(left, right).reduce((sum, gap) => sum + gap, 0);
    gaps[left] += Math.max(0, labelWidth(label) + 44 - span);
  }
  const xs = {};
  let x = 133;
  for (const [i, column] of columns.entries()) {
    xs[column] = x;
    x += gaps[i] ?? 133;
  }
  const width = x;
  const body = [];
  const frames = [];
  let y = 130;
  const text = (value, x, y, anchor = 'middle', weight = 'normal') =>
    `<text x="${x}" y="${y}" text-anchor="${anchor}" font-weight="${weight}">${escape(value)}</text>`;
  for (const row of rows) {
    const match = row.match(message);
    if (match) {
      const [, from, kind, to, label] = match;
      body.push(text(label, (xs[from] + xs[to]) / 2, y));
      body.push(`<line x1="${xs[from]}" x2="${xs[to]}" y1="${y + 10}" y2="${y + 10}" marker-end="url(#${kind === '>' ? 'call' : 'open'})"${kind === '<' ? ' stroke-dasharray="7 5"' : ''}/>`);
      y += 42;
      continue;
    }
    const [type, ...words] = row.split(' ');
    const label = words.join(' ');
    if (['alt', 'opt', 'loop', 'par'].includes(type)) {
      const inset = 31 + frames.length * 16;
      frames.push({type, top: y - 16, inset, index: body.length, branches: 0});
      body.push(`<path d="M ${inset} ${y + 14} h 58 l 12 -12 v -18" fill="white"/>`);
      body.push(text(type, inset + 8, y + 6, 'start', 'bold'));
      body.push(text(`[${label}]`, inset + 82, y + 6, 'start'));
      y += 43;
    } else if (type === 'else') {
      const frame = frames.at(-1);
      assert.ok(['alt', 'par'].includes(frame?.type), `${id}: ${row}`);
      frame.branches++;
      body.push(`<line x1="${frame.inset}" x2="${width - frame.inset}" y1="${y - 14}" y2="${y - 14}" stroke-dasharray="7 5"/>`);
      body.push(text(`[${label}]`, frame.inset + 15, y + 10, 'start'));
      y += 43;
    } else if (type === 'end') {
      const frame = frames.pop();
      assert.ok(frame && (!['alt', 'par'].includes(frame.type) || frame.branches > 0), id);
      body.splice(frame.index, 0, `<rect x="${frame.inset}" y="${frame.top}" width="${width - 2 * frame.inset}" height="${y - frame.top - 7}" fill="none"/>`);
      y += 17;
    } else {
      assert.ok(['note', 'ref'].includes(type), row);
      if (type === 'ref') assert.ok(ids.has(words[0].toLowerCase()), row);
      const box = labelWidth(label) + 115;
      assert.ok(box < width - 110, row);
      body.push(`<rect x="${(width - box) / 2}" y="${y - 21}" width="${box}" height="39" fill="white" stroke-dasharray="${type === 'note' ? '5 4' : 'none'}"/>`);
      body.push(text(type === 'ref' ? `ref · ${label}` : label, width / 2, y + 5));
      y += 54;
    }
  }
  assert.equal(frames.length, 0, id);
  const height = y + 32;
  const lifelines = columns.map(column => {
    const x = xs[column];
    return `<rect x="${x - 97}" y="57" width="194" height="43" rx="3" fill="white"/>`
      + text(names[column], x, 85, 'middle', 'bold')
      + `<line x1="${x}" x2="${x}" y1="100" y2="${height - 20}" stroke="#888" stroke-dasharray="6 6"/>`;
  }).join('');
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" role="img"><title>${escape(title)}</title>
<style>text{font-family:Arial, sans-serif;font-size:${size}px;fill:#171717;paint-order:stroke;stroke:white;stroke-width:4px;stroke-linejoin:round} line,rect,path{stroke:#242424;stroke-width:1.5px}</style>
<defs><marker id="call" markerWidth="10" markerHeight="10" refX="9" refY="5" orient="auto"><path d="M1 1L9 5L1 9Z" fill="#242424"/></marker><marker id="open" markerWidth="10" markerHeight="10" refX="9" refY="5" orient="auto"><path d="M1 1L9 5L1 9" fill="none"/></marker></defs>
<rect width="100%" height="100%" fill="white"/><rect x="8" y="8" width="${width - 16}" height="${height - 16}" fill="none"/>
${text(`${id.toUpperCase()} · ${title}`, 27, 38, 'start', 'bold')}${lifelines}${body.join('')}</svg>`;
}

fs.mkdirSync(out, {recursive: true});
for (const diagram of diagrams) {
  const svg = render(diagram);
  fs.writeFileSync(path.join(out, `${diagram.id}.svg`), svg);
  const png = new Resvg(svg, {font: {defaultFontFamily: 'Arial'}, fitTo: {mode: 'zoom', value: 1.5}}).render().asPng();
  fs.writeFileSync(path.join(out, `${diagram.id}.png`), png);
}
console.log(`Rendered ${diagrams.length} component sequence diagrams.`);
