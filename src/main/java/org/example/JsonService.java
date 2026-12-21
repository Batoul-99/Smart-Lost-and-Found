package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

// export reports to a JSON file and import them back (with validation)
public class JsonService {

    public static final int VERSION = 1;   // the only file version we support
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ======================= EXPORT =======================

    // serialization step 1: Java object (ItemReport) -> ReportJson
    public static ReportJson toJson(ItemReport r, List<Claim> allClaims) throws SQLException {
        ReportJson j = new ReportJson();
        j.setReportId(r.getId());
        j.setReportType(r.getType().name());
        j.setTitle(r.getTitle());
        j.setCategory(r.getCategoryName());
        j.setDescription(r.getDescription());
        j.setColor(r.getColor());
        j.setBrand(r.getBrand());
        j.setDistinguishingFeatures(r.getFeatures());
        j.setItemDate(String.valueOf(r.getItemDate()));
        j.setLocationDescription(r.getLocation());
        j.setReportStatus(r.getStatus().name());
        if (r.getCreatedAt() != null) {
            j.setCreatedAt(r.getCreatedAt().format(TIME_FORMAT));
        }
        if (r instanceof FoundReport) {
            FoundReport found = (FoundReport) r;
            j.setHeldAt(found.getHeldAt());
        }

        // possible matches (only lost reports have them)
        if (r.getType() == ReportType.LOST) {
            for (MatchResult m : MatchDatabase.loadMatches(r.getId())) {
                j.getPossibleMatchIds().add(m.getFoundReportId());
            }
        }

        // short history: date + action (no old/new values, so private details never leave the app)
        for (HistoryEntry h : HistoryDatabase.loadHistory(r.getId())) {
            String line = "";
            if (h.getChangedAt() != null) {
                line = h.getChangedAt().format(TIME_FORMAT) + " - ";
            }
            line = line + h.getAction();
            if (h.getField() != null) {
                line = line + " (" + h.getField() + ")";
            }
            j.getHistorySummary().add(line);
        }

        // claim summary: only the id and the status (no explanation, no identifying details)
        for (Claim c : allClaims) {
            if (c.getFoundReportId() == r.getId()) {
                j.getClaimSummary().add("Claim #" + c.getId() + ": " + c.getStatus());
            }
        }
        return j;
    }

    public static ReportExport createExport(ArrayList<ReportJson> reports) {
        ReportExport data = new ReportExport();
        data.setVersion(VERSION);
        data.setExportedAt(LocalDateTime.now().format(TIME_FORMAT));
        data.setExportedBy(Session.getUser().getUsername());
        data.setReportCount(reports.size());
        data.setReports(reports);
        return data;
    }

    // serialization step 2: ReportExport -> JSON text -> file
    public static void writeFile(File file, ReportExport data) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(data);
        Files.writeString(file.toPath(), json);
    }

    // ======================= IMPORT =======================

    // deserialization: file -> JSON text -> ReportExport object
    // throws JsonSyntaxException if the JSON is malformed
    public static ReportExport readFile(File file) throws IOException {
        String json = Files.readString(file.toPath());
        Gson gson = new Gson();
        return gson.fromJson(json, ReportExport.class);   // null if the file is empty
    }

    // checks the file itself (before the records); returns the error or null
    public static String checkFile(ReportExport data) {
        if (data == null) {
            return "The file is empty";
        }
        if (data.getVersion() == 0) {
            return "Missing \"version\" field";
        }
        if (data.getVersion() != VERSION) {
            return "Unsupported version " + data.getVersion() + " (this application reads version " + VERSION + ")";
        }
        if (data.getReports() == null) {
            return "Missing \"reports\" list";
        }
        return null;
    }

    // checks one record: missing fields and invalid values; returns the error or null
    public static String checkRecord(ReportJson j, List<Category> categories) {
        if (j == null) {
            return "empty record";
        }
        if (isEmpty(j.getReportType())) {
            return "missing reportType";
        }
        String type = j.getReportType().trim().toUpperCase();
        if (!type.equals("LOST") && !type.equals("FOUND")) {
            return "invalid reportType \"" + j.getReportType() + "\" (must be LOST or FOUND)";
        }
        if (isEmpty(j.getTitle())) {
            return "missing title";
        }
        if (isEmpty(j.getCategory())) {
            return "missing category";
        }
        if (findCategory(j.getCategory(), categories) == null) {
            return "unknown category \"" + j.getCategory() + "\"";
        }
        if (isEmpty(j.getItemDate())) {
            return "missing itemDate";
        }
        try {
            LocalDate.parse(j.getItemDate().trim());
        } catch (DateTimeParseException e) {
            return "invalid itemDate \"" + j.getItemDate() + "\" (must be yyyy-MM-dd)";
        }
        if (isEmpty(j.getLocationDescription())) {
            return "missing locationDescription";
        }
        if (!isEmpty(j.getReportStatus()) && findStatus(j.getReportStatus()) == null) {
            return "invalid reportStatus \"" + j.getReportStatus() + "\"";
        }
        return null;
    }

    // deserialization step 2: ReportJson -> LostReport or FoundReport (call checkRecord first)
    public static ItemReport toReport(ReportJson j, List<Category> categories) {
        ItemReport r;
        if (j.getReportType().trim().toUpperCase().equals("FOUND")) {
            FoundReport found = new FoundReport();
            found.setHeldAt(clean(j.getHeldAt()));
            r = found;
        } else {
            r = new LostReport();
        }
        r.setTitle(clean(j.getTitle()));
        r.setCategory(findCategory(j.getCategory(), categories));
        r.setDescription(clean(j.getDescription()));
        r.setColor(clean(j.getColor()));
        r.setBrand(clean(j.getBrand()));
        r.setFeatures(clean(j.getDistinguishingFeatures()));
        r.setItemDate(LocalDate.parse(j.getItemDate().trim()));
        r.setLocation(clean(j.getLocationDescription()));
        if (isEmpty(j.getReportStatus())) {
            r.setStatus(ReportStatus.OPEN);
        } else {
            r.setStatus(findStatus(j.getReportStatus()));
        }
        return r;
    }

    // same type + title + date + location = the same report
    public static boolean isDuplicate(ItemReport r, List<ItemReport> existing) {
        for (ItemReport other : existing) {
            if (other.getType() == r.getType()
                    && other.getTitle().equalsIgnoreCase(r.getTitle())
                    && other.getItemDate().equals(r.getItemDate())
                    && other.getLocation().equalsIgnoreCase(r.getLocation())) {
                return true;
            }
        }
        return false;
    }

    // validates one record and saves it; returns the reason if it was skipped, or null if it was imported
    public static String importRecord(ReportJson j, List<Category> categories, List<ItemReport> existing,
                                      HashSet<Integer> seenIds) throws SQLException {
        if (j != null && j.getReportId() > 0) {
            if (seenIds.contains(j.getReportId())) {
                return "duplicate reportId " + j.getReportId() + " in the file";
            }
            seenIds.add(j.getReportId());
        }

        String error = checkRecord(j, categories);
        if (error != null) {
            return error;
        }
        ItemReport report = toReport(j, categories);
        error = report.validate();   // same rules as the report form (title length, future date...)
        if (error != null) {
            return error;
        }
        if (isDuplicate(report, existing)) {
            return "this report already exists";
        }

        // the imported report belongs to the user who imports it
        User user = Session.getUser();
        report.setOwnerId(user.getId());
        int id = ReportDatabase.insertReport(report);
        report.setId(id);

        ArrayList<HistoryEntry> history = new ArrayList<>();
        history.add(new HistoryEntry(id, user.getId(), "IMPORTED", null, null, "Imported from a JSON file"));
        HistoryDatabase.insertHistory(history);

        existing.add(report);   // so the same report later in the file is seen as a duplicate
        return null;
    }

    private static Category findCategory(String name, List<Category> categories) {
        for (Category c : categories) {
            if (c.getName().equalsIgnoreCase(name.trim())) {
                return c;
            }
        }
        return null;
    }

    private static ReportStatus findStatus(String name) {
        for (ReportStatus s : ReportStatus.values()) {
            if (s.name().equalsIgnoreCase(name.trim())) {
                return s;
            }
        }
        return null;
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    // trims the text, or returns null if it is empty
    private static String clean(String s) {
        if (isEmpty(s)) {
            return null;
        }
        return s.trim();
    }
}
