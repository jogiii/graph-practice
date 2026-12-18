// Linked List Cycle (Floyd slow/fast) - mirrors src/main/java/com/practice/linkedlist/LinkedListCycle.java
const TITLE = 'Linked List Cycle: slow / fast pointers';
const DEFAULT_INPUT = '3,2,0,-4 | 1';
const PRESETS = ['3,2,0,-4 | 1', '1,2,3,4,5,6 | 2', '1,2 | 0', '1 | -1', '1 | 0', '1,2,3,4 | -1'];
const INPUT_HINT = 'values | pos (tail kis index se jude; -1 = cycle nahi). Max 8 values';
const NOTE = 'slowPtr 1 step, fastPtr 2 step. Cycle ho to fast ghoom ke slow ko pakad leta hai (har step gap 1 ghatta hai). Cycle na ho to fast null pe pahunchta hai.';
const JUMPS = [{ label: 'Loop pe jao', line: 'w' }];
const LEGEND = [
  { color: C.blue, label: 'cycle se pehle' },
  { color: C.purple, label: 'cycle ke andar' },
  { color: C.green, label: 'slow == fast (mil gaye)' },
];
const CODE = [
  ['', 'public boolean hasCycle(ListNode head) {'],
  ['s0', '    ListNode slowPtr = head;'],
  ['f0', '    ListNode fastPtr = head;'],
  ['w', '    while(slowPtr != null && fastPtr != null && fastPtr.next != null){'],
  ['s1', '        slowPtr = slowPtr.next;'],
  ['f1', '        fastPtr = fastPtr.next.next;'],
  ['eq', '        if(slowPtr == fastPtr){'],
  ['retT', '            return true;'],
  ['', '        }'],
  ['', '    }'],
  ['retF', '    return false;'],
  ['', '}'],
];

function parseInput(text) {
  const [a, b] = String(text).split('|');
  const vals = parseNumbers(a || '', 8);
  let pos = parseNumbers(b || '', 1)[0];
  if (pos == null || pos < 0 || pos >= vals.length) pos = -1;
  return { vals, pos };
}

function simulate({ vals, pos }) {
  const n = vals.length;
  const next = vals.map((_, i) => (i + 1 < n ? i + 1 : null));
  if (pos >= 0) next[n - 1] = pos;
  const v = id => (id == null ? 'null' : String(vals[id]));
  const head = n ? 0 : null;
  let slowPtr = null, fastPtr = null, meet = null, result = null, round = 0;
  const steps = [];
  const PH = 'slow 1 step, fast 2 step';
  const tailInfo = pos >= 0 ? `tail (${v(n - 1)}) → index ${pos} (${v(pos)}): cycle hai` : 'tail → null: cycle nahi';

  const snap = (line, phase, msg, hl = []) => steps.push({
    line, phase, msg, result,
    vars: { round: String(round), slowPtr: v(slowPtr), fastPtr: v(fastPtr) },
    extra: tailInfo,
    scene: {
      type: 'list', mode: 'fixed', vals, next: next.slice(), head,
      ptrs: { head, slowPtr, fastPtr },
      colors: Object.fromEntries(vals.map((_, i) => [i, i === meet ? C.green : (pos >= 0 && i >= pos ? C.purple : C.blue)])),
      hl: { nodes: hl },
    },
  });

  snap('start', 'Shuru', n ? `List: ${tailInfo}. Kya list kabhi null pe khatam hoti hai?` : 'Empty list (head = null).');
  slowPtr = head;
  snap('s0', PH, `slowPtr = head = ${v(slowPtr)}.`);
  fastPtr = head;
  snap('f0', PH, `fastPtr = head = ${v(fastPtr)}. Dono ek hi jagah se shuru (isliye check move ke BAAD hota hai).`);

  while (true) {
    const fn = fastPtr == null ? null : next[fastPtr];
    const cond = slowPtr != null && fastPtr != null && fn != null;
    snap('w', PH, cond
      ? `slowPtr, fastPtr, fastPtr.next (${v(fn)}) teeno null nahi → 2 step chalna safe hai.`
      : fastPtr == null
        ? 'fastPtr == null → list ka end aa gaya.'
        : `fastPtr.next == null → fast last node (${v(fastPtr)}) pe hai, aage end hai.`);
    if (!cond) break;
    round++;
    slowPtr = next[slowPtr];
    snap('s1', PH, `slowPtr = slowPtr.next → ${v(slowPtr)} (1 step).`);
    const mid = next[fastPtr];
    fastPtr = next[mid];
    snap('f1', PH, `fastPtr = fastPtr.next.next → ${v(mid)} → ${v(fastPtr)} (2 step).`);
    const same = slowPtr === fastPtr;
    if (same) meet = slowPtr;
    snap('eq', PH, same
      ? `slowPtr == fastPtr → dono node ${v(slowPtr)} pe mil gaye!`
      : `slowPtr (${v(slowPtr)}) != fastPtr (${v(fastPtr)}) → aage chalo.`, same ? [slowPtr] : []);
    if (same) {
      result = true;
      snap('retT', 'Done ✅', `return true. Fast ne slow ko ${round} round mein pakad liya, matlab list ghoom rahi hai: cycle hai.`, [slowPtr]);
      return steps;
    }
  }
  result = false;
  snap('retF', 'Done ✅', 'return false. Fast list ke end tak pahunch gaya, to cycle nahi hai.');
  return steps;
}

// Expected outputs: LinkedListCycle.java ke main() se
function selfTest() {
  const cases = [
    ['3,2,0,-4 | 1', 'true'], ['1,2 | 0', 'true'], ['1 | -1', 'false'],
    ['1 | 0', 'true'], ['1,2,3,4 | -1', 'false'], [' | -1', 'false'],
  ];
  return cases.map(([inp, expected]) => {
    const steps = simulate(parseInput(inp));
    return { name: inp, got: String(steps[steps.length - 1].result), expected };
  });
}

