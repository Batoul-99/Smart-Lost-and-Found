package org.example;

public class LostReport extends ItemReport {

    @Override
    public ReportType getType() {
        return ReportType.LOST;
    }

    @Override
    public String getDateLabel() {
        return "Date lost";
    }

    @Override
    public String getLocationLabel() {
        return "Place where it was lost";
    }

    @Override
    public String validate() {
        String error = super.validate();
        if (error != null) {
            return error;
        }
        // a lost item needs some details so people can recognise it
        if (isEmpty(getDescription()) && isEmpty(getFeatures())) {
            return "Write a description or some distinguishing features";
        }
        return null;
    }
}