// Merge Two Sorted Lists - mirrors src/main/java/com/practice/linkedlist/MergeTwoSortedLists.java
const TITLE = 'Merge Two Sorted Lists';
const DEFAULT_INPUT = '1,2,4 | 1,3,4';
const PRESETS = ['1,2,4 | 1,3,4', ' | ', ' | 0', '1,2,3 | 4,5,6', '5 | 1,2,3', '-3,0,7 | -5,0,10'];
const INPUT_HINT = 'list1 | list2 (sorted, max 6 each)';
const NOTE = 'D = dummy node (<code>new ListNode(Integer.MIN_VALUE)</code>). Upar wali row = D se merged list; neeche list1 aur list2 ka bacha hissa. <code>&lt;</code> strict hai, isliye barabar values pe list2 wala node pehle jaata hai.';
const JUMPS = [{ label: 'Loop pe jao', line: 'w' }, { label: 'Bachi list jodo', line: 'n1' }];
const LEGEND = [
  { color: C.gray, label: 'dummy (D)' },
  { color: C.blue, label: 'list1 ke nodes' },
  { color: C.orange, label: 'list2 ke nodes' },
  { arrow: true, label: 'is step mein badla link' },
];
const CODE = [
  ['', 'public ListNode mergeTwoLists(ListNode list1, ListNode list2) {'],
  ['dummy', '    ListNode returnNode = new ListNode(Integer.MIN_VALUE);'],
  ['headv', '    ListNode head = returnNode;'],
  ['', ''],
  ['w', '    while(list1!= null && list2 != null){'],
  ['if', '        if(list1.val<list2.val){'],
  ['a1', '            returnNode.next = list1;'],
  ['a2', '            list1 = list1.next;'],
  ['', ''],
  ['', '        }else{'],
  ['b1', '            returnNode.next = list2;'],
  ['b2', '            list2 = list2.next;'],
  ['', '        }'],
  ['adv', '        returnNode = returnNode.next;   // fix: tail aage badhao, warna har baar dummy.next overwrite hota hai'],
  ['', '    }'],
  ['n1', '    if(list1 == null){'],
  ['n1a', '        returnNode.next = list2;'],
  ['n2', '    } else if (list2 == null) {'],
  ['n2a', '        returnNode.next = list1;'],
  ['', ''],
  ['', '    }'],
  ['ret', '    return head.next;'],
  ['', '}'],
];

function parseInput(text) {
  const [a, b] = String(text).split('|');
  const sorted = xs => xs.slice().sort((x, y) => x - y);
  return { a: sorted(parseNumbers(a || '', 6)), b: sorted(parseNumbers(b || '', 6)) };
}

function simulate({ a, b }) {
  const vals = ['D', ...a, ...b];
  const next = vals.map(() => null);
  for (let i = 1; i <= a.length; i++) next[i] = i < a.length ? i + 1 : null;
  for (let j = 0; j < b.length; j++) { const id = 1 + a.length + j; next[id] = j + 1 < b.length ? id + 1 : null; }
  const v = id => (id == null ? 'null' : String(vals[id]));
  const origin = id => (id === 0 ? C.gray : id <= a.length ? C.blue : C.orange);
  let list1 = a.length ? 1 : null, list2 = b.length ? 1 + a.length : null;
  let returnNode = null, head = null, result = null;
  const steps = [];
  const P1 = 'Step 1 · Dummy node banao';
  const P2 = 'Step 2 · Dono mein se chhota node uthao';
  const P3 = 'Step 3 · Bachi hui list seedha jod do';

  const snap = (line, phase, msg, hl = []) => steps.push({
    line, phase, msg, result,
    vars: { list1: v(list1), list2: v(list2), returnNode: v(returnNode) },
    extra: head == null ? '' : 'merged (head.next se): ' + listChain(next, next[0]).map(v).concat('null').join(' → '),
    scene: {
      type: 'list', mode: 'chain', vals, next: next.slice(), head: 0, heads: [0, list1, list2],
      ptrs: { head, returnNode, list1, list2 },
      colors: Object.fromEntries(vals.map((_, i) => [i, origin(i)])),
      hl: { nodes: hl },
    },
  });

  snap('start', 'Shuru', `list1 = [${a.join(', ')}], list2 = [${b.join(', ')}]. Dono sorted hain.`);
  returnNode = 0;
  snap('dummy', P1, 'returnNode = nakli (dummy) node D. Merged list iske peeche banegi, taaki pehle node ke liye alag if na likhna pade.');
  head = 0;
  snap('headv', P1, 'head = returnNode: dummy ko yaad rakho, end mein head.next return hoga.');

  while (true) {
    const cond = list1 != null && list2 != null;
    snap('w', P2, cond
      ? `list1 (${v(list1)}) aur list2 (${v(list2)}) dono null nahi → loop chalega.`
      : `${list1 == null ? 'list1' : 'list2'} null ho gaya → loop khatam.`);
    if (!cond) break;
    const less = vals[list1] < vals[list2];
    snap('if', P2, less
      ? `${v(list1)} < ${v(list2)} → list1 wala chhota hai.`
      : vals[list1] === vals[list2]
        ? `${v(list1)} < ${v(list2)}? Nahi (barabar hain) → else: list2 wala pehle.`
        : `${v(list1)} < ${v(list2)}? Nahi → list2 wala chhota hai.`);
    if (less) {
      next[returnNode] = list1;
      snap('a1', P2, `returnNode.next = list1 → ${v(returnNode)} → ${v(list1)}. ${v(list1)} merged list mein aa gaya.`, [returnNode]);
      list1 = next[list1];
      snap('a2', P2, `list1 = list1.next → ${v(list1)}.`);
    } else {
      next[returnNode] = list2;
      snap('b1', P2, `returnNode.next = list2 → ${v(returnNode)} → ${v(list2)}. ${v(list2)} merged list mein aa gaya.`, [returnNode]);
      list2 = next[list2];
      snap('b2', P2, `list2 = list2.next → ${v(list2)}.`);
    }
    returnNode = next[returnNode];
    snap('adv', P2, `returnNode = returnNode.next → ${v(returnNode)}. Ab ye merged list ka last node hai (agla node iske baad judega).`);
  }

  if (list1 == null) {
    snap('n1', P3, `list1 == null → list2 ka bacha hissa (${listChain(next, list2).map(v).join(', ') || 'kuch nahi'}) already sorted hai, poora ek saath jodo.`);
    next[returnNode] = list2;
    snap('n1a', P3, `returnNode.next = list2 → ${v(returnNode)} → ${v(list2)}.`, [returnNode]);
  } else {
    snap('n1', P3, 'list1 == null? Nahi.');
    snap('n2', P3, `list2 == null → list1 ka bacha hissa (${listChain(next, list1).map(v).join(', ')}) poora ek saath jodo.`);
    next[returnNode] = list1;
    snap('n2a', P3, `returnNode.next = list1 → ${v(returnNode)} → ${v(list1)}.`, [returnNode]);
  }
  result = listChain(next, next[0]).map(v).join(',');
  snap('ret', 'Done ✅', `return head.next (dummy ke baad wala) → ${listChain(next, next[0]).map(v).concat('null').join(' → ')}`);
  return steps;
}

// Expected outputs: MergeTwoSortedLists.java ke main() se
function selfTest() {
  const cases = [
    ['1,2,4 | 1,3,4', '1,1,2,3,4,4'],
    [' | ', ''],
    [' | 0', '0'],
    ['1,2,3 | 4,5,6', '1,2,3,4,5,6'],
    ['5 | 1,2,3', '1,2,3,5'],
    ['-3,0,7 | -5,0,10', '-5,-3,0,0,7,10'],
  ];
  return cases.map(([inp, expected]) => {
    const steps = simulate(parseInput(inp));
    return { name: inp, got: steps[steps.length - 1].result, expected };
  });
}

