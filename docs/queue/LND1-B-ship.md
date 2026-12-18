<!-- readiness: provisional -->
## changelog
### {next} — LND1-B, the land office on the main map — 2026-12-17, ready, see docs/queue/LND1-B-notes.md
Opening the Land office now turns free-pick buying tools on immediately over the main map beside the panel, removing the separate map page, hero canvas, numbered hatched offers, NEW tags, and every house comparison. Three "Pick it for me" quick picks offer compact patches of the cheapest dry land joined to the city, laid on the map to adjust before buying; room left is measured in buildable dry land area and share built, with detailed figures folded under "Prices and every number" and inline funding kept for BRW1. Map layers (Resources, Borders, Nations, Trade routes) move under the bottom-right layers button on every page, and the Land office follows the Few words rule.

## cost
model: surgical REV-LND1-B fixes only (Game.buyLandParcels draft hold during multi-parcel buys, LandMarket.holdDrafts, LandManager.getLinkedBuildableDrySqFt getter); LongPlaytest default trace byte-identical to origin/main (4,992,216 people at m2405); no save changes.
no new harness; LandCheck §33 and REV-LND1-B checks added across PanelPagesCheck, MapWaitCheck, MapHooksCheck, NeedsBarCheck, FundingPageCheck; tools/pick.sh reports ALL (327 harnesses) -> dry run on gatebox after REV-LND1-B round 2 SHIP.

## pending

## queued

## known-reds
