package org.example;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// parent class of LostReport and FoundReport
public abstract class ItemReport {

    private int id;
    private int ownerId;
    private String ownerName;
    private Category category;
    private String title;
    private String description;
    private String color;
    private String brand;
    private String features;
    private LocalDate itemDate;
    private String location;
    private String photoPath;
    private String privateDetails;
    private ReportStatus status = ReportStatus.OPEN;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public abstract ReportType getType();

    public abstract String getDateLabel();

    public abstract String getLocationLabel();

    // returns the error message, or null if everything is correct
    public String validate() {
        if (isEmpty(title) || title.trim().length() < 3) {
            return "Title must have at least 3 characters";
        }
        if (title.length() > 120) {
            return "Title is too long (max 120 characters)";
        }
        if (category == null) {
            return "Choose a category";
        }
        if (itemDate == null) {
            return getDateLabel() + " is required";
        }
        if (itemDate.isAfter(LocalDate.now())) {
            return getDateLabel() + " cannot be in the future";
        }
        if (isEmpty(location)) {
            return getLocationLabel() + " is required";
        }
        if (isTooLong(color, 40)) {
            return "Color is too long (max 40 characters)";
        }
        if (isTooLong(brand, 60)) {
            return "Brand is too long (max 60 characters)";
        }
        if (isTooLong(features, 255)) {
            return "Distinguishing features is too long (max 255 characters)";
        }
        if (isTooLong(location, 150)) {
            return "Location is too long (max 150 characters)";
        }
        if (isTooLong(privateDetails, 255)) {
            return "Private details is too long (max 255 characters)";
        }
        return null;
    }

    // shows only the last 4 characters, ex: "ID 202312345" -> "********2345"
    public String getMaskedPrivateDetails() {
        if (isEmpty(privateDetails)) {
            return "";
        }
        if (privateDetails.length() <= 4) {
            return "****";
        }
        String stars = "";
        for (int i = 0; i < privateDetails.length() - 4; i++) {
            stars = stars + "*";
        }
        return stars + privateDetails.substring(privateDetails.length() - 4);
    }

    protected boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    protected boolean isTooLong(String value, int max) {
        return value != null && value.length() > max;
    }

    public String getCategoryName() {
        if (category == null) {
            return "";
        }
        return category.getName();
    }

    // used by the "Last update" column of the table
    public String getUpdatedText() {
        if (updatedAt == null) {
            return "";
        }
        return updatedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getFeatures() {
        return features;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public LocalDate getItemDate() {
        return itemDate;
    }

    public void setItemDate(LocalDate itemDate) {
        this.itemDate = itemDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getPrivateDetails() {
        return privateDetails;
    }

    public void setPrivateDetails(String privateDetails) {
        this.privateDetails = privateDetails;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return getType() + " #" + id + " - " + title;
    }
}