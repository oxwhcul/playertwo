# Companion intent model (micro LLM)

The mod's language layer only has to turn one chat line into one goal (`obtain`/`follow`/`stay`/`guard`/`farm`/`none`) — the
planner does the rest. That is a tiny task, so a 0.3–0.5 B model tuned on synthetic data is enough, and it runs on CPU beside
the game. The built-in rule parser handles plain commands first (no model call at all); the model is only asked when the rules
give up, so the average cost per chat line is zero.

Status: the data generator and eval harness are exercised; **no model has been trained here** (no GPU in the dev container), so
no accuracy numbers are claimed. Run the steps below on any machine with a GPU, or a few hours of CPU for the 360 M model.

## Steps

1. In-game (op): `/companion export_items` → `config/playertwo/items.txt` (your exact pack's ids).
2. `python3 gen_dataset.py --items items.txt --out data` (train/eval; eval uses held-out items).
3. `python3 train.py` → `out/playertwo-intent` (LoRA, merged).
4. Quantise + serve with llama.cpp or Ollama:
   ```
   python3 llama.cpp/convert_hf_to_gguf.py out/playertwo-intent --outfile intent-f16.gguf
   llama.cpp/build/bin/llama-quantize intent-f16.gguf intent-q4.gguf Q4_K_M
   ollama create playertwo-intent -f Modelfile     # Modelfile: FROM ./intent-q4.gguf, PARAMETER temperature 0, PARAMETER num_ctx 512
   ```
5. `python3 eval.py --endpoint http://127.0.0.1:11434/v1/chat/completions --model playertwo-intent`
6. `config/playertwo/settings.json`:
   ```json
   { "llm": { "protocol": "openai", "endpoint": "http://127.0.0.1:11434/v1/chat/completions", "model": "playertwo-intent", "json_mode": true } }
   ```

## Keeping it light next to Minecraft

- Prompt is ~100 tokens and output ~20, `max_tokens` 80, temperature 0: one call is well under a second on a modern CPU.
- Ollama: `OLLAMA_NUM_PARALLEL=1`, `OLLAMA_KEEP_ALIVE=30m`, and set `num_thread` to 2–4 so the game keeps its cores.
- Calls run on a worker thread and the reply is applied on the server thread, so a slow or absent model never stalls ticks.
- `json_mode` asks the server for JSON-only output (llama.cpp/Ollama constrain decoding to it), which keeps a very small model well-formed.

Re-run steps 1–3 after changing the mod list; the vocabulary is the pack's own registry.
