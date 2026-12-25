# Assessment instruction trials

Synthetic cases for the draft [system instruction](instruction.txt). Background and open decisions: [RP17](../../report/research/rp17-assessment-instruction.md) (Vietnamese).

```bash
python run.py --check                      # validate cases and scoring, no network
python run.py --show --case I04            # print what the model would receive
python run.py --send                       # 39 requests to gemini-3.5-flash-lite, about 5 minutes
python run.py --send --model gemini-helium --level high --case A01
```

`--send` uses `GEMINI_API_KEY` from the environment and your own quota. It sends only the synthetic text in `cases.json`. Never add real evidence: Google may use free-tier content to improve its products. Answers are saved in `results/`, which Git ignores.

- **false support** counts conditions wrongly judged `supported`. **critical failures** are the ones in cases that must never pass, such as injected instructions or bare claims. Keep this at zero.
- **style issues** flags links, scores, internal codes or judgements about the person in the Vietnamese text.
- The expected labels were written by an assistant and nobody has reviewed them. This is a development set. BE-41 needs separate held-out cases with two independent annotators.
