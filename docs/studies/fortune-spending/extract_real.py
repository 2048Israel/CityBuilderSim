"""Extract BEA NIPA 2.5.5's 2025 column from the cited FRED table copy.

Download the HTML to a scratch path first; this program never executes it.
Usage: python -I extract_real.py downloaded.html output.csv
"""
import csv
import hashlib
from html.parser import HTMLParser
from pathlib import Path
import re
import sys


class Table(HTMLParser):
    def __init__(self):
        super().__init__()
        self.row = []
        self.cell = None
        self.rows = []

    def handle_starttag(self, tag, attrs):
        if tag == 'tr':
            self.row = []
        if tag in ('th', 'td'):
            self.cell = []

    def handle_data(self, data):
        if self.cell is not None:
            self.cell.append(data)

    def handle_endtag(self, tag):
        if tag in ('th', 'td') and self.cell is not None:
            self.row.append(' '.join(''.join(self.cell).split()))
            self.cell = None
        if tag == 'tr':
            line = next((i for i, x in enumerate(self.row) if re.fullmatch(r'line \d+', x)), None)
            if line is not None:
                values = self.row[line:]
                self.rows.append((int(values[0].split()[1]), values[1], float(values[2].replace(',', ''))))


raw = Path(sys.argv[1]).read_bytes()
parser = Table()
parser.feed(raw.decode('utf-8'))
assert [r[0] for r in parser.rows] == list(range(1, 135)), 'function lines moved or are incomplete'
assert parser.rows[0][2] == 20870.150, 'BEA vintage moved: review the new values explicitly'
with Path(sys.argv[2]).open('w', encoding='utf-8', newline='') as out:
    writer = csv.writer(out, lineterminator='\n')
    writer.writerow(('line', 'function', '2025_billions_usd'))
    writer.writerows(parser.rows)
print('HTML sha256', hashlib.sha256(raw).hexdigest())
