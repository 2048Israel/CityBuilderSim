PASS: the frozen cellWidth inset calculation matches JavaFX 21 preferred-width semantics; no native 0.8 px overbudget was found.
Control.java:569-575 passes snappedTop/Right/Bottom/LeftInset to the skin; Region.java:944-952 snaps each inset with snapSpaceX/Y.
LabeledSkinBase.java:315-353 adds leftInset+rightInset once to raw Utils.computeTextWidth; TimeChart.textWidth likewise returns raw text bounds. Palette monoStrongFont(12) matches the chip monoSemiBold CSS.
Thus on the retained native 0.8 logical-pixel grid (1.25x), each 6 px chip inset is round(6*1.25)/1.25=6.4, total12.8; adding it is required, not double counting.
The native driver UXE3Pictures.java:24-26 explicitly prints each Label.prefWidth(-1), block.prefWidth(-1), and cell.prefWidth/minWidth(-1).
Native before/after both record AAA pref34.39999847412109, city credit pref42.17049789428711, blockPref42.17049789428711, cellPref=min60.8. The note dominates the chip; 42.1704979 is not the AAA text/chip width.
VBox.java:411-422 and Region.java:1936-1959 yield ceilGrid(42.1704979)+roundGrid(10)+roundGrid(8)=42.4+10.4+8=60.8, exactly matching the retained native minimum.
The two6 px inset snaps therefore neither inflate this cell to61.6 nor add any independent0.8 beyond its measured preferred width; the max is taken before the parent size snap.
Trace pair PASS: A5cd5e72ee6053c2f577425dfb34d27708dadc9dc and B a13d9a4b0c64479d67d7be5a0c0d4cf415c78057 both exit0 at2405 months; all eight raw CSV pairs match SHA256/size, firstDifference=-1.
Evidence: sizing-audit/native-rating-evidence.txt, retained drivers and JavaFX21 sources/source-receipt.txt; ../comparison.md, ../comparison.json, ../comparison.csv.
All owned jobs finished; source remains clean at frozen B. No source edits or trace reruns during this audit.
