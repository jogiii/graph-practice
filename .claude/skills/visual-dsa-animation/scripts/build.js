#!/usr/bin/env node
// Usage: node build.js <problem.js> <out.html>
// problem.js = sirf PROBLEM block (TITLE, DEFAULT_INPUT, PRESETS, INPUT_HINT, NOTE, JUMPS, LEGEND, CODE,
// parseInput, simulate, selfTest). Ye use template.html mein splice karke self-contained HTML banata hai.
const fs = require('fs');
const path = require('path');

const [, , problemFile, outFile] = process.argv;
if (!problemFile || !outFile) {
  console.error('Usage: node build.js <problem.js> <out.html>');
  process.exit(2);
}
const tpl = fs.readFileSync(path.join(__dirname, '..', 'assets', 'template.html'), 'utf8');
const problem = fs.readFileSync(problemFile, 'utf8')
  .replace(/^\s*\/\/ @@PROBLEM_START.*$/m, '')
  .replace(/^\s*\/\/ @@PROBLEM_END.*$/m, '')
  .trim();

const START = '// @@PROBLEM_START';
const END = '// @@PROBLEM_END';
const s = tpl.indexOf(START);
const e = tpl.indexOf(END);
if (s < 0 || e < 0) {
  console.error('template.html mein PROBLEM markers nahi mile');
  process.exit(2);
}
if (problem.includes('</script>')) {
  console.error('problem.js mein "</script>" nahi ho sakta (HTML toot jayega)');
  process.exit(2);
}
const out = tpl.slice(0, s) + START + '\n' + problem + '\n' + tpl.slice(e);
fs.mkdirSync(path.dirname(path.resolve(outFile)), { recursive: true });
fs.writeFileSync(outFile, out);
console.log('Built ' + outFile);

