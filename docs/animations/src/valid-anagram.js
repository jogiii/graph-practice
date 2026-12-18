// Valid Anagram (count[26] approach) - mirrors src/main/java/com/practice/array/ValidAnagram.java
const TITLE = 'Valid Anagram: count[26] se';
const DEFAULT_INPUT = 'anagram, nagaram';
const PRESETS = ['anagram, nagaram', 'rat, car', 'ab, abc', 'aab, abb', ','];
const INPUT_HINT = 's, t (sirf a-z, max 12 letters each)';
const NOTE = 'Code sirf lowercase a-z maanta hai (<code>- \'a\'</code> se index 0..25). Input box mein baaki characters hata diye jaate hain.';
const JUMPS = [
  { label: 'Counting loop pe jao', line: 'for' },
  { label: 'Final check pe jao', line: 'fc' },
];
const LEGEND = [
  { color: C.slate, label: 'count 0 (barabar)' },
  { color: C.blue, label: 's mein zyada (+)' },
  { color: C.orange, label: 't mein zyada (−)' },
  { color: C.green, label: 'check: 0 hai ✓' },
  { color: C.red, label: 'check: 0 nahi ✗' },
];
const CODE = [
  ['', 'public boolean isAnagram(String s, String t){'],
  ['len', '    if(s.length() != t.length()){'],
  ['retLen', '        return false;'],
  ['', '    }'],
  ['', ''],
  ['arr', '    int[] count = new int[26]; // Assuming only lowercase letters a-z'],
  ['for', '    for(int i=0;i<s.length();i++){'],
  ['si', "        int sIndex = s.charAt(i) - 'a'; // 'a'->0, 'b'->1, ... 'z'->25"],
  ['ti', "        int tIndex = t.charAt(i) - 'a';"],
  ['', ''],
  ['inc', '        count[sIndex]++; // s ka letter: +1'],
  ['dec', '        count[tIndex]--; // t ka letter: -1'],
  ['', '    }'],
  ['', ''],
  ['fc', '    for(int c : count){'],
  ['if', '        if(c !=0){'],
  ['retF', '            return false;'],
  ['', '        }'],
  ['', '    }'],
  ['retT', '    return true;'],
  ['', ''],
  ['', '}'],
];

const LETTERS = 'abcdefghijklmnopqrstuvwxyz'.split('');

function parseInput(text) {
  const parts = String(text).split(/[,|]/);
  const clean = x => (x || '').toLowerCase().replace(/[^a-z]/g, '').slice(0, 12);
  return { s: clean(parts[0]), t: clean(parts[1]) };
}

function simulate({ s, t }) {
  const steps = [];
  let count = null;                  // array abhi bana nahi
  let i = null, sIndex = null, tIndex = null;
  const checked = {};                // final loop: index -> true (0 tha) / false (0 nahi)
  let result = null;
  const P0 = 'Step 1 · Length check';
  const P1 = 'Step 2 · Ek hi loop: s ka letter +1, t ka letter −1';
  const P2 = 'Step 3 · Saare counts 0 hain?';
  const q = ch => `'${ch}'`;

  const colorOf = k => {
    if (k in checked) return checked[k] ? C.green : C.red;
    if (!count) return C.slate;
    return count[k] > 0 ? C.blue : count[k] < 0 ? C.orange : C.slate;
  };
  const snap = (line, phase, msg, hlCells = []) => steps.push({
    line, phase, msg, result,
    vars: {
      's.length()': String(s.length), 't.length()': String(t.length), i: String(i),
      'sIndex': sIndex == null ? 'null' : `${sIndex} (${q(LETTERS[sIndex])})`,
      'tIndex': tIndex == null ? 'null' : `${tIndex} (${q(LETTERS[tIndex])})`,
    },
    extra: result == null ? '' : `return ${result}`,
    panels: [
      { title: `s = "${s}"`, kind: 'list', items: s.split(''), hl: i == null || i >= s.length ? [] : [i] },
      { title: `t = "${t}"`, kind: 'list', items: t.split(''), hl: i == null || i >= t.length ? [] : [i] },
    ],
    scene: {
      type: 'array', label: count ? 'count[26]' : 'count[26] (abhi bana nahi)',
      vals: count ? count.slice() : LETTERS.map(() => ''),
      indexLabels: LETTERS,
      ptrs: { sIndex, tIndex },
      colors: Object.fromEntries(LETTERS.map((_, k) => [k, colorOf(k)])),
      hl: { cells: hlCells },
    },
  });

  snap('start', 'Shuru', `s = "${s}", t = "${t}". Kya dono mein same letters, same ginti mein hain?`);

  const lenDiff = s.length !== t.length;
  snap('len', P0, lenDiff
    ? `s.length() (${s.length}) != t.length() (${t.length}) → length alag, anagram ho hi nahi sakta.`
    : `Dono ki length ${s.length} → aage check karo.`);
  if (lenDiff) {
    result = false;
    snap('retLen', 'Done ❌', 'return false (letters gine bina hi pata chal gaya).');
    return steps;
  }

  count = Array(26).fill(0);
  snap('arr', P1, 'count[26] banaya, sab 0. Har letter ka ek khana: a → 0, b → 1, ... z → 25.');

  for (i = 0; ; i++) {
    const cond = i < s.length;
    snap('for', P1, cond ? `i = ${i} < ${s.length} → loop chalega.` : `i = ${i}, s.length() = ${s.length} → loop khatam.`);
    if (!cond) break;
    sIndex = s.charCodeAt(i) - 97;
    snap('si', P1, `s.charAt(${i}) = ${q(s[i])} → ${q(s[i])} - 'a' = ${sIndex}. Ye ${q(s[i])} ka khana hai.`, [sIndex]);
    tIndex = t.charCodeAt(i) - 97;
    snap('ti', P1, `t.charAt(${i}) = ${q(t[i])} → ${q(t[i])} - 'a' = ${tIndex}. Ye ${q(t[i])} ka khana hai.`, [tIndex]);
    count[sIndex]++;
    snap('inc', P1, `count[${sIndex}]++ → ${q(LETTERS[sIndex])} ki ginti ${count[sIndex]} (s se +1).`, [sIndex]);
    count[tIndex]--;
    snap('dec', P1, sIndex === tIndex
      ? `count[${tIndex}]-- → wapas ${count[tIndex]}. Same letter tha, +1 aur −1 cancel ho gaye.`
      : `count[${tIndex}]-- → ${q(LETTERS[tIndex])} ki ginti ${count[tIndex]} (t se −1).`, [tIndex]);
  }
  i = null; sIndex = null; tIndex = null;

  snap('fc', P2, 'Ab har khana check karo. Anagram hai to har letter s mein jitni baar +1 hua, t mein utni baar −1 → sab 0.');
  for (let k = 0; k < 26; k++) {
    const c = count[k];
    checked[k] = c === 0;
    snap('if', P2, c === 0
      ? `count[${k}] (${q(LETTERS[k])}) = 0 → theek, aage.`
      : `count[${k}] (${q(LETTERS[k])}) = ${c} != 0 → ${q(LETTERS[k])} ${c > 0 ? 's mein zyada' : 't mein zyada'} baar hai.`, [k]);
    if (c !== 0) {
      result = false;
      snap('retF', 'Done ❌', `return false. ${q(LETTERS[k])} ki ginti match nahi hui, baaki check karne ki zaroorat nahi.`, [k]);
      return steps;
    }
  }
  result = true;
  snap('retT', 'Done ✅', 'Saare 26 counts 0 → har letter barabar baar aaya. return true.');
  return steps;
}

// Expected outputs: ValidAnagram.java ke main() se
function selfTest() {
  const cases = [
    ['anagram, nagaram', 'true'],
    ['rat, car', 'false'],
    ['ab, abc', 'false'],
    ['aab, abb', 'false'],
    [',', 'true'],
  ];
  return cases.map(([inp, expected]) => {
    const steps = simulate(parseInput(inp));
    return { name: inp, got: String(steps[steps.length - 1].result), expected };
  });
}

