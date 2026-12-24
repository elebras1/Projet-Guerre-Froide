package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.request.Response;

public final class DiplomacyDetails extends Response {
    public static final int LINK_ALLIED = 1;
    public static final int LINK_WE_GUARANTEE = 1 << 1;
    public static final int LINK_GUARANTEES_US = 1 << 2;
    public static final int LINK_OUR_ACCESS = 1 << 3;
    public static final int LINK_THEIR_ACCESS = 1 << 4;
    public static final int LINK_OUR_SUBJECT = 1 << 5;
    public static final int LINK_OUR_OVERLORD = 1 << 6;
    public static final int LINK_WE_DO_NOT_RECOGNISE = 1 << 7;
    public static final int LINK_THEY_DO_NOT_RECOGNISE = 1 << 8;
    public static final int DEPENDENCY_NONE = 0;
    public static final int DEPENDENCY_COLONY = 1;
    public static final int DEPENDENCY_MANDATE = 2;
    public static final int DEPENDENCY_PROTECTORATE = 3;
    public static final int WAR_DECLARE_CEDE_CORES = 0;
    public static final int WAR_DECLARE_PROTECTORATE = 1;
    public static final int WAR_DECLARE_LIBERATE = 2;
    public static final int WAR_WHITE_PEACE = 3;
    public static final int WAR_DEMAND_GOAL = 4;
    public static final int WAR_ARMISTICE = 5;
    public static final int WAR_ACTION_COUNT = 6;
    private static final int ACTION_COUNT = DiplomaticAction.values().length;
    private final int[] warRefusals = new int[WAR_ACTION_COUNT];
    private long warId;
    private float warScore;
    private float warCost;
    private int warGoal;
    private int warBattles;
    private long warSubjectId;
    private int playerIndex;
    private float influence;
    private float neutrality;
    private float maxInfluence;
    private float neutralityLimit;
    private int acceptanceRelation;
    private final int[] actionAcceptedChanges = new int[ACTION_COUNT];
    private final int[] actionDeclinedChanges = new int[ACTION_COUNT];
    private int rowCount;
    private int[] rowCountries = new int[256];
    private int[] rowRelations = new int[256];
    private int[] rowLinks = new int[256];
    private int[] rowContinents = new int[256];
    private float[] rowNeutralities = new float[256];
    private boolean[] rowNeighbours = new boolean[256];
    private boolean[] rowSovereign = new boolean[256];
    private int[] rowAllyStarts = new int[256];
    private int[] rowAllyCounts = new int[256];
    private int[] allyCountries = new int[512];
    private int allyCount;
    private int selectedIndex;
    private int selectedHeadOfStateIndex;
    private int selectedIdeologyIndex;
    private int selectedRelation;
    private float selectedNeutrality;
    private int selectedLinks;
    private int selectedOverlordIndex;
    private int selectedDependency;
    private int selectedSubjectCount;
    private int selectedAllyCount;
    private final int[] actionRefusals = new int[ACTION_COUNT];
    private final boolean[] actionAccepts = new boolean[ACTION_COUNT];
    private final float[] actionCosts = new float[ACTION_COUNT];
    private int relationCount;
    private int[] relationCountries = new int[256];
    private int[] relationValues = new int[256];

    public void setPlayer(int playerIndex, float influence, float neutrality, float maxInfluence, float neutralityLimit, int acceptanceRelation) {
        this.playerIndex = playerIndex;
        this.influence = influence;
        this.neutrality = neutrality;
        this.maxInfluence = maxInfluence;
        this.neutralityLimit = neutralityLimit;
        this.acceptanceRelation = acceptanceRelation;
        this.rowCount = 0;
        this.allyCount = 0;
        this.relationCount = 0;
    }

    public void addRow(int countryIndex, int relation, int links, int continentIndex, float neutrality, boolean neighbour, boolean sovereign) {
        int row = this.rowCount++;
        this.rowCountries = Columns.fit(this.rowCountries, this.rowCount);
        this.rowRelations = Columns.fit(this.rowRelations, this.rowCount);
        this.rowLinks = Columns.fit(this.rowLinks, this.rowCount);
        this.rowContinents = Columns.fit(this.rowContinents, this.rowCount);
        this.rowNeutralities = Columns.fit(this.rowNeutralities, this.rowCount);
        this.rowNeighbours = Columns.fit(this.rowNeighbours, this.rowCount);
        this.rowSovereign = Columns.fit(this.rowSovereign, this.rowCount);
        this.rowAllyStarts = Columns.fit(this.rowAllyStarts, this.rowCount);
        this.rowAllyCounts = Columns.fit(this.rowAllyCounts, this.rowCount);
        this.rowCountries[row] = countryIndex;
        this.rowRelations[row] = relation;
        this.rowLinks[row] = links;
        this.rowContinents[row] = continentIndex;
        this.rowNeutralities[row] = neutrality;
        this.rowNeighbours[row] = neighbour;
        this.rowSovereign[row] = sovereign;
        this.rowAllyStarts[row] = this.allyCount;
        this.rowAllyCounts[row] = 0;
    }

    public void addRowAlly(int countryIndex) {
        this.allyCountries = Columns.fit(this.allyCountries, this.allyCount + 1);
        this.allyCountries[this.allyCount++] = countryIndex;
        this.rowAllyCounts[this.rowCount - 1]++;
    }

    public void setSelected(int countryIndex, int headOfStateIndex, int ideologyIndex, int relation, float neutrality, int links, int overlordIndex, int dependency,
                            int subjectCount, int allyCount) {
        this.selectedIndex = countryIndex;
        this.selectedHeadOfStateIndex = headOfStateIndex;
        this.selectedIdeologyIndex = ideologyIndex;
        this.selectedRelation = relation;
        this.selectedNeutrality = neutrality;
        this.selectedLinks = links;
        this.selectedOverlordIndex = overlordIndex;
        this.selectedDependency = dependency;
        this.selectedSubjectCount = subjectCount;
        this.selectedAllyCount = allyCount;
    }

    public void setAction(DiplomaticAction action, int refusal, boolean accepts, float cost, int acceptedChange, int declinedChange) {
        this.actionRefusals[action.ordinal()] = refusal;
        this.actionAccepts[action.ordinal()] = accepts;
        this.actionCosts[action.ordinal()] = cost;
        this.actionAcceptedChanges[action.ordinal()] = acceptedChange;
        this.actionDeclinedChanges[action.ordinal()] = declinedChange;
    }

    public void setWarAction(int warAction, int refusal) {
        this.warRefusals[warAction] = refusal;
    }

    public void setWar(long warId, float score, float cost, int goal, long subjectId, int battles) {
        this.warId = warId;
        this.warSubjectId = subjectId;
        this.warScore = score;
        this.warCost = cost;
        this.warGoal = goal;
        this.warBattles = battles;
    }

    public int warRefusal(int warAction) {
        return this.warRefusals[warAction];
    }

    public long warId() {
        return this.warId;
    }

    public float warScore() {
        return this.warScore;
    }

    public float warCost() {
        return this.warCost;
    }

    public int warGoal() {
        return this.warGoal;
    }

    public long warSubjectId() {
        return this.warSubjectId;
    }

    public int warBattles() {
        return this.warBattles;
    }

    public void addRelation(int countryIndex, int value) {
        int position = this.relationCount++;
        this.relationCountries = Columns.fit(this.relationCountries, this.relationCount);
        this.relationValues = Columns.fit(this.relationValues, this.relationCount);
        this.relationCountries[position] = countryIndex;
        this.relationValues[position] = value;
    }

    public void sortRelations() {
        for (int i = 1; i < this.relationCount; i++) {
            int country = this.relationCountries[i];
            int value = this.relationValues[i];
            int j = i - 1;
            while (j >= 0 && this.relationValues[j] < value) {
                this.relationCountries[j + 1] = this.relationCountries[j];
                this.relationValues[j + 1] = this.relationValues[j];
                j--;
            }
            this.relationCountries[j + 1] = country;
            this.relationValues[j + 1] = value;
        }
    }

    public int playerIndex() {
        return this.playerIndex;
    }

    public float influence() {
        return this.influence;
    }

    public float neutrality() {
        return this.neutrality;
    }

    public float maxInfluence() {
        return this.maxInfluence;
    }

    public float neutralityLimit() {
        return this.neutralityLimit;
    }

    public int acceptanceRelation() {
        return this.acceptanceRelation;
    }

    public int actionAcceptedChange(DiplomaticAction action) {
        return this.actionAcceptedChanges[action.ordinal()];
    }

    public int actionDeclinedChange(DiplomaticAction action) {
        return this.actionDeclinedChanges[action.ordinal()];
    }

    public int rowCount() {
        return this.rowCount;
    }

    public int rowCountry(int row) {
        return this.rowCountries[row];
    }

    public int rowRelation(int row) {
        return this.rowRelations[row];
    }

    public int rowLinks(int row) {
        return this.rowLinks[row];
    }

    public int rowContinent(int row) {
        return this.rowContinents[row];
    }

    public float rowNeutrality(int row) {
        return this.rowNeutralities[row];
    }

    public boolean rowNeighbour(int row) {
        return this.rowNeighbours[row];
    }

    public boolean rowSovereign(int row) {
        return this.rowSovereign[row];
    }

    public int rowAllyCount(int row) {
        return this.rowAllyCounts[row];
    }

    public int rowAlly(int row, int ally) {
        return this.allyCountries[this.rowAllyStarts[row] + ally];
    }

    public int selectedIndex() {
        return this.selectedIndex;
    }

    public int selectedHeadOfStateIndex() {
        return this.selectedHeadOfStateIndex;
    }

    public int selectedIdeologyIndex() {
        return this.selectedIdeologyIndex;
    }

    public int selectedRelation() {
        return this.selectedRelation;
    }

    public float selectedNeutrality() {
        return this.selectedNeutrality;
    }

    public int selectedLinks() {
        return this.selectedLinks;
    }

    public int selectedOverlordIndex() {
        return this.selectedOverlordIndex;
    }

    public int selectedDependency() {
        return this.selectedDependency;
    }

    public int selectedSubjectCount() {
        return this.selectedSubjectCount;
    }

    public int selectedAllyCount() {
        return this.selectedAllyCount;
    }

    public int actionRefusal(DiplomaticAction action) {
        return this.actionRefusals[action.ordinal()];
    }

    public boolean actionAccepts(DiplomaticAction action) {
        return this.actionAccepts[action.ordinal()];
    }

    public float actionCost(DiplomaticAction action) {
        return this.actionCosts[action.ordinal()];
    }

    public int relationCount() {
        return this.relationCount;
    }

    public int relationCountry(int position) {
        return this.relationCountries[position];
    }

    public int relationValue(int position) {
        return this.relationValues[position];
    }
}
