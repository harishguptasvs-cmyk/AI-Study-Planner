package com.studyplanner.dto;

public class AdminAnalyticsDto {
    private long totalActiveUsers;
    private double averageStudyHoursConfigured;
    private double averageMinutesLoggedPerUser;

    public AdminAnalyticsDto() {}

    public AdminAnalyticsDto(long totalActiveUsers, double averageStudyHoursConfigured, double averageMinutesLoggedPerUser) {
        this.totalActiveUsers = totalActiveUsers;
        this.averageStudyHoursConfigured = averageStudyHoursConfigured;
        this.averageMinutesLoggedPerUser = averageMinutesLoggedPerUser;
    }

    public long getTotalActiveUsers() {
        return totalActiveUsers;
    }

    public void setTotalActiveUsers(long totalActiveUsers) {
        this.totalActiveUsers = totalActiveUsers;
    }

    public double getAverageStudyHoursConfigured() {
        return averageStudyHoursConfigured;
    }

    public void setAverageStudyHoursConfigured(double averageStudyHoursConfigured) {
        this.averageStudyHoursConfigured = averageStudyHoursConfigured;
    }

    public double getAverageMinutesLoggedPerUser() {
        return averageMinutesLoggedPerUser;
    }

    public void setAverageMinutesLoggedPerUser(double averageMinutesLoggedPerUser) {
        this.averageMinutesLoggedPerUser = averageMinutesLoggedPerUser;
    }
}
