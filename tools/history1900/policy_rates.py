"""The eight central banks' policy rates before January 2000, as change lines, put in front of the table's own
January 2000 to December 2025 (src/main/resources/policy-rates.tsv; batch EP1b-A, call 8 of the 1900 study,
LC1's sources). Pure Python 3 standard library; run as `python -I policy_rates.py --cbpol ZIP --boc CSV
--table TSV [--out TSV]` (--out defaults to --table: the table is rewritten in place, its 2000-2025 lines kept).

WHY. The table began in January 2000; before it each bank ran the game's rule on the US CPI the stand-in
century gave every nation, so on Historical 1900-1999 the eight rates followed the Fed's at 0.995 to 1.000
(Jerus, 2026-12-13: "some other nations rates purely follow USA"). These are the banks' own rates where an
owner whose terms allow a sold game publishes them; before that, the study's gap rule (PolicyRates fills it).

SOURCES (docs/studies/licences.md, section 2):
  bis   the BIS's central bank policy rates (WS_CBPOL, monthly, end of period): the eight from the month each
        series begins (GBP, JPY, CHF 1946-01; EUR as Germany's 1948-07 to 1998-12 and the euro area's from
        1999-01; USD 1954-07; CAD 1960-07; AUD 1976-04; CNY 1996-01). Two of them are an overnight market
        rate, not a decision, in their first years, and are read as the month's mean of the BIS's daily series
        (an end-of-month overnight rate is noise; the US in December 1974: 3.87% on the last day, 8.53% over the
        month): USD's effective federal funds rate 1954-07 to 1985-12 and AUD's interbank cash rate 1976-04 to
        1990-01.
  boc   the Bank of Canada's Bank Rate (Valet V122530, monthly), March 1935 (the Bank opened on the 11th) to
        June 1960; the data came free from the Bank's website.
  hsus  the US Census Bureau's Historical Statistics of the United States, Colonial Times to 1970 (1975),
        series X 445 (prime commercial paper, 4-6 months, the year's average) 1900-1914, the US having no
        central bank before the Reserve Banks opened on 16 November 1914, and X 454-455 (the Federal Reserve
        Bank of New York's discount rate, the year's lowest and highest) from then to June 1954: one line a
        year at the middle of the two (est.), the highest in 1942-1946, when the lowest was the preferential
        0.5% on advances secured by short government paper. Public domain; read from census.gov's copy,
        transcribed in hsus-x445-x455.tsv beside this.
  pboc  the People's Bank of China's statutory lending rate to state industry (from 1985 its one-year
        working-capital, benchmark, lending rate) at each change from January 1950 to the BIS's January 1996
        (PBOC below): to 1981 the Fujian Provincial Gazetteer's Finance Annals (Fujian Local Chronicles
        Compilation Committee), part 4, chapter 4, section 1, the statutory rates "approved by the State Council
        or set by the People's Bank under its authority", tables 4-18 to 4-21 and the text between them
        (data.fjdsfzw.org.cn, pages 342-343 of its online edition); from 1982 the State Council's notices approving the Bank's reports
        as the Guangdong Provincial Government Gazette reprints them (1982 no. 1, Guofa [1981] 176: 7.20%
        from the first quarter of 1982; 1985 no. 5, Guofa [1985] 39: 7.92% from 1 April 1985; gd.gov.cn), the
        Bank's notices in the Hubei Provincial Government Gazette (1988 no. 10, pp. 34-35: 9% from 1 September
        1988; 1989 no. 6, p. 32: 11.34% from 1 February 1989; hubei.gov.cn), then the Bank's table (Fujian
        Statistical Yearbook 2011, table 10-8, "data provided by the People's Bank of China";
        tjj.fujian.gov.cn), whose first line, 1 January 1990, is the 11.34% already in force. A state organ's
        decisions and official documents (the PRC Copyright Law, article 5); twenty lines transcribed, the
        annals' figures and dates only, none of their text.
Before a bank's first line PolicyRates fills its months: CAD the US$'s, AUD the pound's, CNY the US$'s
(the study's call 8), every other bank its first line held (the gap rule; Banking and Monetary Statistics
1914-1941 has the Bank of England's, the Reichsbank's, the Bank of Japan's and the Swiss National Bank's
discount rates before 1946, but its only copy online is FRASER's, whose terms forbid a sold game).
"""
import argparse
import csv
import io
import zipfile

EIGHT = ['USD', 'EUR', 'JPY', 'GBP', 'CNY', 'CAD', 'AUD', 'CHF']
FIRST_YEAR, TABLE_YEAR = 1900, 2000
# The BIS's area for each money, and the months (inclusive, yyyy-mm) each area's monthly end-of-period series is read.
BIS = {'USD': [('US', '1954-07', '1999-12')], 'EUR': [('DE', '1948-07', '1998-12'), ('XM', '1999-01', '1999-12')],
       'JPY': [('JP', '1946-01', '1999-12')], 'GBP': [('GB', '1946-01', '1999-12')], 'CNY': [('CN', '1996-01', '1999-12')],
       'CAD': [('CA', '1960-07', '1999-12')], 'AUD': [('AU', '1976-04', '1999-12')], 'CHF': [('CH', '1946-01', '1999-12')]}
# Months read as the mean of the BIS's daily series, not its end of period: an overnight market rate, not a decision.
DAILY_MEAN = {'US': ('1954-07', '1985-12'), 'AU': ('1976-04', '1990-01')}
# Months the BIS leaves blank, and the rate the table's own reading gives them: Japan's zero-rate policy (the Bank's
# guidance of 12 February 1999, the call rate "as low as possible"; the BIS carries no figure from March 1999 until
# the table's own January 2000, which reads it 0).
BLANK = {'JP': ('1999-03', '1999-12', 0.0)}
# The yuan's own rate before the BIS's series: each change of the People's Bank of China's statutory lending rate to
# state industry (from 1985 its one-year working-capital rate) from the first the record gives, January 1950, to the
# BIS's first month. 1950 to 1981 are the Fujian Finance Annals' tables 4-18 to 4-21 (monthly per mille, times 1.2 for
# a year's percent; EP1b-A's review, delta 3): January 1950 the 180 per mille the annals' text gives state industry and
# commerce alike at the start of 1950 (table 4-18 has it for commerce, the industry cell blank); April 1950 the table
# gives state industry only as "the commercial loan's rate, reduced as fit", so the commercial loan's 42-72 is read,
# an upper bound; a range at its middle (1951-04 13.5-16.5, 1952-04 13.5-15, 1952-06 6-9, 1953-10 6-9.9, 1955-10
# 4.65-4.8); 6 from January 1958 (table 4-19) to October 1971, when it was cut to 4.2 (table 4-20; the text: held
# through 1966-1970); 6 again from 1982 (table 4-21). The 1982 change is the State Council's of the first quarter of
# 1982 (Guofa [1981] 176 gives the quarter, not the month: taken from January, the quarter's first; the annals' table
# puts its column in April). The BIS opens in January 1996 on the 12.06% in force since 1 July 1995, and the Bank's
# table's first line, 1 January 1990, is the 11.34% in force since 1 February 1989, so neither is a change (EP1b-A's
# review, finding 1 and delta 2). Before January 1950 a gap: no record found of the Central Bank of China's rates
# (1928-1949) or the People's Bank's of 1949, and PolicyRates fills the months with the US$'s.
PBOC = [('1950-01', 216.00), ('1950-04', 68.40), ('1950-10', 21.60), ('1951-04', 18.00), ('1952-04', 17.10),
        ('1952-06', 9.00), ('1953-10', 9.54), ('1955-10', 5.67), ('1958-01', 7.20), ('1971-10', 5.04),
        ('1982-01', 7.20), ('1985-04', 7.92), ('1988-09', 9.00), ('1989-02', 11.34), ('1990-04', 10.08),
        ('1990-08', 9.36), ('1991-04', 8.64), ('1993-05', 9.36), ('1993-07', 10.98), ('1995-07', 12.06)]


def months(first, last):
    y, m = int(first[:4]), int(first[5:])
    while (y, m) <= (int(last[:4]), int(last[5:])):
        yield '%04d-%02d' % (y, m)
        y, m = (y + 1, 1) if m == 12 else (y, m + 1)


def number(cell):
    """True when a cell holds a figure: the BIS writes NaN on days and months it has none."""
    return cell.strip() not in ('', 'NaN', 'nan')


def read_bis(path):
    """{area: {yyyy-mm: end of period}} and {area: {yyyy-mm: mean of the days}} for the areas named in BIS."""
    areas = {a for lines in BIS.values() for a, _, _ in lines}
    end, mean = {}, {}
    z = zipfile.ZipFile(path)
    with z.open(z.namelist()[0]) as f:
        rows = csv.reader(io.TextIOWrapper(f, encoding='utf-8'))
        head = next(rows)
        col = {h: i for i, h in enumerate(head)}
        for row in rows:
            area, freq = row[col['REF_AREA']], row[col['FREQ']]
            if area not in areas:
                continue
            if freq == 'M':
                end[area] = {h: float(row[i]) for i, h in enumerate(head) if len(h) == 7 and h[4] == '-' and h[:1].isdigit() and i < len(row) and number(row[i])}
            elif freq == 'D':
                sums = {}
                for i, h in enumerate(head):
                    if len(h) == 10 and h[:1].isdigit() and i < len(row) and number(row[i]):
                        s = sums.setdefault(h[:7], [0.0, 0])
                        s[0] += float(row[i])
                        s[1] += 1
                mean[area] = {k: v[0] / v[1] for k, v in sums.items()}
    return end, mean


def read_boc(path):
    """{yyyy-mm: Bank Rate} from the Valet CSV."""
    out, on = {}, False
    with open(path, encoding='utf-8-sig') as f:
        for row in csv.reader(f):
            if row[:1] == ['date']:
                on = True
                continue
            if on and len(row) == 2 and row[1]:
                out[row[0][:7]] = float(row[1])
    return out


def read_hsus(path):
    """{year: (commercial paper, discount low, discount high)}, None where the book has none."""
    out = {}
    with open(path, encoding='utf-8') as f:
        for line in f:
            if line.startswith('#') or line.startswith('year') or not line.strip():
                continue
            cells = line.rstrip('\n').split('\t')
            num = [float(c) if c.strip() else None for c in cells[1:4]]
            out[int(cells[0])] = tuple(num)
    return out


def monthly(args):
    """{code: {yyyy-mm: percent}} before January 2000, each bank from its first sourced month."""
    end, mean = read_bis(args.cbpol)
    boc, hsus = read_boc(args.boc), read_hsus(args.hsus)
    out = {code: {} for code in EIGHT}
    for code, spans in BIS.items():
        for area, first, last in spans:
            daily = DAILY_MEAN.get(area)
            for mo in months(first, last):
                v = mean[area].get(mo) if daily and daily[0] <= mo <= daily[1] else end[area].get(mo)
                blank = BLANK.get(area)
                if v is None and blank and blank[0] <= mo <= blank[1]:
                    v = blank[2]
                if v is None:
                    raise SystemExit('policy rates: the BIS has no %s for %s' % (area, mo))
                out[code][mo] = v
    for mo in months('1935-03', '1960-06'):
        out['CAD'][mo] = boc[mo]
    for i, (first, v) in enumerate(PBOC):
        until = PBOC[i + 1][0] if i + 1 < len(PBOC) else BIS['CNY'][0][1]
        for mo in months(first, until):
            if mo < until:
                out['CNY'][mo] = v
    for year in range(FIRST_YEAR, 1955):
        paper, low, high = hsus[year]
        for mo in months('%d-01' % year, '%d-12' % year):
            if mo >= '1954-07':
                break
            if mo < '1914-11':
                out['USD'][mo] = paper
            else:
                out['USD'][mo] = high if 1942 <= year <= 1946 else (low + high) / 2
    return out


def percent(x):
    """A rate as the table writes it: two places, or three for an eighth of a point (a midpoint of two discount rates, 5.875)."""
    if abs(x * 8 - round(x * 8)) < 1e-9 and abs(x * 100 - round(x * 100)) > 1e-9:
        return '%.3f' % x
    return '%.2f' % x


def lines(series):
    """Change lines (code, month, percent as percent() writes it), a line where the rate differs from the month before."""
    out = []
    for code in EIGHT:
        last = None
        for mo in sorted(series[code]):
            v = percent(series[code][mo])
            if v != last:
                out.append('%s\t%s\t%s' % (code, mo, v))
                last = v
    return out


HEADER = """# The eight central banks' policy rates, January 1900 to December 2025 (XR4; spec-exchange-rates 3.8, star 11;
# EP1b-A from 1900, the 1900 study's call 8).
# Each line is a change: the money, the month it took effect (a decision announced and in force in that month),
# and the rate after it, percent a year. A month's rate is the last change at or before it: the rate at the
# month's end, so two changes in one month leave the second. A money's first line is the first month its own
# bank's rate is sourced; before it PolicyRates fills the months: CAD the US$'s, AUD the pound's, CNY the US$'s
# (the study's call 8), every other bank its first line held (the gap rule, est.).
#
# January 2000 on: transcribed from each bank's announced decisions, as the BIS's central bank policy rates
# (CBPOL) carry them. Before January 2000: made by tools/history1900/policy_rates.py from the BIS's CBPOL
# (monthly, end of period; an overnight market rate as the month's mean of its days), the Bank of Canada's Bank
# Rate (Valet V122530; the data came free from the Bank's website) and the US Census Bureau's Historical
# Statistics of the United States, Colonial Times to 1970, series X 445 and X 454-455 (public domain), and the
# People's Bank of China's rates as the Fujian Provincial Gazetteer's Finance Annals tabulate them (1950-1981,
# tables 4-18 to 4-21), as the State Council's and the Bank's notices set them (the Guangdong and Hubei Provincial
# Government Gazettes, 1982-1989) and as the Bank's table gives them (Fujian Statistical Yearbook 2011, table 10-8).
# Readings:
#   USD  1900-01 to 1914-10 New York prime commercial paper, the year's average (no central bank; est.);
#        1914-11 to 1954-06 the Federal Reserve Bank of New York's discount rate, the middle of the year's lowest
#        and highest (est.; the highest in 1942-1946); 1954-07 to 1985-12 the effective federal funds rate, the
#        month's mean; from 1985-12-19 the Federal Reserve's federal funds target; a target range (since December
#        2008) at its midpoint.
#   EUR  1948-07 to 1998-12 Germany's: the Bank deutscher Laender's and the Bundesbank's discount rate to 1978,
#        the Lombard rate 1979-1984, the repo rate 1985-1998; from 1999 the ECB's main refinancing rate to December
#        2008; its deposit facility rate from January 2009, when the ECB's full allotment put the euro's overnight
#        rate at the deposit floor (EONIA, then the euro short-term rate).
#   JPY  1946-01 on the Bank of Japan's official discount rate, then its guidance for the overnight call rate (0
#        under the zero-rate and quantitative policies, 0.05 for "0 to 0.1%"); the rate on the policy-rate
#        balance, -0.1%, from February 2016 to March 2024. 1999-03 to 1999-12 is a gap the maker fills: the BIS
#        has no figure, and the 0 is the Bank's guidance of 12 February 1999, the call rate "as low as possible"
#        (it stood about 0.02-0.03%), not a sourced change.
#   GBP  1946-01 on the Bank of England's Bank Rate (Minimum Lending Rate 1972-1981, the Band 1 dealing rate
#        1981-1997, the repo rate 1997-2006).
#   CNY  1950-01 on the People's Bank of China's statutory lending rate to state industry (from 1985 its one-year
#        working-capital, benchmark, lending rate). 1950-01 to 1981-12 the Finance Annals' monthly per mille as a
#        year's percent (times 1.2), a range at its middle (est.): 216.00 in January 1950 (180 per mille, the annals'
#        figure for state industry and commerce at the start of 1950, the inflation's last months), 68.40 from
#        April 1950 (the state commercial loan's 42-72 per mille; state industry's own is given only as below it:
#        an upper bound, est.), 21.60 from October 1950, 18.00 from April 1951, 17.10 from April 1952, 9.00 from
#        June 1952, 9.54 from October 1953, 5.67 from October 1955, 7.20 from January 1958, 5.04 from October 1971;
#        7.20 from the first quarter of 1982 (Guofa [1981] 176 gives the quarter, not the month: the maker takes
#        January; the annals' table puts it in April), 7.92 from 1 April 1985 (Guofa [1985] 39), 9.00 from
#        1 September 1988 and 11.34 from 1 February 1989 (the Bank's notices), then each change of the Bank's own
#        table to 1995-12 (its first line, 1 January 1990, the 11.34 in force), then the BIS's; from August 2019 the
#        one-year loan prime rate. Before 1950-01 a gap: no record found of the Central Bank of China's rates
#        (1928-1949) or the People's Bank's of 1949, and the months follow the US$'s (PolicyRates' fill), not a
#        record.
#   CAD  1935-03 to 1994-05 the Bank of Canada's Bank Rate; then its target for the overnight rate.
#   AUD  1976-04 to 1990-01 the interbank overnight cash rate, the month's mean; then the Reserve Bank of
#        Australia's cash rate target.
#   CHF  1946-01 to 1999-12 the Swiss National Bank's discount rate; then its target for three-month franc Libor
#        (the range's middle, or the rate it said it aimed at) to June 2019, and its policy rate from then.
# code	month	rate
"""


def main():
    p = argparse.ArgumentParser()
    p.add_argument('--cbpol', required=True)
    p.add_argument('--boc', required=True)
    p.add_argument('--hsus', required=True)
    p.add_argument('--table', required=True)
    p.add_argument('--out')
    args = p.parse_args()
    with open(args.table, encoding='utf-8') as f:
        own = [l.rstrip('\n') for l in f if l.strip() and not l.startswith('#') and l.split('\t')[1] >= '%d-01' % TABLE_YEAR]
    before = lines(monthly(args))
    by_code = {code: [l for l in before if l.startswith(code + '\t')] + [l for l in own if l.startswith(code + '\t')] for code in EIGHT}
    with open(args.out or args.table, 'w', encoding='utf-8', newline='\n') as f:
        f.write(HEADER)
        for code in EIGHT:
            for l in by_code[code]:
                f.write(l + '\n')
    print('policy rates: %d lines before %d, %d from it' % (len(before), TABLE_YEAR, len(own)))


if __name__ == '__main__':
    main()
