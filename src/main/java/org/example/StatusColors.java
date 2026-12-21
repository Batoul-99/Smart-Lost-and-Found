package org.example;

// color used to show each status
public class StatusColors {

    public static String of(ReportStatus status) {
        switch (status) {
            case OPEN:
                return "#1f77b4";
            case RESOLVED:
                return "#2ca02c";
            case RETURNED:
                return "#17803d";
            case EXPIRED:
                return "#888888";
            case CLOSED:
                return "#b22222";
            default:
                return "black";
        }
    }
}
