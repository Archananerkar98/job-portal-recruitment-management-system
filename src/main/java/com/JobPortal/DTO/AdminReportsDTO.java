
package com.JobPortal.DTO;

public class AdminReportsDTO {

    private long totalApplications;
    private long applied;
    private long underReview;
    private long shortlisted;
    private long selected;
    private long rejected;
    private long withdrawn;

    public AdminReportsDTO() {
    }

    public AdminReportsDTO(
            long totalApplications,
            long applied,
            long underReview,
            long shortlisted,
            long selected,
            long rejected,
            long withdrawn) {

        this.totalApplications = totalApplications;
        this.applied = applied;
        this.underReview = underReview;
        this.shortlisted = shortlisted;
        this.selected = selected;
        this.rejected = rejected;
        this.withdrawn = withdrawn;
    }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getApplied() { return applied; }
    public void setApplied(long applied) { this.applied = applied; }

    public long getUnderReview() { return underReview; }
    public void setUnderReview(long underReview) { this.underReview = underReview; }

    public long getShortlisted() { return shortlisted; }
    public void setShortlisted(long shortlisted) { this.shortlisted = shortlisted; }

    public long getSelected() { return selected; }
    public void setSelected(long selected) { this.selected = selected; }

    public long getRejected() { return rejected; }
    public void setRejected(long rejected) { this.rejected = rejected; }

    public long getWithdrawn() { return withdrawn; }
    public void setWithdrawn(long withdrawn) { this.withdrawn = withdrawn; }
}
