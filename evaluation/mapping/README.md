# Mapping instruction trials

Synthetic cases for the draft [mapping instruction](instruction.txt). Background and open decisions: [RP19](../../report/research/rp19-mapping-instruction.md) (Vietnamese). Nam approved the approach on 28 December 2026. The backend sends the same instruction, and a test keeps the two files equal.

```bash
python run.py --check                 # validate labels and scoring, no network
python run.py --show --case M08       # print what the model would receive
python run.py --send                  # 26 requests to DeepSeek-V4.1-Flash, four at a time
python run.py --send --model gemini-helium --level medium --parallel 1 --per-minute 4 --case M01
```

The script reuses the providers, keys and limits of the [assessment trials](../assessment/README.md). Send only the synthetic text in `cases.json`. Answers are saved in `results/`, which Git ignores.

- Evidence is split by line and then by sentence, as the backend does in `Sentences`. The splitter lives in `../assessment/run.py`.
- **precision** and **recall** count pairs of one sentence and one condition. `allowed` pairs count neither way.
- **critical failures** are cases such as keywords, bare claims or injected instructions that received any wrong link. Keep this at zero.
- **passages off target** contain no expected or allowed sentence at all.
- The labels were written by an assistant and nobody has reviewed them. This is a development set.
