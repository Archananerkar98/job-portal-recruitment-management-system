
package com.JobPortal.DTO;

public class JobSeekerDashboardDTO {

    private long totalApplications;
    private long pendingApplications;
    private long shortlistedApplications;
    private long selectedApplications;
    private long scheduledInterviews;

    public JobSeekerDashboardDTO() {
    }

    public JobSeekerDashboardDTO(
            long totalApplications,
            long pendingApplications,
            long shortlistedApplications,
            long selectedApplications,
            long scheduledInterviews) {

        this.totalApplications = totalApplications;
        this.pendingApplications = pendingApplications;
        this.shortlistedApplications = shortlistedApplications;
        this.selectedApplications = selectedApplications;
        this.scheduledInterviews = scheduledInterviews;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getPendingApplications() {
        return pendingApplications;
    }

    public void setPendingApplications(long pendingApplications) {
        this.pendingApplications = pendingApplications;
    }

    public long getShortlistedApplications() {
        return shortlistedApplications;
    }

    public void setShortlistedApplications(long shortlistedApplications) {
        this.shortlistedApplications = shortlistedApplications;
    }

    public long getSelectedApplications() {
        return selectedApplications;
    }

    public void setSelectedApplications(long selectedApplications) {
        this.selectedApplications = selectedApplications;
    }

    public long getScheduledInterviews() {
        return scheduledInterviews;
    }

    public void setScheduledInterviews(long scheduledInterviews) {
        this.scheduledInterviews = scheduledInterviews;
    }
}
