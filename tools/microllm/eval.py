#!/usr/bin/env python3
"""Score any OpenAI-compatible endpoint (Ollama, llama.cpp server, LM Studio) on data/eval.jsonl using the exact
request shape the mod sends. Reports exact-goal accuracy, JSON validity and latency.

  python3 eval.py --endpoint http://127.0.0.1:11434/v1/chat/completions --model playertwo-intent --limit 300
"""
import argparse, json, time, urllib.request, statistics


def ask(endpoint, model, msgs, key):
    body = {"model": model, "max_tokens": 80, "temperature": 0, "messages": msgs, "response_format": {"type": "json_object"}}
    req = urllib.request.Request(endpoint, json.dumps(body).encode(), {"content-type": "application/json", **({"authorization": f"Bearer {key}"} if key else {})})
    t = time.time()
    with urllib.request.urlopen(req, timeout=60) as r: txt = json.load(r)["choices"][0]["message"]["content"]
    return txt, time.time() - t


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--endpoint", required=True); ap.add_argument("--model", required=True); ap.add_argument("--key", default="")
    ap.add_argument("--data", default="data/eval.jsonl"); ap.add_argument("--limit", type=int, default=300)
    a = ap.parse_args()
    ok = valid = n = 0; lat = []; misses = []
    for line in open(a.data):
        if n >= a.limit: break
        ex = json.loads(line); gold = json.loads(ex["messages"][2]["content"]); n += 1
        try:
            txt, dt = ask(a.endpoint, a.model, ex["messages"][:2], a.key); lat.append(dt)
            got = json.loads(txt[txt.index("{"):txt.rindex("}") + 1]); valid += 1
            if got == gold: ok += 1
            elif len(misses) < 8: misses.append((ex["messages"][1]["content"].split("\n")[-1], gold, got))
        except Exception as e:
            if len(misses) < 8: misses.append((ex["messages"][1]["content"].split("\n")[-1], gold, repr(e)))
    print(f"n={n} valid_json={valid/n:.1%} exact={ok/n:.1%} latency p50={statistics.median(lat):.2f}s max={max(lat):.2f}s" if lat else "no responses")
    for m in misses: print(" miss:", m)


if __name__ == "__main__":
    main()
