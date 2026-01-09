package ru.teamscore.sportsrental.dto;

import java.time.LocalDateTime;

public class OverdueRentalDTO {

    private Long rentalId;
    private LocalDateTime issueDateTime;
    private Integer hoursIssued;
    private Long overdueHours;
    private String clientContacts;

    public OverdueRentalDTO() {
    }

    public OverdueRentalDTO(Long rentalId, LocalDateTime issueDateTime, 
                           Integer hoursIssued, Long overdueHours, String clientContacts) {
        this.rentalId = rentalId;
        this.issueDateTime = issueDateTime;
        this.hoursIssued = hoursIssued;
        this.overdueHours = overdueHours;
        this.clientContacts = clientContacts;
    }

    public Long getRentalId() {
        return rentalId;
    }

    public void setRentalId(Long rentalId) {
        this.rentalId = rentalId;
    }

    public LocalDateTime getIssueDateTime() {
        return issueDateTime;
    }

    public void setIssueDateTime(LocalDateTime issueDateTime) {
        this.issueDateTime = issueDateTime;
    }

    public Integer getHoursIssued() {
        return hoursIssued;
    }

    public void setHoursIssued(Integer hoursIssued) {
        this.hoursIssued = hoursIssued;
    }

    public Long getOverdueHours() {
        return overdueHours;
    }

    public void setOverdueHours(Long overdueHours) {
        this.overdueHours = overdueHours;
    }

    public String getClientContacts() {
        return clientContacts;
    }

    public void setClientContacts(String clientContacts) {
        this.clientContacts = clientContacts;
    }
}
