package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class PoliticsDetails extends Response {
    public static final int LAW_ACTIVE = 0;
    public static final int LAW_ENACTING = 1;
    public static final int LAW_ENACTABLE = 2;
    public static final int LAW_BUSY = 3;
    public static final int LAW_MISSING_TECHNOLOGY = 4;
    public static final int LAW_INCOMPATIBLE = 5;
    private int countryIndex;
    private int governmentIndex;
    private int rulingIdeologyIndex;
    private int headOfStateIndex;
    private int headOfGovernmentIndex;
    private int headOfStateIdeologyIndex;
    private int headOfGovernmentIdeologyIndex;
    private float[] popularity = new float[16];
    private float[] voteIntentions = new float[16];
    private float[] lastVotes = new float[16];
    private int ideologyCount;
    private float nationalUnity;
    private float militancy;
    private float consciousness;
    private int politicalPowerLawIndex;
    private float electorateShare;
    private long nextElectionDay;
    private long lastElectionDay;
    private int electionTerm;
    private int enactingLawIndex;
    private long enactmentEndDay;
    private float enactingSupportFor;
    private float enactingSupportAgainst;
    private int lastEnactedLawIndex;
    private boolean lastEnactmentPassed;
    private long lastEnactmentDay;
    private float lastEnactmentSupport;
    private int[] activeLawIndexes = new int[32];
    private int lawGroupCount;
    private int selectedLawGroupIndex;
    private int[] groupLawIndexes = new int[16];
    private int[] groupLawStates = new int[16];
    private int[] groupLawGovernments = new int[16];
    private float[] groupLawSupportFor = new float[16];
    private float[] groupLawSupportAgainst = new float[16];
    private int[] groupLawMissingRequirements = new int[16];
    private int[] groupLawConflictStarts = new int[16];
    private int[] groupLawConflictCounts = new int[16];
    private int[] conflictLawIndexes = new int[64];
    private int conflictCount;
    private int groupLawCount;

    public void set(int countryIndex, int governmentIndex, int rulingIdeologyIndex, int headOfStateIndex, int headOfStateIdeologyIndex, int headOfGovernmentIndex, int headOfGovernmentIdeologyIndex) {
        this.countryIndex = countryIndex;
        this.governmentIndex = governmentIndex;
        this.rulingIdeologyIndex = rulingIdeologyIndex;
        this.headOfStateIndex = headOfStateIndex;
        this.headOfStateIdeologyIndex = headOfStateIdeologyIndex;
        this.headOfGovernmentIndex = headOfGovernmentIndex;
        this.headOfGovernmentIdeologyIndex = headOfGovernmentIdeologyIndex;
    }

    public void setIdeologyCount(int ideologyCount) {
        this.ideologyCount = ideologyCount;
        this.popularity = Columns.fit(this.popularity, ideologyCount);
        this.voteIntentions = Columns.fit(this.voteIntentions, ideologyCount);
        this.lastVotes = Columns.fit(this.lastVotes, ideologyCount);
    }

    public void setIdeology(int ideologyIndex, float popularity, float voteIntention, float lastVote) {
        this.popularity[ideologyIndex] = popularity;
        this.voteIntentions[ideologyIndex] = voteIntention;
        this.lastVotes[ideologyIndex] = lastVote;
    }

    public void setSituation(float nationalUnity, float militancy, float consciousness, int politicalPowerLawIndex, float electorateShare) {
        this.nationalUnity = nationalUnity;
        this.militancy = militancy;
        this.consciousness = consciousness;
        this.politicalPowerLawIndex = politicalPowerLawIndex;
        this.electorateShare = electorateShare;
    }

    public void setElections(long lastElectionDay, long nextElectionDay, int electionTerm) {
        this.lastElectionDay = lastElectionDay;
        this.nextElectionDay = nextElectionDay;
        this.electionTerm = electionTerm;
    }

    public void setEnactment(int enactingLawIndex, long enactmentEndDay, float supportFor, float supportAgainst) {
        this.enactingLawIndex = enactingLawIndex;
        this.enactmentEndDay = enactmentEndDay;
        this.enactingSupportFor = supportFor;
        this.enactingSupportAgainst = supportAgainst;
    }

    public void setLastEnactment(int lawIndex, boolean passed, long day, float support) {
        this.lastEnactedLawIndex = lawIndex;
        this.lastEnactmentPassed = passed;
        this.lastEnactmentDay = day;
        this.lastEnactmentSupport = support;
    }

    public void setLawGroupCount(int lawGroupCount) {
        this.lawGroupCount = lawGroupCount;
        this.activeLawIndexes = Columns.fit(this.activeLawIndexes, lawGroupCount);
    }

    public void setActiveLaw(int lawGroupIndex, int lawIndex) {
        this.activeLawIndexes[lawGroupIndex] = lawIndex;
    }

    public void clearGroupLaws(int selectedLawGroupIndex) {
        this.selectedLawGroupIndex = selectedLawGroupIndex;
        this.groupLawCount = 0;
        this.conflictCount = 0;
    }

    public int addGroupLaw(int lawIndex, int state, int governmentIndex, float supportFor, float supportAgainst, int missingRequirements) {
        int position = this.groupLawCount++;
        this.groupLawIndexes = Columns.fit(this.groupLawIndexes, this.groupLawCount);
        this.groupLawStates = Columns.fit(this.groupLawStates, this.groupLawCount);
        this.groupLawGovernments = Columns.fit(this.groupLawGovernments, this.groupLawCount);
        this.groupLawSupportFor = Columns.fit(this.groupLawSupportFor, this.groupLawCount);
        this.groupLawSupportAgainst = Columns.fit(this.groupLawSupportAgainst, this.groupLawCount);
        this.groupLawMissingRequirements = Columns.fit(this.groupLawMissingRequirements, this.groupLawCount);
        this.groupLawConflictStarts = Columns.fit(this.groupLawConflictStarts, this.groupLawCount);
        this.groupLawConflictCounts = Columns.fit(this.groupLawConflictCounts, this.groupLawCount);
        this.groupLawIndexes[position] = lawIndex;
        this.groupLawStates[position] = state;
        this.groupLawGovernments[position] = governmentIndex;
        this.groupLawSupportFor[position] = supportFor;
        this.groupLawSupportAgainst[position] = supportAgainst;
        this.groupLawMissingRequirements[position] = missingRequirements;
        this.groupLawConflictStarts[position] = this.conflictCount;
        this.groupLawConflictCounts[position] = 0;
        return position;
    }

    public void setGroupLawGovernment(int position, int governmentIndex) {
        this.groupLawGovernments[position] = governmentIndex;
    }

    public void addConflict(int position, int lawIndex) {
        this.conflictLawIndexes = Columns.fit(this.conflictLawIndexes, this.conflictCount + 1);
        this.conflictLawIndexes[this.conflictCount++] = lawIndex;
        this.groupLawConflictCounts[position]++;
    }

    public int countryIndex() {
        return this.countryIndex;
    }

    public int governmentIndex() {
        return this.governmentIndex;
    }

    public int rulingIdeologyIndex() {
        return this.rulingIdeologyIndex;
    }

    public int headOfStateIndex() {
        return this.headOfStateIndex;
    }

    public int headOfStateIdeologyIndex() {
        return this.headOfStateIdeologyIndex;
    }

    public int headOfGovernmentIndex() {
        return this.headOfGovernmentIndex;
    }

    public int headOfGovernmentIdeologyIndex() {
        return this.headOfGovernmentIdeologyIndex;
    }

    public int ideologyCount() {
        return this.ideologyCount;
    }

    public float popularity(int ideologyIndex) {
        return this.popularity[ideologyIndex];
    }

    public float voteIntention(int ideologyIndex) {
        return this.voteIntentions[ideologyIndex];
    }

    public float lastVote(int ideologyIndex) {
        return this.lastVotes[ideologyIndex];
    }

    public float nationalUnity() {
        return this.nationalUnity;
    }

    public float militancy() {
        return this.militancy;
    }

    public float consciousness() {
        return this.consciousness;
    }

    public int politicalPowerLawIndex() {
        return this.politicalPowerLawIndex;
    }

    public float electorateShare() {
        return this.electorateShare;
    }

    public long lastElectionDay() {
        return this.lastElectionDay;
    }

    public long nextElectionDay() {
        return this.nextElectionDay;
    }

    public int electionTerm() {
        return this.electionTerm;
    }

    public int enactingLawIndex() {
        return this.enactingLawIndex;
    }

    public long enactmentEndDay() {
        return this.enactmentEndDay;
    }

    public float enactingSupportFor() {
        return this.enactingSupportFor;
    }

    public float enactingSupportAgainst() {
        return this.enactingSupportAgainst;
    }

    public int lastEnactedLawIndex() {
        return this.lastEnactedLawIndex;
    }

    public boolean lastEnactmentPassed() {
        return this.lastEnactmentPassed;
    }

    public long lastEnactmentDay() {
        return this.lastEnactmentDay;
    }

    public float lastEnactmentSupport() {
        return this.lastEnactmentSupport;
    }

    public int lawGroupCount() {
        return this.lawGroupCount;
    }

    public int activeLawIndex(int lawGroupIndex) {
        return this.activeLawIndexes[lawGroupIndex];
    }

    public int selectedLawGroupIndex() {
        return this.selectedLawGroupIndex;
    }

    public int groupLawCount() {
        return this.groupLawCount;
    }

    public int groupLawIndex(int position) {
        return this.groupLawIndexes[position];
    }

    public int groupLawState(int position) {
        return this.groupLawStates[position];
    }

    public int groupLawGovernmentIndex(int position) {
        return this.groupLawGovernments[position];
    }

    public float groupLawSupportFor(int position) {
        return this.groupLawSupportFor[position];
    }

    public float groupLawSupportAgainst(int position) {
        return this.groupLawSupportAgainst[position];
    }

    public boolean groupLawRequirementMissing(int position, int requirement) {
        return (this.groupLawMissingRequirements[position] & (1 << requirement)) != 0;
    }

    public int groupLawConflictCount(int position) {
        return this.groupLawConflictCounts[position];
    }

    public int groupLawConflictLawIndex(int position, int conflict) {
        return this.conflictLawIndexes[this.groupLawConflictStarts[position] + conflict];
    }
}
