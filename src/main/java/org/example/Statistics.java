package org.example;

import java.util.LinkedHashMap;
import java.util.TreeMap;

// all the numbers shown on the dashboard
public class Statistics {

    private int lostCount;
    private int foundCount;
    private int returnedCount;     // found items given back to their owner
    private int openClaims;        // claims that are pending or under review
    private int totalClaims;

    // category name -> number of reports
    private TreeMap<String, Integer> lostPerCategory = new TreeMap<>();
    private TreeMap<String, Integer> foundPerCategory = new TreeMap<>();

    // month ("2026-11") -> number of reports created in that month
    private TreeMap<String, Integer> lostPerMonth = new TreeMap<>();
    private TreeMap<String, Integer> foundPerMonth = new TreeMap<>();

    // claim status -> number of claims
    private LinkedHashMap<ClaimStatus, Integer> claimsPerStatus = new LinkedHashMap<>();

    public Statistics() {
        for (ClaimStatus status : ClaimStatus.values()) {
            claimsPerStatus.put(status, 0);
        }
    }

    // return rate = returned found items / all found items (between 0 and 1)
    public double getReturnRate() {
        if (foundCount == 0) {
            return 0;
        }
        return (double) returnedCount / foundCount;
    }

    public int getLostCount() {
        return lostCount;
    }

    public void setLostCount(int lostCount) {
        this.lostCount = lostCount;
    }

    public int getFoundCount() {
        return foundCount;
    }

    public void setFoundCount(int foundCount) {
        this.foundCount = foundCount;
    }

    public int getReturnedCount() {
        return returnedCount;
    }

    public void setReturnedCount(int returnedCount) {
        this.returnedCount = returnedCount;
    }

    public int getOpenClaims() {
        return openClaims;
    }

    public void setOpenClaims(int openClaims) {
        this.openClaims = openClaims;
    }

    public int getTotalClaims() {
        return totalClaims;
    }

    public void setTotalClaims(int totalClaims) {
        this.totalClaims = totalClaims;
    }

    public TreeMap<String, Integer> getLostPerCategory() {
        return lostPerCategory;
    }

    public TreeMap<String, Integer> getFoundPerCategory() {
        return foundPerCategory;
    }

    public TreeMap<String, Integer> getLostPerMonth() {
        return lostPerMonth;
    }

    public TreeMap<String, Integer> getFoundPerMonth() {
        return foundPerMonth;
    }

    public LinkedHashMap<ClaimStatus, Integer> getClaimsPerStatus() {
        return claimsPerStatus;
    }
}
