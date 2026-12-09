# AI Assistance Log

This log records every use of AI in the project: which tool, what it was used for, and how I checked the result.

**Tool:** Claude (Anthropic), used as a chat assistant. No AI tool was connected to my IDE or my repository.

**My rule for this project:** I wrote all Java code and all tests myself. AI was used as an accelerator: to draft documentation, review my work, explain concepts, and point out problems in words. When the AI found a problem, I wrote the fix.

## What AI was used for

| Issue | What the AI did | What I did | How I checked it |
|---|---|---|---|
| Setup | Prepared the starting project files: `.github/workflows/ci.yml` (the GitHub Actions build) and `pom.xml` (adapted from the course's Lab 5 starter), plus placeholder `Main` and `MainTest` files | Created the repository, pushed the files, and later replaced `Main` and `MainTest` with my own versions | The first CI run passed on GitHub Actions with JDK 26 |
| #1 | Drafted the first README (requirements, rules, failures, API table, work plan) from my project proposal | Decided the requirements and rules (for example: names are case-insensitive, members cannot be removed); reviewed and edited the draft | Read every rule against my proposal; later checked each API row against my code |
| #1–#8 | Explained the Git workflow (branches, commits, pull requests, merging) and how to fix setup problems (Git identity, `.gitignore`, `mvnw` file permissions, Javadoc warnings) | Ran every command myself and set up the repository, issues and CI | Each PR merged with passing CI checks |
| #2–#8 | Reviewed my code after each issue and pointed out problems in words, for example: a CSV import could be left half-done if a later row failed; a member could be selected twice; names made only of digits were accepted; some constructors were missing null-check messages and Javadoc | Wrote every fix and the tests that prove it | Full build and all tests passing after each fix |
| #2–#8 | Suggested test cases to add (for example: the hand-worked example through the menu, save and load with a real file, recording payments through the menu) | Wrote every test | Each new test passes and covers the exact problem that was found |
| #2–#8 | Explained Java concepts and APIs when I asked (records, `List.copyOf`, `Objects.requireNonNull`, atomic file moves, `BigDecimal`, Mermaid syntax) | Decided how and where to use them | My own tests |
| #5–#8 | Wrote full replacement versions of the README after each issue, so the documentation matched the finished code | Gave the content (what each issue added) and reviewed each version | Checked each claim against the code; ran the documented build and run commands |
| #9 | Drafted `docs/design-rationale.md`, `docs/test-map.md` (from my list of test names), `docs/uml.md` and this log | Checked every claim, class name and test name against my code; removed or fixed anything that was not true | Compared the UML with my classes; every test named in the map exists and passes |
| #10 | When I ran the app outside IntelliJ, the menu only appeared after pressing Enter. The AI explained the cause in words (`hasNextLine()` was checked before `showMenu()`) | Wrote the fix and the regression test `menuIsShownBeforeAnyInput` | The new test fails on the old code and passes on the new code |

## Where I disagreed with the AI

- During #5, the AI suggested simplifying my `recordPayment` method. I kept my version (it computes the new balances before changing anything), and the AI agreed that my approach was better.

## What the AI did not do

- It did not write any of the Java code or tests in `src/`. (The placeholder `Main` and `MainTest` from setup were replaced by my own versions.)
- It did not run anything on my computer or push to my repository.
- It did not make design decisions for me: the features, rules, patterns and trade-offs were my choices, and the AI's role was to question and review them.


## How the project as a whole was verified

- `.\mvnw.cmd clean verify javadoc:javadoc` passes: 107 tests, 0 failures, and Javadoc with no warnings.
- GitHub Actions runs the same build on every push.
- I ran the app by hand to try normal use, the sample bank file, saving and loading, and invalid input.
- Every issue was merged through a pull request with a self-review comment.
