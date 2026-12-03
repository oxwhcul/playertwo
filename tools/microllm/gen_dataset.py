#!/usr/bin/env python3
"""Synthetic training/eval data for the companion's intent model.

The model's whole job: chat line -> one JSON goal. Everything else (planning, crafting, mining) is the local planner's.
That makes the task small enough for a ~0.5B model, and the data can be generated, not collected.

  python3 gen_dataset.py --items items.txt --out data            # items.txt from `/companion export_items`
  python3 gen_dataset.py --items items.txt --out data --n 40000 --seed 7

Item names come from YOUR pack's registry, so a model tuned on its export knows the modded items it will be asked for.
Output: data/train.jsonl, data/eval.jsonl (held-out item names, so eval measures generalisation, not memorisation).
"""
import argparse, json, random, re, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[2] if len(pathlib.Path(__file__).resolve().parents) > 2 else pathlib.Path("/nonexistent")
JAVA = ROOT / "core/src/main/java/dev/playertwo/core/llm/HttpLlmClient.java"
# Same text the mod sends. Read from the Java source when run inside the repo; the copy below is for standalone use (Colab) and must match.
SYSTEM = """You control a Minecraft companion. Reply with ONLY one JSON object:
{"goal":"obtain","item":"<namespace:item_id>","count":<int>} | {"goal":"follow"} | {"goal":"stay"} | {"goal":"guard"} | {"goal":"farm"} | {"goal":"unload"} | {"goal":"none"}
Use "none" if the message is not a request to the companion."""
if JAVA.exists():
    SYSTEM = re.search(r'SYSTEM = """\n(.*?)"""', JAVA.read_text(), re.S).group(1)
    SYSTEM = "\n".join(l.strip() for l in SYSTEM.splitlines())

NUM = [("a", 1), ("an", 1), ("one", 1), ("a couple of", 2), ("a pair of", 2), ("two", 2), ("a few", 3), ("three", 3), ("some", 4), ("four", 4),
       ("five", 5), ("several", 5), ("six", 6), ("eight", 8), ("ten", 10), ("a dozen", 12), ("fifteen", 15), ("twenty", 20),
       ("half a stack of", 32), ("a stack of", 64), ("two stacks of", 128)]
GET_T = ["get {q} {i}", "grab {q} {i}", "fetch {q} {i}", "bring me {q} {i}", "i need {q} {i}", "can you get me {q} {i}", "could you please gather {q} {i}",
         "go find {q} {i}", "make {q} {i}", "craft {q} {i}", "collect {q} {i}", "mine {q} {i}", "i'm going to need {q} {i}", "p2 get {q} {i}",
         "would you mind getting {q} {i}?", "rustle up {q} {i}", "hey, {q} {i} when you can", "i'm building a house and need {q} {i}",
         "we're running low, {q} {i} please", "pls get {q} {i}", "{i} x{n}", "{n} {i}", "get {n} {i}", "yo get {q} {i}", "can u grab {q} {i} for me",
         "I want {q} {i}", "go get me {q} {i} would you", "round up {q} {i}"]
FOLLOW = ["follow me", "come here", "come with me", "stick with me", "walk with me", "keep up", "tag along", "follow", "over here, come on", "let's go, follow me",
          "come on, we're leaving", "don't fall behind"]
STAY = ["stay", "wait here", "stay here", "hold on", "stop", "stand still", "stay put", "hang on a sec", "wait for me", "don't move", "stop what you're doing", "cancel that", "never mind, stay"]
GUARD = ["guard me", "protect me", "watch my back", "have my back", "keep me safe", "defend me", "stand guard", "cover me", "look out for monsters", "fight anything that comes near"]
FARM = ["farm", "harvest the crops", "tend the farm", "tend the wheat", "take care of the crops", "harvest and replant", "go farm for me", "work the fields", "please harvest everything that's ripe", "do some farming"]
UNLOAD = ["unload", "unload your inventory", "drop off your stuff", "empty your backpack", "put your stuff away", "stash your items", "unload into the chest", "store your items", "drop it off", "empty your inventory please"]
NONE = ["nice weather today", "lol", "what's the time", "where is the nearest village", "hey Steve want to trade", "anyone seen my pickaxe", "brb", "gg",
        "that creeper was huge", "who wants to go to the nether", "I love this texture pack", "why is my game lagging", "good morning", "thanks", "ok", "haha nice",
        "how many diamonds do you have", "should I build here or there", "I think the server is restarting", "can someone give me op", "lets play bedwars later",
        "what's your name", "are you a bot", "I died again", "the sun is setting", "help me decide: stone or deepslate bricks", "is it raining", "hello"]
CTX = ["Companion inventory: {{}}", "Companion inventory: {{minecraft:oak_log=7, minecraft:cobblestone=21}}", "Companion inventory: {{minecraft:iron_pickaxe=1}}",
       "Companion inventory: {{minecraft:wheat=14, minecraft:bread=3}}"]
ALIAS = {"minecraft:oak_log": ["wood", "logs", "oak wood", "timber"], "minecraft:stick": ["sticks"], "minecraft:cobblestone": ["cobble", "stone blocks"],
         "minecraft:iron_ingot": ["iron", "iron bars worth of iron"], "minecraft:diamond": ["diamonds", "gems"], "minecraft:coal": ["coal"], "minecraft:torch": ["torches", "light sources"]}


def words(item_id):
    return item_id.split(":")[1].replace("_", " ")


def plural(w):
    return w if w.endswith("s") else w + "s"


def make(rng, items):
    r = rng.random()
    if r < 0.62:
        iid = rng.choice(items)
        qname, n = rng.choice(NUM)
        if rng.random() < 0.3: n = rng.choice([1, 2, 3, 4, 5, 8, 10, 16, 24, 32, 48, 64]); qname = str(n)
        name = rng.choice(ALIAS.get(iid, []) + [words(iid)] * 3)
        if n > 1 and not name.endswith("s"): name = plural(name)
        msg = rng.choice(GET_T).format(q=qname, i=name, n=n)
        out = {"goal": "obtain", "item": iid, "count": n}
    else:
        kind = rng.choices(["follow", "stay", "guard", "farm", "unload", "none"], [3, 3, 2, 2, 2, 4])[0]
        msg = rng.choice({"follow": FOLLOW, "stay": STAY, "guard": GUARD, "farm": FARM, "unload": UNLOAD, "none": NONE}[kind])
        out = {"goal": kind}
    if rng.random() < 0.15: msg = msg.upper()
    elif rng.random() < 0.15: msg = msg.capitalize() + rng.choice(["", ".", "!", " pls", " thx"])
    if rng.random() < 0.08 and len(msg) > 5:  # typo
        i = rng.randrange(1, len(msg) - 1); msg = msg[:i] + msg[i + 1:]
    ctx = rng.choice(CTX).replace("{{", "{").replace("}}", "}")
    return {"messages": [{"role": "system", "content": SYSTEM}, {"role": "user", "content": f"{ctx}\nPlayer says: {msg}"},
                         {"role": "assistant", "content": json.dumps(out, separators=(",", ":"))}]}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--items", required=True); ap.add_argument("--out", default="data")
    ap.add_argument("--n", type=int, default=30000); ap.add_argument("--seed", type=int, default=1)
    a = ap.parse_args()
    items = [l.strip() for l in open(a.items) if ":" in l]
    rng = random.Random(a.seed)
    held = set(rng.sample(items, max(1, len(items) // 10)))
    train_items = [i for i in items if i not in held]
    out = pathlib.Path(a.out); out.mkdir(exist_ok=True)
    for name, pool, n in (("train", train_items, a.n), ("eval", sorted(held), max(500, a.n // 20))):
        with open(out / f"{name}.jsonl", "w") as f:
            for _ in range(n): f.write(json.dumps(make(rng, pool)) + "\n")
    print(f"{len(items)} items ({len(held)} held out) -> {out}/train.jsonl, eval.jsonl")


if __name__ == "__main__":
    main()
