package org.example;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DashboardJsonTest {

    Category electronics = new Category(1, "Electronic Devices", null);
    Category clothing = new Category(2, "Clothing", null);
    List<Category> categories = List.of(electronics, clothing);

    ItemReport makeReport(boolean lost, int id, Category c, ReportStatus status, String created) {
        ItemReport r;
        if (lost) {
            r = new LostReport();
        } else {
            r = new FoundReport();
        }
        r.setId(id);
        r.setTitle("Item " + id);
        r.setCategory(c);
        r.setDescription("desc");
        r.setItemDate(LocalDate.of(2026, 11, 1));
        r.setLocation("Library");
        r.setStatus(status);
        r.setCreatedAt(LocalDateTime.parse(created + "T10:00:00"));
        return r;
    }

    Claim makeClaim(int foundId, ClaimStatus status) {
        Claim c = new Claim();
        c.setFoundReportId(foundId);
        c.setStatus(status);
        return c;
    }

    ReportJson goodRecord() {
        ReportJson j = new ReportJson();
        j.setReportId(5);
        j.setReportType("FOUND");
        j.setTitle("Black headphones");
        j.setCategory("electronic devices");
        j.setItemDate("2026-11-19");
        j.setLocationDescription("University library");
        j.setReportStatus("OPEN");
        return j;
    }

    @Test
    void statisticsAreCounted() {
        ArrayList<ItemReport> reports = new ArrayList<>();
        reports.add(makeReport(true, 1, electronics, ReportStatus.OPEN, "2026-10-05"));
        reports.add(makeReport(true, 2, clothing, ReportStatus.OPEN, "2026-11-02"));
        reports.add(makeReport(false, 3, electronics, ReportStatus.RETURNED, "2026-11-03"));
        reports.add(makeReport(false, 4, electronics, ReportStatus.OPEN, "2026-11-04"));

        ArrayList<Claim> claims = new ArrayList<>();
        claims.add(makeClaim(3, ClaimStatus.RETURNED));
        claims.add(makeClaim(4, ClaimStatus.PENDING));
        claims.add(makeClaim(99, ClaimStatus.APPROVED));   // report not in the list (filtered out)

        Statistics s = StatisticsService.calculate(reports, claims);
        assertEquals(2, s.getLostCount());
        assertEquals(2, s.getFoundCount());
        assertEquals(1, s.getReturnedCount());
        assertEquals(0.5, s.getReturnRate(), 0.0001);
        assertEquals(2, s.getTotalClaims());
        assertEquals(1, s.getOpenClaims());
        assertEquals(1, (int) s.getClaimsPerStatus().get(ClaimStatus.RETURNED));
        assertEquals(0, (int) s.getClaimsPerStatus().get(ClaimStatus.APPROVED));
        assertEquals(2, (int) s.getFoundPerCategory().get("Electronic Devices"));
        assertEquals(List.of("2026-10", "2026-11"), StatisticsService.allMonths(s));
        assertEquals(List.of("Clothing", "Electronic Devices"), StatisticsService.allCategories(s));
    }

    @Test
    void emptyStatistics() {
        Statistics s = StatisticsService.calculate(new ArrayList<>(), new ArrayList<>());
        assertEquals(0.0, s.getReturnRate(), 0.0001);
        assertEquals(0, s.getTotalClaims());
    }

    @Test
    void fileChecks() {
        assertEquals("The file is empty", JsonService.checkFile(null));
        ReportExport data = new ReportExport();
        assertTrue(JsonService.checkFile(data).contains("version"));
        data.setVersion(2);
        assertTrue(JsonService.checkFile(data).startsWith("Unsupported version 2"));
        data.setVersion(1);
        assertTrue(JsonService.checkFile(data).contains("reports"));
        data.setReports(new ArrayList<>());
        assertNull(JsonService.checkFile(data));
    }

    @Test
    void recordChecks() {
        assertNull(JsonService.checkRecord(goodRecord(), categories));

        ReportJson noTitle = goodRecord();
        noTitle.setTitle("  ");
        assertEquals("missing title", JsonService.checkRecord(noTitle, categories));

        ReportJson badType = goodRecord();
        badType.setReportType("STOLEN");
        assertTrue(JsonService.checkRecord(badType, categories).startsWith("invalid reportType"));

        ReportJson badDate = goodRecord();
        badDate.setItemDate("19/11/2026");
        assertTrue(JsonService.checkRecord(badDate, categories).startsWith("invalid itemDate"));

        ReportJson badCategory = goodRecord();
        badCategory.setCategory("Pets");
        assertTrue(JsonService.checkRecord(badCategory, categories).startsWith("unknown category"));

        ReportJson badStatus = goodRecord();
        badStatus.setReportStatus("LOST_FOREVER");
        assertTrue(JsonService.checkRecord(badStatus, categories).startsWith("invalid reportStatus"));
    }

    @Test
    void recordBecomesReportAndDuplicatesAreFound() {
        ItemReport r = JsonService.toReport(goodRecord(), categories);
        assertTrue(r instanceof FoundReport);
        assertEquals(electronics, r.getCategory());
        assertEquals(LocalDate.of(2026, 11, 19), r.getItemDate());
        assertEquals(ReportStatus.OPEN, r.getStatus());

        ArrayList<ItemReport> existing = new ArrayList<>();
        assertFalse(JsonService.isDuplicate(r, existing));
        existing.add(JsonService.toReport(goodRecord(), categories));
        assertTrue(JsonService.isDuplicate(r, existing));
    }

    @Test
    void jsonFileRoundTripAndMalformedFile() throws Exception {
        Session.login(new User(1, "admin", "Admin", "a@test.com", Role.ADMIN, true, null));
        ArrayList<ReportJson> list = new ArrayList<>();
        list.add(goodRecord());

        File file = File.createTempFile("reports", ".json");
        JsonService.writeFile(file, JsonService.createExport(list));
        String text = Files.readString(file.toPath());
        assertTrue(text.contains("\"reportType\": \"FOUND\""));
        assertFalse(text.contains("password"));

        ReportExport back = JsonService.readFile(file);
        assertNull(JsonService.checkFile(back));
        assertEquals(1, back.getReports().size());
        assertEquals("Black headphones", back.getReports().get(0).getTitle());
        assertEquals("admin", back.getExportedBy());

        Files.writeString(file.toPath(), "{ \"version\": 1, \"reports\": [ { \"title\": ");
        assertThrows(JsonParseException.class, () -> JsonService.readFile(file));

        Files.writeString(file.toPath(), "");
        assertEquals("The file is empty", JsonService.checkFile(JsonService.readFile(file)));
    }
}
