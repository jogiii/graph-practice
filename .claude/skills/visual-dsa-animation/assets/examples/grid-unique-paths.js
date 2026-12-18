// Example: Unique Paths DP (grid). Scene: grid; cell values fill in step by step.
const TITLE = 'Unique Paths: DP table';
const DEFAULT_INPUT = '3,4';
const PRESETS = ['2,2', '3,4', '4,5'];
const INPUT_HINT = 'rows,cols (max 6x8)';
const NOTE = 'dp[r][c] = upar wala + left wala. Pehli row aur pehla column sab 1.';
const JUMPS = [{ label: 'Main loop pe jao', line: 'cell' }];
const LEGEND = [
  { color: C.slate, label: 'abhi khaali' },
  { color: C.teal, label: 'base case (1)' },
  { color: C.blue, label: 'calculate ho gaya' },
  { color: C.orange, label: 'abhi jo cells use ho rahe' },
];
const CODE = [
  ['', 'public int uniquePaths(int m, int n) {'],
  ['new', '    int[][] dp = new int[m][n];'],
  ['row0', '    for (int c = 0; c < n; c++) dp[0][c] = 1;'],
  ['col0', '    for (int r = 0; r < m; r++) dp[r][0] = 1;'],
  ['', '    for (int r = 1; r < m; r++)'],
  ['', '        for (int c = 1; c < n; c++)'],
  ['cell', '            dp[r][c] = dp[r - 1][c] + dp[r][c - 1];'],
  ['end', '    return dp[m - 1][n - 1];'],
  ['', '}'],
];

function parseInput(text) {
  const [m, n] = parseNumbers(text, 2);
  return { m: Math.max(1, Math.min(6, m || 1)), n: Math.max(1, Math.min(8, n || 1)) };
}

function simulate({ m, n }) {
  const dp = Array.from({ length: m }, () => Array(n).fill(null));
  const kind = {};
  const steps = [];
  let r = null, c = null;
  const snap = (line, phase, msg, uses = []) => steps.push({
    line, phase, msg,
    vars: { m: String(m), n: String(n), r: String(r), c: String(c) },
    extra: '',
    scene: {
      type: 'grid', vals: dp.map(row => row.slice()),
      rowLabels: dp.map((_, i) => 'r' + i), colLabels: dp[0].map((_, j) => 'c' + j),
      colors: Object.fromEntries(Object.keys(kind).map(k => [k, uses.includes(k) ? C.orange : kind[k]]).concat(uses.filter(k => !kind[k]).map(k => [k, C.orange]))),
      ptrs: r != null && c != null ? { cur: [r, c] } : {},
      hl: { cells: r != null && c != null ? [r + ',' + c] : [] },
    },
  });

  snap('start', 'Shuru', `Grid ${m} x ${n}: top-left se bottom-right, sirf right ya down.`);
  snap('new', 'Table banao', 'dp table banao (sab khaali).');
  for (let j = 0; j < n; j++) { dp[0][j] = 1; kind['0,' + j] = C.teal; }
  snap('row0', 'Base case', 'Pehli row: sirf right ja sakte ho → har cell 1.');
  for (let i = 0; i < m; i++) { dp[i][0] = 1; kind[i + ',0'] = C.teal; }
  snap('col0', 'Base case', 'Pehla column: sirf down ja sakte ho → har cell 1.');
  for (r = 1; r < m; r++) {
    for (c = 1; c < n; c++) {
      dp[r][c] = dp[r - 1][c] + dp[r][c - 1];
      kind[r + ',' + c] = C.blue;
      snap('cell', 'Table bharo', `dp[${r}][${c}] = upar ${dp[r - 1][c]} + left ${dp[r][c - 1]} = ${dp[r][c]}.`, [(r - 1) + ',' + c, r + ',' + (c - 1)]);
    }
  }
  r = m - 1; c = n - 1;
  snap('end', 'Done ✅', `Answer = dp[${m - 1}][${n - 1}] = ${dp[m - 1][n - 1]}.`);
  return steps;
}

function selfTest() {
  const cases = [['3,7', '28'], ['3,2', '3'], ['2,2', '2'], ['1,1', '1']];
  return cases.map(([inp, expected]) => {
    const { m, n } = parseInput(inp);
    const steps = simulate({ m, n });
    return { name: inp, got: String(steps[steps.length - 1].scene.vals[m - 1][n - 1]), expected };
  });
}

