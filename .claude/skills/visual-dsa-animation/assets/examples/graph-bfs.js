// Example: BFS on an undirected graph. Scene: graph + Queue / Visited panels.
const TITLE = 'BFS: Queue se';
const DEFAULT_INPUT = '0-1, 0-2, 1-3, 2-3, 3-4 | 0';
const PRESETS = ['0-1, 0-2, 1-3, 2-3, 3-4 | 0', '0-1, 1-2, 2-0, 3-4 | 0', '0-1, 0-2, 0-3, 1-4, 2-5 | 0'];
const INPUT_HINT = 'Edges "a-b, ..." | start node';
const NOTE = 'Node queue mein daalte hi visited mark karo, taaki duplicate na jaaye.';
const JUMPS = [{ label: 'Loop pe jao', line: 'w' }];
const LEGEND = [
  { color: C.gray, label: 'unvisited' },
  { color: C.yellow, label: 'queue mein (visited)' },
  { color: C.green, label: 'process ho gaya' },
  { color: C.red, label: 'abhi process ho raha' },
];
const CODE = [
  ['', 'public List<Integer> bfs(int start) {'],
  ['init', '    Queue<Integer> queue = new LinkedList<>();'],
  ['vis', '    Set<Integer> visited = new HashSet<>();'],
  ['add', '    queue.add(start); visited.add(start);'],
  ['w', '    while (!queue.isEmpty()) {'],
  ['poll', '        int node = queue.poll();'],
  ['out', '        result.add(node);'],
  ['for', '        for (int nb : adj.get(node)) {'],
  ['if', '            if (!visited.contains(nb)) {'],
  ['push', '                visited.add(nb); queue.add(nb);'],
  ['', '            }'],
  ['', '        }'],
  ['', '    }'],
  ['end', '    return result;'],
  ['', '}'],
];

function parseInput(text) {
  const [edgePart, startPart] = String(text).split('|');
  const edges = (edgePart || '').split(',').map(s => s.trim()).filter(Boolean)
    .map(s => s.split('-').map(Number)).filter(e => e.length === 2 && e.every(Number.isFinite));
  const ids = [...new Set(edges.flat())].sort((a, b) => a - b).slice(0, 10);
  const start = Number.isFinite(Number(startPart)) && startPart != null && startPart.trim() !== '' ? Number(startPart) : ids[0];
  return { edges: edges.filter(([a, b]) => ids.includes(a) && ids.includes(b)), ids, start };
}

// Simple layout: BFS levels from start (left → right), dusre components neeche
function graphLayout(ids, adj, start) {
  const level = {};
  const order = [];
  for (const s of [start, ...ids]) {
    if (s == null || level[s] != null || !ids.includes(s)) continue;
    const base = order.length ? Math.max(...Object.values(level)) + 1 : 0;
    level[s] = base; const q = [s];
    while (q.length) { const x = q.shift(); order.push(x); for (const y of adj[x]) if (level[y] == null) { level[y] = level[x] + 1; q.push(y); } }
  }
  const byLevel = {};
  for (const id of order) (byLevel[level[id]] = byLevel[level[id]] || []).push(id);
  const L = Object.keys(byLevel).map(Number);
  const maxL = Math.max(0, ...L);
  const pos = {};
  for (const l of L) byLevel[l].forEach((id, i, arr) => { pos[id] = { x: maxL ? l / maxL : 0.5, y: arr.length > 1 ? i / (arr.length - 1) : 0.5 }; });
  return pos;
}

function simulate(input) {
  const { edges, ids, start } = input;
  const adj = Object.fromEntries(ids.map(id => [id, []]));
  for (const [a, b] of edges) { adj[a].push(b); adj[b].push(a); }
  for (const id of ids) adj[id].sort((a, b) => a - b);
  const layout = graphLayout(ids, adj, start);
  const nodes = ids.map(id => ({ id, label: id, x: layout[id].x, y: layout[id].y }));
  const sceneEdges = edges.map(([a, b]) => ({ from: a, to: b }));

  const steps = [];
  const queue = [], visited = new Set(), done = new Set(), result = [];
  let node = null, nb = null;
  const PH = 'Level by level: queue se nikalo, unvisited neighbours daalo';
  const snap = (line, msg, hlEdges = []) => steps.push({
    line, phase: line === 'end' ? 'Done ✅' : PH, msg,
    vars: { node: String(node), nb: String(nb) },
    extra: 'result = [' + result.join(', ') + ']',
    panels: [
      { title: 'Queue', kind: 'queue', items: queue.map(String) },
      { title: 'Visited', kind: 'set', items: [...visited].map(String) },
    ],
    scene: {
      type: 'graph', nodes, edges: sceneEdges,
      colors: Object.fromEntries(ids.map(id => [id, id === node && !done.has(id) ? C.red : done.has(id) ? C.green : visited.has(id) ? C.yellow : C.gray])),
      ptrs: { node, nb },
      hl: { nodes: node == null ? [] : [node], edges: hlEdges },
    },
  });

  snap('start', ids.length ? `Graph. Start = ${start}.` : 'Empty graph.');
  if (!ids.length) { snap('end', 'Kuch nahi.'); return steps; }
  snap('init', 'Khaali queue banao.');
  snap('vis', 'Khaali visited set banao.');
  queue.push(start); visited.add(start);
  snap('add', `start ${start} ko queue mein daalo aur visited mark karo.`);
  while (true) {
    const cond = queue.length > 0;
    snap('w', cond ? `Queue khaali nahi (${queue.length} node) → loop chalega.` : 'Queue khaali → BFS khatam.');
    if (!cond) break;
    node = queue.shift(); nb = null;
    snap('poll', `node = queue.poll() = ${node}.`);
    result.push(node);
    snap('out', `${node} ko result mein daalo.`);
    for (const x of adj[node]) {
      nb = x;
      snap('for', `Neighbour nb = ${nb}.`, [node + '-' + nb]);
      const unseen = !visited.has(nb);
      snap('if', unseen ? `${nb} visited nahi hai → daalna hai.` : `${nb} pehle se visited → skip.`, [node + '-' + nb]);
      if (unseen) { visited.add(nb); queue.push(nb); snap('push', `${nb} visited mark, queue mein daala.`, [node + '-' + nb]); }
    }
    done.add(node);
  }
  node = null; nb = null;
  snap('end', 'BFS order: [' + result.join(', ') + ']');
  return steps;
}

function selfTest() {
  const cases = [
    ['0-1, 0-2, 1-3, 2-3, 3-4 | 0', '0,1,2,3,4'],
    ['0-1, 1-2, 2-0, 3-4 | 0', '0,1,2'],
    ['0-1, 0-2, 0-3, 1-4, 2-5 | 0', '0,1,2,3,4,5'],
  ];
  return cases.map(([inp, expected]) => {
    const steps = simulate(parseInput(inp));
    return { name: inp, got: steps[steps.length - 1].extra.replace(/^result = \[|\]$/g, '').replace(/ /g, ''), expected };
  });
}

