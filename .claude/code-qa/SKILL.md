---
name: code-qa
description: Answer questions about this codebase and save each approved answer to a per-commit file in docs/q-and-a/ for later review. Use when the user runs /code-qa, asks to start a Q&A session, or asks to save or log an explanation of the code. Keep using it for every later question in that session until the user ends it.
---

# Code Q&A

The user asks questions about the code to learn it, and wants to review the answers later. Answer first. Save to `docs/q-and-a/` only after the user approves, so the folder holds only answers they accepted.

If this skill was started with a question, answer it. If not, tell the user in one short line that you are ready for questions.

## Answer the question

1. Read the relevant code before you answer. Do not answer from memory, because the code may have changed.
2. Start the reply with a short code snippet for the question, because the reader needs to see the code before the explanation. Copy it from the real code, keep it to the lines that matter (about 15 lines at most), and put its `path/to/File.java:start-end` location above it. Mark any lines you skip with a `// ...` comment. If no code relates to the question, say so instead of inventing a snippet.
3. Explain the reason behind the code, not only what it does. Use short examples or tables when they make the idea clearer.
4. Point to code as `path/to/File.java:line`.
5. Say clearly when you did not check something.
6. Use simple language: short sentences, common words, active voice, and no idioms.

Do not change any code or Q&A file while answering. If the user asks for a code change, make it as a normal task, outside this Q&A flow.

## Wait for the user's response

The question and all its follow-ups form one **thread**. Do not write anything yet, and do not ask for approval after each answer. The user's next message decides what happens:

| The user's message | What to do |
|---|---|
| Approves, such as "approve", "ok", "good", "looks good", or "save it" | Save the thread (see below) |
| Asks a follow-up, or says the answer is wrong or incomplete | Answer it. The thread stays open |
| Asks about an unrelated topic | Answer it as a new thread. End your reply by naming the open thread and asking whether to save or drop it |
| Says to drop it, or not to save it | Drop the thread and write nothing |

If you cannot tell whether a message is an approval, ask. A thanks alone, or a comment on the answer, is not an approval.

If several threads are open, an approval covers only the latest one, unless the user says otherwise.

## Save the approved thread

### 1. Write one combined answer

Combine all answers in the thread into one clear explanation. A reader who did not see the conversation must be able to follow it.

- Organize it by topic, not by the order of the questions.
- Remove repeated points.
- Keep all the important details, examples, and code references from each answer.
- Move the code snippets out of the answer and place each one right after the question it belongs to. Keep only one copy of a snippet that appeared more than once. The answer can refer to a snippet by its file and line.
- When a follow-up corrected an earlier answer, write only the correct version.
- Do not add new claims. The user approved what they saw, and they will not see this version before you save it.

### 2. Find the file for the current commit

Each commit has its own file, named `docs/q-and-a/<YYYYMMDD-HHMMSS>-<hash>.md`. The timestamp is the commit time in UTC, so the files sort from oldest to newest by name.

Run this from the repository root. It creates the file if it is missing, then prints the file path and the number of entries in it. The file can hold many entries, so do not read all of it.

```bash
pathspec=(-- . ':(exclude)docs/q-and-a')
name=$(TZ=UTC git log -1 --date=format-local:%Y%m%d-%H%M%S --format='%cd-%h' "${pathspec[@]}")
file="docs/q-and-a/$name.md"
mkdir -p docs/q-and-a
test -f "$file" || printf '# Q&A for commit `%s`\n\n%s\n\nThese answers describe the code at this commit. The code may have changed since then.\n' "${name##*-}" "$(git log -1 --format=%s "${pathspec[@]}")" > "$file"
echo "$file"
grep -c '^<summary><strong>Q' "$file" || true
```

The command skips commits that only change `docs/q-and-a/`. Those commits do not change the code, so committing the Q&A files does not start a new file.

The hash at the end of the file name is the commit hash for the entry. The next entry number is the count plus one. Numbers restart at Q1 in each file.

Then check the commit against the answer:

- If a new commit or code change happened during the thread, first check that the answer still matches the code.
- Check the files that the answer depends on:

  ```bash
  git status --porcelain -- <files>
  ```

  If any have uncommitted changes, add this after the hash in the entry: `(with uncommitted changes in <files>)`.

### 3. Append the entry

Add it to the end of the file with a shell append, so you do not need to read the file. Use the path that step 2 printed. The quoted delimiter stops the shell from changing `$` and backticks in the text.

````bash
cat >> docs/q-and-a/20261031-151414-5f5523a.md <<'QA_ENTRY_END'

<details>
<summary><strong>Q3.</strong> Why do you insert before checking email and ID?</summary>

**Commit:** `5f5523a`  
**Date:** 2026-11-04

**Question:** Why do you insert before checking email and ID?

`src/main/java/com/hcmute/dsc/managementservice/account/service/AccountService.java:39-41`

```java
if (accountRepository.insertIfAbsent(account, clock.instant())) {
    return;
}
```

**Follow-up:** What happens if two requests use the same email?

`src/main/java/com/hcmute/dsc/managementservice/account/repository/AccountRepositoryCustomImpl.java:30-31`

```sql
ON CONFLICT DO NOTHING
RETURNING id
```

**Answer**

The combined answer goes here.

</details>
QA_ENTRY_END
````

Follow these rules, because small mistakes here break how the entry displays:

- **Summary line:** use the first question, and shorten it if it is long. Keep it on one line, because the numbering command in step 2 and the reader both depend on it.
- **Blank lines:** keep the blank line after `</summary>` and before `</details>`. Without them, GitHub does not format the Markdown inside the entry.
- **Line break in the metadata:** end the `**Commit:**` line with two spaces, so the date appears on its own line.
- **Questions:** use the user's own words. Remove the `**Follow-up:**` part if there were no follow-ups, and repeat it for each one if there were several.
- **Code snippets:** place each snippet right after its question, before the answer. A follow-up that adds no new code needs no snippet. Use a fenced code block with a language name, with a blank line before and after it. Check that the snippet and its line numbers match the commit in the entry.
- **Headings:** use bold text instead of `#` headings in the answer, so entries do not add to the page outline.
- **Special characters:** in the summary line, write code with `<code>` tags and write `<` as `&lt;`. In the answer, put anything with angle brackets, such as `List<String>`, in backticks. Otherwise it is treated as HTML and disappears.

### 4. Confirm

Tell the user in one line that you saved the entry, with its file path and entry number. Do not repeat the answer. Do not commit the file unless the user asks.
