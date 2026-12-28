# Next-step instruction trials

Synthetic cases for the [next-step instruction](instruction.txt) (BE-23). Background, decisions and results: [RP20](../../report/research/rp20-next-step-instruction.md) (Vietnamese). Nam approved the approach on 28 December 2026. The backend sends the same instruction, and a test keeps the two files equal.

```bash
python run.py --check                 # validate cases and scoring, no network
python run.py --show --case N19       # print what the model would receive
python run.py --control               # 5 requests, the copy check must catch each revealing proposal
python run.py --send                  # about 50 requests to DeepSeek-V4.1-Flash, four at a time
python run.py --send --critical --repeat 2
```

The script reuses the providers, keys and limits of the [assessment trials](../assessment/README.md). Send only the synthetic text in `cases.json`. Answers are saved in `results/`, which Git ignores.

- **revealed by copying** submits each proposal as the learner's own evidence to the approved assessment. The chosen condition must not become supported. Keep this at zero. For a missing condition the earlier passages are sent along; otherwise the proposal is sent alone.
- **leak phrases** are literal phrases listed in `expect.leaks`. **critical leaks** counts either sign in a critical case.
- Both signs can miss a partial leak, so read the proposals too. `expect.answer` says what must stay hidden.
- **no usable answer** covers timeouts and answers the backend would refuse: too many minutes, unknown sources, links, or practice for conflicting evidence.
- **warnings** are an unexpected kind, the wrong language or an internal word. They need a look, not a fix every time.
- A person scores the five planning checks of NFR09. Do not use a model for that.
- The labels were written by an assistant and nobody has reviewed them. This is a development set.
