package org.example;

public enum MatchStatus {
    SUGGESTED("Suggested"), //Algorithm identified a potential match
    NOT_A_MATCH("Not a match"), //User confirmed it is not their item
    CLAIMED("Claimed"); //User submitted an ownership claim

    private String label;

    MatchStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
