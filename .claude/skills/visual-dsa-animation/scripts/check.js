#!/usr/bin/env node
// Usage: node check.js <animation.html>
// 1. Script syntax check
// 2. selfTest(): simulation ka final result user ke expected outputs se match karta hai?
// 3. Har step ka structure (line key CODE mein hai, scene.type valid hai, steps ki ginti theek hai)
// 4. Render smoke test: fake DOM mein DEFAULT_INPUT + har PRESET ke har step ko draw karo,
//    output mein "undefined" / "NaN" nahi hona chahiye
const fs = require('fs');

const file = process.argv[2];
if (!file) { console.error('Usage: node check.js <animation.html>'); process.exit(2); }
const html = fs.readFileSync(file, 'utf8');
const m = html.match(/<script>([\s\S]*?)<\/script>/);
if (!m) { console.error('FAIL: <script> block nahi mila'); process.exit(1); }
const script = m[1];

let failed = 0;
const fail = msg => { failed++; console.log('FAIL  ' + msg); };
const pass = msg => console.log('ok    ' + msg);

// 1. syntax
try { new Function(script); pass('syntax'); } catch (e) { fail('syntax: ' + e.message); finish(); }

// 2 + 3. problem block (shared helpers + problem)
const region = script.slice(script.indexOf('// @@SHARED_START'), script.indexOf('// @@PROBLEM_END'));
let P;
try {
  P = new Function(region + '\nreturn { simulate, selfTest, parseInput, DEFAULT_INPUT, PRESETS, CODE, JUMPS };')();
} catch (e) { fail('problem block load: ' + e.message); finish(); }

try {
  const results = P.selfTest();
  if (!results.length) fail('selfTest() ne koi case nahi diya');
  for (const r of results) {
    if (String(r.got) === String(r.expected)) pass(`selfTest ${r.name} → ${r.got}`);
    else fail(`selfTest ${r.name}: got "${r.got}", expected "${r.expected}"`);
  }
} catch (e) { fail('selfTest threw: ' + e.stack); }

const codeKeys = new Set(P.CODE.map(c => c[0]).filter(Boolean));
const TYPES = new Set(['list', 'array', 'grid', 'graph']);
const inputs = [P.DEFAULT_INPUT, ...P.PRESETS];
for (const inp of inputs) {
  let steps;
  try { steps = P.simulate(P.parseInput(inp)); } catch (e) { fail(`simulate("${inp}") threw: ${e.stack}`); continue; }
  if (!Array.isArray(steps) || !steps.length) { fail(`simulate("${inp}") ne steps nahi diye`); continue; }
  if (steps.length > 400) fail(`simulate("${inp}"): ${steps.length} steps (bahut zyada, input chhota karo)`);
  const unknown = new Set();
  steps.forEach((s, i) => {
    if (!s.scene || !TYPES.has(s.scene.type)) fail(`"${inp}" step ${i + 1}: scene.type galat (${s.scene && s.scene.type})`);
    if (s.line && !codeKeys.has(s.line) && s.line !== 'start') unknown.add(s.line);
    if (!s.msg) fail(`"${inp}" step ${i + 1}: msg khaali hai`);
  });
  if (unknown.size) fail(`"${inp}": line keys CODE mein nahi hain: ${[...unknown].join(', ')}`);
  pass(`simulate("${inp}") → ${steps.length} steps`);
}
for (const j of P.JUMPS || []) {
  if (!codeKeys.has(j.line)) fail(`JUMPS "${j.label}": line key "${j.line}" CODE mein nahi hai`);
}

// 4. render smoke test with a fake DOM
const els = {};
function fake() {
  return {
    style: {}, dataset: {}, value: '', innerHTML: '', textContent: '', title: '', className: '',
    classList: { add() {}, remove() {} },
    appendChild(c) { return c; }, scrollIntoView() {}, addEventListener() {},
  };
}
const doc = {
  title: '',
  getElementById: id => (els[id] = els[id] || fake()),
  createElement: () => fake(),
  createTextNode: t => ({ t }),
  querySelectorAll: () => [],
  addEventListener() {},
};
let api;
try {
  api = new Function('document', 'performance', 'requestAnimationFrame', 'setInterval', 'clearInterval',
    script + '\nreturn { load, go, count: () => steps.length };')(
    doc, { now: () => 0 },
    cb => cb(1e9),            // animation frame turant poora chala do (tween path bhi test ho)
    () => 0, () => 0);
} catch (e) { fail('engine start: ' + e.stack); finish(); }

for (const inp of inputs) {
  try {
    api.load(inp);
    const n = api.count();
    for (let i = 0; i < n; i++) {
      api.go(i, i === 0);   // step 0 instant, baaki animated (tween) path se
      const out = els.g.innerHTML + els.panels.innerHTML + els.vars.textContent + els.msg.textContent + els.extra.textContent;
      const bad = out.match(/undefined|NaN/);
      if (bad) { fail(`render "${inp}" step ${i + 1}: output mein "${bad[0]}" hai`); break; }
    }
    pass(`render "${inp}" (${n} steps)`);
  } catch (e) { fail(`render "${inp}" threw: ${e.stack}`); }
}

finish();
function finish() {
  console.log(failed ? `\n${failed} problem(s) mile` : '\nSab theek ✅');
  process.exit(failed ? 1 : 0);
}



