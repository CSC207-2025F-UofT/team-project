import argparse
from pathlib import Path

DEFAULT_TARGET = "english-adjectives.txt"
DEFAULT_DUMP = "english-adjectives-capitalized.txt"
DEFAULT_INPUT = Path(__file__).parent.parent / "src" / "main" / "resources" / DEFAULT_TARGET


def main():
    parser = argparse.ArgumentParser(description="Capitalize each word in a line-based text file.")
    parser.add_argument("input", nargs="?", type=Path, default=DEFAULT_INPUT)
    parser.add_argument(
        "output",
        nargs="?",
        type=Path,
        default=DEFAULT_INPUT.with_name(DEFAULT_DUMP),
    )
    args = parser.parse_args()

    nouns = args.input.read_text(encoding="utf-8").splitlines()
    capitalized = [noun.capitalize() for noun in nouns]
    args.output.write_text("\n".join(capitalized) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
