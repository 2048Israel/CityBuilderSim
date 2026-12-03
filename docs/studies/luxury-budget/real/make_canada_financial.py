"""Extract dated household financial NW/GDP from pinned Statistics Canada tables.

Source: Statistics Canada, tables 36-10-0580-01 and 36-10-0104-01,
downloaded 2026-12-02. See sources.md; no endorsement is implied.
Pass the two original ZIP files and an explicit output CSV path.
"""
import argparse
import csv
from decimal import Decimal
import hashlib
import io
from pathlib import Path
import zipfile


PINS = {
    "36100580": "f271d808d119cef5393151dd13aae6fda3e528ebc07d9fb0bf8585252b45627c",
    "36100104": "1a532fb328b3e91b0a3197ba713455d6a23484219a9fb50e7d203b1498fbae6f",
}


def rows(path, table):
    if hashlib.sha256(path.read_bytes()).hexdigest() != PINS[table]:
        raise ValueError("Source ZIP is not the documented 2026-12-02 vintage: " + table)
    with zipfile.ZipFile(path) as archive, archive.open(table + ".csv") as raw:
        yield from csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig", newline=""))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("balance_zip", type=Path)
    parser.add_argument("gdp_zip", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    stocks, flows = {}, {"2022": {}, "2025": {}}
    categories = {"Total financial assets", "Total financial liabilities", "Net financial assets"}
    for row in rows(args.balance_zip, "36100580"):
        period = row["REF_DATE"]
        if (period in ("2022-10", "2025-10") and row["Sectors"] == "Households"
                and row["Valuation"] == "Market value" and row["Categories"] in categories):
            assert row["UOM"] == "Dollars" and row["SCALAR_FACTOR"] == "millions"
            key = (period[:4], row["Categories"])
            assert key not in stocks
            stocks[key] = Decimal(row["VALUE"])
    for row in rows(args.gdp_zip, "36100104"):
        year = row["REF_DATE"][:4]
        if (year in flows and row["Prices"] == "Current prices"
                and row["Seasonal adjustment"] == "Unadjusted"
                and row["Estimates"] == "Gross domestic product at market prices"):
            assert row["UOM"] == "Dollars" and row["SCALAR_FACTOR"] == "millions"
            assert row["REF_DATE"] not in flows[year]
            flows[year][row["REF_DATE"]] = Decimal(row["VALUE"])
    with args.output.open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output, lineterminator="\n")
        writer.writerow(["year", "stock_basis", "financial_assets_million_CAD",
                         "financial_liabilities_million_CAD", "net_financial_assets_million_CAD",
                         "annual_nominal_GDP_million_CAD", "financial_NW_over_GDP_years_derived"])
        for year in ("2022", "2025"):
            assets = stocks[(year, "Total financial assets")]
            liabilities = stocks[(year, "Total financial liabilities")]
            net = stocks[(year, "Net financial assets")]
            assert assets - liabilities == net
            assert set(flows[year]) == {year + "-" + q for q in ("01", "04", "07", "10")}
            gdp = sum(flows[year].values())
            writer.writerow([year, "year-end household sector; market value", assets,
                             liabilities, net, gdp, format(net / gdp, ".9f")])


if __name__ == "__main__":
    main()
