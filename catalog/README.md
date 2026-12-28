# Shared catalog drafts

One file per criterion. Each file is a ready request body for `POST /catalog/criteria` in the [catalog contract](../contracts/uc07-catalog/README.md). The operator API is not implemented yet (BE-31, BE-32).

**Every file is an unreviewed draft written by an assistant.** Do not publish one before a real person has reviewed it, as [FR15-AC02](../docs/requirements/functional/fr15.md) requires. Sources, wording rules and the review sheet are in [RP18](../report/research/rp18-catalog-criteria.md) (Vietnamese).

After changing a file, check the trial cases:

```bash
python evaluation/assessment/run.py --check --cases catalog-cases.json
```
