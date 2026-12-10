# Util proposals (for review)

Tick what you want, cross out what you don't, and edit signatures freely.

## Status (2026-12-09 evening)
**Built (uncommitted, tested in `util/test/NewHelpersTest.kt`):**
- **A2:** `x.fixedPoint { }`, `x.fixedPointBy({ key }) { }`, `repeatWhileChanged { …; changed }`, and
  `untilStable { … changed() … }`. The last replaces the `var c = true; while (c) { c = false; … c = true }` loop
  (`changed(set.add(p))` also works).
- **A3:** `bfsDistances(start, maxDist?)`, `bfsDistancesL(starts)`, `bfsLayers(start)` (lazy `Sequence<Set>`), `bfsLayer(start, d)`,
  `dijkstraDistances(start, maxCost?)`, `dijkstraDistancesL`, receiver versions (`start.bfsDistances { }`),
  `graph.distancesFrom(a)` (weighted) and `graph.hopsFrom(a)` (edge count). Maps iterate nearest first.
- **All paths:** `dijkstraAll(...)` results now also have:
  - `onPaths`: states on any cheapest path.
  - `pathsTo`: number of cheapest paths from the start to each state.
  - `pathsFrom`: number of cheapest paths from each state to an end.
  - `visitCounts`: how many cheapest paths go through each state (`pathsTo × pathsFrom`).

  Summing `visitCounts` per position double-counts a path that turns in place; `onPaths.map { it.first }.toSet()` doesn't. For BFS-style
  all-paths, use `dijkstraAll` with cost 1.
- **B1:** `UnionFind<T>` is generic: `UnionFind<Point>()` or `points.uf()`. Adds `groups(): List<Set<T>>`, `groupOf(a)`
  and `sizeOf(a)`. Old calls still compile, except a bare `UnionFind()` now needs its type. I fixed the two such call
  sites: `y2026/day 09.kt` and line 149 of `today/src/day xx.kt`.
- **B3:** `p.manRing(d)`/`manBall(d)`, `chebyshevRing(d)`/`chebyshevBall(d)`, `sqrRing(d²)`/`sqrBall(d²)` (exact
  squared distance), `euclidBall(r)` and `euclidRing(r)` (distance rounds to r; rings 0, 1, 2, … cover the plane
  exactly once). They take Int or Sint and return lists; `…Seq(d)` is the lazy version and `manRings()`/`chebyshevRings()`/`euclidRings()` give the rings at distance 0, 1, 2, …. BGP/MBGP versions are clipped to the grid, and their `…Rings()` stop at the farthest cell. Distance 0 gives just `p`.

- **A1 (z3):** `z3 { … solve { … } }` in `helpers/z3.kt`, on `tools.aqua:z3-turnkey` (added to util as `api`).
  Tested on 2024 d13, 2025 d10 and 2023 d24 examples in `util/test/Z3Test.kt`. `solve2`/`solveLinear` not built.
- **A5b:** `MutableUGraph<T>` in `graph/MutableUGraph.kt`.
- **Small fixes:** `PointOrdering.WE` now sorts west first (so `NS_WE` is reading order; nothing used it),
  `points()`/`points3D()` reject leftover numbers, `split2` names the missing separator.

**Also fixed (found by the new tests):** `bsLastI`/`bsLastL`/`bsLast` with an explicit upper bound (broken since
dd4962d, 2025-12-03), `cartesianPower(0)` (now `[[]]`), `rotateLeft`/`rotateRight` on an empty list, and sink nodes
missing from `graph.nodes` and `roi`. Still open, and your call: `Point.DIRS` keeps the first Clock's directions
(lazy per instance).

**Your calls so far:** A1 explained below (no decision yet); A2 yes; A3 yes, plus a Dijkstra version; all-paths visit
counts yes; B1 yes; B3 yes, with Chebyshev and Euclidean.

**Evidence from 2019–2022** (old repo, timed solves only; details in `C:\Users\Robbe\AocAnalysis\old-repo-patterns.md`):

| Item | 2019–22 days | | Item | 2019–22 days |
|---|---|---|---|---|
| A1 solvers | 2 (2022 d21 p2 inverted by hand, 2021 d24 decompiled by hand) | | B3 Manhattan | 1 |
| **A2 fixed point** | **10** | | B4 shoelace/Pick | 0 |
| A3 BFS distances | 4 | | **B5 grid value shortcuts** | **9** (2022 d06 reflection asked for `findPoints`/`findSinglePoint`) |
| A4 binary search | 1 | | C1 orientations | 3 |
| A5 graph viz | 0 in code | | C2 toposort | 3 (2019 reflection asked for it) |
| B1 UnionFind | 0 | | C4 point-set print / edges→graph | 5 / 3 |
| B2 regions | 2 | | | |

New patterns, hand-written on several old days, that util doesn't cover:
- [ ] **Weighted counting**, `m[k] = (m[k] ?: 0) + n` (6 days): a `Counter<Sint>` with `add(k, n)`, or a `Map.addTo(k, n)`.
- [ ] **Game-of-Life step**, counting neighbours that match (5 days): `grid.lifeStep { cell, liveNeighbours -> … }`.
- [ ] **First repeat / period with a custom key** (5 days): on 2022 d17 you hand-rolled it because `pureStateLoop` takes no key.
- [ ] Bits to number (4 days) and unique-candidate elimination, as in matching fields to positions (3 days).
- Graph contraction, collapsing corridors to weighted edges (asked for in the 2019 and 2022 reflections): **already exists** as
  `graph.roi { keep }`. The 2023 d23 reflection's open items still apply: it's slow; special-case removing nodes with 2 neighbours.

`toCGraph()` already exists for weighted maps (`Map<T, Map<T, Sint>>` and `Map<Pair<T, T>, Sint>`); an unweighted `Map<T, Iterable<T>>` version is still missing.

Ordering: tier A would have saved the most time on recorded days, tier C is nice to have.
"Days" lists the timed solves where this pattern was hand-written.

Dropped from the earlier analysis:
- **Grid visualiser:** already exists (`grid.print { }`, `bounds.print { }`, `printCrt()`).
- **`part12()`:** you rewrite part 1 into a combined part 1+2 on the day anyway.
- **Recursive `memoize`:** done; `memoize { x -> … this(x - 1) }` works.

---

## Tier A: biggest time losses

### A1. Linear algebra and an integer solver
**What "solvers" means here:** three tools for when the answer is the solution of equations rather than a search.
1. **`solve2(a, b, target)`:** finds integers i, j with `i·a + j·b = target`, where a, b and target are 2D vectors. That
   is two equations in two unknowns, solved exactly with Cramer's rule. It returns null when there's no integer solution.
   2024 d13 (claw machines) was exactly this; you lost about 25 min to a binary search and an abandoned Gaussian elimination.
2. **`solveLinear(A, b)`:** the same for n equations in n unknowns, Gaussian elimination with exact fractions (no
   floating point). Use it when the system has exactly one solution.
3. **`z3 { }`:** for everything else: inequalities, "minimise the sum", integers only, or underdetermined systems. You
   declare integer variables, add constraints and an objective, and z3 searches. 2025 d10 p2 ("fewest button presses";
   you switched to Python) and 2026 d7 p2 (SMT-LIB printed by hand) needed this. It's a library dependency
   (z3-turnkey, see the bottom section), not something to write ourselves.
*Days:*
- 2024 d13: about 25 min; `bsFirst` was pasted in and Gaussian elimination abandoned.
- 2025 d10 p2: about 30 min; you left Kotlin for Python and z3.
- 2026 d7 p2: SMT-LIB text printed by hand to paste into z3.

```kotlin
// LinearAlgebra.kt
fun solve2(a: Point, b: Point, target: Point): Pair<Sint, Sint>?   // i*a + j*b == target; exact integers, or null (singular or non-integral)
fun solveLinear(a: List<List<Sint>>, b: List<Sint>): List<Frac>?  // exact Gaussian elimination over BigInteger fractions; null if singular
```
- [ ] `solve2`
- [ ] `solveLinear` (needs a small `Frac` type, or returns null when the solution isn't integral)
- [ ] z3 wrapper: see the "z3 from Kotlin" section at the bottom.

**The wrapper on your 2026 d7 part 2** (`y2026/day 07.kt`). Today, lines 153–188 print SMT-LIB (`declare-const A_X Real`,
`assert (= …)`), you paste it into z3, and you read the answer back by hand. With the wrapper, the whole of part 2
becomes:
```kotlin
private fun part2() {
	val hob = getLines(2026, 5).map { it.split(" ") }
	z3 {
		// one unknown (x, y) per name, made on first use; reals, because midpoints can be halves
		for (v in hob) when (v.size) {
			4 -> constraint(realPoint(v[0]) eq v.last().point())               // A is at a known spot
			5 -> constraint(realPoint(v[0]) eq realPoint(v[4]) + v[2].point())  // A = B + offset
			else -> constraint(realPoint(v[0]) * 2 eq realPoint(v[3]) + realPoint(v[5]))  // A = midpoint of B and C
		}
		realPoint("X")                       // the block's last value is what you get back
	}!! log 2                              // a Point; null if unsat
}
```
That would remove the part 1 style resolve loop, the `ss` name collection and the copy-paste through z3.

Revised after your feedback: the block ends with `solve { … }`, which runs z3 and hands you the model, so you can
read out as many values as you like. Points use whole numbers by default (`point(name)`); `realPoint(name)` is the
opt-in for when midpoints or other fractions are legitimately in between:
```kotlin
val (pos, n) = z3 {
	val x = point("X"); val n = int("n")
	…constraints…
	solve { x.value to n.value }         // null when unsat
}!!
```
API this needs (on top of the sketch at the bottom):
- `int(name)` / `real(name)` / `intPoint(name)` / `realPoint(name)`: cached by name, so asking twice gives the same unknown.
- `ZPoint` with `+ - *` against `ZPoint`, `Point`, `Sint` and `Int`, and `eq`.
- `z3 { … }` returns the last expression's value: `Sint` for an int, a `Point` for a point (null when unsat). A real
  that isn't a whole number is an error, which is what you want for an AoC answer.
- `minimize(e)` / `maximize(e)` for the "fewest presses" kind (2025 d10 p2):
```kotlin
z3 {
	val presses = ints("b", buttons.size)          // ints default to >= 0
	for (j in target.indices) constraint(buttons.indices.filter { j in buttons[it] }.sumOf { presses[it] } eq target[j])
	minimize(presses.sum())
} log 2                                            // the minimised value
```

### A2. Fixed point / "repeat until nothing changes"
*Days:* 2023 d22, 2024 d5, 2025 d4, 2026 d6, 2026 d7 (twice), 2026 d9 (nested `while(c)` inside `while(xx)`).
```kotlin
inline fun <T> T.fixedPoint(step: (T) -> T): T                       // iterate until step(x) == x
inline fun <T> T.fixedPointBy(key: (T) -> Any?, step: (T) -> T): T   // stop when key stops changing, e.g. { it.size }
inline fun repeatWhileChanged(body: () -> Boolean): Int              // body returns "changed"; returns the number of rounds
```
- [ ] `fixedPoint`  - [ ] `fixedPointBy`  - [ ] `repeatWhileChanged`

### A3. BFS distances and layers
*Days:*
- 2024 d20: four identical dequeue loops.
- 2026 d6: five separate `bfs(...).length` calls plus a hand-copied BFS with a cutoff that never finished; part of the 18–20 min loss.
- 2023 d21 and 2024 d10.

```kotlin
fun <S> bfsDistances(start: S, maxDist: Sint? = null, next: (S) -> Iterable<S>): Map<S, Sint>
fun <S> Iterable<S>.bfsDistancesL(maxDist: Sint? = null, next: (S) -> Iterable<S>): Map<S, Sint>   // multi-source
fun <S> bfsLayers(start: S, next: (S) -> Iterable<S>): Sequence<Set<S>>                           // frontier per step
fun <S> dijkstraDistances(start: S, next: (S) -> Iterable<Pair<S, Sint>>): Map<S, Sint>
fun <T> CGraph<T>.distancesFrom(start: T): Map<T, Sint>
```
- [ ] `bfsDistances` / `bfsDistancesL`  - [ ] `bfsLayers`  - [ ] `dijkstraDistances`  - [ ] `CGraph.distancesFrom`

### A4. A binary search that doesn't throw
`bsFirstI`/`bsFirst` call `error("predicate fails on high")` when the predicate is false at `upper`. On 2024 d18 that led to a `bsLastI(...) + 1` hack with an off-by-one guard.
```kotlin
inline fun bsFirstIOrNull(lower: Int, upper: Int, predicate: (Int) -> Boolean): Int?   // null if never true in [lower, upper]
// plus L and Sint versions, and the bsLast*OrNull mirrors
```
- [ ] `*OrNull` variants
- [ ] Deprecate the `*Old` pathing APIs (`bfsOld`, `dfsOld`, …) so they stop showing up in autocomplete. 2024 d18 used `bfsOld(...).state == null`.

### A5. Graph visualisation
Nothing exists yet: there's no DOT export and Graphviz isn't installed on this PC. You've used it several times overall, but in the
45 recordings (2024–2026) only once: on 2026 d7 you printed about 870 `a -> b` lines, pasted them into Graphviz Online (dreampuf.github.io) at about +9:35,
and went back at about +20:51. 2024 d24 (the adder) was traced by hand in Notepad++ and IntelliJ search instead, which took about
40 min of the 48:52 total. Earlier Graphviz days aren't recorded and their code isn't in either repo (2023 d20, d24, d25 are missing). The only
other trace is a commented-out edge dump in 2023 d22. The days where looking at the graph is the
fastest route are the structure-in-the-input ones: an adder circuit, a min-cut between two clusters, module counters,
"paths through X and Y", dependency definitions.

Design: one call writes a self-contained HTML page and opens it in the browser. The layout comes from Graphviz compiled to
WebAssembly (`@hpcc-js/wasm-graphviz`, loaded from a CDN), so nothing needs installing. You get pan and zoom, a search box
that highlights a node, and a `.dot` file written next to the page.
```kotlin
// graph/viz.kt
fun <T> CGraph<T>.viz(name: String = "graph", highlight: Iterable<T> = emptyList(), label: (T) -> String = { "$it" })
fun <T> Map<T, Iterable<T>>.viz(name: String = "graph", directed: Boolean = true, highlight: …, label: …)  // adjacency map
fun <T> Iterable<Pair<T, T>>.vizEdges(name: String = "graph", directed: Boolean = true, …)                   // edge list
fun <T> BfsResult<T>.highlightIn(g: CGraph<T>)   // or: g.viz(highlight = path.path)
```
Details to decide:
- **Edges:** a CGraph edge that exists in both directions with the same weight is drawn once, undirected. Weights other than 1 become edge labels.
- **Layout:** `dot` (layered) for directed graphs up to about 1–2k nodes, `sfdp` (force-directed) for larger or undirected ones; overridable with `layout = "neato"`.
- **Node styling:** `color: (T) -> String?` and `shape: (T) -> String?` lambdas, so you can colour gate types or mark start and end.
- **Output:** `build/viz/<name>.html` and `<name>.dot`. Opens via `Desktop.browse` only when not under example_runner (`aoc.input` set), so example reruns don't spam tabs.
- **Offline fallback:** if you'd rather not depend on a CDN at 06:00, `winget install Graphviz.Graphviz` gives a local `dot` to render straight to SVG.

- [ ] DOT export (`toDot()`)  - [ ] HTML viewer with wasm Graphviz  - [ ] adjacency-map and edge-list overloads  - [ ] path/set highlighting  - [ ] node colour/shape lambdas

### A5b. A mutable graph
Today's options: `CGraph` can't be changed after `buildGraph`, `SimpleGraph` is a 13-line unused stub (connect and
neighboursOf only), and `Graph.kt` is interfaces and notes with no implementation. So on 2026 d9 you kept two
`Map<BGP, MutableSet<BGP>>` maps (`known` and `options`) and had to mirror every change by hand
(`options[point]!!.remove(k)` plus `known[point]!!.add(k)`), then built a UnionFind to get the components.
```kotlin
class MutableUGraph<T> {                 // undirected; optional Sint weights
	fun connect(a: T, b: T, w: Sint = 1.s); fun disconnect(a: T, b: T); fun remove(node: T)
	operator fun contains(edge: UPair<T>): Boolean
	fun neighbours(a: T): Set<T>; fun degree(a: T): Int
	fun components(): List<Set<T>>; fun toCGraph(): CGraph<T>   // for bfs/dijkstra/roi
}
```
That puzzle shape is "every edge is yes, no or unknown". A single map keyed by the unordered pair already exists and
is symmetric for free: `val edge = mutableMapOf<UPair<BGP<Char>>, Boolean>()` with `edge[a toU b] = true`.
- [ ] `MutableUGraph<T>`  - [ ] a directed variant  - [ ] cheatsheet line for the `UPair` edge-state pattern

### A6. Example-aware constants: `ex`
Your idea: the left value for the real input, the right value under an example (`useExample(n)` or example_runner).
```kotlin
// input.kt, next to InputSettings
public infix fun <T> T.ex(example: T): T = if (InputSettings.usingExample) example else this
// val size = 71 ex 7;  val steps = 1000 ex 10;  val target = 2026.s ex 6.s
```
Gotcha: if you use it in a top-level `val`, that `val` has to come after the `useExample` line in the file, because
top-level vals initialise in order. Inside `part1()` it always works. Every example block the runner tries gets the same
right-hand value.
- [x] added `ex` (input.kt, tested in ExTest)

### A7. Mapping and printing a `Map<BGP, …>` as a grid
**Today (2026 d9, +24:22 to +24:42 on the recording):** `known` was a `Map<BGP<Char>, MutableSet<…>>` from `hob.associateWith`.
You wanted to see it as a grid. You tried `known.entries.map2 { (k,v) -> … }` (doesn't exist on a set of entries), then
`known.entries.gr…` (no grid in the autocomplete), and fell back to `known.entries.map { … } log 0`, a flat list you had
to reconstruct in your head.
What would have worked: `hob.mapGrid { known[it]!!.let { v -> when { … } } } log 0` or `hob.print { … }`. The grid is
always `hob`, not the map. Nothing on a Map points you there.

Also inconsistent: `SimpleGrid.mapGrid` passes the cell (`BGP<T>`), while `MutableSimpleGrid.mapGrid` passes the value (`T`).
```kotlin
fun <T, V, R> Map<BGP<T>, V>.mapGrid(transform: (BGP<T>, V) -> R): SimpleGrid<R>   // grid taken from the keys
fun <T, V> Map<BGP<T>, V>.print(transform: (BGP<T>, V) -> Char)
fun <V> Map<Point, V>.print(default: Char = '.', transform: (Point, V) -> Char)     // bounds from the keys
fun Iterable<Point>.print(on: Char = '#', off: Char = '.')
fun <T, R> SimpleGrid<T>.mapValues(transform: (T) -> R): SimpleGrid<R>              // value-only variant
```
- [ ] `Map<BGP,…>.mapGrid` / `.print`  - [ ] `Map<Point,…>.print`  - [ ] point-set print  - [ ] make the two `mapGrid`s agree (BGP for both; `mapValues` for value-only)

---

## Tier B: recurring friction

### B1. Generic `UnionFind<T>`
*Days:* 2026 d9 (`it as List<BGP<Char>>` cast), 2025 d8, 2024 d12.
```kotlin
class UnionFind<T> { fun join(a: T, b: T): Boolean; fun areJoined(a: T, b: T): Boolean; fun groups(): List<Set<T>>; val size: Int }
fun <T> Iterable<T>.uf(): UnionFind<T>
```
- [ ] Make it generic. Existing call sites only use `Any`, so the type parameter can default through `uf()`.

### B2. Components, regions, perimeter, sides
*Days:* 2024 d12 (seen set + `floodFill` per cell, written twice; corner counting), 2026 d9, 2023 d10.
```kotlin
fun <S> Iterable<S>.components(next: (S) -> Iterable<S>): List<Set<S>>
fun <T> SimpleGrid<T>.regions(same: (BGP<T>, BGP<T>) -> Boolean = { a, b -> a.v == b.v }): List<Set<BGP<T>>>
fun Set<Point>.perimeter(): Sint
fun Set<Point>.sides(): Sint   // = number of corners
```
- [ ] `components`  - [ ] `regions`  - [ ] `perimeter`  - [ ] `sides`

### B3. Manhattan geometry
*Days:* 2026 d6 (underdetermined trilateration), 2024 d14 (hand-typed midlines off by one, about 8.5 min).
```kotlin
fun Point.manRing(d: Sint): List<Point>            // all points at exactly distance d
fun Point.manBall(d: Sint): List<Point>            // all points within distance d
fun Point.quadrant(bounds: Bounds): Int?           // 0..3, or null on a midline (odd-sized bounds)
fun Iterable<Point>.byQuadrant(bounds: Bounds): List<List<Point>>
```
- [ ] `manRing`  - [ ] `manBall`  - [ ] `quadrant` / `byQuadrant`

### B4. Polygon area: shoelace and Pick
*Days:* 2023 d18 ("messed up my shoelace"), 2023 d10, 2025 d9.
```kotlin
fun <T> List<T>.zipWithNextCyclic(): List<Pair<T, T>>
fun List<Point>.area2(): Sint            // |shoelace| * 2; the polygon is closed implicitly
fun List<Point>.boundaryCount(): Sint    // sum of gcd steps
fun List<Point>.interiorCount(): Sint    // Pick
```
- [ ] all four

### B5. Grid value shortcuts
About 40 `{ it.v == 'X' }` lambdas in 2023–2026 timed files.
```kotlin
fun <T> SimpleGrid<T>.single(v: T): BGP<T>      // careful: overload clash with single(predicate)
fun <T> SimpleGrid<T>.allOf(v: T): List<BGP<T>>
fun <T> SimpleGrid<T>.countOf(v: T): Int
val <T> Iterable<BGP<T>>.ps: List<Point>
```
- [ ] `single(v)` (or name it `find(v)`)  - [ ] `allOf`  - [ ] `countOf`  - [ ] `.ps`

---

## Tier C: occasional

### C1. Orientations and grid rotate/flip
*Days:* 2025 d12, 2024 d4, 2023 d13 and d14.
```kotlin
fun Iterable<Point>.normalized(): Set<Point>
fun Iterable<Point>.orientations(): Set<Set<Point>>   // 8 variants, normalized, deduplicated
fun <T> SimpleGrid<T>.rotateClock(); rotateAntiClock(); flipH(); flipV(); transposed()
```
- [ ] point-set orientations  - [ ] grid rotate/flip

### C2. Toposort and ordering from rules
*Days:* 2026 d7, 2024 d5, 2023 d22. This has been open since the 2019 reflection.
```kotlin
fun <T> Iterable<T>.topoSort(deps: (T) -> Iterable<T>): List<T>
fun <T> comparatorFrom(before: Set<Pair<T, T>>): Comparator<T>
```
- [ ] `topoSort`  - [ ] `comparatorFrom`

### C3. Pipe table
*Days:* 2023 d10, 2026 d9 (about 100 lines each, both directions written by hand).
```kotlin
val PIPES: Map<Char, Set<Point>>   // '|' -> {up, down}, '-', 'L', 'J', '7', 'F'
fun Set<Point>.toPipe(): Char?
fun BGP<Char>.pipeNeighbours(): List<BGP<Char>>
```
- [ ] add

### C4. Small ones
- [ ] `List<List<T>>.cartesianProduct(): List<List<T>>` for any number of lists (2024 d21; util stops at arity 6).
- [ ] `String.groups(regex): List<List<String>>` (2024 d3).
- [ ] `Map<T, Iterable<T>>.toCGraph(directed = true)` (2025 d11) and `GraphBuilder.connectDirected`.
- [ ] `Iterable<Point>.print(on = '#', off = '.')` as a shortcut for `bounds().print { if (it in set) … }`.
- [ ] A test that every numeric helper has Int, Long and Sint overloads (2024 d13 `bsFirst`, 2023 d8 `lcm`).

---

## Retire the Brachylog aliases
`b()`, `h()`, `k()`, `t()` in `util.kt` (also `g()`), used 26 times in 2024–2026 timed files, mostly `h`.
- [ ] Mark them `@Deprecated("…", ReplaceWith("first()"))` etc. rather than deleting them. Old solutions keep compiling, the IDE strikes them through, and Alt+Enter rewrites them to `drop(1)` / `first()` / `dropLast(1)` / `last()`.
- [ ] Keep `g()` (`listOf(this)`)? It's the one without a short stdlib spelling.

## Template ("day xx.kt")
- [ ] Uncomment `YCombSettings.useMemoization(true)` by default (2025 d3: hand-rolled DP because yComb memoisation was off).

## Logging (done today, not committed)
- `log 1/2/3` now prints an `@@answer` line under example_runner with the copy string (a Point as `x,y`, whitespace collapsed). The runner compares that instead of `toString()`. Older solution files without it fall back to the previous line.
- The clipboard, the answers log and the runner all use the same string now.

---

## z3 from Kotlin
The repo has no solver dependency yet. Options checked on 2026-12-09:

| Option | Coordinates | Works on Windows with no DLL setup? | Optimize (minimize/maximize)? |
|---|---|---|---|
| **z3-turnkey** (TU Dortmund) | `tools.aqua:z3-turnkey:5.3.3` | **Yes, tested on this PC.** The jar bundles `libz3.dll` and `z3java.dll` and extracts them itself. | Yes: it's the unmodified official `com.microsoft.z3` API |
| Official Z3 Java bindings | not on Maven Central; zip from the GitHub releases | No (local jar plus DLLs on `java.library.path`) | Yes |
| JavaSMT (SoSy-Lab) | `org.sosy-lab:java-smt:7.0.0` + `javasmt-solver-z3` | No (natives need a Gradle copy task) | Yes, but the API is heavy and solver-agnostic |
| KSMT (UnitTestBot, Kotlin DSL) | `io.ksmt:ksmt-core` + `ksmt-z3` 0.6.7 | Probably (not tested) | **No optimize API found** |

**Recommendation: z3-turnkey**, behind a small DSL of your own in util. Measured here: creating the first `Context` (DLL extraction plus load) takes 0.2–0.5 s, and a small `Optimize` solve about 10 ms. On JDK 24+ it prints a native-access warning. The repo's toolchain is JDK 21, which doesn't.

```toml
# gradle/libs.versions.toml
z3 = { module = "tools.aqua:z3-turnkey", version = "5.3.3" }
```
```kotlin
// util/build.gradle.kts
api(libs.z3)
```

Proposed wrapper (sketch, not compiled yet):
```kotlin
val presses = z3 {
    val p = ints("b", buttons.size)                    // ints default to >= 0
    for (j in target.indices)
        constraint(buttons.indices.filter { j in buttons[it] }.map { p[it] }.sum() eq target[j])
    minimize(p.sum())
}!!.values.sum()                                       // z3 returns Map<String, Long>?, null if unsat
```
Scope API: `int(name, min = 0)`, `ints(prefix, n)`, `constraint(...)`, `minimize`/`maximize`, plus operators
`+ - *` between expressions and numbers, and `eq`/`le`/`ge`.

- [ ] Add the z3-turnkey dependency to util
- [ ] Add the `z3 { }` wrapper (Sint-friendly: accept `Sint` wherever `Number` is accepted, return `Sint`s)
- [ ] Warm it up in the template (one throwaway `Context()` at startup) so the first real call doesn't cost 0.5 s
