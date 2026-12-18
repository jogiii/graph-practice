# Scene API reference

Problem file (`problem.js`) mein ye cheezein define karni hain. Engine baaki sab sambhalta hai.

## Contents
1. Problem block: required names
2. Step object
3. Scene types: `list`, `array`, `grid`, `graph`
4. Panels (queue / stack / set / map)
5. Shared helpers
6. Snapshot pattern (copy karo)

---

## 1. Problem block: required names

| Name | Type | Kya hai |
|---|---|---|
| `TITLE` | string | Header mein dikhta hai |
| `DEFAULT_INPUT` | string | Page khulte hi ye input load hota hai |
| `PRESETS` | string[] | Header ke quick buttons. `''` = empty input. User ke `main()` ke cases yahan daalo |
| `INPUT_HINT` | string | Input box ka tooltip (format batao) |
| `NOTE` | string (HTML allowed) | Code panel ke neeche chhota note: fix kiya ho to yahan batao |
| `JUMPS` | `[{label, line}]` | "X pe jao" buttons; `line` = CODE key |
| `LEGEND` | `[{color, label}]`, `{dashed:true, label}`, `{arrow:true, label}` | Colors ka matlab |
| `CODE` | `[[key, text], ...]` | User ka code, line by line, **as written**. `key` = `''` agar line kabhi highlight nahi hogi |
| `parseInput(text)` | fn | Input box string → `simulate` ka input |
| `simulate(input)` | fn → `Step[]` | User ka algorithm chalao, har meaningful line ke baad ek step push karo |
| `selfTest()` | fn → `[{name, got, expected}]` | User ke `main()` ke expected outputs se final state compare |

`got` aur `expected` string compare hote hain (`String(got) === String(expected)`).

## 2. Step object

```js
{
  line: 'k1',                 // CODE key jo highlight hogi ('start' = koi line nahi)
  phase: 'Step 3 · Jodo',     // upar peeli heading
  msg: 'p1.next = p2 → 1 → 6', // Hinglish: is line ne kya kiya, kyun
  vars: { p1: '1', p2: '6' }, // variables ki line (values string mein, null ho to 'null')
  extra: 'head se list: 1 → 6 → 2 → null', // optional: poora current state ek line mein
  panels: [ ... ],            // optional, section 4
  scene: { type: 'list', ... }, // section 3
}
```

Rules:
- `msg` kabhi khaali nahi. Condition check wale step pe batao **kya check hua aur result kya**.
- Har step mein **poori state ki copy** (`next.slice()`, `vals.slice()`, `{...ptrs}`). Reference mat daalo, warna sab steps last state dikhayenge.
- Saare steps ka `scene.type` same rakho.

## 3. Scene types

### `list`: linked list

```js
scene: {
  type: 'list',
  mode: 'chain',          // 'chain': nodes head se chain ke order mein khisakte hain; bahar nikle nodes upar dashed
                          // 'fixed': nodes original index pe fixed, sirf arrows badalte hain (reverse ke liye best)
  vals: [1, 2, 3],        // node id = index
  next: [1, 2, null],     // next[id] = agla id ya null
  head: 0,                // chain mode: is head se chain banti hai
  heads: [dummyId, list1, list2], // optional (chain mode): max 3 alag chains, har ek apni row mein (jaise merge: merged + dono bachi lists). Pehle row mein aa chuka node dobara nahi dikhta
  ptrs: { head: 0, p1: 1, p2: null },  // null wale pointer nahi dikhte
  colors: { 0: C.blue, 1: C.orange },
  hl: { nodes: [1] },     // in nodes ka next is step mein badla: yellow ring + red arrow
}
```

- Kab kaunsa mode: node order badalta hai (reorder, merge, partition, remove) → `chain`. Sirf direction badalti hai (reverse, cycle) → `fixed`.
- `mode` har step mein alag ho sakta hai: jaise process `fixed` mein dikhao, aur last "return" step `chain` mein, to nodes naye order mein slide ho jaate hain.
- Dummy node chahiye to use bhi ek node bana do (`vals[0] = 'D'`, gray color).
- Cycle (`next` peeche point kare) aur self-loop dono draw hote hain.

### `array`

```js
scene: {
  type: 'array',
  vals: [5, 1, 4],
  ids: [0, 1, 2],         // optional: har value ki stable identity. Swap pe ids bhi swap karo → cells slide karte hain
  ptrs: { left: 0, right: 2, i: null },   // index pointers, cell ke neeche
  colors: { 0: C.green },
  hl: { cells: [0, 2] },
  label: 'nums',          // optional: array ke upar naam
  indexLabels: ['a', 'b'],// optional: har index ke upar extra label (jaise count[26] ke letters)
}
```

Strings ke liye `vals = s.split('')`. Do arrays (jaise prefix/suffix) chahiye to `grid` use karo (har array ek row). Ek main array + chhote strings (jaise anagram ka `count[26]` + `s`, `t`) → `array` + strings ko `panels` mein (`hl: [i]` se current char).

### `grid`: 2D table / DP / matrix / multiple arrays

```js
scene: {
  type: 'grid',
  vals: [[1, 1, 1], [1, 2, null]],  // null = khaali cell
  rowLabels: ['r0', 'r1'], colLabels: ['c0', 'c1', 'c2'],   // optional
  colors: { '1,1': C.blue },        // key = 'r,c'
  ptrs: { cur: [1, 1] },            // colored outline
  hl: { cells: ['1,1'] },
}
```

### `graph`: graphs aur trees

```js
scene: {
  type: 'graph',
  nodes: [{ id: 0, label: 'A', x: 0, y: 0.5 }, ...],  // x, y: 0..1 (engine scale karta hai)
  edges: [{ from: 0, to: 1, directed: false, weight: 4 }],
  colors: { 0: C.green },
  edgeColors: { '0-1': C.green },   // undirected mein '1-0' bhi match hota hai
  ptrs: { node: 0 },
  hl: { nodes: [0], edges: ['0-1'] },
}
```

- Tree: `layoutTree(rootId, childrenMap)` se positions lo (section 5). Binary tree mein `children[id] = [left, right]` (null allowed).
- Graph positions ek baar compute karo (simulate ke shuru mein) aur har step mein same use karo, taaki nodes hilein nahi.

## 4. Panels

`step.panels` = scene ke neeche boxes. Queue, stack, visited set, HashMap, result list ke liye.

```js
panels: [
  { title: 'Queue', kind: 'queue', items: ['2', '3'] },          // front → [..] ← back
  { title: 'Stack', kind: 'stack', items: ['1', '4'], hl: [1] },  // last item = top
  { title: 'Visited', kind: 'set', items: ['0', '1'] },
  { title: 'map (value → index)', kind: 'map', items: ['2→0', '7→1'] },
]
```

`hl` = items ke index jo highlight hon (abhi add/remove hua).

## 5. Shared helpers (template mein already hain)

| Helper | Kaam |
|---|---|
| `C.gray / blue / orange / green / red / yellow / purple / teal / pink / slate` | Fill colors |
| `listChain(next, head)` | head se chain ke ids (cycle safe) |
| `parseNumbers(text, max)` | `"1, 2 3"` → `[1, 2, 3]` |
| `layoutTree(root, children)` | `{id: {x, y}}` 0..1 mein |

## 6. Snapshot pattern

```js
function simulate(input) {
  const steps = [];
  // ... state variables ...
  const snap = (line, phase, msg, hl = []) => steps.push({
    line, phase, msg,
    vars: { /* har variable String() mein */ },
    extra: /* optional */ '',
    scene: { /* state ki COPY */ },
  });

  snap('start', 'Shuru', 'Original input.');
  // User ke code ko line by line mirror karo:
  //   - assignment / link change ke baad: snap(key, ..., hl: badla hua element)
  //   - while / if condition pe: snap(key, ..., 'kya check hua → result')
  //   - loop ke andar har line ka apna snap
  snap('end', 'Done ✅', 'Final answer ...');
  return steps;
}
```

Default input ke steps **~20–80** rakho. Zyada ho to chhota default input lo; presets mein bade cases daal sakte ho (limit 400).

