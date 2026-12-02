// The figures the mockups show, as ui.PagePictures drew them on main at 1ab71eed3 (0.9.253), 2026-12-02: the big city is the playtest
// at month 2,406 (1 June 2100), the young town slot 1's copy at month 115 (1 July 1909). The transcripts are ../figures-*.md.

/** The big city's Policy hub (pictures 103 and 104-127). */
const FIG = {
  food: { short: '59.1%', sub: '52.2% cannot afford one · 6.9% met empty shelves', dial: '0%' },
  pension: { seniors: '6,651', sub: 'a pensioner household eats out of savings: $478k drawn this month', dial: '0%' },
  research: { sub: 'the city has built no school; nothing is in reach in any field · 102 finds came from abroad' },
  tax: { st: '22.6% of a year\'s GDP · profit 47%, sales 24%, wage 16%, property 13%',
    parts: [[.47, '#5aa9ff'], [.24, '#7fbfff'], [.16, '#a9d1ff'], [.13, '#5f7189']] },
  ground: { free: '1.4 km² free' },
  recent: [['m1,768', 'Bought reserves for $1.6B'], ['m1,742', 'Bought reserves for $162M'], ['m1,741', 'Bought reserves for $1.02B']],
};
