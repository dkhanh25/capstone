import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {Resvg} from '@resvg/resvg-js';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../../..');
const out = path.join(root, 'report/images/api-reference');
const fixture = name => JSON.parse(fs.readFileSync(path.join(root, 'contracts', name, 'fixture.json'), 'utf8'));
const assessment = fixture('assessment');
const priority = fixture('uc04');
const dispute = fixture('uc03-dispute');
const groups = [
  ['assessment', 'Nhận định và trạng thái xử lý', [
    [assessment.setup.post, assessment.setup.http.accepted, '409 · 422 · 429'],
    [assessment.setup.get, assessment.scenarios.timeout.http.final, '401 · 404 · 503'],
  ]],
  ['priority-plan', 'Khoảng trống, ưu tiên và kế hoạch', [
    [priority.readGaps.request, priority.readGaps.response, '401 · 404 · 503'],
    [priority.selectPriority.request, priority.selectPriority.response, '409 · 422 · 503'],
    [priority.saveStep.request, priority.saveStep.response, '409 · 422 · 503'],
  ]],
  ['dispute', 'Phản biện nhận định', [
    [dispute.request, dispute.response, '404 · 409 · 422 · 503'],
  ]],
];

const escape = value => value.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;');
const line = (value, x, y, options = '') => `<text x="${x}" y="${y}" ${options}>${escape(value)}</text>`;
const fields = body => {
  if (!body) return ['Path parameters only'];
  return Object.entries(body).flatMap(([key, value]) => {
    if (Array.isArray(value) && value.some(item => typeof item === 'object')) return `${key}: [object]`;
    if (value && typeof value === 'object' && !Array.isArray(value)) {
      const keys = Object.keys(value).join(', ');
      return keys.length + key.length < 48
        ? `${key}: { ${keys} }`
        : [`${key}: {`, ...Object.keys(value).map(field => `  ${field}`), '}'];
    }
    const summary = JSON.stringify(value);
    const available = 48 - key.length;
    return `${key}: ${summary.length > available ? summary.slice(0, available - 1) + '…' : summary}`;
  });
};

fs.mkdirSync(out, {recursive:true});
for (const [name, title, operations] of groups) {
  const chunks = [];
  let y = 92;
  for (const [request, response, errors] of operations) {
    const req = fields(request.body);
    const rsp = fields(response.body);
    const height = 132 + Math.max(req.length, rsp.length) * 24;
    const endpoint = request.path.replace(/\/(as1|g1|r1)(?=\/|$)/g, '/{id}');
    const color = request.method === 'GET' ? '#17613a' : '#124d82';
    chunks.push(`<rect x="28" y="${y}" width="1214" height="${height}" rx="9" fill="#f7fafc" stroke="${color}" stroke-width="2"/>
    <rect x="43" y="${y + 13}" width="79" height="35" rx="5" fill="${color}"/>`);
    chunks.push(line(request.method, 55, y + 38, 'fill="white" font-weight="bold"'));
    chunks.push(line(endpoint, 139, y + 38, 'font-weight="bold" font-family="Consolas"'));
    chunks.push(line(request.body ? 'Request · các trường chính' : 'Request', 48, y + 78, 'font-weight="bold"'));
    chunks.push(line(`Response ${response.status} · các trường chính`, 638, y + 78, 'font-weight="bold"'));
    req.forEach((v, i) => chunks.push(line(v, 48, y + 109 + i * 24, 'font-family="Consolas" font-size="17"')));
    rsp.forEach((v, i) => chunks.push(line(v, 638, y + 109 + i * 24, 'font-family="Consolas" font-size="17"')));
    chunks.push(line(`Lỗi HTTP tiêu biểu    ${errors}`, 48, y + height - 10, 'font-size="17"'));
    y += height + 17;
  }
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="1270" height="${y + 12}" viewBox="0 0 1270 ${y + 12}">
  <title>${escape(title)}</title><rect width="100%" height="100%" fill="white"/>
  <g font-family="Arial, sans-serif" font-size="21" fill="#152333">
  ${line(title,28,40,'font-size="30" font-weight="bold"')}
  ${line('Eterate · OpenAPI 3.1 · Hợp đồng thiết kế',28,68,'font-size="19"')}
  ${chunks.join('')}</g></svg>`;
  fs.writeFileSync(path.join(out, name + '.svg'), svg);
  fs.writeFileSync(path.join(out, name + '.png'),new Resvg(svg,{font:{defaultFontFamily:'Arial'},fitTo:{mode:'zoom',value:2}}).render().asPng());
}
