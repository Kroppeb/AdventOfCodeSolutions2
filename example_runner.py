# /// script
# requires-python = ">=3.12"
# dependencies = ["beautifulsoup4", "requests"]
# ///
"""Fetches today's puzzle and reruns the solution on every example whenever it changes.

    uv run example_runner.py ["today/src/day xx.kt"] [--year 2026] [--day 3] [--part 1]

Started before a puzzle unlocks, it waits and fetches the input and page shortly after.
While the cached page has no part 2 yet, it refetches it after a real answer is logged,
when an example logs a part 2 answer, or when Enter is pressed.
"""

import argparse
import math
import os
import random
import re
import subprocess
import sys
import tempfile
import time
from dataclasses import dataclass
from datetime import date, datetime, timedelta, timezone
from pathlib import Path

import aoc_fetch
import aoc_page

if os.name == "nt":
    import msvcrt
else:
    import select

ROOT = Path(__file__).resolve().parent
LOG_LINE = re.compile(r"^\d{3} \d{3}:\t([123])\t(.*)$")
# printed by today's `log` next to LOG_LINE: the answer as it would be pasted (a Point as "x,y"), on one line
ANSWER_LINE = re.compile(r"^@@answer\t([123])\t(.*)$")
# the first input read, e.g. `getLines(3)`, `getLines(2026, 3)` or `getData(202603)`
INPUT_CALL = re.compile(r"\bget\w*\(\s*(\d+)\s*(?:,\s*(\d+)\s*)?\)")
# puzzles unlock at midnight US Eastern, which is always standard time in December
UNLOCK_ZONE = timezone(timedelta(hours=-5))
# started this long before an unlock, the runner targets the puzzle about to unlock
UNLOCK_LEAD = timedelta(hours=1)
# seconds after unlock to fetch, picked at random from this range
UNLOCK_FETCH_DELAY = (5, 15)
# written by `log` whenever a real answer is copied to the clipboard
ANSWER_MARKER = ROOT / "solutions/resources/answer-logged"
# seconds after a real answer is logged; the page only changes once that answer has been submitted
PART2_FETCH_DELAYS = (3, 6, 10)
# an example logging `log 2` refetches at most this often
PART2_LOG_COOLDOWN = 30
# a failed fetch of a missing input or page is retried this many times, this many seconds apart
FETCH_RETRIES = 5
FETCH_RETRY_DELAY = 5

GREEN = "\x1b[32m"
YELLOW = "\x1b[33m"
RED = "\x1b[31m"
DIM = "\x1b[2m"
BOLD = "\x1b[1m"
RESET = "\x1b[0m"

SHOW_HIDDEN = False

class BuildError(Exception):
    pass


@dataclass
class Run:
    candidate: aoc_page.Candidate
    input_path: Path
    status: str = "queued"  # queued, running, done, failed, timeout
    # the last value logged as an answer, whatever part it was labeled with
    answer: str | None = None
    logged_part2: bool = False
    error: str | None = None
    proc: subprocess.Popen | None = None
    started: float = 0.0


def enter_pressed() -> bool:
    global SHOW_HIDDEN
    if os.name == "nt":
        pressed = False
        while msvcrt.kbhit():
            key = msvcrt.getwch()
            if key.lower() == "h":
                SHOW_HIDDEN = not SHOW_HIDDEN
            pressed |= key in "\r\n"
        return pressed
    if not sys.stdin.isatty():
        return False
    if select.select([sys.stdin], [], [], 0)[0]:
        if sys.stdin.readline().strip().lower() == "h":
            SHOW_HIDDEN = not SHOW_HIDDEN
            return False
        return True
    return False


def upcoming_puzzle(now: datetime) -> tuple[int, int, datetime] | None:
    """The puzzle unlocked today, or the one about to unlock; None outside of December."""
    target = (now.astimezone(UNLOCK_ZONE) + UNLOCK_LEAD).date()
    if target.month != 12 or target.day > 25:
        return None
    return target.year, target.day, datetime(target.year, 12, target.day, tzinfo=UNLOCK_ZONE)


class Fetcher:
    """Fetches the input and the puzzle page while they are missing, and the page again until it has part 2."""

    def __init__(self, year: int, day: int, unlock: datetime | None, session_problem: str | None):
        self.year, self.day = year, day
        self.session_problem = session_problem
        self.marker_stamp = mtimes([ANSWER_MARKER])
        self.due: list[float] = []
        self.retries = 0
        self.last_part2_trigger = -math.inf
        self.status = ""
        self.shown_countdown: int | None = None
        if self.missing_files():
            delay = 0.0
            if unlock is not None:
                delay = max(0.0, (unlock - datetime.now(timezone.utc)).total_seconds() + random.uniform(*UNLOCK_FETCH_DELAY))
            self.schedule([delay])

    def missing_files(self) -> bool:
        return not aoc_fetch.input_path(self.day).exists() or not aoc_fetch.page_path(self.year, self.day).exists()

    def missing_part2(self) -> bool:
        path = aoc_fetch.page_path(self.year, self.day)
        return path.exists() and not aoc_fetch.has_part2(path.read_bytes())

    def schedule(self, delays):
        now = time.monotonic()
        self.due = sorted({*self.due, *(now + d for d in delays)})

    def part2_logged(self):
        if time.monotonic() - self.last_part2_trigger >= PART2_LOG_COOLDOWN:
            self.last_part2_trigger = time.monotonic()
            self.schedule([0])

    def tick(self) -> bool:
        """Returns whether the status line changed."""
        if (stamp := mtimes([ANSWER_MARKER])) != self.marker_stamp:
            self.marker_stamp = stamp
            if self.missing_part2():
                self.schedule(PART2_FETCH_DELAYS)
        previous_visibility = SHOW_HIDDEN
        if enter_pressed():
            self.retries = 0
            self.schedule([0])
        if previous_visibility != SHOW_HIDDEN:
            return True
        now = time.monotonic()
        if not self.due:
            return False
        if self.due[0] > now:
            countdown = math.ceil(self.due[0] - now)
            changed = countdown != self.shown_countdown
            self.shown_countdown = countdown
            return changed
        self.due = [t for t in self.due if t > now]
        if not self.missing_files() and not self.missing_part2():
            self.due.clear()
            return True
        try:
            if not aoc_fetch.input_path(self.day).exists():
                aoc_fetch.save_input(self.day, aoc_fetch.fetch_input(self.year, self.day))
            html = aoc_fetch.fetch_page(self.year, self.day)
            if not aoc_fetch.page_path(self.year, self.day).exists() or aoc_fetch.has_part2(html):
                # the page changing triggers a rerun
                aoc_fetch.save_page(self.year, self.day, html)
        except Exception as e:
            self.status = f"{RED}fetch failed: {e}{RESET}"
            if self.missing_files() and self.retries < FETCH_RETRIES:
                self.retries += 1
                self.schedule([FETCH_RETRY_DELAY])
            return True
        self.retries = 0
        if self.missing_part2():
            self.status = f"{DIM}fetched at {time.strftime('%H:%M:%S')}, no part 2 yet{RESET}"
        else:
            self.due.clear()
            self.status = ""
        return True

    def describe(self) -> str:
        if self.missing_files():
            what = f"{self.year} day {self.day}"
            if self.due:
                state = f"fetching {what} in {max(0, math.ceil(self.due[0] - time.monotonic()))}s"
            else:
                state = f"{what} not fetched, Enter to retry"
        elif self.missing_part2():
            state = f"page has no part 2 yet, {f'refetching ({len(self.due)} more)' if self.due else 'Enter to refetch'}"
        else:
            state = ""
        pieces = [
            self.session_problem and f"{RED}session check failed: {self.session_problem}{RESET}",
            state and f"{DIM}{state}{RESET}",
            state and self.status,
        ]
        return "  ".join(piece for piece in pieces if piece)


def puzzle_of(source: str) -> tuple[int, int | None]:
    found_year = found_day = None
    if match := INPUT_CALL.search(source):
        first, second = int(match[1]), match[2] and int(match[2])
        if second:
            found_year, found_day = first, second
        elif first > 100:
            found_year, found_day = divmod(first, 100)
        else:
            found_day = first
    return found_year or date.today().year, found_day


def main_class(path: Path, source: str) -> str:
    if match := re.search(r'@file:JvmName\("([^"]+)"\)', source):
        name = match[1]
    else:
        name = re.sub(r"\W", "_", path.stem[:1].upper() + path.stem[1:]) + "Kt"
    package = re.search(r"^package\s+([\w.]+)", source, re.MULTILINE)
    return f"{package[1]}.{name}" if package else name


def build(module: str) -> tuple[str, str]:
    gradle = [str(ROOT / "gradlew.bat")] if os.name == "nt" else ["sh", str(ROOT / "gradlew")]
    result = subprocess.run(
        # Its own build directory, and a daemon the IDE never picks, so a build started from the IDE
        # neither collides with this one nor makes it wait for a fresh daemon to start. The task history
        # in the project cache is keyed by task path, so sharing it would make each build see the other's
        # outputs as stale and recompile everything.
        [*gradle, "-q", "--priority", "low", "--project-cache-dir", "build/example-runner/gradle",
         "-Paoc.buildDir=build/example-runner", f":{module}:printLaunchInfo"],
        cwd=ROOT, stdin=subprocess.DEVNULL, capture_output=True, text=True, errors="replace",
    )
    if result.returncode != 0:
        raise BuildError((result.stdout + result.stderr).strip())
    java, classpath = [line for line in result.stdout.splitlines() if line.strip()][-2:]
    return java, classpath


def mtimes(paths: list[Path]) -> tuple[int | None, ...]:
    return tuple(p.stat().st_mtime_ns if p.exists() else None for p in paths)


def wait_for_change(paths: list[Path], stamp: tuple, fetcher: Fetcher | None, redraw):
    while mtimes(paths) == stamp:
        if fetcher is not None and fetcher.tick():
            redraw()
        time.sleep(0.1)
    # editors may write in several steps
    time.sleep(0.1)


def shown_part(page: aoc_page.Page, wanted_part: int | None) -> int:
    # without --part, the part being solved is the last one on the page
    return min(wanted_part or len(page.answers), len(page.answers))


def flash_red():
    # clearing the screen fills it with the current background color
    for _ in range(2):
        sys.stdout.write("\x1b[41m\x1b[H\x1b[2J\x1b[0m")
        sys.stdout.flush()
        time.sleep(0.12)
        sys.stdout.write("\x1b[H\x1b[2J")
        sys.stdout.flush()
        time.sleep(0.08)


def mark(page: aoc_page.Page, candidate: aoc_page.Candidate, part: int, value: str) -> str:
    """'strong' when the value is the part's final answer or written right next to this input."""
    answers = page.answers[part - 1]
    if value == answers.final or candidate.part == part and value in candidate.adjacent:
        return "strong"
    if value in answers.all:
        return "weak"
    return "none"


def finish(run: Run, out: Path, err: Path, timed_out: bool):
    lines = out.read_text(errors="replace").splitlines()
    # solution files whose `log` predates ANSWER_LINE only print LOG_LINE, the value's toString
    pattern = ANSWER_LINE if any(ANSWER_LINE.match(line) for line in lines) else LOG_LINE
    for line in lines:
        if match := pattern.match(line):
            run.answer = match[2]
            run.logged_part2 |= match[1] == "2"
    if timed_out:
        run.status = "timeout"
    elif run.proc.returncode != 0:
        run.status = "failed"
        lines = [line for line in err.read_text(errors="replace").splitlines() if line.strip()]
        run.error = lines[0] if lines else f"exit code {run.proc.returncode}"
    else:
        run.status = "done"


def execute(runs: list[Run], java: str, classpath: str, main: str, args, workdir: Path,
            redraw, watched: list[Path], stamp: tuple, fetcher: Fetcher) -> bool:
    """Runs everything, returns early with True when a watched file changes."""
    queue = list(runs)
    running: list[tuple[Run, Path, Path]] = []
    while queue or running:
        while queue and len(running) < args.jobs:
            run = queue.pop(0)
            index = runs.index(run)
            out, err = workdir / f"{index}.out", workdir / f"{index}.err"
            with open(out, "wb") as out_file, open(err, "wb") as err_file:
                run.proc = subprocess.Popen(
                    [java, f"-Daoc.input={run.input_path}", "-cp", classpath, main],
                    cwd=ROOT, stdin=subprocess.DEVNULL, stdout=out_file, stderr=err_file,
                )
            run.status = "running"
            run.started = time.monotonic()
            running.append((run, out, err))
        redraw()

        while running:
            if mtimes(watched) != stamp:
                for run, _, _ in running:
                    run.proc.kill()
                    run.proc.wait()
                return True
            if fetcher.tick():
                redraw()
            finished = False
            for entry in list(running):
                run, out, err = entry
                timed_out = run.proc.poll() is None and time.monotonic() - run.started > args.timeout
                if timed_out:
                    run.proc.kill()
                    run.proc.wait()
                if run.proc.returncode is not None:
                    finish(run, out, err, timed_out)
                    running.remove(entry)
                    finished = True
                    if run.logged_part2 and fetcher.missing_part2():
                        fetcher.part2_logged()
            if finished:
                break
            time.sleep(0.05)
    redraw()
    return False


def render(header: list[str], page: aoc_page.Page | None, runs: list[Run], fetcher: Fetcher | None,
           wanted_part: int | None):
    lines = list(header)
    if fetcher is not None and (status := fetcher.describe()):
        lines.append(status)
    if page is not None and page.answers:
        part = shown_part(page, wanted_part)
        if part != (wanted_part or part):
            lines.append(f"{YELLOW}part {wanted_part} is not on the cached page yet{RESET}")
        answers = page.answers[part - 1]
        shown = [f"{BOLD}{a}{RESET}" if i == len(answers.all) - 1 else a for i, a in enumerate(answers.all)]
        lines.append(f"{DIM}part {part} answers{RESET}  " + " ".join(shown))
        lines.append("")

        def cell(run: Run) -> tuple[str, str]:
            if run.status in ("queued", "running"):
                return "…", DIM
            if run.answer is None:
                return {"timeout": ("timeout", YELLOW), "failed": ("error", RED)}.get(run.status, ("", ""))
            kind = mark(page, run.candidate, part, run.answer)
            value = run.answer if len(run.answer) <= 40 else run.answer[:39] + "…"
            return {"strong": (f"✓ {value}", GREEN), "weak": (f"~ {value}", YELLOW)}.get(kind, (f"  {value}", ""))

        shown_runs = [
            r for r in runs
            if SHOW_HIDDEN or not r.candidate.inline or r.answer is not None and mark(page, r.candidate, part, r.answer) == "strong"
        ]
        hidden = len(runs) - len(shown_runs)
        rows = []
        for run in shown_runs:
            text = run.candidate.text.strip()
            preview = text.splitlines()[0] if text else ""
            preview = preview if len(preview) <= 20 else preview[:19] + "…"
            rows.append((run.candidate.name, preview, cell(run), run.error))
        name_w = max([len(r[0]) for r in rows] + [5])
        preview_w = max([len(r[1]) for r in rows] + [0])
        answer_w = max([len(r[2][0]) for r in rows] + [6])
        lines.append(f"{'input'.ljust(name_w)}  {''.ljust(preview_w)}  answer")
        for name, preview, (answer, color), error in rows:
            line = f"{name.ljust(name_w)}  {DIM}{preview.ljust(preview_w)}{RESET}  {color}{answer.ljust(answer_w)}{RESET}"
            if error:
                line += f"  {RED}{error[:80]}{RESET}"
            lines.append(line)
        if hidden:
            lines.append(f"{DIM}+ {hidden} inline snippets next to an answer, none matching{RESET}")
    sys.stdout.write("\x1b[H\x1b[2J" + "\n".join(lines) + "\n")
    sys.stdout.flush()


def watch(args):
    path = Path(args.file).resolve()
    module = path.relative_to(ROOT).parts[0]
    workdir = Path(tempfile.mkdtemp(prefix="aoc-examples-"))

    unlock = None
    if args.day is not None:
        fixed = args.year or date.today().year, args.day
    elif (upcoming := upcoming_puzzle(datetime.now(timezone.utc))) is not None:
        *fixed, unlock = upcoming
    else:
        fixed = None

    sys.stdout.write(f"\x1b[H\x1b[2J{DIM}checking session token…{RESET}\n")
    sys.stdout.flush()
    try:
        aoc_fetch.check_session()
        session_problem = None
    except Exception as e:
        session_problem = str(e)

    fetcher: Fetcher | None = None
    while True:
        source = path.read_text(encoding="utf-8")
        year, day = fixed or puzzle_of(source)
        if args.year is not None:
            year = args.year
        html = aoc_fetch.page_path(year, day) if day is not None else None
        watched = [path, html] if html is not None else [path]
        stamp = mtimes(watched)
        header = [f"{BOLD}{year} day {day}{RESET}  {DIM}{path.relative_to(ROOT)}  {time.strftime('%H:%M:%S')}{RESET}"]
        if day is None:
            fetcher = None
        elif fetcher is None or (fetcher.year, fetcher.day) != (year, day):
            fetcher = Fetcher(year, day, unlock, session_problem)
        page, runs = None, []

        def redraw():
            render(header, page, runs, fetcher, args.part)

        if day is None:
            header.append(f"{RED}No input call found, pass --day{RESET}")
        else:
            # building before the page is there also warms up the Gradle daemon while waiting for the unlock
            header.append(f"{DIM}building…{RESET}")
            redraw()
            started = time.monotonic()
            try:
                java, classpath = build(module)
            except BuildError as e:
                header[1:] = [f"{RED}build failed{RESET}", str(e)]
            else:
                header[0] += f"  {DIM}build {time.monotonic() - started:.1f}s{RESET}"
                del header[1:]
                if html.exists():
                    page = aoc_page.parse(html.read_bytes())
                    # inline snippets are mostly prose; only the ones written next to an answer are worth a JVM
                    candidates = [c for c in page.candidates if not c.inline] + [c for c in page.candidates if c.inline and c.adjacent]
                    for i, candidate in enumerate(candidates):
                        input_path = workdir / f"{i}.txt"
                        input_path.write_text(candidate.text, encoding="utf-8")
                        runs.append(Run(candidate, input_path))
                    if execute(runs, java, classpath, main_class(path, source), args, workdir,
                               redraw, watched, stamp, fetcher):
                        time.sleep(0.1)
                        continue
                    part = shown_part(page, args.part) if page.answers else None
                    if runs and part is not None and not any(
                        r.answer is not None and mark(page, r.candidate, part, r.answer) == "strong" for r in runs
                    ):
                        flash_red()
        redraw()
        wait_for_change(watched, stamp, fetcher, redraw)


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("file", nargs="?", default="today/src/day xx.kt")
    parser.add_argument("--year", type=int)
    parser.add_argument("--day", type=int)
    parser.add_argument("--part", type=int, choices=(1, 2), help="compare against this part (default: the last part on the page)")
    parser.add_argument("--timeout", type=float, default=10, help="seconds per example")
    parser.add_argument("--jobs", type=int, default=os.cpu_count())
    args = parser.parse_args()

    if os.name == "nt":
        # enables ANSI escape handling in the Windows console
        os.system("")
    sys.stdout.reconfigure(encoding="utf-8")
    try:
        watch(args)
    except KeyboardInterrupt:
        pass


if __name__ == "__main__":
    main()
