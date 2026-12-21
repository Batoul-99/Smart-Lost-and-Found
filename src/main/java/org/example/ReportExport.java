package org.example;

import java.util.ArrayList;

// the whole JSON file:
// {
//   "version": 1,
//   "exportedAt": "2026-11-30 18:40",
//   "exportedBy": "admin",
//   "reportCount": 6,
//   "reports": [ {...}, {...} ]
// }
public class ReportExport {

    private int version;
    private String exportedAt;
    private String exportedBy;
    private int reportCount;
    private ArrayList<ReportJson> reports;   // stays null if the file has no "reports" key

    public ReportExport() {
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getExportedAt() {
        return exportedAt;
    }

    public void setExportedAt(String exportedAt) {
        this.exportedAt = exportedAt;
    }

    public String getExportedBy() {
        return exportedBy;
    }

    public void setExportedBy(String exportedBy) {
        this.exportedBy = exportedBy;
    }

    public int getReportCount() {
        return reportCount;
    }

    public void setReportCount(int reportCount) {
        this.reportCount = reportCount;
    }

    public ArrayList<ReportJson> getReports() {
        return reports;
    }

    public void setReports(ArrayList<ReportJson> reports) {
        this.reports = reports;
    }
}
