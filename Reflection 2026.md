# Reflection 2026

Draft written from the recordings (including what I said out loud), build snapshots and logged answers; add your own notes.
Times are since unlock: part 1 / both stars (part 2 alone). "Answer pages" counts the answer responses seen on the
recording, so more than 1 means a wrong answer or a lockout. No global leaderboard this year, so no ranks.

## Day 01: Dusty Shed
1:14 / 1:30 (+0:16)
* Example gave 36: keys and values swapped ("I swapped keys and values", 3:12), caught before submitting

## Day 02: Fulminating Farmland
5:21 / 8:30 (+3:09)
* Reading took 88 s ("that took way too long to read"); part 1 crashed, then `<` → `<=`
* Part 2: guessed the constant on the real input, 5 then 7 then 6 ("Was it really 6-5?"); 4 answer pages, one lockout
* "This was not a good day"

## Day 03: Foggy Forest
4:20 / 10:08 (+5:48)
* Re-themed the page first because it was "physically hard to read"
* Part 1 likely right first time (the 2 "answer pages" are probably the sparse `#` grid fooling the detector)
* Part 2: flipped `!==`/`===` a few times; said "this should double count everything" at 7:26, added `/ 4` at 9:32
* "is there an eastOf? No… that's so inconsistent, and that's why I'm getting confused"
* [ ] Consistent direction helpers (`eastOf`/`leftOf`)

## Day 04: Perilous Pier
7:33 / 8:13 (+0:40)
* First day with example_runner ("I have a new feature this year")
* First submit came from a run where my input hadn't downloaded ("My input was not downloaded"); lockout
* Said "the question mark" while reading, but the first code ignored the `?` wildcards; the example caught it

## Day 05: Rhythmic Factory
9:45 / 11:37 (+1:52)
* Read "at most three number presses" aloud, coded `d < 2`; and `distinct()` on strings counted "099" and "99" separately
* 3 answer pages before I forced the example (8:29); both bugs were then fixed within a minute

## Day 06: Obscured Airfield
11:37 / 39:13 (+27:36)
* Part 1: one-directional edges and `k()` vs `b()`; submitted with "let's hope that's correct, I have no idea" (5:42),
  only tried the example after the wrong answer
* Part 2: trilateration with Manhattan distances (8 candidates), through a hand-copied BFS with
  `start.g().toMutableList()` as `seen`, so it never finished; then a slow geometric workaround
* Recording crashed at +20:11
* -> what I needed was the points at exactly distance d: `manRing(d)` / `bfsLayer(start, d)`
* [x] BFS distances and layers in util
* [x] `manRing` / `chebyshevRing` / `euclidRing`
* [ ] Stop copying util code into the solve; the copy was the bug

## Day 07: Lava Flows
6:29 / 23:35 (+17:06)
* Part 2: system of equations with midpoints; used Graphviz at +9:35 and +20:51
* "I need … an integer solver" at 8:26, then wrote SMT-LIB with `println` ("I didn't count the brackets correctly"),
  one wrong submit, "Oh, no solution"; ~15 min on plumbing
* [x] z3 wrapper (`z3 { … solve { } }`), use `realPoint` for the midpoints
* [ ] Graph visualisation without leaving the IDE

## Day 08: Word Pass
4:16 / 18:01 (+13:45)
* Part 1: start index off by one, guessed +1 on the real input ("off by one in the wrong direction");
  "That's why you get example runners on the second screen"
* Part 2: brute force first ("stop this before it crashes my PC"), then a closed form ("How do you undo a triangle number?")
* Kept submitting real-input answers ("I'm not even close") until forcing the example at 12:31 ("I want to see the logs");
  5 more minutes of indexing, then dropped the closed form for a loop
* [ ] example_runner: show the example's logs, so I don't have to force `useExample` to see them

## Day 09: Peaceful Parlor
26:44 / 34:45 (+8:01)
* 10 minutes of coding before the first run; then an extra `+1` on the ×1000 term ("I don't need to plus one here", 12:42)
* Kept two `Map<BGP, MutableSet>` maps in sync by hand; a `MutableMap<UPair<BGP>, Boolean>` would have done it
* Tried to print the grid of `known` and ended up reading a flat list
* Fought `UnionFind` because it wasn't generic
* [x] Generic `UnionFind<T>` with `groups()`
* [x] `untilStable { changed(…) }` for the propagation loop
* [x] `MutableUGraph`
* [ ] Print a `Map<BGP, X>` as a grid (`hob.print { known[it] }` exists, but I didn't think of it)

## Day 10: Icy Expanse
~4:05 / ~41:50 (+~37:45)
* Part 1 fast: independent BFS per robot
* Part 2: the examples passed, so I pasted "my answer", but the real input was still running and the clipboard
  still held part 1's answer. Wrong answer → assumed I had to handle robot collisions → the run looked like an infinite
  loop, but my debug prints in the new code never fired → removed the collision code and it still hung (~12:30–16:00)
* Only then saw what happened: BFS over all robots together, the frontier doubled every step, out of memory at depth 18
  (~70 s per try)
* From the audio: "do I need to use A*? I don't want it" at 18:08, "I need A* for reals. The states double each time"
  at 20:41, then ~15 min of hand-tracing the example, suspecting states weren't being deduplicated, before
  "I actually think I need A* but for real this time" at 35:34
* [x] A real run empties the clipboard at its first `log`, so a stale answer can't be pasted mid-run
* Solved with Dijkstra guided by the farthest robot's distance to a shelter (A* by hand, cost 1 + h(new) − h(old))
* Logged `+ maxOf` on top of `.length` first; example_runner went red, fixed 23 s later, so no lockout
* "If Dijkstra is too slow it's a bug" held for years; this was the first real exception
* [x] `aStar` / `aStarUnit`
* [x] Searches print progress after 1 s (per layer, with heap use)
* [x] Log cap per label

## Day 11: Sprawling Warehouse
6:36 / 56:03 (+49:27)
* Part 1: field indices off by one, and the unconditional instructions sat inside the `if (l.size == 9)` branch, so they
  never ran. example_runner said 2026 (nothing happened) from the first run at ~3:25; three real runs gave -711 (not
  submitted). Forced the example at 6:03, "oh fuck that was stupid" at 6:17
* Part 2: run the program backwards. Point sets got the example right at 11:58, but "that's gonna be an exponential growth,
  isn't it?" (12:04). Read the input until "it's really tuned so that you get ranges" (17:22), then rewrote it on ranges
* `unions()` didn't merge neighbouring ranges, so I changed `tryUnion` in util mid-solve (~24:00)
* Example gave 36, not 40 (25:29). Hand-traced 450 → 498 → 1040 → 1553 until "is fracture the other way? … left is used
  to fracture the right" (29:29). Swapped the args in the `acc` branch → 40
* **The same swapped call was still in the `app` branch.** The full run didn't finish. I briefly considered a delta
  structure (it would only help compute, not memory), then spent most of ~31:00–50:00 with `take(10)` / `take(80)` finding
  where the number of ranges starts growing, looking for a second compression trick, until I saw the calculations
  themselves were wrong. "oh I didn't swap these around" at 50:44, fixed at 54:41; then `take(80)` was still in
  ("do I still have take? that was stupid") → 56:03
* -> When the count of something explodes, first check one value by hand through the step where it explodes
* My own verdict: "almost all my time is lost on fracture… I swapped the args". About 28 of the 49 minutes: without it
  I would have finished around 28:00 (example right at 25:30, then `take(10)` out and the hash-code overflow fixed)
* The final version is instant, so "too slow" was the bug this time; the opposite of day 10
* [x] `a.fracture(b)` splits **b** by **a**: easy to call backwards. Added `r.splitAt(y)` and `below` / `atMost` /
  `above` / `atLeast`; for "if acc < y": `r.below(y)` applies, `r.atLeast(y)` doesn't
* [x] Finished the `tryUnion` change: `unions()` merges touching ranges in one pass, no overflow at Sint MIN/MAX
* [ ] Remove `take(n)` debug limits before trusting an answer

## Overall
* Median part 1 went up (6:29 vs 3:10 in 2025), but I get to a first run faster; the time goes to debugging after it
* The big losses are a few days (6, 7, 9, 10), each 15–30 min: a missing tool or a search that can't finish
* example_runner paid for itself on day 10
* From the audio: I often say the right thing out loud (the rule, the bug, "I need A*") minutes before acting on it
* Off-by-one guesses on the real input (days 2, 5, 8) caused most wrong answers; the example fixed each within minutes
* [x] Cheatsheet instead of "read the reflections"
* [x] `ex` for example-only values
* [ ] `Point.DIRS` keeps the first Clock's directions
* [ ] `solve2` / `solveLinear` for small exact systems
* [ ] Deprecate the Brachylog aliases (`h`, `t`, `b`, `k`, `g`)
* [ ] Template: yComb memoisation on by default?
* [ ] Weighted counter, Game-of-Life step, "first repeat by key" helpers
* [x] Recording audio: it's narration, transcribed locally with Whisper (`AocAnalysis\audio`)
