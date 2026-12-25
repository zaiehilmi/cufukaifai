#!/usr/bin/env python3
"""Jana nota keluaran GitHub dalam Bahasa Melayu daripada sejarah komit git."""

import argparse
import os
import re
import subprocess
import sys

CONVENTIONAL_REGEX = re.compile(r"^([a-zA-Z]+)(?:\(([^)]+)\))?(!)?:\s*(.+)$")

SECTION_ORDER = [
    "Ciri Baharu",
    "Pembaikan",
    "Penambahbaikan",
    "Penyelenggaraan",
    "Lain-lain",
]

PRIMARY_MAP = {
    "feat": "Ciri Baharu",
    "fix": "Pembaikan",
    "revert": "Pembaikan",
    "perf": "Penambahbaikan",
    "refactor": "Penambahbaikan",
    "style": "Penambahbaikan",
    "chore": "Penyelenggaraan",
    "build": "Penyelenggaraan",
}

INTERNAL_TYPES = {"docs", "ci", "test"}
INTERNAL_CHORE_SCOPES = {"apm", "dev", "preview", "internal"}


def run_git(*args: str) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["git", *args],
        capture_output=True,
        text=True,
        check=False,
    )


def find_previous_tag(target_ref: str) -> str | None:
    result = run_git("describe", "--tags", "--abbrev=0", "--match", "v*", f"{target_ref}^")
    if result.returncode != 0:
        return None
    tag = result.stdout.strip()
    return tag or None


def get_commit_subjects(target_ref: str, prev_tag: str | None) -> list[str]:
    rev_range = f"{prev_tag}..{target_ref}" if prev_tag else target_ref
    result = run_git("log", "--no-merges", "--pretty=format:%s", rev_range)
    if result.returncode != 0:
        print(f"RALAT: gagal membaca sejarah git untuk {rev_range}: {result.stderr.strip()}", file=sys.stderr)
        sys.exit(1)
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def format_description(text: str) -> str:
    cleaned = text.strip()
    if not cleaned:
        return cleaned
    return cleaned[0].upper() + cleaned[1:]


def generate_notes(target_ref: str, repo: str) -> str:
    prev_tag = find_previous_tag(target_ref)
    subjects = get_commit_subjects(target_ref, prev_tag)

    sections: dict[str, list[str]] = {name: [] for name in SECTION_ORDER}
    internal_fallback: list[str] = []

    for subject in subjects:
        match = CONVENTIONAL_REGEX.match(subject)
        if not match:
            sections["Lain-lain"].append(format_description(subject))
            continue

        commit_type = match.group(1).lower()
        scope = (match.group(2) or "").strip().lower()
        desc = format_description(match.group(4))

        if commit_type in INTERNAL_TYPES or (commit_type == "chore" and scope in INTERNAL_CHORE_SCOPES):
            internal_fallback.append(desc)
            continue

        section = PRIMARY_MAP.get(commit_type, "Lain-lain")
        sections[section].append(desc)

    has_primary = any(sections[name] for name in SECTION_ORDER)
    if not has_primary and internal_fallback:
        sections["Penyelenggaraan"].extend(internal_fallback)

    blocks: list[str] = []
    for name in SECTION_ORDER:
        items = sections[name]
        if not items:
            continue
        lines = [f"### {name}", *(f"- {item}" for item in items)]
        blocks.append("\n".join(lines))

    if not blocks:
        blocks.append("Kemas kini baharu Cufukaifai.")

    if prev_tag:
        blocks.append(f"**Log Perubahan Penuh**: https://github.com/{repo}/compare/{prev_tag}...{target_ref}")

    return "\n\n".join(blocks) + "\n"


def main() -> None:
    parser = argparse.ArgumentParser(description="Jana nota keluaran Bahasa Melayu daripada komit git.")
    parser.add_argument("target_ref", help="Tag atau rujukan git sasaran (cth: v2.2.0(1) atau HEAD)")
    parser.add_argument(
        "--repo",
        default=os.environ.get("GITHUB_REPOSITORY", "zaiehilmi/cufukaifai"),
        help="Nama repositori GitHub (format: owner/repo)",
    )
    args = parser.parse_args()
    print(generate_notes(args.target_ref, args.repo), end="")


if __name__ == "__main__":
    main()
