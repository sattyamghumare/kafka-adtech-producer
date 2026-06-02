package org.adtech.model;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.Serializable;


public class AdImpression implements Serializable{

    @JsonProperty("event_id")
    private String eventId;

    @JsonProperty("event_type")
    private String eventType; // IMPRESSION, CLICK, CONVERSION

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("device_id")
    private String deviceId;

    @JsonProperty("publisher_id")
    private String publisherId;

    @JsonProperty("publisher_name")
    private String publisherName; // ESPN, CNN, YouTube, etc.

    @JsonProperty("advertiser_id")
    private String advertiserId;

    @JsonProperty("advertiser_name")
    private String advertiserName; // Nike, Apple, etc.

    @JsonProperty("campaign_id")
    private String campaignId;

    @JsonProperty("creative_id")
    private String creativeId;

    @JsonProperty("bid_price")
    private double bidPrice; // In USD

    @JsonProperty("win_price")
    private double winPrice; // Actual clearing price

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("device_type")
    private String deviceType; // MOBILE, DESKTOP, TABLET, CTV

    @JsonProperty("os")
    private String os; // iOS, Android, Windows, macOS, Roku

    @JsonProperty("browser")
    private String browser;

    @JsonProperty("country")
    private String country;

    @JsonProperty("city")
    private String city;

    @JsonProperty("timestamp")
    private long timestamp;

    @JsonProperty("ip_address")
    private String ipAddress;

    public AdImpression(){}

    public String getEventId(){return eventId;}
    public void setEventId(String eventId){this.eventId = eventId;}

    public String getEventType(){return eventType;}
    public void setEventType(String eventType){this.eventType = eventType;}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getPublisherId() { return publisherId; }
    public void setPublisherId(String publisherId) { this.publisherId = publisherId; }

    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }


    public String getAdvertiserId() { return advertiserId; }
    public void setAdvertiserId(String advertiserId) { this.advertiserId = advertiserId; }

    public String getAdvertiserName() { return advertiserName; }
    public void setAdvertiserName(String advertiserName) { this.advertiserName = advertiserName; }

    public String getCampaignId() { return campaignId; }
    public void setCampaignId(String campaignId) { this.campaignId = campaignId; }

    public String getCreativeId() { return creativeId; }
    public void setCreativeId(String creativeId) { this.creativeId = creativeId; }

    public double getBidPrice() { return bidPrice; }
    public void setBidPrice(double bidPrice) { this.bidPrice = bidPrice; }

    public double getWinPrice(double v) { return winPrice; }
    public void setWinPrice(double winPrice) { this.winPrice = winPrice; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public String getBrowser() { return browser; }
    public void setBrowser(String browser) { this.browser = browser; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String toJson() throws Exception {
        return new ObjectMapper().writeValueAsString(this);
    }

}
