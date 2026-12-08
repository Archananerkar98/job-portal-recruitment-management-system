package com.JobPortal.DTO;

public class RecruiterDashboardDTO {

    private long totalJobsPosted;
    private long activeJobs;
    private long totalApplications;
    private long pendingApplications;
    private long shortlistedCandidates;

    public RecruiterDashboardDTO() {
    }

    public RecruiterDashboardDTO(
            long totalJobsPosted,
            long activeJobs,
            long totalApplications,
            long pendingApplications,
            long shortlistedCandidates) {

        this.totalJobsPosted = totalJobsPosted;
        this.activeJobs = activeJobs;
        this.totalApplications = totalApplications;
        this.pendingApplications = pendingApplications;
        this.shortlistedCandidates = shortlistedCandidates;
    }

    public long getTotalJobsPosted() {
        return totalJobsPosted;
    }

    public void setTotalJobsPosted(long totalJobsPosted) {
        this.totalJobsPosted = totalJobsPosted;
    }

    public long getActiveJobs() {
        return activeJobs;
    }

    public void setActiveJobs(long activeJobs) {
        this.activeJobs = activeJobs;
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

    public long getShortlistedCandidates() {
        return shortlistedCandidates;
    }

    public void setShortlistedCandidates(long shortlistedCandidates) {
        this.shortlistedCandidates = shortlistedCandidates;
    }
}