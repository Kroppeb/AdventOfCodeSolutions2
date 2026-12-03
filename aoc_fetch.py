"""Downloads puzzle inputs and pages from adventofcode.com and caches them in the repository."""

import os
from pathlib import Path

import requests
from bs4 import BeautifulSoup

import aoc_page

ROOT = Path(__file__).resolve().parent
AGENT = "Mr. Kropp's automated download script part 2 using python and requests. Contact me at @kroppeb@tech.lgbt"


class FetchError(Exception):
    pass


def page_path(year: int, day: int) -> Path:
    return ROOT / f"solutions/resources/puzzles/{year}/{day}.html"


def input_path(day: int) -> Path:
    return ROOT / f"today/resources/{day}.txt"


def has_part2(html: bytes) -> bool:
    return b'id="part2"' in html


def session_token() -> str:
    token = os.environ.get("AOC_SESSION_TOKEN")
    if not token:
        raise FetchError("AOC_SESSION_TOKEN environment variable is not set")
    return token


def _get(url: str) -> bytes:
    response = requests.get(url, headers={"User-Agent": AGENT, "Cookie": f"session={session_token()}"}, timeout=10)
    if response.status_code != 200:
        raise FetchError(f"{url}: HTTP {response.status_code}")
    return response.content


def fetch_page(year: int, day: int) -> bytes:
    return _get(f"https://adventofcode.com/{year}/day/{day}")


def fetch_input(year: int, day: int) -> bytes:
    return _get(f"https://adventofcode.com/{year}/day/{day}/input")


def check_session():
    """Raises FetchError when the session token is missing or no longer accepted."""
    # every account can download the inputs of past puzzles
    fetch_input(2015, 1)


def save_input(day: int, data: bytes):
    path = input_path(day)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)


def save_page(year: int, day: int, html: bytes):
    """Caches the page, and writes its code blocks for `InputSettings.useExample` and its keywords."""
    soup = BeautifulSoup(html, "html.parser")

    blocks_folder = ROOT / f"solutions/resources/auto-test-cases/{year}/{day}"
    blocks_folder.mkdir(parents=True, exist_ok=True)
    for i, block in enumerate(aoc_page.extract_blocks(soup)):
        (blocks_folder / f"{i}.txt").write_text(block)

    keywords_path = ROOT / f"solutions/resources/keywords/{year}/{day}.txt"
    keywords_path.parent.mkdir(parents=True, exist_ok=True)
    keywords_path.write_text("\n".join(em.text for em in soup.find_all("em")))

    # written last, as the runner reruns as soon as the page changes
    path = page_path(year, day)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(html)
