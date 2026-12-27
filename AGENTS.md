# Agent and contributor workflow

This repository tracks MVP work as [GitHub issues](https://github.com/joasdavid/Basket/issues) with native **status** values (`Backlog`, `In progress`, `Done`, …). Status changes are applied by GitHub Actions, not by editing issues from a local token or agent integration.

## Ticket lifecycle

1. **Pick up** a specific issue (start from that issue in Cursor or keep its number in scope).
2. **Branch** using `feature/{issueNumber}-short-slug` when possible (for example `feature/2-create-items`). Cursor Cloud Agents may use `cursor/{slug}-0993`; the PR body must still link the issue (see below).
3. **Open a draft pull request** early with a body line such as `Fixes #N` (or legacy `ticket: #N`). Opening the PR moves the issue to **In progress**.
4. **Implement** the ticket; keep the same `Fixes #N` line in the final PR description.
5. **Merge** the PR. The workflow sets the issue to **Done** and closes it as completed.

Do not rely on `gh issue edit` or REST issue updates from the agent environment for status—the integration token typically cannot write issues. Actions handle pickup and completion.

## Commits ([Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/))

Each commit message uses:

```text
<type>(<optional scope>): <description>

[optional body]

[optional footer(s)]
```

- **type:** `feat` (new behaviour), `fix` (bug fix), or common chores: `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`.
- **scope:** optional area, e.g. `android`, `list`, `stores`.
- **description:** short, imperative, lowercase (no period at the end).
- **breaking change:** `feat!:` / `fix!:` in the subject, or a `BREAKING CHANGE:` footer.

Examples:

```text
feat(android): add compose screen for creating items
fix(list): preserve order after drag reorder
docs: describe ticket lifecycle in AGENTS.md
```

Use one logical change per commit when practical.

## Pull requests

Match the same pattern in the **PR title** so a squash merge stays conventional (GitHub uses the PR title as the default squash commit).

Fill in [.github/pull_request_template.md](.github/pull_request_template.md): summary, `Fixes #N`, and test plan before marking ready to merge.

## Parsing rules (automation)

Workflows read issue numbers from:

- Branch: `feature/{n}-...`
- PR title or body: `Fixes #n`, `Closes #n`, `Resolves #n`, or `ticket: #n` (case insensitive)

The pull request’s own number is never treated as an issue number.

## Manual verification

After changing workflows, you can sanity-check issue [#2](https://github.com/joasdavid/Basket/issues/2) without shipping feature code:

1. Push a branch `feature/2-test-pickup` and open a **draft** PR whose body contains `Fixes #2`.
2. Confirm issue #2 status becomes **In progress** and stays open.
3. Merge the PR and confirm issue #2 is **Done** and closed.

Close the PR without merging to confirm the issue is not marked Done.