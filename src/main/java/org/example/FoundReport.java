package org.example;

public class FoundReport extends ItemReport {

    private String heldAt;   // where the item is kept now

    public String getHeldAt() {
        return heldAt;
    }

    public void setHeldAt(String heldAt) {
        this.heldAt = heldAt;
    }

    @Override
    public ReportType getType() {
        return ReportType.FOUND;
    }

    @Override
    public String getDateLabel() {
        return "Date found";
    }

    @Override
    public String getLocationLabel() {
        return "Place where it was found";
    }

    @Override
    public String validate() {
        String error = super.validate();
        if (error != null) {
            return error;
        }
        if (isTooLong(heldAt, 150)) {
            return "Currently held at is too long (max 150 characters)";
        }
        return null;
    }
}