import time
import requests
from pathlib import Path
from bs4 import BeautifulSoup

YEAR = 2026
DAY = 1
SLEEP_TIME = 25


def extract_blocks(soup):
    blocks = []
    for block in soup.find_all("pre"):
        # check if the block contains a code block
        children = list(block.children)
        if len(children) == 1 and children[0].name == "code":
            # extract the code block
            code = children[0].text
            blocks.append(code)

    print(f"found {len(blocks)} blocks")
    for block in blocks:
        print("-#" * 20 + "-")
        print(block)

    return blocks


def extract_keywords(soup):
    # find all text in `<em>` tags
    keywords = []
    for em in soup.find_all("em"):
        keywords.append(em.text)
    return keywords


def main():
    time.sleep(SLEEP_TIME)

    # cache path
    cache_path = Path(f"solutions/resources/puzzles/{YEAR}/{DAY}.html")

    if not cache_path.exists():
        # download aoc puzzle article
        print("downloading aoc puzzle article")
        url = f"https://adventofcode.com/{YEAR}/day/{DAY}"
        agent = f"Mr. Kropp's automated download script part 2 using python and requests. Contact me at @kroppeb@tech.lgbt"
        response = requests.get(url)
        if response.status_code != 200:
            print("failed to download aoc puzzle article")
            return

        # cache the downloaded article
        cache_path.parent.mkdir(parents=True, exist_ok=True)
        with open(cache_path, "wb") as f:
            f.write(response.content)

        text = response.text
    else:
        print("using cached aoc puzzle article")
        with open(cache_path, "rb") as f:
            text = f.read()

    # parse html
    print("parsing html")

    soup = BeautifulSoup(text, "html.parser")

    try:
        blocks = extract_blocks(soup)

        block_path_folder = Path(f"solutions/resources/auto-test-cases/{YEAR}/{DAY}/")
        block_path_folder.mkdir(parents=True, exist_ok=True)
        for i, block in enumerate(blocks):
            with open(block_path_folder / f"{i}.txt", "w") as f:
                f.write(block)
    except Exception as e:
        print(f"failed to extract blocks: {e}")

    try:
        keywords = extract_keywords(soup)
        keywords_path = Path(f"solutions/resources/keywords/{YEAR}/{DAY}.txt")
        keywords_path.parent.mkdir(parents=True, exist_ok=True)
        with open(keywords_path, "w") as f:
            f.write("\n".join(keywords))
    except Exception as e:
        print(f"failed to extract keywords: {e}")


if __name__ == "__main__":
    main()
