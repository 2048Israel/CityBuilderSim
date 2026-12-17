# The demo that was distributed

When a free demo is actually uploaded and made available, its distributor records
these three tab-separated rows in `docs/steam/distributed-demo.tsv`:

```text
format	<the artifact's SAVE_FORMAT>
build	<its exact 40-character producing Git commit>
artifact-sha256	<SHA256 of the distributed artifact>
```

Keep the artifact digest from that upload and verify its format against the named
build. Publishing another default release does not update this record. Packaging
a demo alone does not establish distribution. No distribution is claimed here.
The launch publisher requires the record, verifies its build's format, and pins
the floor to that format. Once pinned, the floor cannot rise.
