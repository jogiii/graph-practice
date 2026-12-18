// Reverse Linked List II (reverse the part, then join) - mirrors src/main/java/com/practice/linkedlist/ReverseLinkedListII.java
const TITLE = 'Reverse Linked List II: hissa reverse karo, phir jodo';
const DEFAULT_INPUT = '1,2,3,4,5 | 2,4';
const PRESETS = ['1,2,3,4,5 | 2,4', '1,2,3,4,5 | 1,5', '1,2,3,4,5 | 1,3', '1,2,3,4,5 | 3,5', '5 | 1,1', '3,5 | 1,2', '1,2,3 | 2,2'];
const INPUT_HINT = 'values | left,right (1-indexed). Max 8 values';
const NOTE = 'D = dummy node. Reverse ke time nodes apni jagah rehte hain aur sirf arrows ulte hote hain; last step mein nodes naye order mein khisak jaate hain.';
const JUMPS = [{ label: 'Reverse loop pe jao', line: 'f2' }, { label: 'Jodne pe jao', line: 'j1' }];
const LEGEND = [
  { color: C.gray, label: 'dummy (D)' },
  { color: C.blue, label: 'hisse ke bahar' },
  { color: C.orange, label: 'left..right (ulta karna hai)' },
  { color: C.green, label: 'link ulta ho gaya' },
  { arrow: true, label: 'is step mein badla link' },
];
const CODE = [
  ['', 'public ListNode reverseBetween(ListNode head, int left, int right) {'],
  ['d1', '    ListNode dummy = new ListNode(0);'],
  ['d2', '    dummy.next = head;'],
  ['', ''],
  ['lp', '    ListNode leftPre = dummy;'],
  ['cn', '    ListNode currNode = head;'],
  ['f1', '    for (int i = 0; i < left - 1; i++) {'],
  ['f1a', '        leftPre = leftPre.next;'],
  ['f1b', '        currNode = currNode.next;'],
  ['', '    }'],
  ['', ''],
  ['', '    // Reverse ke baad ye hisse ka tail banega'],
  ['sh', '    ListNode subListHead = currNode;'],
  ['', ''],
  ['', '    // <= isliye: hisse mein (right - left + 1) nodes hain, sab ko reverse karna hai'],
  ['pn', '    ListNode preNode = null;'],
  ['f2', '    for (int i = 0; i <= right - left; i++) {'],
  ['nn', '        ListNode nextNode = currNode.next;'],
  ['cl', '        currNode.next = preNode;'],
  ['pp', '        preNode = currNode;'],
  ['cc', '        currNode = nextNode;'],
  ['', '    }'],
  ['', ''],
  ['', '    // Teen tukde jodo: [aage] -> [reversed hissa] -> [baaki]'],
  ['j1', '    leftPre.next = preNode;'],
  ['j2', '    subListHead.next = currNode;'],
  ['', ''],
  ['ret', '    return dummy.next;'],
  ['', '}'],
];

function parseInput(text) {
  const [a, b] = String(text).split('|');
  let vals = parseNumbers(a || '', 8);
  if (!vals.length) vals = [1];
  const n = vals.length;
  let [left, right] = parseNumbers(b || '', 2);
  left = Math.min(n, Math.max(1, left || 1));
  right = Math.min(n, Math.max(left, right || left));
  return { vals, left, right };
}

function simulate({ vals: input, left, right }) {
  const vals = ['D', ...input];          // id 0 = dummy, id k = position k (1-indexed)
  const n = input.length;
  const next = vals.map((_, i) => (i + 1 < vals.length ? i + 1 : null));
  const v = id => (id == null ? 'null' : String(vals[id]));
  const flipped = new Set();
  let dummy = null, leftPre = null, currNode = null, subListHead = null, preNode = null, nextNode = null, i = null;
  let mode = 'fixed', result = null;
  const steps = [];
  const P1 = 'Step 1 · leftPre aur currNode ko jagah pe lao';
  const P2 = 'Step 2 · Hissa reverse karo (normal prev/curr/next)';
  const P3 = 'Step 3 · Teen tukde jodo';

  const color = id => (id === 0 ? C.gray : id >= left && id <= right ? (flipped.has(id) ? C.green : C.orange) : C.blue);
  const snap = (line, phase, msg, hl = []) => steps.push({
    line, phase, msg, result,
    vars: { left: String(left), right: String(right), i: String(i) },
    extra: 'dummy se list: ' + listChain(next, 0).map(v).concat('null').join(' → '),
    scene: {
      type: 'list', mode, vals, next: next.slice(), head: 0,
      ptrs: { dummy, leftPre, currNode, subListHead, preNode, nextNode },
      colors: Object.fromEntries(vals.map((_, id) => [id, color(id)])),
      hl: { nodes: hl },
    },
  });

  snap('start', 'Shuru', `List [${input.join(', ')}], left = ${left}, right = ${right}: position ${left} se ${right} tak (orange) ulta karna hai.`);
  dummy = 0;
  snap('d1', P1, 'dummy node D banaya. Isse left = 1 wala case alag nahi likhna padta.');
  snap('d2', P1, `dummy.next = head → D → ${v(1)}.`, [0]);
  leftPre = 0;
  snap('lp', P1, 'leftPre = dummy.');
  currNode = 1;
  snap('cn', P1, `currNode = head = ${v(1)}.`);
  for (i = 0; ; i++) {
    const cond = i < left - 1;
    snap('f1', P1, cond ? `i = ${i} < left - 1 (${left - 1}) → ek step aage.` : `i = ${i}, left - 1 = ${left - 1} → ruko. leftPre (${v(leftPre)}) hisse se just pehle, currNode (${v(currNode)}) hisse ka pehla node.`);
    if (!cond) break;
    leftPre = next[leftPre];
    snap('f1a', P1, `leftPre = leftPre.next → ${v(leftPre)}.`);
    currNode = next[currNode];
    snap('f1b', P1, `currNode = currNode.next → ${v(currNode)}.`);
  }
  i = null;
  subListHead = currNode;
  snap('sh', P1, `subListHead = currNode = ${v(subListHead)}. Reverse ke baad ye hisse ka TAIL banega, isliye yaad rakha.`);

  preNode = null;
  snap('pn', P2, 'preNode = null (ulta hissa abhi khaali).');
  for (i = 0; ; i++) {
    const cond = i <= right - left;
    snap('f2', P2, cond
      ? `i = ${i} <= right - left (${right - left}) → reverse karo (${right - left + 1} nodes, isliye <=).`
      : `i = ${i} > ${right - left} → hissa poora ulta ho gaya. preNode (${v(preNode)}) = naya start, currNode (${v(currNode)}) = hisse ke baad wala.`);
    if (!cond) break;
    nextNode = next[currNode];
    snap('nn', P2, `nextNode = currNode.next = ${v(nextNode)} (aage ka rasta bachao).`);
    next[currNode] = preNode;
    flipped.add(currNode);
    snap('cl', P2, `currNode.next = preNode → ${v(currNode)} ab ${v(preNode)} ko point karta hai (link ulta).`, [currNode]);
    preNode = currNode;
    snap('pp', P2, `preNode = currNode = ${v(preNode)}.`);
    currNode = nextNode;
    snap('cc', P2, `currNode = nextNode = ${v(currNode)}.`);
  }
  i = null; nextNode = null;

  next[leftPre] = preNode;
  snap('j1', P3, `leftPre.next = preNode → ${v(leftPre)} → ${v(preNode)}. Aage ka tukda ab ulte hisse ke naye start se juda.`, [leftPre]);
  next[subListHead] = currNode;
  snap('j2', P3, `subListHead.next = currNode → ${v(subListHead)} → ${v(currNode)}. Ulte hisse ka tail baaki list se juda.`, [subListHead]);
  mode = 'chain';
  result = listChain(next, next[0]).map(v).join(',');
  snap('ret', 'Done ✅', `return dummy.next → ${listChain(next, next[0]).map(v).concat('null').join(' → ')}. (Nodes ab naye order mein.)`);
  return steps;
}

// Expected outputs: ReverseLinkedListII.java ke main() se
function selfTest() {
  const cases = [
    ['1,2,3,4,5 | 2,4', '1,4,3,2,5'], ['1,2,3,4,5 | 1,5', '5,4,3,2,1'], ['1,2,3,4,5 | 1,3', '3,2,1,4,5'],
    ['1,2,3,4,5 | 3,5', '1,2,5,4,3'], ['5 | 1,1', '5'], ['3,5 | 1,2', '5,3'], ['1,2,3 | 2,2', '1,2,3'],
  ];
  return cases.map(([inp, expected]) => {
    const steps = simulate(parseInput(inp));
    return { name: inp, got: steps[steps.length - 1].result, expected };
  });
}

