package com.fitfair.dto;

public class DashboardStatsDto {
    private long totalUsers;
    private long totalMembers;
    private long totalStaff;
    private long activeMemberships;
    private long frozenMemberships;
    private long pendingFreezeRequests;
    private long approvedFreezeRequests;
    private long rejectedFreezeRequests;
    private long totalFreezeDaysGranted;
    private long openDisputes;
    private long resolvedDisputes;

    public DashboardStatsDto() {
    }

    public DashboardStatsDto(long totalUsers, long totalMembers, long totalStaff,
                             long activeMemberships, long frozenMemberships,
                             long pendingFreezeRequests, long approvedFreezeRequests,
                             long rejectedFreezeRequests, long totalFreezeDaysGranted,
                             long openDisputes, long resolvedDisputes) {
        this.totalUsers = totalUsers;
        this.totalMembers = totalMembers;
        this.totalStaff = totalStaff;
        this.activeMemberships = activeMemberships;
        this.frozenMemberships = frozenMemberships;
        this.pendingFreezeRequests = pendingFreezeRequests;
        this.approvedFreezeRequests = approvedFreezeRequests;
        this.rejectedFreezeRequests = rejectedFreezeRequests;
        this.totalFreezeDaysGranted = totalFreezeDaysGranted;
        this.openDisputes = openDisputes;
        this.resolvedDisputes = resolvedDisputes;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(long totalMembers) {
        this.totalMembers = totalMembers;
    }

    public long getTotalStaff() {
        return totalStaff;
    }

    public void setTotalStaff(long totalStaff) {
        this.totalStaff = totalStaff;
    }

    public long getActiveMemberships() {
        return activeMemberships;
    }

    public void setActiveMemberships(long activeMemberships) {
        this.activeMemberships = activeMemberships;
    }

    public long getFrozenMemberships() {
        return frozenMemberships;
    }

    public void setFrozenMemberships(long frozenMemberships) {
        this.frozenMemberships = frozenMemberships;
    }

    public long getPendingFreezeRequests() {
        return pendingFreezeRequests;
    }

    public void setPendingFreezeRequests(long pendingFreezeRequests) {
        this.pendingFreezeRequests = pendingFreezeRequests;
    }

    public long getApprovedFreezeRequests() {
        return approvedFreezeRequests;
    }

    public void setApprovedFreezeRequests(long approvedFreezeRequests) {
        this.approvedFreezeRequests = approvedFreezeRequests;
    }

    public long getRejectedFreezeRequests() {
        return rejectedFreezeRequests;
    }

    public void setRejectedFreezeRequests(long rejectedFreezeRequests) {
        this.rejectedFreezeRequests = rejectedFreezeRequests;
    }

    public long getTotalFreezeDaysGranted() {
        return totalFreezeDaysGranted;
    }

    public void setTotalFreezeDaysGranted(long totalFreezeDaysGranted) {
        this.totalFreezeDaysGranted = totalFreezeDaysGranted;
    }

    public long getOpenDisputes() {
        return openDisputes;
    }

    public void setOpenDisputes(long openDisputes) {
        this.openDisputes = openDisputes;
    }

    public long getResolvedDisputes() {
        return resolvedDisputes;
    }

    public void setResolvedDisputes(long resolvedDisputes) {
        this.resolvedDisputes = resolvedDisputes;
    }
}
