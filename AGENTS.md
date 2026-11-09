# AGENTS.md

Guidance for AI agents working in this repository. Read this before making
changes.

## Git

1. **Never commit, push, or alter git history.** Do not run `git commit`,
   `git push`, `git commit --amend`, `git rebase`, `git reset`, `git tag`
   (create/move/delete), `git filter-branch`, `git reflog expire`, force-push,
   or any other command that creates, rewrites, or removes commits, tags, or
   remote refs. Read-only git commands (`git status`, `git diff`, `git log`,
   `git show`, `git remote -v`) are fine.

2. **Always propose a commit message when finishing a unit of work.** Once a
   change is complete and verified, output a ready-to-use commit message in a
   code block. Use [Conventional Commits](https://www.conventionalcommits.org/):
   `<type>(<scope>): <imperative summary>`, terse and exact, with a body only
   when the *why* is not obvious. Do not run `git commit` yourself — wait for
   the maintainer to commit.

## Project context

- Lightweight, zero-bloat Java client for the Greek AADE myDATA REST API.
- **Target:** Java 17 (LTS) baseline, compiled with `--release 17`; also tested
  on 21 and 25. Records, sealed interfaces, `instanceof` pattern matching,
  `java.net.http.HttpClient`. Do not use APIs or language features newer than
  17 (e.g. `List.getFirst()`, pattern-matching `switch`, `HttpClient.close()`).
- **Dependencies:** JDK standard library only at runtime. No Jackson, Spring,
  Lombok, or third-party HTTP clients. New runtime dependencies require strong
  justification.
- **Design:** immutable models, fluent builders, sealed result types, typed
  exceptions. Standard SDK conventions (Stripe, Resilience4j).
- **Layout:** `io.github.marinosagap.aade.mydata.*`, with clear separation
  between API models, serialization, and HTTP transport. Thorough Javadoc.
  The Maven `groupId` matches the root package exactly — no mismatch.
- **Pacing:** work phase by phase; do not write the whole library at once.

## Branching

Trunk-based development. There is no permanent `develop` branch.

- `main` is always buildable (`mvn verify` green).
- One short-lived branch per unit of work, named by intent rather than phase
  number: `feat/http-transport`, `feat/invoice-models`, `docs/readme`.
- A branch lives days, not weeks. If it lives longer, it is really two tasks.
- Merge only when green — never merge a red build into `main`.
- Merge with a squash so `main` keeps one clean commit per feature.
- Phases are planning labels, not branches: one phase becomes one to three
  short-lived branches.

## Releases and tagging

Semantic Versioning. Development versions carry a `-SNAPSHOT` suffix, which
Sonatype Central rejects — snapshots are local-only.

Release steps (run by the maintainer, not by an agent):

1. `git switch main && git pull`, then create `release/<version>`.
2. Set the version in `pom.xml` from `X.Y.Z-SNAPSHOT` to `X.Y.Z`.
3. Move the `[Unreleased]` changelog entries under `[X.Y.Z] - YYYY-MM-DD`.
4. Commit (`chore(release): X.Y.Z`).
5. Annotated tag: `git tag -a vX.Y.Z -m "Release X.Y.Z"`.
6. `mvn -Prelease -DskipTests deploy` — signs and uploads to the Central Portal.
7. Publish the deployment in the Central Portal (manual while
   `autoPublish=false`).
8. Bump `main` to the next `X.Y.(Z+1)-SNAPSHOT`, commit.
9. Push `main` and the tag.

Rules and conventions:

- Tag format is `vX.Y.Z`, annotated, always matching the `pom.xml` version.
- A published tag and its Central artifacts are immutable — never move, delete,
  or force-push a tag, and never retag.
- Release only from a clean working tree.
- Git tag names use a consistent `v` prefix; do not mix styles.
- `groupId` (`io.github.marinosagap.aade.mydata`) is auto-verified by Central
  through the GitHub account; requiring a custom domain would need DNS
  verification instead.

