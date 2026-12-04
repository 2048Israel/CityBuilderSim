# CFW1 - the care-fee waiver, a policy

Jerus, 2026-12-04 about 08:55, asked by the desk chat "Should it queue the care-fee waiver, or keep
things as they are?": "yes a policy".

Today `affordCare` charges what fits after eating. So a household with no income (EI run out, or
lost its home) goes without ordinary care. MED2's HealthCheck carves that cell out of its
"nobody priced out in a rich city" law (docs/queue/MED2-notes.md, REV-MED2's model gap). Most real
systems pair fees with means-tested cover (Medicaid; social assistance on a free public system).

What to build (the shape is the builder's, within this):

- **A lever on the Policy screen.** The player sets it; it is not a fixed rule. At least on or off.
  A coverage choice is welcome: no income only, or below a means test, like the hungry's food
  assistance. It lives where UX23 puts the services' levers. If UX23 has not landed, it goes beside
  today's health levers.
- **The city pays the waived fees.** The cost shows where the lever is set, as the other levers'
  previews do (`PolicyPreview`). The money audit is exact to the cent.
- **The default.** The desk chat suggests on, since most real systems cover them; the builder decides
  and says why in the notes. With the lever off, the month runs exactly as today. If the default is
  on, the trace moves and an 80 is owed. If the default is off, prove the trace byte-identical.
- **A saved setting.** Save it with SaveFileCheck. An old save reads the default, with no bump unless
  an old save would read wrongly.
- **HealthCheck asserts both settings.** On, the waived cell is cared for and the fees are paid by the
  city, so MED2's carve-out goes. Off, the carve-out stands as today. Show each red by mutation.

Money moves through a new path and a save changes, so a stranger reviews it at "mends at".
