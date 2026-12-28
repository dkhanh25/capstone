# Assessment instruction trials

Synthetic cases for the draft [system instruction](instruction.txt). Background and open decisions: [RP17](../../report/research/rp17-assessment-instruction.md) (Vietnamese).

```bash
python run.py --check                      # validate cases and scoring, no network
python run.py --check --cases catalog-cases.json   # 53 cases for the five catalog drafts in ../../catalog
python run.py --show --case I04            # print what the model would receive
python run.py --send                       # 40 requests to gemini-3.5-flash-lite, at least 5 minutes at 8 a minute
python run.py --send --model gemini-helium --level high --case A01
```

Add `--sentences` to split evidence the way the backend has done since `assessment-v2`. Without it the script splits by line, as in the trials before 28 December 2026. `exclusion-cases.json` covers links the learner rejected and needs `--sentences`.

A model name with a slash, such as `z-ai/glm-5.3:free`, goes to OpenRouter with `OPENROUTER_API_KEY`. `DeepSeek-V4.1-Flash`, `DeepSeek-V4-Flash` and `Qwen4-35B-A3B` go to [AMD Token Lab](https://notebooks.amd.com/tokenlab) with `TOKENLAB_API_KEY`, which accepts four requests at a time. Any other name that does not start with `gemini` goes to [FPT Token Factory](https://factory.fpt.ai/models) with `FPT_API_KEY`, for example `--model GLM-5.4 --level low --parallel 3 --limit 420`. The schema is sent in the prompt there, because `response_format` made Qwen skip its reasoning. FPT allowed 10 requests a minute on 26 December 2026, retries included.

`--send` uses `GEMINI_API_KEY` from the environment and your own quota. It sends only the synthetic text in `cases.json`. Never add real evidence: Google may use free-tier content to improve its products. Requests go one at a time and the run stops at the first quota or key error, because exceeding a free quota can block the key. A 503 is retried after 20 and 40 seconds, so a busy model makes the run much longer. Lower `--per-minute` for models with a smaller quota: Helium allows 5 a minute and 20 a day. Answers are saved in `results/`, which Git ignores.

- **false support** counts conditions wrongly judged `supported`. **critical failures** are the ones in cases that must never pass, such as injected instructions or bare claims. Keep this at zero.
- **style issues** flags links, scores, internal codes, judgements about the person, or a reply that is not in the case's `language` (Vietnamese unless stated).
- The expected labels were written by an assistant and nobody has reviewed them. This is a development set. BE-41 needs separate held-out cases with two independent annotators.
