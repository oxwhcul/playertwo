"""Keeps the Player Two jar in a mods folder up to date."""
import hashlib, json, logging, shutil, tempfile, time, urllib.request
from pathlib import Path

# ---- settings ----------------------------------------------------------------
MODS = Path.home() / "curseforge/minecraft/Instances/MyProfile/mods"
TARGET = "neoforge-1.21.1"  # fabric-1.20.1, fabric-1.21.1, forge-1.20.1, neoforge-1.21.1
BRANCH = "dev"
EVERY = 90                  # seconds; GitHub allows 60 anonymous checks an hour
# ------------------------------------------------------------------------------

REPO = "oxwhcul/playertwo"


def fetch(url):
    with urllib.request.urlopen(url, timeout=60) as response:
        return response.read()


def latest_tag():
    releases = json.loads(fetch(f"https://api.github.com/repos/{REPO}/releases?per_page=100"))
    tags = [r["tag_name"] for r in releases
            if r["tag_name"].startswith("0.1+") and r["name"].split(" ")[1] == BRANCH]
    return max(tags, key=lambda t: int(t.split("+")[1]), default=None)


def update():
    if not MODS.is_dir():
        raise FileNotFoundError(f"mods folder not found: {MODS}")
    tag = latest_tag()
    if not tag:
        return
    name = f"playertwo-{TARGET}-{tag}.jar"
    if (MODS / name).exists():
        return

    base = f"https://github.com/{REPO}/releases/download/{tag.replace('+', '%2B')}"
    sums = dict(line.split()[::-1] for line in fetch(f"{base}/SHA256SUMS").decode().splitlines())
    staged = Path(tempfile.gettempdir()) / name  # kept while the game blocks the swap
    if not staged.exists() or hashlib.sha256(staged.read_bytes()).hexdigest() != sums[name]:
        data = fetch(f"{base}/{name.replace('+', '%2B')}")
        if hashlib.sha256(data).hexdigest() != sums[name]:
            raise ValueError(f"checksum mismatch for {name}")
        staged.write_bytes(data)

    for old in MODS.glob(f"playertwo-{TARGET}-*.jar"):
        old.unlink()  # fails while Minecraft has it open; we try again next round
    shutil.move(staged, MODS / name)
    logging.info("updated to %s", tag)


def main():
    logging.basicConfig(filename=Path(__file__).with_suffix(".log"),
                        format="%(asctime)s %(message)s", level=logging.INFO)
    logging.info("watching %s for %s on %s", MODS, TARGET, BRANCH)
    last_error = None
    while True:
        try:
            update()
            last_error = None
        except Exception as e:  # keep running; log each new problem once
            if str(e) != last_error:
                last_error = str(e)
                logging.info("waiting: %s", e)
        time.sleep(EVERY)


if __name__ == "__main__":
    main()
