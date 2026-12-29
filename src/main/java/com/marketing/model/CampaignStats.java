package com.marketing.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaign_stats")
public class CampaignStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "campaign_id")
    private Campaign campaign;

    private int sentCount = 0;

    private int openedCount = 0;

    private int clickedCount = 0;

    private int bounceCount = 0;

    private int convertedCount = 0;

    private int sentA = 0;

    private int sentB = 0;

    private int openedA = 0;

    private int openedB = 0;

    private int clickedA = 0;

    private int clickedB = 0;

    private double openRate = 0.0;

    private double clickRate = 0.0;

    private double bounceRate = 0.0;

    private double conversionRate = 0.0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Campaign getCampaign() { return campaign; }
    public void setCampaign(Campaign campaign) { this.campaign = campaign; }

    public int getSentCount() { return sentCount; }
    public void setSentCount(int sentCount) { this.sentCount = sentCount; }

    public int getOpenedCount() { return openedCount; }
    public void setOpenedCount(int openedCount) { this.openedCount = openedCount; }

    public int getClickedCount() { return clickedCount; }
    public void setClickedCount(int clickedCount) { this.clickedCount = clickedCount; }

    public int getBounceCount() { return bounceCount; }
    public void setBounceCount(int bounceCount) { this.bounceCount = bounceCount; }

    public int getConvertedCount() { return convertedCount; }
    public void setConvertedCount(int convertedCount) { this.convertedCount = convertedCount; }

    public int getSentA() { return sentA; }
    public void setSentA(int sentA) { this.sentA = sentA; }

    public int getSentB() { return sentB; }
    public void setSentB(int sentB) { this.sentB = sentB; }

    public int getOpenedA() { return openedA; }
    public void setOpenedA(int openedA) { this.openedA = openedA; }

    public int getOpenedB() { return openedB; }
    public void setOpenedB(int openedB) { this.openedB = openedB; }

    public int getClickedA() { return clickedA; }
    public void setClickedA(int clickedA) { this.clickedA = clickedA; }

    public int getClickedB() { return clickedB; }
    public void setClickedB(int clickedB) { this.clickedB = clickedB; }

    public double getOpenRate() { return openRate; }
    public void setOpenRate(double openRate) { this.openRate = openRate; }

    public double getClickRate() { return clickRate; }
    public void setClickRate(double clickRate) { this.clickRate = clickRate; }

    public double getBounceRate() { return bounceRate; }
    public void setBounceRate(double bounceRate) { this.bounceRate = bounceRate; }

    public double getConversionRate() { return conversionRate; }
    public void setConversionRate(double conversionRate) { this.conversionRate = conversionRate; }

    /** Recalculates all percentage fields from the counters. */
    public void recalc() {
        openRate = sentCount == 0 ? 0 : Math.min(100.0, openedCount * 100.0 / sentCount);
        clickRate = sentCount == 0 ? 0 : Math.min(100.0, clickedCount * 100.0 / sentCount);
        conversionRate = sentCount == 0 ? 0 : Math.min(100.0, convertedCount * 100.0 / sentCount);
        int attempts = sentCount + bounceCount;
        bounceRate = attempts == 0 ? 0 : bounceCount * 100.0 / attempts;
    }

}
