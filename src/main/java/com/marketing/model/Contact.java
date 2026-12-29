package com.marketing.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    private String firstName;

    private String lastName;

    private String company;

    private String phone;

    @Column(name = "lead_score")
    private int leadScore = 0;

    private String status = "NEW";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_engaged_at")
    private LocalDateTime lastEngagedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getLeadScore() { return leadScore; }
    public void setLeadScore(int leadScore) { this.leadScore = leadScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastEngagedAt() { return lastEngagedAt; }
    public void setLastEngagedAt(LocalDateTime lastEngagedAt) { this.lastEngagedAt = lastEngagedAt; }

    public String getFullName() {
        String f = firstName == null ? "" : firstName;
        String l = lastName == null ? "" : lastName;
        String n = (f + " " + l).trim();
        return n.isEmpty() ? email : n;
    }

    /** HOT / WARM / COLD based on the configured thresholds. */
    public String getLevel() {
        return com.marketing.util.LeadScore.level(leadScore);
    }

}
