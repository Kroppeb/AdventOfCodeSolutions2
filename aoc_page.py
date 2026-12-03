"""Finds example inputs and the answers highlighted next to them on a cached AoC puzzle page."""

from dataclasses import dataclass, field

from bs4 import BeautifulSoup, Tag


@dataclass
class Candidate:
    name: str
    text: str
    inline: bool
    part: int
    # answers of `part` on either side of this input, with no other input in between
    adjacent: set[str] = field(default_factory=set)


@dataclass
class Answers:
    all: list[str] = field(default_factory=list)

    @property
    def final(self) -> str | None:
        return self.all[-1] if self.all else None


@dataclass
class Page:
    candidates: list[Candidate]
    answers: list[Answers]  # index 0 is part 1


def _is_block(pre: Tag) -> bool:
    children = list(pre.children)
    return len(children) == 1 and children[0].name == "code"


def extract_blocks(soup: BeautifulSoup) -> list[str]:
    """The `<pre><code>` blocks, numbered as `InputSettings.useExample` expects."""
    return [pre.code.text for pre in soup.find_all("pre") if _is_block(pre)]


def _wraps_only(node: Tag, outer: str, inner: str) -> bool:
    children = list(node.children)
    return node.name == outer and len(children) == 1 and children[0].name == inner


def _is_answer(text: str) -> bool:
    # lone characters are almost always grid cells being pointed at
    return len(text) > 1 or text.isdigit()


def parse(html: bytes | str) -> Page:
    soup = BeautifulSoup(html, "html.parser")
    candidates: list[Candidate] = []
    answers: list[Answers] = []
    seen_inline: set[str] = set()
    block_index = 0
    # answers seen since the last input, waiting to be attached to the next one
    pending: list[str] = []
    last: Candidate | None = None

    def add_answer(text: str):
        answers[-1].all.append(text)
        pending.append(text)
        if last is not None:
            last.adjacent.add(text)

    def add_input(candidate: Candidate):
        nonlocal last
        candidate.adjacent.update(pending)
        pending.clear()
        candidates.append(candidate)
        last = candidate

    for part, article in enumerate(soup.select("article.day-desc"), 1):
        answers.append(Answers())
        for node in article.descendants:
            if not isinstance(node, Tag):
                continue
            if node.name == "pre":
                if _is_block(node):
                    add_input(Candidate(f"block {block_index}", node.code.text, False, part))
                    block_index += 1
                continue
            if node.find_parent("pre") is not None:
                continue
            # answers are written as both <code><em>..</em></code> and <em><code>..</code></em>
            if _wraps_only(node, "code", "em") or _wraps_only(node, "em", "code"):
                text = node.get_text()
                if _is_answer(text):
                    add_answer(text)
            elif node.name == "code" and node.find_parent("em") is None:
                text = node.get_text()
                if text not in seen_inline:
                    seen_inline.add(text)
                    add_input(Candidate(f"inline {text!r}", text, True, part))
        # adjacency does not cross from part 1 into part 2
        last = None
        pending.clear()

    return Page(candidates, answers)
