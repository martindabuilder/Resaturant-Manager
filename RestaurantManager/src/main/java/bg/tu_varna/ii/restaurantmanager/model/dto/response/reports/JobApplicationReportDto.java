package bg.tu_varna.ii.restaurantmanager.model.dto.response.reports;

public class JobApplicationReportDto {
    private final long totalApplications;
    private final long pendingApplications;
    private final long approvedApplications;
    private final long rejectedApplications;

    public JobApplicationReportDto(
            long totalApplications,
            long pendingApplications,
            long approvedApplications,
            long rejectedApplications) {

        this.totalApplications = totalApplications;
        this.pendingApplications = pendingApplications;
        this.approvedApplications = approvedApplications;
        this.rejectedApplications = rejectedApplications;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public long getPendingApplications() {
        return pendingApplications;
    }

    public long getApprovedApplications() {
        return approvedApplications;
    }

    public long getRejectedApplications() {
        return rejectedApplications;
    }
}
