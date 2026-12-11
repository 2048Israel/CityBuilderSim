# Rebuild and publish ME2

`edit.py` and its HTML/JSON fragments update ME1's Version 22. They never edit
the generated `docs/manual.*` files and never access the network. Run from the
repository root with standard-library Python:

```
python docs/queue/ME2/edit.py docs/manual.html target/ME2/rebuild --self-test
```

After publication, `docs/manual.html` contains ME2. Recover the frozen input
from git first (these redirections are Git Bash commands, not PowerShell):

```bash
mkdir -p target/ME2
git show 48ed06530:docs/manual.html > target/ME2/manual-before.html
python docs/queue/ME2/edit.py target/ME2/manual-before.html target/ME2/rebuild --self-test
```

The input must be the UTF-8 LF standalone page produced by
`tools.ManualToMarkdown --wrap`, SHA256
`4c9e70845d42ea4a36b718bdb2140d59c7d73b1e2ad315704262eeb95d22aca7`.
No changed anchor is accepted unless it occurs exactly once. A different live
page requires a fresh review and update of the fragments before publication.

The script emits `manual.publish.html` (the Artifact payload),
`manual.checked.html` (the same page with the known standalone wrapper), and
`checks.json` (sizes, hashes and structural results). The committed copies are
under this directory. Rebuilding must compare byte for byte with both HTML
outputs; hashes and byte counts are in `checks.json`. The nine negative controls
must fail: missing/duplicate anchors, a dead link, an unbalanced added tag, a new
character, contents/separator/section disorder, and a changed source.

For the Claude publication step:

1. Read every line of the live Artifact with its Artifact tool. The repository
   input is ME1 Version 22, `1794279014-df0c`. Pull the live version to scratch;
   never use a browser or Computer Use. If it differs, stop for reconciliation.
2. Run ManualToMarkdown's `--wrap` on that pull to a scratch input, checking
   committed memory immediately before every JVM and starting none above 85%.
   Use the required Earth/world data properties for worktree commands.
3. Rebuild from that input with the script. Compare the rebuilt outputs against
   the two committed HTML files byte for byte, not just rendered appearance.
4. Publish `manual.publish.html` in place to the existing Artifact
   `BkBAN1RDiQTpCj79WPbpCp`. Keep its URL. Record the returned version id.
5. Pull the published bytes and run the two documented commands in order:

   ```
   java -cp target/classes ham.citybuildersim.tools.ManualToMarkdown --wrap PULLED_PAGE docs/manual.html
   java -cp target/classes ham.citybuildersim.tools.ManualToMarkdown docs/manual.html docs/manual.md
   ```

6. Compare `docs/manual.html` byte for byte with `manual.checked.html`, then
   commit both generated manual files on `batch/ME2`. Return the new Artifact
   version, publish size and comparison results to the orchestrator/ME2.

ME2 then completes its notes and untagged ship file. The historical masthead
remains dated as before; the new footer states the precise scope of this edition.

End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f. Other sessions and a tray program called MemWatch run on this PC and must survive. Every helper brief you write carries this rule word for word.
