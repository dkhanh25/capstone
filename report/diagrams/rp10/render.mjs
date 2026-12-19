// Render the logical ERD with the same Graphviz and PNG libraries as RP08.
import { mkdirSync, writeFileSync } from 'node:fs';
import { createRequire } from 'node:module';
const require = createRequire(new URL('../rp08/package.json', import.meta.url));
const { instance } = require('@viz-js/viz');
const { Resvg } = require('@resvg/resvg-js');

const out = new URL('../../images/rp10/', import.meta.url);
mkdirSync(out, { recursive: true });
const viz = await instance();
const fields = {
  ACCOUNT:'PK id|state', GOAL:'PK id|FK ownerId|state', GOAL_REVISION:'PK id|FK goalId|revisionNo',
  EVIDENCE:'PK id|FK ownerId|sourceKind', EVIDENCE_REVISION:'PK id|FK evidenceId|revisionNo',
  EVIDENCE_SPAN:'PK id|FK evidenceRevisionId|locator', CRITERION:'PK id|scope, ownerId?',
  CRITERION_VERSION:'PK id|FK criterionId|versionNo, status', GOAL_CRITERION:'PK/FK goalRevisionId|PK/FK criterionVersionId',
  INFERENCE_RUN:'PK id|FK goalRevisionId|state, deadlineAt', RUN_EVIDENCE:'PK/FK runId|PK/FK evidenceRevisionId',
  RUN_CRITERION:'PK/FK runId|PK/FK criterionVersionId', MAPPING_PROPOSAL:'PK id|FK runId, criterionVersionId',
  MAPPING_DECISION:'PK id|FK proposalId|decisionNo, choice', ASSESSMENT:'PK id|FK goalId, criterionVersionId|FK runId (optional)|support, currentness',
  ASSESSMENT_SOURCE:'FK assessmentId|source references', PLAN_REVISION:'PK id|FK goalId|versionNo',
  ACTION:'PK id|FK goalId|state', PLAN_ACTION:'PK/FK planRevisionId|PK/FK actionRevisionId', ACTION_REVISION:'PK id|FK actionId|revisionNo',
  ACTION_RESULT:'PK id|FK actionId|note or reference', REVIEW:'PK id|FK goalId|context', REMINDER:'PK id|FK goalId|scheduleVersion, dueAt',
  DELIVERY:'PK id|FK reminderId|dueAt, channel, state', DELIVERY_ATTEMPT:'PK id|FK deliveryId|outcome',
  EXPORT:'PK id|FK ownerId|state, expiresAt', DELETE_REQUEST:'PK id|FK ownerId|state', DELETION_MARKER:'target identity|deletedAt',
};
// Relationships are parent, child, minimum children, minimum parents (default 1).
const views = [
  ['erd-01', 'ERD 01 — Mục tiêu, minh chứng và tiêu chí', [
    ['ACCOUNT','GOAL'], ['ACCOUNT','EVIDENCE'], ['ACCOUNT','CRITERION',0,0], ['GOAL','GOAL_REVISION',1],
    ['EVIDENCE','EVIDENCE_REVISION',1], ['EVIDENCE_REVISION','EVIDENCE_SPAN'], ['CRITERION','CRITERION_VERSION',1],
    ['GOAL_REVISION','GOAL_CRITERION'], ['CRITERION_VERSION','GOAL_CRITERION'],
  ]],
  ['erd-02', 'ERD 02 — Inference và căn cứ đánh giá', [
    ['GOAL_REVISION','INFERENCE_RUN'], ['INFERENCE_RUN','RUN_EVIDENCE'], ['EVIDENCE_REVISION','RUN_EVIDENCE'],
    ['INFERENCE_RUN','RUN_CRITERION'], ['CRITERION_VERSION','RUN_CRITERION'], ['INFERENCE_RUN','MAPPING_PROPOSAL'],
    ['MAPPING_PROPOSAL','MAPPING_DECISION'], ['INFERENCE_RUN','ASSESSMENT',0,0], ['GOAL','ASSESSMENT'], ['ASSESSMENT','ASSESSMENT_SOURCE'],
  ]],
  ['erd-03', 'ERD 03 — Kế hoạch, rà soát và vòng đời', [
    ['ACCOUNT','GOAL'], ['GOAL','PLAN_REVISION'], ['GOAL','ACTION'], ['ACTION','ACTION_REVISION',1],
    ['PLAN_REVISION','PLAN_ACTION'], ['ACTION_REVISION','PLAN_ACTION'], ['ACTION','ACTION_RESULT'], ['GOAL','REVIEW'],
    ['GOAL','REMINDER'], ['REMINDER','DELIVERY'], ['DELIVERY','DELIVERY_ATTEMPT'], ['ACCOUNT','EXPORT'],
    ['ACCOUNT','DELETE_REQUEST'], ['DELETE_REQUEST','DELETION_MARKER'],
  ]],
];

for (const [name, title, relations] of views) {
  const entities = new Set(relations.flatMap(([parent, child]) => [parent, child]));
  const nodes = [...entities].map(entity => `${entity} [label="{${entity}|${fields[entity].split('|').join('\\l')}\\l}"];`);
  const edges = relations.map(([parent, child, minChildren = 0, minParents = 1]) =>
    `${parent} -> ${child} [taillabel="${minParents ? '1' : '0..1'}", headlabel="${minChildren}..*"];`);
  const svg = viz.renderString(`digraph { graph [label="${title}",labelloc=t,pad=.25,bgcolor=white,fontname=Arial,fontsize=20,ranksep=.75,nodesep=.35]; node [shape=record,fontname=Arial,fontsize=12]; edge [fontname=Arial,fontsize=10,dir=none,labeldistance=1.55]; ${nodes.join('\n')} ${edges.join('\n')} }`,{format:'svg'});
  writeFileSync(new URL(`${name}.svg`,out),svg);
  const renderer = new Resvg(svg,{fitTo:{mode:'width', value:2400},font:{defaultFontFamily:'Arial',fontFiles:process.platform==='win32'?['C:/Windows/Fonts/arial.ttf']:[]}});
  writeFileSync(new URL(`${name}.png`,out),renderer.render().asPng());
}
