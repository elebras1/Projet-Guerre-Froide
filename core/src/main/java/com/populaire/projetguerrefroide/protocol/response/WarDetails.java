package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.request.Response;

public final class WarDetails extends Response {
    public static final int NO_CAPITULATION = Integer.MAX_VALUE;
    private static final int TERM_COUNT = WarGoal.values().length;
    private final int[] termRefusals = new int[TERM_COUNT];
    private long warId;
    private String nameId;
    private int startDay;
    private int battles;
    private int goalType;
    private int goalSubjectIndex;
    private boolean attacker;
    private boolean leader;
    private float score;
    private float battleScore;
    private float cost;
    private long offerId;
    private int offerTerm;
    private float weeklyLoss;
    private float lossPerOccupiedPercent;
    private float lossPerCasualtyPercent;
    private float lossPerExhaustion;
    private float capitalLoss;
    private int memberCount;
    private int[] memberCountries = new int[16];
    private boolean[] memberAllies = new boolean[16];
    private float[] memberSupports = new float[16];
    private float[] memberExhaustions = new float[16];
    private float[] memberOccupations = new float[16];
    private float[] memberLosses = new float[16];
    private boolean[] memberCapitalsLost = new boolean[16];
    private int[] memberCapitulationDay = new int[16];

    public void setWar(long warId, String nameId, int startDay, int battles, int goalType, int goalSubjectIndex, boolean attacker, boolean leader, float score, float battleScore, float cost) {
        this.warId = warId;
        this.nameId = nameId;
        this.startDay = startDay;
        this.battles = battles;
        this.goalType = goalType;
        this.goalSubjectIndex = goalSubjectIndex;
        this.attacker = attacker;
        this.leader = leader;
        this.score = score;
        this.battleScore = battleScore;
        this.cost = cost;
        this.offerId = 0L;
        this.memberCount = 0;
    }

    public void setSupportRates(float weeklyLoss, float lossPerOccupiedPercent, float lossPerCasualtyPercent, float lossPerExhaustion, float capitalLoss) {
        this.weeklyLoss = weeklyLoss;
        this.lossPerOccupiedPercent = lossPerOccupiedPercent;
        this.lossPerCasualtyPercent = lossPerCasualtyPercent;
        this.lossPerExhaustion = lossPerExhaustion;
        this.capitalLoss = capitalLoss;
    }

    public void setOffer(long offerId, int offerTerm) {
        this.offerId = offerId;
        this.offerTerm = offerTerm;
    }

    public void setTermRefusal(WarGoal term, WarRefusal refusal) {
        this.termRefusals[term.ordinal()] = refusal.ordinal();
    }

    public void addMember(int countryIndex, boolean ally, float support, float exhaustion, float occupation, float losses, boolean capitalLost, int capitulationDay) {
        int position = this.memberCount++;
        this.memberCountries = Columns.fit(this.memberCountries, this.memberCount);
        this.memberAllies = Columns.fit(this.memberAllies, this.memberCount);
        this.memberSupports = Columns.fit(this.memberSupports, this.memberCount);
        this.memberExhaustions = Columns.fit(this.memberExhaustions, this.memberCount);
        this.memberOccupations = Columns.fit(this.memberOccupations, this.memberCount);
        this.memberLosses = Columns.fit(this.memberLosses, this.memberCount);
        this.memberCapitalsLost = Columns.fit(this.memberCapitalsLost, this.memberCount);
        this.memberCapitulationDay = Columns.fit(this.memberCapitulationDay, this.memberCount);
        this.memberCountries[position] = countryIndex;
        this.memberAllies[position] = ally;
        this.memberSupports[position] = support;
        this.memberExhaustions[position] = exhaustion;
        this.memberOccupations[position] = occupation;
        this.memberLosses[position] = losses;
        this.memberCapitalsLost[position] = capitalLost;
        this.memberCapitulationDay[position] = capitulationDay;
    }

    public long warId() {
        return this.warId;
    }

    public String nameId() {
        return this.nameId;
    }

    public int startDay() {
        return this.startDay;
    }

    public int battles() {
        return this.battles;
    }

    public int goalType() {
        return this.goalType;
    }

    public int goalSubjectIndex() {
        return this.goalSubjectIndex;
    }

    public boolean attacker() {
        return this.attacker;
    }

    public boolean leader() {
        return this.leader;
    }

    public float score() {
        return this.score;
    }

    public float battleScore() {
        return this.battleScore;
    }

    public float cost() {
        return this.cost;
    }

    public long offerId() {
        return this.offerId;
    }

    public int offerTerm() {
        return this.offerTerm;
    }

    public int termRefusal(WarGoal term) {
        return this.termRefusals[term.ordinal()];
    }

    public int memberCount() {
        return this.memberCount;
    }

    public int memberCountry(int member) {
        return this.memberCountries[member];
    }

    public boolean memberAlly(int member) {
        return this.memberAllies[member];
    }

    public float memberSupport(int member) {
        return this.memberSupports[member];
    }

    public float memberExhaustion(int member) {
        return this.memberExhaustions[member];
    }

    public float memberOccupation(int member) {
        return this.memberOccupations[member];
    }

    public float memberLosses(int member) {
        return this.memberLosses[member];
    }

    public boolean memberCapitalLost(int member) {
        return this.memberCapitalsLost[member];
    }

    public float weeklyLoss() {
        return this.weeklyLoss;
    }

    public float memberOccupationLoss(int member) {
        return this.lossPerOccupiedPercent * this.memberOccupations[member];
    }

    public float memberCasualtyLoss(int member) {
        return this.lossPerCasualtyPercent * this.memberLosses[member];
    }

    public float memberExhaustionLoss(int member) {
        return this.lossPerExhaustion * this.memberExhaustions[member];
    }

    public float capitalLoss() {
        return this.capitalLoss;
    }

    public int memberCapitulationDay(int member) {
        return this.memberCapitulationDay[member];
    }

    public int leader(boolean ally) {
        for (int member = 0; member < this.memberCount; member++) {
            if (this.memberAllies[member] == ally) {
                return member;
            }
        }
        return -1;
    }
}
