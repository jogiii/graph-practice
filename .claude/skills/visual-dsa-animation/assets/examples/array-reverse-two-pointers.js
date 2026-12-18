// Example: Reverse array in place (two pointers + swap). Scene: array with `ids` so swapped cells slide.
const TITLE = 'Reverse Array: two pointers';
const DEFAULT_INPUT = '1,2,3,4,5,6';
const PRESETS = ['1,2,3,4,5', '7', ''];
const INPUT_HINT = 'Comma separated, max 12 values';
const NOTE = 'left aur right dono taraf se andar aate hain; har step pe dono ki values swap.';
const JUMPS = [];
const LEGEND = [
  { color: C.slate, label: 'abhi baaki' },
  { color: C.green, label: 'final jagah pe' },
];
const CODE = [
  ['', 'public void reverse(int[] nums) {'],
  ['l', '    int left = 0;'],
  ['r', '    int right = nums.length - 1;'],
  ['w', '    while (left < right) {'],
  ['t', '        int temp = nums[left];'],
  ['a', '        nums[left] = nums[right];'],
  ['b', '        nums[right] = temp;'],
  ['il', '        left++;'],
  ['dr', '        right--;'],
  ['', '    }'],
  ['end', '}'],
];

function parseInput(text) {
  return parseNumbers(text, 12);
}

function simulate(input) {
  const nums = input.slice();
  const ids = nums.map((_, i) => i);       // har value ki identity, taaki swap pe cell slide kare
  const done = new Set();
  const steps = [];
  let left = null, right = null, temp = null;
  const PH = 'Dono kinaron se swap karte hue andar aao';
  const snap = (line, phase, msg, hl = []) => steps.push({
    line, phase, msg,
    vars: { left: String(left), right: String(right), temp: String(temp) },
    extra: 'nums = [' + nums.join(', ') + ']',
    scene: {
      type: 'array', vals: nums.slice(), ids: ids.slice(),
      ptrs: { left, right },
      colors: Object.fromEntries(nums.map((_, i) => [i, done.has(i) ? C.green : C.slate])),
      hl: { cells: hl },
    },
  });

  snap('start', 'Shuru', nums.length ? 'Original array.' : 'Empty array.');
  left = 0; snap('l', PH, 'left = 0 (shuru se).');
  right = nums.length - 1; snap('r', PH, `right = ${right} (end se).`);
  while (true) {
    const cond = left < right;
    snap('w', PH, cond ? `left (${left}) < right (${right}) → swap karna hai.` : `left (${left}) >= right (${right}) → beech mil gaya, ruko.`);
    if (!cond) break;
    temp = nums[left]; snap('t', PH, `temp = nums[${left}] = ${temp} (left wali value bachao).`, [left]);
    nums[left] = nums[right];
    snap('a', PH, `nums[${left}] = nums[${right}] = ${nums[left]}.`, [left]);
    nums[right] = temp;
    [ids[left], ids[right]] = [ids[right], ids[left]];
    done.add(left); done.add(right);
    snap('b', PH, `nums[${right}] = temp = ${temp}. Dono values ki jagah badal gayi.`, [left, right]);
    left++; snap('il', PH, `left++ → ${left}.`);
    right--; snap('dr', PH, `right-- → ${right}.`);
  }
  if (left === right && left >= 0 && left < nums.length) done.add(left);
  snap('end', 'Done ✅', 'Reversed: [' + nums.join(', ') + ']');
  return steps;
}

function selfTest() {
  const cases = [['1,2,3,4,5,6', '6,5,4,3,2,1'], ['1,2,3,4,5', '5,4,3,2,1'], ['7', '7'], ['', '']];
  return cases.map(([inp, expected]) => {
    const steps = simulate(parseInput(inp));
    return { name: `[${inp}]`, got: steps[steps.length - 1].scene.vals.join(','), expected };
  });
}

