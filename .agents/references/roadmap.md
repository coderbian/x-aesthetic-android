# Roadmap and documentation sync

`TODO.md` is the phase and progress tracker.

Before features, refactors, non-trivial fixes, or UI work:

1. Read `TODO.md`.
2. Name the matching phase and checklist item in the plan.
3. If no item fits, get agreement before expanding scope.
4. Do not begin work solely from a screenshot or idea unless it maps to a TODO
   item.

After implementation, mark completed work `[x]`, partial work `[~]`, and keep
pending work `[ ]`. Mention updated TODO items in the handoff.

Do not add, remove, reorder, or rename phases silently. Typos or wording that
directly reflects approved work are the exception.

Update documentation only when behavior changes:

| Change | Update |
| --- | --- |
| Setup or run instructions | `README.md` |
| Layer flow or architecture | `docs/ANDROID_ARCHITECTURE.md` |
| Migration assumptions | `docs/MIGRATION_PLAN.md` |
| Design tokens, themes, screenshot interpretation | `docs/DESIGN.md` |
| API contract or payload behavior | Relevant file under `docs/` |
