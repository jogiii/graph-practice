// Example: Reorder List (LeetCode 143). Scene: list, mode 'chain' (nodes khisakte hain, bahar nikle nodes upar).
const TITLE = 'Reorder List';
const DEFAULT_INPUT = '1,2,3,4,5,6';
const PRESETS = ['1,2,3,4', '1,2,3,4,5', '1,2,3,4,5,6'];
const INPUT_HINT = 'Comma separated, max 10 values';
const NOTE = 'Middle loop mein <code>p2.next != null</code> check zaroori hai, warna odd length pe NullPointerException.';
const JUMPS = [{ label: 'Step 3 (jodna) pe jao', line: 'j1' }];
const LEGEND = [
  { color: C.blue, label: 'pehla half' },
  { color: C.orange, label: 'second half' },
  { dashed: true, label: 'abhi chain se bahar' },
  { arrow: true, label: 'is step mein badla link' },
];
const CODE = [
  ['', 'public void reorderList(ListNode head) {'],
  ['ret', '  if(head == null || head.next==null){ return; }'],
  ['', '  //find the middle node'],
  ['p1', '  ListNode p1 = head;'],
  ['p2', '  ListNode p2 = head;'],
  ['w1', '  while(p2.next != null && p2.next.next != null){'],
  ['s1', '      p1 = p1.next;'],
  ['s2', '      p2 = p2.next.next;'],
  ['', '  }'],
  ['', '  //reverse the second half'],
  ['pm', '  ListNode preMiddle = p1;'],
  ['pc', '  ListNode preCurrent = p1.next;'],
  ['w2', '  while (preCurrent.next != null) {'],
  ['cur', '      ListNode current = preCurrent.next;'],
  ['r1', '      preCurrent.next = current.next;'],
  ['r2', '      current.next = preMiddle.next;'],
  ['r3', '      preMiddle.next = current;'],
  ['', '  }'],
  ['', '  //start joining'],
  ['j1', '  p1 = head;'],
  ['j2', '  p2 = preMiddle.next;'],
  ['w3', '  while(p1 != preMiddle){'],
  ['k1', '      preMiddle.next = p2.next;'],
  ['k2', '      p2.next = p1.next;'],
  ['k3', '      p1.next = p2;'],
  ['k4', '      p1 = p2.next;'],
  ['k5', '      p2 = preMiddle.next;'],
  ['', '  }'],
  ['end', '}'],
];

function parseInput(text) {
  return parseNumbers(text, 10);
}

function simulate(vals) {
  const n = vals.length;
  const next = vals.map((_, i) => (i + 1 < n ? i + 1 : null));
  const v = id => (id == null ? 'null' : String(vals[id]));
  const steps = [];
  let ptr = n ? { head: 0 } : {};
  let midIdx = null;
  const P1 = 'Step 1 · Middle dhoondho (p1 = slow, p2 = fast)';
  const P2 = 'Step 2 · preMiddle ke baad wala hissa reverse karo';
  const P3 = 'Step 3 · Dono halves jodo (zipper)';
  const snap = (line, phase, msg, changed = null) => steps.push({
    line, phase, msg,
    vars: Object.fromEntries(Object.keys(ptr).map(k => [k, v(ptr[k])])),
    extra: 'head se list: ' + listChain(next, 0).map(v).concat('null').join(' → '),
    scene: {
      type: 'list', mode: 'chain', vals, next: next.slice(), head: n ? 0 : null, ptrs: { ...ptr },
      colors: Object.fromEntries(vals.map((_, i) => [i, midIdx == null ? C.gray : (i <= midIdx ? C.blue : C.orange)])),
      hl: { nodes: changed == null ? [] : [changed] },
    },
  });

  snap('start', 'Shuru', n ? `Original list. head = ${v(0)}.` : 'Empty list.');
  if (n <= 1) { snap('ret', 'Done ✅', 'head null hai ya sirf ek node: kuch karna nahi, return.'); return steps; }

  let p1 = 0, p2 = 0;
  ptr.p1 = p1; snap('p1', P1, 'p1 = head');
  ptr.p2 = p2; snap('p2', P1, 'p2 = head. p1 har baar 1 step, p2 2 step.');
  while (true) {
    const a = next[p2], b = a == null ? null : next[a];
    const cond = a != null && b != null;
    snap('w1', P1, cond ? `p2.next = ${v(a)}, p2.next.next = ${v(b)}: dono hain → loop chalega.`
      : `p2.next = ${v(a)}, p2.next.next = ${v(b)}: null mila → ruko. p1 = ${v(p1)} pehle half ka last node.`);
    if (!cond) break;
    p1 = next[p1]; ptr.p1 = p1; snap('s1', P1, `p1 1 step aage → ${v(p1)}`);
    p2 = b; ptr.p2 = p2; snap('s2', P1, `p2 2 step aage → ${v(p2)}`);
  }

  const pm = p1;
  midIdx = pm;
  ptr = { head: 0, preMiddle: pm };
  snap('pm', P2, `preMiddle = ${v(pm)}. Blue = pehla half, orange = second half.`);
  const pc = next[pm];
  ptr.preCurrent = pc;
  snap('pc', P2, `preCurrent = ${v(pc)}. Ye fix rahega; iske aage wala node uthke preMiddle ke baad jayega.`);
  while (true) {
    const cond = next[pc] != null;
    snap('w2', P2, cond ? `preCurrent.next = ${v(next[pc])} → loop chalega.` : 'preCurrent.next = null → second half ulta ho gaya.');
    if (!cond) break;
    const cur = next[pc];
    ptr.current = cur;
    snap('cur', P2, `current = ${v(cur)} (ise preMiddle ke turant baad daalna hai).`);
    next[pc] = next[cur];
    snap('r1', P2, `preCurrent.next = current.next → ${v(pc)} → ${v(next[pc])}. ${v(cur)} chain se bahar.`, pc);
    next[cur] = next[pm];
    snap('r2', P2, `current.next = preMiddle.next → ${v(cur)} → ${v(next[cur])}.`, cur);
    next[pm] = cur;
    snap('r3', P2, `preMiddle.next = current → ${v(pm)} → ${v(cur)}. ${v(cur)} wapas chain mein.`, pm);
    delete ptr.current;
  }

  ptr = { head: 0, preMiddle: pm };
  p1 = 0; ptr.p1 = p1; snap('j1', P3, 'p1 = head.');
  p2 = next[pm]; ptr.p2 = p2; snap('j2', P3, `p2 = preMiddle.next = ${v(p2)}.`);
  while (true) {
    const cond = p1 !== pm;
    snap('w3', P3, cond ? `p1 (${v(p1)}) != preMiddle (${v(pm)}) → loop chalega.` : 'p1 == preMiddle → sabko partner mil gaya. Ruko.');
    if (!cond) break;
    next[pm] = next[p2]; snap('k1', P3, `preMiddle.next = p2.next → ${v(pm)} → ${v(next[pm])}. ${v(p2)} bahar.`, pm);
    next[p2] = next[p1]; snap('k2', P3, `p2.next = p1.next → ${v(p2)} → ${v(next[p2])}.`, p2);
    next[p1] = p2; snap('k3', P3, `p1.next = p2 → ${v(p1)} → ${v(p2)}. ${v(p2)} fit ho gaya.`, p1);
    p1 = next[p2]; ptr.p1 = p1; snap('k4', P3, `p1 = p2.next → ${v(p1)}.`);
    p2 = next[pm]; ptr.p2 = p2; snap('k5', P3, `p2 = preMiddle.next → ${v(p2)}.`);
  }
  snap('end', 'Done ✅', 'Final list: ' + listChain(next, 0).map(v).join(' → ') + ' → null');
  return steps;
}

function selfTest() {
  const cases = [['1,2,3,4', '1,4,2,3'], ['1,2,3,4,5', '1,5,2,4,3'], ['1', '1'], ['1,2', '1,2'], ['1,2,3', '1,3,2'], ['', '']];
  return cases.map(([inp, expected]) => {
    const vals = parseInput(inp);
    const steps = simulate(vals);
    const sc = steps[steps.length - 1].scene;
    return { name: `[${inp}]`, got: listChain(sc.next, sc.head).map(i => vals[i]).join(','), expected };
  });
}

