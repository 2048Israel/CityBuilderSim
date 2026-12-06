# PPF1 — PagePictures on the box: account for renderer failures per page

Found finishing UX23. Diagnose the Monocle capture path; no product redesign,
model or save change. Native Windows pictures remain the trailer record.

The four box picture7 walks on main d76c762e4 and branch 831d1d18e all exit 0
and write 214 PNGs, while logging 817 `BufferOverflowException` occurrences:
main young/big 195/168, branch young/big 236/218. Ninety are thread-headlined
`Framebuffer.composePixels` failures and 727 are `UploadingPainter` failures.
Every log has another painter failure after its final picture-count line.
See [the captured contexts and hashes](UX23/picture-box-finding.tsv).

The requested page families were Policy, History, Rankings, the city, Alerts,
Construction, the map, the opening and home, at months 117 and 2406. Logs have
no per-page markers or PNG names, so the failures cannot honestly be assigned
to individual screens. Add page/file context and account for work still on
the render thread after capture before diagnosing the offending dimensions
or lifecycle. An exit code and image count alone do not prove a clean walk.

Reproduce the native failure, repair its cause, and require the same four
walks to finish without renderer faults. Preserve original-size images,
whole-scroll companions, real page navigation and native workload. Do not
silence exceptions or declare a capture successful before queued rendering
is accounted for. Native Windows control walks are clean and must stay so.

Expected files: `ui/PagePictures.java` and its capture/box driver as the
diagnosis proves necessary; JavaFX/Monocle setup only with measured evidence.
Keep this separate from the UI batch and from unrelated page repairs.

End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f. Other sessions and a tray program called MemWatch run on this PC and must survive.
