# Shared catalog drafts

One file per criterion. Each file is a ready request body for `POST /catalog/criteria` in the [catalog contract](../contracts/uc07-catalog/README.md). 

**Every file is an unreviewed draft written by an assistant.** Do not publish one before a real person has reviewed it, as [FR15-AC02](../docs/requirements/functional/fr15.md) requires. Sources, wording rules and the review sheet are in [RP18](../report/research/rp18-catalog-criteria.md) (Vietnamese).

## Review and publish

`publish.py` signs in, shows each draft in full and publishes only the ones the reviewer approves by typing. The approval is stored under that account, so the person who really reviewed the text must run it.

```bash
python catalog/publish.py
```

Khánh is the reviewer and already has the role on the live site. Any other account needs the operator role, which an administrator grants in the database:

```sql
update account set operator = true where email = 'reviewer@example.test';
```

Published text can never be edited. Correct a mistake with a new version.

## Check a change

After changing a file, check the trial cases:

```bash
python evaluation/assessment/run.py --check --cases catalog-cases.json
```
