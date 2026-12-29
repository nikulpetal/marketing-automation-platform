package com.marketing.dto;

import java.time.LocalDateTime;

public class CampaignDto {

    private Long id;
    private String name;
    private String subject;
    private String status;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private String segmentName;
    private boolean abTest;
    private int sent;
    private int opened;
    private int clicked;
    private int bounced;
    private double openRate;
    private double clickRate;
    private double bounceRate;
    private double conversionRate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public String getSegmentName() { return segmentName; }
    public void setSegmentName(String segmentName) { this.segmentName = segmentName; }

    public boolean isAbTest() { return abTest; }
    public void setAbTest(boolean abTest) { this.abTest = abTest; }

    public int getSent() { return sent; }
    public void setSent(int sent) { this.sent = sent; }

    public int getOpened() { return opened; }
    public void setOpened(int opened) { this.opened = opened; }

    public int getClicked() { return clicked; }
    public void setClicked(int clicked) { this.clicked = clicked; }

    public int getBounced() { return bounced; }
    public void setBounced(int bounced) { this.bounced = bounced; }

    public double getOpenRate() { return openRate; }
    public void setOpenRate(double openRate) { this.openRate = openRate; }

    public double getClickRate() { return clickRate; }
    public void setClickRate(double clickRate) { this.clickRate = clickRate; }

    public double getBounceRate() { return bounceRate; }
    public void setBounceRate(double bounceRate) { this.bounceRate = bounceRate; }

    public double getConversionRate() { return conversionRate; }
    public void setConversionRate(double conversionRate) { this.conversionRate = conversionRate; }

}
