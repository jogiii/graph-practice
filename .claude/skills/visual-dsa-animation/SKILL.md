---
name: visual-dsa-animation
description: Build an interactive step-by-step HTML animation of the user's own DSA code (linked lists, arrays, two pointers, sliding window, stacks/queues, hash maps, DP tables, grids, graphs, BFS/DFS, trees). The animation highlights each code line, moves nodes and pointers, and explains every step in Hinglish, then opens in the browser. Use this whenever the user asks to "explain visually", "visually samjhao", "animation", "animate", "visualize", "dikhao kaise chalta hai", "dry run dikhao", "step by step dikhao", or says a static diagram isn't enough, for any data structure or algorithm code, even if they don't say "HTML" or "animation". Do NOT use for Markdown revision notes (use hinglish-dsa-notes) or for non-algorithm UI work.
---

# Visual DSA Animation

User ke **apne code** ka interactive animation banao: har line highlight hoti hai, nodes/cells/pointers smoothly move karte hain, aur har step pe Hinglish mein likha hota hai ki kya hua aur kyun. Output ek self-contained HTML file hai jo browser mein khulti hai (koi install nahi).

Shared engine already bana hua hai (`assets/template.html`): controls (Play / Prev / Next / speed / keyboard), code panel, tweening, aur 4 renderers (`list`, `array`, `grid`, `graph`). Tumhe sirf ek **problem file** likhni hai: code lines + simulation.

## Workflow

1. **User ka code padho** (active/attached file, ya jo snippet bheja). Animation **unke code** ka hona chahiye: same variable names, same line order, same approach. Generic textbook solution mat animate karo.
2. **Bug check karo.** Code mentally chalao (default input + edge cases: empty, 1 element, odd/even length).
   - Code sahi hai → as-is animate karo.
   - Kisi input pe crash/galat answer → animation mein **minimal fix** lagao, `NOTE` mein likho kya badla aur kyun, aur reply mein user ko batao. User ki Java/source file **mat badlo** jab tak woh na bole.
3. **Scene type chuno** (details: `references/scene-api.md`):
   - Linked list → `list` (`mode: 'chain'` jab node order badle, `'fixed'` jab sirf arrows badlein)
   - Array / string / two pointers / sliding window / sorting → `array` (swaps ke liye `ids`)
   - DP table / matrix / sudoku / multiple arrays → `grid`
   - Graph / tree / BFS / DFS → `graph` (+ queue/stack/visited `panels`)
   - HashMap / Set / Stack / Queue state → `panels` kisi bhi scene ke saath
4. **Ek similar example padho** `assets/examples/` se, aur pattern copy karo:
   - `list-reorder-list.js`: linked list, chain mode, 3 phases, jump button
   - `array-reverse-two-pointers.js`: array, pointers, swap slide
   - `graph-bfs.js`: graph + queue/visited panels, custom input format
   - `grid-unique-paths.js`: DP grid
   - Template ke andar wala default problem: linked list reverse, fixed mode
5. **Problem file likho**: `docs/animations/src/<topic>.js` (repo mein, taaki baad mein edit ho sake). Isme sirf ye names: `TITLE, DEFAULT_INPUT, PRESETS, INPUT_HINT, NOTE, JUMPS, LEGEND, CODE, parseInput, simulate, selfTest`. Rules neeche.
6. **Build + check**:
   ```bash
   SKILL=.claude/skills/visual-dsa-animation
   node $SKILL/scripts/build.js docs/animations/src/<topic>.js docs/animations/<topic>.html
   node $SKILL/scripts/check.js docs/animations/<topic>.html
   ```
   `check.js` syntax, `selfTest`, step structure, aur har step ka render (fake DOM, animated path bhi) check karta hai. **Jab tak "Sab theek ✅" na aaye, fix karte raho.** Koi FAIL ignore mat karo.
7. **Kholo**: macOS pe `open docs/animations/<topic>.html` (Linux: `xdg-open`).
8. **Reply**: chhota summary: file path, kaise use karein (Play / ←→ / Space / jump buttons / apna input), kya-kya dikhta hai (colors, pointers), aur agar animation mein fix lagaya to woh clearly batao.

## Problem file rules

- **`CODE` = user ka code line by line, verbatim** (indentation ke saath). Har executable line ko unique short key do (`'w1'`, `'k3'`); braces / comments / blank lines ko `''`.
- **`simulate` user ke code ko line-by-line mirror kare.** Har assignment, link change, swap, push/pop ke baad ek `snap`. Har `while`/`if`/`for` condition pe bhi ek `snap` jisme likha ho kya check hua aur result kya (`left (2) < right (4) → loop chalega`).
- **Har step mein state ki copy daalo** (`next.slice()`, `{...ptrs}`), reference nahi.
- **`msg` Hinglish mein**, chhota, actual values ke saath: `p1.next = p2 → 1 → 6. 6 ab 1 ke baad fit ho gaya.` Sirf "kya" nahi, jahan tricky ho wahan "kyun" bhi.
- **`phase`** se bade steps alag karo (`Step 1 · Middle dhoondho`). 2+ phases hon to har bade phase ke liye `JUMPS` button do.
- **`hl`** mein sirf woh element jo **is step mein badla** (red arrow / yellow ring). Isse aankh seedha change pe jaati hai.
- **Colors ka matlab ho** (pehla half / second half, visited / processed, done / pending) aur `LEGEND` mein likha ho.
- **`PRESETS`** = user ke `main()` / test cases + edge cases (empty, single). **`selfTest`** mein unke expected outputs daalo (user ki file ke `// expected:` comments se).
- **Default input chhota rakho**: ~20–80 steps. 5–6 elements usually kaafi.
- `NOTE` mein `</script>` mat likhna. HTML (`<code>`) chalta hai.

## Agar renderer kaafi na ho

Pehle existing scene types + `panels` se kaam chalao. Jaise: heap = `graph` scene + `layoutTree` (array form `panels` mein), sliding window = `array` with `colors`, HashMap = `panels` kind `map`. Sach mein naya visual chahiye (jaise intervals timeline) to `assets/template.html` ke `RENDERERS` mein naya renderer jodo (`layout(scene, prevTargets)` → `{key: {x, y}}`, `draw(scene, pos, target)` → SVG string), `check.js` ke `TYPES` set mein naam jodo, aur ek example `assets/examples/` mein daalo. Phir saare examples dobara build + check karo.

## Related

- Static Markdown revision notes chahiye → `hinglish-dsa-notes` skill. Notes mein animation ka link de sakte ho: `> Animation: [<topic>.html](animations/<topic>.html)`.


