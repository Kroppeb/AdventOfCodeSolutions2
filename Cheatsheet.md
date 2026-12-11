# AoC helper cheatsheet (`me.kroppeb.aoc.helpers`)

```
+------------------------------------------------------------------------------+
| BEFORE YOU HAND-ROLL A LOOP:                                                 |
| 1. Queue / visited set / path?  -> bfs / dijkstra / dijkstraAll / floodFill. |
| 2. Nodes + edges?  -> buildGraph { a con b } (bidirectional!), gg.bfs(a, b). |
| 3. Recursion with repeats?  -> memoize { this(x) } / yComb / @Memoize.       |
| 4. Grid walk?  -> grid(), BGP .up/.easts()/offsetOrNull, grid.bounds.print.  |
| 5. Pairs/top-n/groups/cycles? -> pairWise, maxBy(3){}, uf(), pureStateLoop.|
+------------------------------------------------------------------------------+
```

★ = helpers you've forgotten before. Template: `Clock(6, 3)` means **x = row (going down), y = col (going right)**.

---

## 1. Parsing input

- `getLines(9)` — lines of the input file, trailing empty line dropped; `getData(9)` — raw text
- `getCGrid(9)` — same as `getLines(9).grid()` → `SimpleGrid<Char>`
- `getCSV(9)` / `getSSV(9)` / `getWSV(9)` — lines split on `,` / `;` / space-or-tab
- `getIntLines(9)` / `getLongLines(9)` / `getWordLines(9)` / `getPointLines(9)` — every number/word/point per line
- `line.sints()` — all `-?\d+` as `List<Sint>`. **Gotcha:** `"1-5"` → `[1, -5]`; use `posSints()`
- `line.posSints()` / `posInts()` / `longs()` / `ints()` / `doubles()` — number lists without the minus sign / as other types
- `line.sint()` / `int()` / `posSint()` — first number (throws if none); `getSint()` returns null instead
- `line.sints { (a, b, c) -> a toP b }` — parse and destructure in one call (every type has this lambda form)
- `line.digits()` (Sint) / `digitsI()` (Int) — every single digit
- `line.words()` / `word()` / `alphaNums()` — `[a-zA-Z]+` / `[a-zA-Z0-9]+` tokens
- `line.points()` / `point()` / `points3D()` — consecutive numbers chunked into `Point`/`Point3D`
- `inp.sints()` / `inp.words()` / `inp.points()` — same thing mapped over `List<String>` (one list per line)
- `inp.splitOnEmpty()` — split lines into blank-line-separated blocks
- `s.split2(": ")` — `Pair` split at the first occurrence; `list.split2(item)` works on lists too
- `s.splitIn2()` / `s.splitIn(3)` — cut into 2 / n equal parts (strings and collections)
- `s.splitAt(i)` — `take(i) to drop(i)`
- `s.e()` / `inp.e()` — `List<Char>` / `List<List<Char>>`
- `val (a, b, c) = "abc"` — String has component1..30; List has component1..100
- `s[2..4]` — substring by IntRange (also `list[1..3]` sublist, `s[0..10 step 2]` chars)
- `list.on { a, b -> ... }` — require exactly n elements and destructure (1..10 args)
- `"12".s` / `'7'.toSint()` — String/Char → Sint

## 2. Grid & points

**Building and reading the grid**
- ★ `val g = inp.grid()` — `List<String>` → `SimpleGrid<Char>` (`List<List<T>>.grid()` works too)
- `for (b in g)` — iterate `BGP` (= `BoundedGridPoint`): `b.p` Point, `b.v` value, `b.g` grid
- `g.single { it.v == 'S' }` — find a unique cell (stdlib, works because the grid is Iterable)
- `g.filter { it.v == '#' }.map { it.p }.toSet()` — wall set
- `g[p]` — value at a Point; `g.getBp(p)` — BGP at p (throws out of bounds); `g.getBpOrNull(p)`
- ★ `g.bounds` — `Bounds` of the grid (`p in g.bounds`, `.xSize`, `.ySize`, `.area`)
- `g.rows()` / `g.cols()` / `g.rowsCols()` / `g.diagonals()` (square only) / `g.allItems()`
- `g.mapGrid { b -> b.v == '#' }` — new SimpleGrid from a per-cell transform
- `g.copyWith(p, 'X')` — immutable update
- `val m = g.mutable(); m[p] = '#'; m.immutable()` — `MutableSimpleGrid` (its MBGP has a settable `v`)
- `inp.e().mutableGrid()` — mutable grid straight from lines
- `g.entityGrid { it == '#' }` — `StrictPointGrid` (`p in eg`); `points.entityGrid()` does the same from a set of points
- `g.asQuadGraph { a, b -> b.v != '#' }` → `CGraph<BGP>`; `asQuadGraphWeight { a, b -> cost or null }`; `asOctGraph()`

**Moving around on a BGP** (nullable at the edge)
- `b.up` / `b.down` / `b.left` / `b.right` / `b.north` … — neighbour BGP or null
- `b.upRight` / `b.northEast` / `b.downLeft` … — diagonal neighbour or null
- ★ `b.offsetOrNull(dir)` / `b.offsetOrNull('R')` — step by Point/Char, null outside the grid
- `b + dir` / `b + 'U'` — step, **throws** outside the grid; `b - other` → Point difference
- `b.getQuadNeighbours()` / `getOctNeighbours()` / `getDiagonalNeighbours()` — in-bounds neighbours
- `b.getQuadNeighbourHood()` — neighbours plus the cell itself
- ★ `b.easts()` / `wests()` / `norths()` / `souths()` — all cells in that direction up to the edge, **excluding** b
- `b.eastsInc()` … — same, **including** b; `b.eastsSeq()` for a lazy version
- `b.sequenceInc(dir)` / `b.sequence(dir)` — ray in any direction (incl./excl. b) until it leaves the grid
- `b.manDistTo(other)` — Manhattan distance (Point or BGP)

**Points**
- `x toP y` — Point (Int/Long/Sint mixes OK); `x toP y toP z` → Point3D
- `p.up` / `p.right` / `p.ne` / `p.u`/`p.r`/`p.d`/`p.l` — shifted Point (Clock-aware)
- `p.north(5)` / `p.right(n)` — move n steps
- `p + 'R'` / `'^'.toPoint()` — direction chars: `URDL`, `NESW`, `^>v<`
- `Point.DIRS` — the 4 unit directions (Clock-aware); `Point.ZERO`
- `p.rotateClock()` / `p.rotateAntiClock()` — turn a direction 90°
- `p.getQuadNeighbours()` / `getOctNeighbours()` — unbounded neighbours
- `p.manDist()` / `p.manDistTo(q)` / `chebyshevDist()` / `sqrDist()` / `dist()`
- `p.manRing(d)` / `manBall(d)` — List of points at / within Manhattan distance d; also `chebyshev…`, `euclid…`, `sqrRing(d²)`
- `p.manRingSeq(d)` — the same, lazy: `.first { … }` on a ring of millions stops early (2022 d15 style)
- `p.manRings()` — lazy sequence of the rings at distance 0, 1, 2, … (endless on a point)
- On a BGP/MBGP: same names, only cells in the grid, clipped (not filtered); `cell.manRings()` ends at the farthest cell
- `p.chebyshevRing(d)` / `chebyshevBall(d)` — square outline / filled square
- `p.euclidRing(r)` (distance rounds to r) / `euclidBall(r)` / `sqrRing(d2)` / `sqrBall(d2)` — circles
- `p * 3`, `3 * p`, `p % q`, `-p`, `p.sign()`, `p.abs()`, `p.dot(q)`, `p.cross(q)`, `p.gcd()`
- `p.isZero()` / `isAxisAligned()` / `isHorizontal()` / `isVertical()`
- `p.isLeftOf(q)` / `isAbove(q)` / `isNorthOf(q)` / `sameUpDown(q)`
- `p.sequenceInc(dir)` — infinite `Sequence<Point>` ray (`sequence` skips p)
- `pts.sum()` / `pts.cumSum()` / `xs.sumOf { it.dir }` — Point arithmetic over lists
- `pts.getClosestManTo(q)` / `getFurthestMan()` / `sortByClosestManTo(q)`
- `pts.sortedWith(PointOrdering.NS_WE)` — reading order (north to south, then west to east; also `XMayor`, `YMayor`, `NS`, `WE`…)
- `a toL b` — `LineN` of points from a to b (iterable, `line[i]`, `.length`); `line.isHorizontal()`
- `p.reflect(PointTransformers.ns(center))` / `p.trans(...)` — mirror a point

**Bounds**
- `pts.bounds()` — tight `Bounds` around a set of points (Point3D → `Bounds3D`)
- `a toB b` / `a..b` — Bounds from two corners; `p in bounds`
- `for (p in bounds)` / `bounds.first { … }` — iterates lazily (x outer, y inner), so a huge box is fine to search
- `bounds.expand(1)` / `retract(1)` — grow/shrink
- `p % bounds` / `p mod bounds` — wrap a point into the bounds (torus)
- `bounds.rows()` / `columns()` — `List<Line>`; `bounds.edges()`
- `bounds.easts(p)` / `norths(p)` … — points from p to the edge
- `bounds.nw` / `ne` / `se` / `sw` — corner points

**Printing**
- ★ `g.print { if (it.p in seen) 'O' else it.v }` — draw the grid (lambda may return Char or String)
- `g.bounds.print { if (it in seen) '#' else '.' }` — draw any point set (`pts.bounds().print { … }`)
- `rows.printCrt()` — `Iterable<Iterable<Boolean>>` as `##` blocks (CRT puzzles)
- ★ Data in a `Map<BGP, X>` (from `g.associateWith`)? Print through the **grid**, not the map: `g.print { m[it]!!.let { v -> … } }` or `g.mapGrid { m[it]!! … } log 0`
- Gotcha: `SimpleGrid.mapGrid` gets the cell (`BGP`, use `.v`), `MutableSimpleGrid.mapGrid` gets the value

## 3. BFS / Dijkstra / flood fill / all paths

Every one comes in four forms: `bfs(start, isEnd, next)`, `bfsL(starts, isEnd, next)`, `start.bfs(isEnd) { next }`, and infix `start pathTo end bfs { next }`. **Never use the `*Old` versions** (`bfsOld`, `dfsOld`, …).

- `start pathTo end bfs { it.getQuadNeighbours().filter { n -> n.v != '#' } }` — `BfsResult?`, **null if unreachable**
- `start pathTo { it.v == 'E' } bfs { … }` — end given as a predicate
- `bfs(start, { it == end }) { next(it) }` — same thing, plain-function form
- `bfsL(starts, isEnd) { … }` — multi-source BFS
- `res.length` (steps) / `res.path` / `res.start` / `res.end` — `res log 1` copies the length
- `bfsDist(start, { s, d -> … }) { s, d -> … }` — time-dependent BFS (seen set per layer)
- `start pathTo end dfs { … }` — any path (not the shortest), same result type
- `start pathTo end dijkstra { s -> s.next().map { it to 1.s } }` — `DijkstraResult?`; edge costs **must be Sint**
- `res.cost` / `res.path` — `res log 1` copies the cost
- **Dijkstra too slow? First suspect a bug** (it always was, until 2026 d10). Moving many robots at once: the state space blows up, so guide it:
  `val h = bfsDistancesL(targets) { … }` then `aStarUnit(robots, { rs -> rs.all { it in targets } }, { rs -> rs.maxOf { h[it]!! } }) { rs -> moves(rs) }`
  — `aStar(start, isEnd, estimate) { next with costs }` for weighted steps; the estimate must never overestimate; answer is `.length` (steps) or `.cost`
- Searches running over 1 s print progress to stderr: a line for every new BFS layer / Dijkstra cost (at most 10/s), else one per second (depth, seen, queue, heap). A queue that doubles each line or a heap near its max means it won't finish. `SearchSettings.progressAfterMs = null` turns it off
- `start pathTo end dijkstraY { s -> yield(s.fwd to 1.s); yield(s.turn to 1000.s) }` — Dijkstra with yield-style neighbours
- `dijkstraD(...)` — Double costs; `dijkstraDist(start, { s, c -> }, { s, c -> })` — cost-aware callbacks
- ★ `(start pathTo { it.p == end } dijkstraAll { … }).totalCount` — number of shortest paths
- `all.cost` (−1 if unreachable) / `all.endPoints` / `all.getAllPaths()` (lists every path: can explode)
- `all.onPaths` — states on any best path, without listing paths; `all.onPaths.map { it.first }.toSet()` for positions
- `all.visitCounts[s]` — how many best paths go through s; `all.pathsTo[s]` / `all.pathsFrom[s]` — paths from start / to end
- ★ `bfsDistances(start) { next }` — `Map<State, Sint>` distance to everything reachable, nearest first; `maxDist = 64.s` caps it
- `bfsDistancesL(starts) { … }` / `start.bfsDistances { … }` — multi-source / receiver form
- `bfsLayers(start) { … }` — lazy `Sequence<Set>`: element d = first reached at distance d (`.take(65)` on infinite graphs)
- `bfsLayer(start, 64) { … }` — just the states first reached at exactly that distance
- `dijkstraDistances(start, maxCost) { s -> next(s).map { it to cost } }` — cost to everything reachable
- `gg.distancesFrom(a)` / `gg.hopsFrom(a)` — weighted / edge-count distances on a CGraph
- `dijkstraYAll` / `dijkstraLAll` — yield variant / multi-source variant
- ★ `floodFill(start) { it.getQuadNeighbours().filter { … } }` — `Set` of everything reachable, including start
- `start.floodFill { … }` / `floodFillL(starts) { … }` / `floodFillY(start) { s -> yield(n) }`
- `withFIFO(start) { s -> if (ok) yield(next) }` — hand-rolled BFS queue (no visited set!)
- ★ `withFIFOList(starts) { s -> yieldFrom(s.ns) }` / `withLIFO` / `withLIFOList` — `yieldAll(a, b)` also works
- `dequeOf(a)` / `q.drainFirst { … }` / `drainLast` — raw deque loop

## 4. Graphs & union-find

- ★ `val gg = buildGraph<String> { a con b }` — `con` is weight 1 and **already bidirectional**
- ★ `a conAll listOf(b, c)` / `a conAll mapOf(b to 5.s)` (Sint weights; plain `5` is ambiguous) — connect to many nodes, optionally weighted
- `connect(a, b, 7.s)` / `a to b weight 7` / `a con0 b` — weighted (cost Sint) / zero-cost edges, also bidirectional
- `mapOf(a to mapOf(b to 1.s)).toCGraph()` / `Map<Pair<T,T>, Sint>.toCGraph()` — **directed** graph
- ★ `gg.bfs(a, b)?.length` — shortest hops (also `gg.bfs(starts, ends)`, `gg.bfs(a) { isEnd }`)
- `gg.dijkstra(a, b)?.cost` — weighted shortest path, same overloads
- `gg.floodFill(a)` — connected component as a `Set<T>`
- ★ `gg[a].ns` — neighbour `GNode`s; `gg[a].neighbours` — `List<Pair<GNode, Sint>>`; `.value` gives back T
- `gg.nodes` / `gg.values` / `gg.neighbours[a]` — all GNodes / all T / adjacency map with costs
- `gg.allPairsShortestPath()` — Floyd–Warshall, `Map<Pair<T,T>, Sint>`
- `gg.roi { it.value in important }` — compress the graph down to the kept nodes (edges become path lengths)
- ★ `val uf = items.uf()` — UnionFind preloaded with the items; `UnionFind<Point>()` empty (needs the type)
- `uf.join(a, b)` — returns true if two groups merged; `uf.areJoined(a, b)`
- `uf.groups()` — `List<Set<T>>`; `uf.groupOf(a)` / `uf.sizeOf(a)`; `uf.size` — number of groups
- ★ `val g = MutableUGraph<Point>()` — undirected graph you can change while solving; both directions kept in sync
- `g.connect(a, b)` / `g.disconnect(a, b)` / `g.remove(a)` / `(a toU b) in g` / `g.neighbours(a)` / `g.degree(a)`
- `g.components()` / `g.componentOf(a)` / `g.toCGraph()`; `bfs(a, { it == b }) { g.neighbours(it) }`
- `pairs.toMutableUGraph()` / `mapOf(a to listOf(b, c)).toMutableUGraph()`
- Edge yes/no/unknown puzzles: `val edge = mutableMapOf<UPair<BGP<Char>>, Boolean>()`, `edge[a toU b] = true` (symmetric for free)

## 5. DP / memoization / recursion

- ★ `val f = memoize<Int, Sint> { n -> if (n < 2) n.s else this(n - 1) + this(n - 2) }` — `this(...)` recurses through the cache
- `memoize { a: Int, b: Int -> … this(a - 1, b) … }` — up to 10 args; lambda parameters need types
- `@Memoize fun ways(p: Point, d: Int): Sint { … }` — annotation (imported in the template) caches a top-level fun
- ★ `yComb(start) { s -> if (s == end) 1.s else s.ns.sumOf { this(it) } }` — recursive lambda inline, up to 5 args
- `start.yComb { s -> … }` — receiver form; `ret(v)` returns early from the current call
- `YCombSettings.useMemoization(true)` — makes every yComb memoized (commented out at the top of the template)
- `xs.mapY { x -> … this(child) … }` / `sumOfY` / `filterY` / `maxOfY` / `allMinByY` — yComb per element
- inside a yComb: `children.sumOfC()` / `mapC()` / `maxOfC()` — recurse over a list
- `editDistance(a, b)` / `hammingDistance(a, b)` — Levenshtein / position mismatches

## 6. Simulation & cycles

- ★ `untilStable { for (…) if (canResolve) { resolve(); changed() } }` — reruns until a round changes nothing (replaces `while (c) { c = false … }`); `changed(set.add(p))` works too
- `x.fixedPoint { step(it) }` — apply until `step(x) == x` (step must return a **new** value); `fixedPointBy({ it.size }) { … }`
- `repeatWhileChanged { …; didChange }` — same idea with a Boolean-returning body

- ★ `pureStateLoop(start, 1_000_000_000_000) { next(it) }` — state after n steps (Int, Long or Sint), skips ahead once a state repeats (state needs equals); `pureStateLoop(start, n, 10) { }` ignores the first 10 states
- `pureStateLoopScore(start, n) { s -> nxt to runningScore }` — cycle-skipped **running total** (like a tower height), not a per-step score
- `generateTimes(n) { rnd() }` — n calls; `generateTimes(n, seed) { next(it) }` — n states, **seed excluded**
- `generateStateTimes(n, seed) { s -> newS to out }` — list of outputs
- `x.applyNTimes(n) { step(it) }` — requires n > 0; `applyNTimesOr0` allows 0
- `loop { i -> if (done) return … }` — infinite loop with a counter (type is Nothing)
- `xs.stateScan(s0) { s, x -> newS to out }` / `xs.scan { a, b -> a + b }` / `cumSum()`
- `xs.rotateLeft(k)` / `rotateRight(k)` — modulo the size
- `list.cyclic()` — index wraps around; `ml.py()` — negative indexing
- `list.copyWith(i, v)` / `map.copyWith(k, v)` / `map.copyWith(k) { old -> new }` — immutable update for state keys
- `ml.swap(i, j)` / `mm.swap(k1, k2)`
- `xs.bracketStack { old, new -> cancels }` / `bsSelfDestroying()` — reduce like matching brackets

## 7. Ranges & intervals (Sint)

- `a..b` / `a until b` / `a..<b` on Sint → `SintRange`; `.sizeS`, `.first`, `.last`, `.endExclusive`
- `intRange.s` / `intRange.sint()` / `sr.int()` — convert; `IntRange.size`
- `r1.intersect(r2)` (may be empty) / `r1.merge(r2)` (hull) / `r1.tryUnion(r2)` — merges overlapping **or touching** ranges (`0..5` + `6..9` = `0..9`), null if there's a gap
- ★ `ranges.unions()` — disjoint, non-touching, sorted `List<SintRange>` in one pass; `ranges.union()` → `SintRangeSet` (`.sizeS`, `x in set`)
- ★ Cut a range at a value: `r.below(y)` (`< y`), `r.atMost(y)`, `r.above(y)`, `r.atLeast(y)` — may be empty; `val (lt, eq, gt) = r.splitAt(y)`.
  For "do X if acc < y" on ranges: `r.below(y)` is where it applies, `r.atLeast(y)` where it doesn't
- `ranges.intersect()` / `ranges.merge()` — fold over a list
- `cut.fracture(r)` — splits the **argument** `r` at `cut`'s edges (easy to call backwards: cost 28 min on 2026 d11; prefer `splitAt`). `fractureOrNull` keeps all 3 slots
- `r.frac(n)` — split into n near-equal chunks (also on Bounds)
- `xs.minMaxRange()` — `min..max` (Int/Long/Sint); `xs.minMaxRangeOf { it.x }` → SintRange
- `x % (lo..hi)` / `x mod (lo..hi)` — wrap into a range (Int/Long/Sint)
- `r.exactCenter()`

## 8. Counting / min-max / top-n

- `xs.cnt { it > 3 }` / `xs.cnt()` — count as Sint
- `xs.countEach()` → `Map<T, Sint>` (`countEachI()` for Int); `xs.counter()` → Counter (`.counts`)
- `xs.max(3)` / `xs.min(3)` — top / bottom n values
- ★ `xs.maxBy(3) { it.size }` / `minBy(n) {}` / `maxOf(n) {}` / `minOf(n) {}` — top n by key
- `xs.allMaxBy { it.v }` / `allMinBy {}` / `allMax()` / `allMinOf {}` — every element tied for best
- `xs.minMax()` → `Pair(min, max)`
- `map.maxByValue()` / `minByValue()` — key with the best value; `maxByKey()` / `allMaxByValue()`
- `xs.product()` / `xs.productOf { it.size }` — Int/Long inputs return **Long**, Sint stays Sint
- `xs.sumOf { it.s }` / `xs.sum()` — Sint sums; `xs.medianOdd()` / `medianEven()`
- `xs.allEqual()` / `xs.areDistinct()` / `isAscending()` / `isStrictDescending()` / `isSorted()`
- `xs.blocks()` / `blockBy { key }` / `blockCounts()` — runs of equal values; `rleEncode { v, n -> }`
- ★ `default()` on maps: `mutableMapOf<K, MList<V>>().default()` / `counts.default()` (0) / `map.default { k -> … }` — **writes the default on get**
- `defaultMapOf<Point, Sint> { 0.s }` — create an empty DefaultMap
- `map.filterNotNullValues()` / `xs.associateWithNotNull { … }` / `associateByNotNull {}`
- `m1.merge(m2) { a, b -> a + b }` / `m1.intersect(m2)` / `m1.union(m2)` — map algebra
- `xs.sortedBy { sortKey(listOf(it.a, it.b)) }` — compare lists/pairs/triples by key

## 9. Combinatorics & set ops

- `xs.pairWise()` — unordered pairs i<j
- ★ `xs.orderedPairWise()` — all ordered pairs i≠j
- `xs.selfPairWise()` — i≤j; `xs.cartesianSquare()` — all (a, b) including a==b
- `xs.cartesianProduct(ys)` / `xs.cartesianProduct(ys) { a, b -> … }`
- `cartesianProductOf(xs, ys, zs) { a, b, c -> … }` — 2 to 6 lists
- ★ `ops.cartesianPower(n)` — every length-n list over ops (operator-insertion puzzles)
- `xs.permutations()` / `xs.powerSet()` / `xs.subSetsWithLength(k)`
- `permutationsSeq()` / `powerSetSeq()` / `subSetsWithLengthSeq(k)` / `cartesianPowerSeq(n)` — lazy, same order; `.first { … }` stops early, nothing stored
- ★ `grid.transpose()` / `lines.transpose()` (strings) / `transposeOrStop()` / `transposeOrNulls()` — plain `transpose` throws on ragged input
- `a toU b` — `UPair`, unordered pair (equal both ways), good as an edge key
- `a or b` / `a and b` / `a notIn b` / `a symDiff b` — lazy set ops on any Iterables
- `a anyIn b` / `a allIn b` / `a noneIn b` / `a containsAllOf b`
- `sets.union()` / `sets.intersect()` — over a list of collections; `setA + setB` / `setA * setB`
- `xs.withIdx()` (`IdxValue(idx, value)`) / `mapIdx {}` / `filterIdx {}` / `forEachIdx {}` / `flatMapIdx {}` — Sint indices
- `list.idx()` — Sint index range; `list.lastIdx`
- `xs.splitOn { it == "" }` / `takeUntilInc { }` / `split2On { }` / `partitionIdx { i, x -> }`
- `list.repeat(5)` / `list * 5` — concatenate copies
- `pairs.firsts` / `pairs.seconds` / `(as to bs).zipped()`
- `xs.asSet()` — cached set view; `xs.mut()` / `mut2()` — mutable copies
- **Brachylog aliases, don't use:** `h()` → `first()`, `t()` → `last()`, `b()` → `drop(1)`, `k()` → `dropLast(1)`, `x.g()` → `listOf(x)`. These are defined only on Iterable (and `g` on any value); there are no String or Pair overloads.

## 10. Math (Sint, gcd/lcm/mod)

- `5.s` / `x.s` / `xs.s` — Int/Long/List → **Sint** (overflow-checked Long; throws `ArithmeticException` on overflow)
- `n.i` (throws if it doesn't fit in Int) / `n.l` / `n.d` — back to Int/Long/Double
- `a mod m` — always ≥ 0 (Int/Long/Sint); `a.floorDiv(b)`; `a divBy b` — divisibility test
- `gcd(a, b)` / `lcm(a, b)` / `xs.lcm()` / `lcm(a, b, c)` / `egcd(a, b)`
- `crt(listOf(rem to mod, …))` — Sint; moduli need not be coprime; `crtE` returns `(a, M)`
- `a.pow(k)` / `a.powMod(k, m)` / `a.modInv(m)`
- `n.rootFloor()` / `n.rootCeil()` — integer square root (Sint)
- `n.primeFactors()` → `List<Pair<p, exp>>` / `n.allDivisors()` (Int)
- `Sint.ZERO`, `Sint.MAX_VALUE`, `Sint.POS_MEGA` — infinity stand-ins
- `b.toInt()` — Boolean → 0/1; `min(a, b, c)` / `max(a, b, c)` vararg
- `@SkipOverflowChecks` (template annotation) — drop overflow checks when they are too slow

## 10b. z3 (equation systems, integer optimisation)

```kotlin
val (p, v) = z3 {
	val p = point3D("P"); val v = point3D("V")          // whole numbers; realPoint/real when fractions are fine
	for ((i, h) in hail.withIndex()) { val t = int("t$i"); constraint(t ge 0, p + v * t eq h.pos + t * h.vel) }
	solve { p.value to v.value }                         // null when there is no solution
}!!
```
- Unknowns: `int("a")`, `real("x")`, `bool("b")`, `ints(n, "n")`, `point`/`realPoint`/`point3D`/`realPoint3D`
- Ops: `+ - * / %` with Z, Int, Long, Sint, Point; compare with `eq ne lt le gt ge`, `x inRange 0..9`
- Logic: `and or xor implies !`, `ite(c, a, b)`, `abs`, `min`, `max`, `sum(xs)` / `xs.sum()`, `count(cond)`, `distinct(xs)`
- `minimize(e)` / `maximize(e)` before `solve`; `solveAll(a, b) { … }` lists every solution
- In `solve { }`: `x.value` (Sint, fails on a fraction), `x.fraction`, `x.double`, `p.value` (Point), `(a + b).value`
- First call in a run costs ~0.3 s; each solve after that ~10–30 ms on AoC sizes

## 11. Binary search

- ★ `bsFirstI(lo, hi) { pred(it) }` — **smallest** Int where pred is true (false…true); without bounds it gallops from 0
- `bsLastI(lo, hi) { pred }` — **largest** Int where pred is true (true…false)
- `bsFirstL` / `bsLastL` — Long; `bsFirst(lower = 0.s) { }` / `bsLast(…)` — Sint (named args)
- `list.bsFirst { it >= x }` / `list.bsLast { }` — returns the element
- Gotchas: `bsFirstI` **throws** ("predicate fails on high") if pred is false at upper; `list.bsFirst` throws if it fails on the last element; `bsLastI` with upper returns upper−1 when pred is false at upper

## 12. Logging, examples, misc

- `ans log 1` / `ans log 2` — print and copy to the clipboard (not while using an example); recorded in run-history. A real run empties the clipboard at its first `log`, so an empty paste means it is still running
- `x log 0` / `x.log()` — debug print; returns x, so it can sit mid-chain
- Loggable copy strings: `Point` → `"x,y"`, `BfsResult` → length, `DijkstraResult` → cost, `DijkstraResultAll` → totalCount
- `InputSettings.useExample(n)` — run on scraped example block n (template line `xxxxt`)
- ★ `val size = 71 ex 7` — left value on the real input, right value on an example (in a top-level val: below the `xxxxt` line)
- `LoggerSettings.logNonAnswers(false)` — silence everything except `log 1`/`2`/`3`
- Each log label prints at most 300 times, and only the first 300 distinct labels print; the rest are counted and summed up at exit. `LoggerSettings.maxPerLabel(5000)` / `maxLabels(n)` to raise. Answers always print
- `Clock(6, 3)` — sets the directions (template line `xxxxx`); `Clock.up`, `Clock.right`
- ★ `no()` — `error("no")` placeholder with type Nothing (`no(like = 0.s)` for a typed one)
- `block { … }` — scoped block; `x.asEx(example)` — cast to the example's type
- `"txt".color("red")` / `Colors.GREEN` — ANSI colours for debug output
- `@SkipDestructuringChecks` — template annotation for destructuring checks
