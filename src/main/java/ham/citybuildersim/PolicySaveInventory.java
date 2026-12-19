package ham.citybuildersim;

import static ham.citybuildersim.SaveFileCheck.PolicyDial.*;

import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Classifies the keys declared by DataSave and the leaves of its policy carriers.
 * A new field or mixed-array slot needs a replay or an explicit reason to exclude it.
 */
final class PolicySaveInventory {
    private final Map<String, Type> declared = new HashMap<>();
    private final Set<String> classified = new TreeSet<>();
    private final Set<String> unswept = new TreeSet<>();
    private final Set<Enum<?>> mapped = new LinkedHashSet<>();
    private final Set<Enum<?>> remaining;

    private PolicySaveInventory(Set<Enum<?>> remaining) {
        this.remaining = remaining;
        fields("", DataSave.class);
    }

    static void check(DataSave saved, Set<Enum<?>> remaining) {
        PolicySaveInventory inventory = new PolicySaveInventory(remaining);
        inventory.scalarDials();
        inventory.recordDials();
        inventory.arrayDials(saved);
        inventory.exclusions();
        inventory.report();
    }

    private void scalarDials() {
        replay("subsidisedSectors", SECTOR_SUPPORT, SECTOR_SUPPORT_KEYS);
        replay("policyRate", POLICY_RATE);
        replay("policyAutopilot", AUTOPILOT);
        replay("inflationTarget", INFLATION_TARGET);
        replay("policyStrictness", STRICTNESS);
        replay("policyAim", POLICY_AIM);
        replay("pegSpread", PEG_SPREAD);
        replay("rolloverMode", ROLLOVER_MODE);
        replay("rolloverCapMode", ROLLOVER_CAP);
        replay("rolloverCapValue", ROLLOVER_CAP);
        replay("landPaidFromVault", LAND_PAYMENT_SOURCE);
        replay("qeTargetShare", CENTRAL_BANK_HOLDINGS);
        replay("advancesCeilingMonths", CENTRAL_BANK_ADVANCES);
    }

    private void recordDials() {
        record("taxPayroll");
        replay("taxPayroll.total", CURRENCY_REFORM);
        replay("taxPayroll.staffed", CURRENCY_REFORM);

        record("research");
        replay("research.grants", RESEARCH_GRANT, RESEARCH_GRANT_KEYS);
        replay("research.prizes", RESEARCH_PRIZE, RESEARCH_PRIZE_KEYS);
        // Work in progress, discoveries, research posts and flows booked by the month.
        exclude("""
                research.posts research.piles research.found research.payroll research.costs research.pots
                research.labPiles research.cityShares research.labIdleMonths research.prizePaid
                research.researchers research.idle research.open research.labResearchers research.labsIdle
                """);

        record("sectorOffsets");
        replay("sectorOffsets.profit", PROFIT_OFFSET, PROFIT_OFFSET_KEYS);
        replay("sectorOffsets.sales", SALES_OFFSET, SALES_OFFSET_KEYS);
        replay("sectorOffsets.property", PROPERTY_OFFSET, PROPERTY_OFFSET_KEYS);
        exclude("sectorOffsets.sector"); // Row identity for the three offsets.

        record("fund");
        replay("fund.dial", FUND_PAY_IN);
        replay("fund.withdrawalSteps", FUND_DRAW);
        replay("fund.withdrawalRule", FUND_DRAW_RULE);
        replay("fund.rescue", RESCUE_MODE);
        // Fund books, individual orders and the case history of past rescue offers.
        exclude("""
                fund.cash fund.offerPending fund.offerMonth fund.declinedMonth fund.acceptedMonth
                fund.offersMade fund.offersAccepted fund.offersDeclined fund.rescueCost fund.resolutions
                fund.hand fund.posted fund.ledger fund.lastPayInMonth fund.transferYear fund.lastPayInYearSurplus
                fund.lastPayInFromSurplus fund.lastPayInFromCash fund.transfersThisYear fund.transferShortThisYear
                fund.life fund.month
                """);

        record("autoBuild");
        replay("autoBuild.on", AUTO_BUILD);
        replay("autoBuild.slack", BUILD_SLACK);
        replay("autoBuild.debtToGdp", BUILD_DEBT_LIMIT);
        replay("autoBuild.cashAnyway", BUILD_FROM_CASH);
        record("autoBuild.cap");
        replay("autoBuild.cap.mode", BUILD_CAP);
        replay("autoBuild.cap.value", BUILD_CAP);
        // Orders in flight, counters, spending and reasons from the last automatic pass.
        exclude("""
                autoBuild.log autoBuild.held autoBuild.lastPass autoBuild.orders autoBuild.buildings
                autoBuild.spent autoBuild.borrowed autoBuild.bonds autoBuild.paid autoBuild.landSqFt
                autoBuild.landSpent autoBuild.landOffers autoBuild.asks autoBuild.paybackHolds
                autoBuild.pendingUntil autoBuild.wiresPromised autoBuild.fundingHolds autoBuild.crewHolds
                """);

        record("zoning");
        replay("zoning.keptShare", FOREST_KEPT);
        replay("zoning.protectedShare", FOREST_PROTECTED);
        record("zoning.zones");
        replay("zoning.zones.sector", ZONE_REMOVAL, ZONE_REMOVAL_KEYS); // Removing the row removes its sector key.
        replay("zoning.zones.kind", ZONE_SIZE_UNIT, ZONE_UNIT_KEYS);
        replay("zoning.zones.size", ZONE_SIZE, ZONE_SIZE_KEYS);
        replay("zoning.zones.priceShare", ZONE_PRICE, ZONE_PRICE_KEYS);
        replay("zoning.zones.farmland", FARMLAND_RESERVE);
        // The last struck farmland price, land in use and clearings already made.
        exclude("""
                zoning.farmlandShare zoning.clearedSqFt zoning.clearedM3 zoning.salvageM3
                zoning.zones.usedSqFt zoning.zones.cityFarmSqFt
                """);

        record("reserve");
        replay("reserve.fill", OIL_RESERVE_FILL);
        replay("reserve.release", OIL_RESERVE_RELEASE);
        // Inventories and trade already booked or awaiting settlement.
        exclude("""
                reserve.tonnes reserve.cost reserve.boughtHome reserve.boughtHomeTonnes reserve.boughtAbroad
                reserve.boughtAbroadTonnes reserve.soldHome reserve.soldHomeTonnes reserve.soldAbroad
                reserve.soldAbroadTonnes reserve.settledImports reserve.settledExports reserve.settledBought reserve.settledSold
                """);
    }

    private void arrayDials(DataSave saved) {
        int bands = WageBand.values().length;
        int jobs = JobType.values().length;
        EducationType[] kinds = EducationType.values();
        int courseMonths = Arrays.stream(kinds).filter(EducationType::isAdult).mapToInt(EducationType::months).sum();

        Slots tax = slots("taxPolicyState", saved.getTaxPolicyState()); // TaxPolicy.getPolicyState()
        tax.exclude(1); // Legacy income rate mirrors the current rates below.
        tax.replay(PROPERTY_TAX);
        tax.replay(CPP);
        tax.replay(PENSION);
        tax.replay(bands, WAGE_OFFSET, WAGE_OFFSET_KEYS);
        tax.replay(EI_PREMIUM);
        tax.replay(EI_BENEFIT);
        tax.exclude(1); // Legacy grant share mirrors the current basis and amount below.
        tax.replay(FARMLAND_RELIEF);
        tax.replay(FARE);
        tax.replay(HEALTH_FEE);
        tax.replay(HEALTH_PREMIUM);
        tax.replay(STUDENT_GRANT_BASIS);
        tax.replay(STUDENT_GRANT_AMOUNT);
        tax.replay(STUDENT_LOAN_RATE);
        tax.exclude(1); // Legacy common tuition scale mirrors the current scales below.
        tax.replay(PROFIT_TAX, COMBINED_TAX);
        tax.replay(SALES_TAX, COMBINED_TAX);
        tax.replay(WAGE_TAX, WAGE_TAX_ZERO, COMBINED_TAX);
        for (EducationType kind : kinds) {
            if (kind == EducationType.NONE) continue;
            if (kind == EducationType.COLLEGE) tax.replay(ALL_TUITION, COLLEGE_TUITION, SCHOOL_TUITION_KEYS);
            else tax.replay(ALL_TUITION, SCHOOL_TUITION_KEYS);
        }
        tax.exclude(2); // Flags for the real grant and fare units.
        tax.replay(FOOD_ASSISTANCE);
        tax.replay(FUEL_DUTY);
        tax.replay(PORT_DUES);
        tax.replay(CAPITAL_GAINS_INCLUSION);
        tax.replay(CARE_FEE_WAIVER);

        Slots labour = slots("labour", saved.getLabour()); // LabourMarket.state()
        labour.exclude(1 + jobs); // Legacy floor mirror and the wage path by job.
        labour.replay(MINIMUM_WAGE);
        labour.replay(WAGE_FLOOR_ADJUSTMENT);
        labour.exclude(2 * bands + jobs + 1); // Tightness, multiples and living target.
        labour.replay(WAGE_FLOOR_INDEX);
        labour.replay(WAGE_TIE_SHARE);
        labour.exclude(4); // Last average and three local-money constants.

        Slots education = slots("education", saved.getEducation()); // Education.getState()
        education.replay(TUITION_SUBSIDY);
        education.exclude(bands + courseMonths); // Graduates and pupils in flight.
        education.exclude(4 + 4 * kinds.length + 1); // Books, enrolment, coverage and this month's graduates.

        foreignDials(slots("foreignAccounts", saved.getForeignAccounts()));
        Slots vault = slots("vaultFloor", saved.getVaultFloor());
        vault.replay(VAULT_FLOOR_MONTHS);
        vault.replay(VAULT_FLOOR_SHARE);
        vault.exclude(2); // Purchases this month and since founding.
        Slots money = slots("denomination", saved.getDenomination());
        money.replay(CURRENCY_REFORM);
        money.exclude(1); // Count of completed reforms.
        if (saved.getDenomination() != null && saved.getDenomination().length > 2) money.exclude(1); // Opening quote, fixed at founding (CUR2).

        ruleDials(slots("holdingsRules", saved.getHoldingsRules()), HoldingsRules.Dial.values());
        ruleDials(slots("bankRules", saved.getBankRules()), BankRules.Dial.values());
        ruleDials(slots("creditRules", saved.getCreditRules()), CreditRules.Dial.values());
    }

    private static void foreignDials(Slots fx) {
        // ForeignAccounts.toSaveArray() labels the save format's existing ranges.
        fx.excludeThrough(70); // Balances, past flows, rates and the simulated float path.
        fx.replay(CURRENCY_REGIME);
        fx.replay(EDGE_PAYER);
        fx.replay(BAND_CENTRE);
        fx.replay(BAND_CRAWL);
        fx.replay(BAND_WIDTH);
        fx.replay(PEG_PARITY);
        fx.excludeThrough(120); // Peg breaks, trades, world pressures, balances and last rates.
        fx.replay(RESERVE_MIX);
        fx.replay(8, RESERVE_SHARES); // The eight currencies; gold was appended later.
        fx.excludeThrough(147); // Trade shares, revaluation, interest and fading peg support.
        fx.replay(PEG_ANCHOR);
        fx.exclude(2); // Gold balance and last US$ price.
        fx.replay(RESERVE_SHARES); // Gold share.
        fx.replay(MINT_PRICE);
        fx.excludeThrough(159); // Struck mint rate, dated gold responses, peg break and foreign loan-package holdings.
    }

    private static void ruleDials(Slots slots, Enum<?>[] dials) {
        for (Enum<?> dial : dials) slots.replay(dial);
    }

    private void exclusions() {
        // Save metadata, inbox and display/recording choices.
        exclude("""
                slotName gameVersion saveFormat savedAt savePairToken cityId timelineId timelineAncestors historyOrigin
                notices alerts alertsTaken alertStories decisionLog
                reports graphs recordingId recording mapStamp bandNames shapeNames
                """);
        // The automatic currency reforms' Settings switch has its own SaveFileCheck replay.
        exclude("moneysReform");
        // Founding settings and the external world's path and prices.
        exclude("""
                cityName currencyName currencyPlural currencyCode currencySymbol currencyQualified currencySignAfter
                foundingCash foundingReserveUsd worldSeed worldKind earthLat earthLon earthData worldPath pathSeed
                foundedUnfitted foundingEndowments foundingSchools worldYear worldPrices worldScales partnerTrade
                worldMoneys moneyZeros policyRates worldSeaTheta worldTotals worldEconomy
                """);
        // Building and terrain stocks, one-off orders and per-site construction queue edits.
        exclude("""
                buildings progress underConstruction constructionProgressById underConstructionById materialsOwedById
                contractValueById contractRecords constructionControl landmasses bridges stackOrder abroadOwedById
                abroadClaimById unfittedById lotsById recipeChoices licenceFees publicIpPending publicIpPaid fittings
                constructionShedMonth constructionShedPoints demolitions builds constructionMaterials
                cityCapitalSpending monthlyMaterialImports monthlyMaterialImportBill materialsConsumed buildersWork
                buildersOwedAfterAdvance cityMaintenancePaid lastInvestment
                """);
        // Land already held or offered, one-off transactions, and stocks of resources.
        exclude("""
                landCentre landCentreRects landHoldings landPartFields landConverted landLanes landPurchases landOffers
                landCentreRelief landHoldingsRelief landOffersRelief landOffersSellers landBoughtKm2 landBoughtUsd
                nextOfferId depletion oilDepletionAtSea depletionByType landOldWorldHoldings landListing landMarketPrices
                ironDeposits ironReserveTonnes freshRights waterSettled landOwned landAllocatedSqFt landFootprintSqFt
                landBlocksPurchased landPricePerSqFt landWorksSqFt landPreparedSqFt landRunsSqFt landMonth
                """);
        // Legacy mirrors, derived rates and ratios, and completed taxes/fees rather than their settings.
        exclude("""
                incomeTaxRate propertyTaxRate policyRuleShadow householdPaperRatio householdBondRatio
                tradedExchangeRate struckRate priceIndex expectations costOfLiving rentWeight rentWeightStudio
                propertyTaxCharged bankTaxCharged transitBill transitFares appliedFare handOnPublicPay handOnPensions
                handOnWageTax handOnWageTaxPerTier captiveShare fuelPerJourney salesTax
                """);
        // Production, utilities and sector accounts, including the month's costs and subsidies.
        exclude("""
                month sectors markets oldMetal powerBooks portMonth nationalAccounts gdpRolling sectorBooks sectorBooksBefore
                sectorDebt sectorDebtBefore creditMoved sectorStock sectorShares sectorSharesBefore creditStatements
                restructureCounts blockedMonths writeOffTotals sectorLossMonths sectorOperatingLossMonths subsidyPaid
                """);
        // Treasury, bank and market books, debt issuance/trading, and pending or struck flows.
        exclude("""
                cash debts businessDebts loanPackages cityInterestAccrued cityForeignInterest treasuryMonth treasuryJournalLabels
                treasuryJournalAmounts treasuryJournalPendingLabels treasuryJournalPendingAmounts treasuryRaisedPending
                retiredGainPending interestBookedByKind interestBooked curveBook cityPaperUnsettled cityDiscountUnsettled governmentMonth
                bankCash bankFunding largeExposures bankSecurities bankHouseholdDeposits bankSectorDeposits
                bankBranchesCapitalised bankProfitLastMonth bankDepositRate centralBank treasuryArrearsKeys treasuryArrearsAmounts
                bankSolvency bankLastMonth bankPricingHistory bankLateProfit bankAllowance bankCapitalRecord bankMonthLines bankHeldBooks
                bankStatementYear bankSheetYear bankPaidInOpening bankRetainedOpening bankPreferred bankPreferredRecord debtMarket
                auctionTally rolloverLedger rolloverRecord bondMarket bondWrittenOff householdBondsByCell buybackToHouseholdsUnsettled
                buybackAbroadUnsettled equityKeys equity exchange exchangeState rateHistory foreignStanding capitalFlows
                capitalFlowsStopReason outwardInvestment
                """);
        // Housing and household inventories, contracts and booked flows.
        exclude("""
                housingInventory housingMarket parking homeMarket homePositions homeContracts usedCarTrade newCarTrade petrolPrices
                homePayIndices homePayMonth householdSavings householdBalance householdCellKeys householdCells hungerMeasured
                ownerFamilies ownerAdults housingOccupancy mortgageRepaid insuranceClaims insurancePremiums
                studentLoansLent studentLoansRepaid studentLoansWrittenOff fedByAssistance rememberedCommute carsPerHousehold
                householdFuel homeFuelSale householdGraduates householdFlows householdInvestmentTaxes securedHouseholdTaxes
                securedForeignTaxes estateCustody unbackedCustodyPaper householdParkingBilled homePower householdPowerBilled
                householdPowerUnpaid householdPowerByRow usedCarPrice householdStatement householdJournal
                """);
        // Population, labour and health observations, stocks and flows.
        exclude("""
                population workforce cohorts families migration unemployment sickness sicknessAcute crime health causesOfDeath
                kidneyPool healthcare healthcareAccess populationWageTotals wantedPosts skilledWorkforce licences populationTrend
                """);
    }

    private void report() {
        Set<String> unclassified = new TreeSet<>(declared.keySet());
        unclassified.removeAll(classified);
        Set<String> absent = new TreeSet<>(classified);
        absent.removeAll(declared.keySet());
        Set<Enum<?>> unmapped = new LinkedHashSet<>(List.of(SaveFileCheck.PolicyDial.values()));
        unmapped.removeAll(mapped);
        SaveFileCheck.assertTrue("saved keys or slots needing a policy replay or explicit exclusion " + unclassified,
                unclassified.isEmpty());
        SaveFileCheck.assertTrue("policy inventory entries missing from DataSave " + absent, absent.isEmpty());
        SaveFileCheck.assertTrue("policy replays needing a saved key or slot " + unmapped, unmapped.isEmpty());
        SaveFileCheck.assertTrue("saved policy keys or slots needing a passing replay " + unswept, unswept.isEmpty());
    }

    private void fields(String prefix, Class<?> type) {
        for (var field : type.getDeclaredFields()) {
            if (field.isSynthetic() || Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers())) continue;
            SerializedName name = field.getAnnotation(SerializedName.class);
            declared.put(prefix + (name == null ? field.getName() : name.value()), field.getGenericType());
        }
    }

    private void record(String key) {
        Type type = expand(key);
        if (type instanceof ParameterizedType list && list.getRawType() == List.class) {
            type = list.getActualTypeArguments()[0];
        }
        if (type instanceof Class<?> owner) fields(key + ".", owner);
    }

    private Slots slots(String key, double[] saved) {
        expand(key);
        int length = saved == null ? 0 : saved.length;
        for (int i = 0; i < length; i++) declared.put(key + "[" + i + "]", double.class);
        return new Slots(key);
    }

    private Type expand(String key) {
        Type type = declared.remove(key);
        if (type == null) classified.add(key);
        return type;
    }

    private void replay(String key, Enum<?>... dials) {
        classified.add(key);
        for (Enum<?> dial : dials) {
            mapped.add(dial);
            if (remaining.contains(dial)) unswept.add(key);
        }
    }

    private void exclude(String keys) {
        classified.addAll(List.of(keys.strip().split("\\s+")));
    }

    private final class Slots {
        private final String key;
        private int next;

        Slots(String key) { this.key = key; }

        void replay(Enum<?>... dials) { replay(1, dials); }

        void replay(int count, Enum<?>... dials) {
            for (int i = 0; i < count; i++) PolicySaveInventory.this.replay(key + "[" + next++ + "]", dials);
        }

        void exclude(int count) {
            excludeThrough(next + count - 1);
        }

        void excludeThrough(int end) {
            while (next <= end) classified.add(key + "[" + next++ + "]");
        }
    }
}
