package org.adtech.generator;
import org.adtech.model.AdImpression;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class AdEventGenerator {
    private static final String[] EVENT_TYPES = {"IMPRESSION", "IMPRESSION", "IMPRESSION", "CLICK", "CONVERSION"};
    private static final String[] PUBLISHERS = {
            "ESPN", "CNN", "YouTube", "Facebook", "Instagram",
            "TikTok", "Reddit", "Bloomberg", "Forbes", "Weather.com"
    };

    private static final String[] ADVERTISERS = {
            "Nike", "Apple", "Samsung", "Amazon", "Coca-Cola",
            "Toyota", "Netflix", "Spotify", "Airbnb", "Uber"
    };

    private static final String[] DEVICE_TYPES = {"MOBILE", "DESKTOP", "TABLET", "CTV"};
    private static final String[] OS_LIST = {"iOS", "Android", "Windows", "macOS", "Roku", "Fire TV"};

    private static final String[] BROWSERS = {"Chrome", "Safari", "Firefox", "Edge", "Samsung Internet", "In-App"};
    private static final String[] COUNTRIES = {"US", "IN", "UK", "CA", "DE", "BR", "JP", "AU", "FR", "SG"};

    private static final Map<String, String[]> CITIES = Map.of(
            "US", new String[]{"New York", "Los Angeles", "Chicago", "San Francisco", "Miami"},
            "IN", new String[]{"Mumbai", "Delhi", "Bangalore", "Hyderabad", "Chennai"},
            "UK", new String[]{"London", "Manchester", "Birmingham", "Edinburgh"},
            "CA", new String[]{"Toronto", "Vancouver", "Montreal"},
            "DE", new String[]{"Berlin", "Munich", "Hamburg"}
            );

    private final Random random = ThreadLocalRandom.current();

    public AdImpression generate(){


        AdImpression event = new AdImpression();
        String eventType = EVENT_TYPES[random.nextInt(EVENT_TYPES.length)];
        String publisher = PUBLISHERS[random.nextInt(PUBLISHERS.length)];
        String advertiser = ADVERTISERS[random.nextInt(ADVERTISERS.length)];
        String country = COUNTRIES[random.nextInt(COUNTRIES.length)];
        String deviceType = DEVICE_TYPES[random.nextInt(DEVICE_TYPES.length)];
        String os = OS_LIST[random.nextInt(OS_LIST.length)];
        String browser = BROWSERS[random.nextInt(BROWSERS.length)];

        //get random city for country

        String[] countryCities = CITIES.getOrDefault(country, new String[]{"Unknown"});
        String city = countryCities[random.nextInt(countryCities.length)];

        // Bid price logic: varies by device type

        double bidPrice = switch (deviceType){
            case "CTV" -> 8.0 + random.nextDouble() * 12.0; // $8-$20 (premium)
            case "MOBILE" -> 0.5 + random.nextDouble() * 4.5; //$0.5-$5
            case "DESKTOP" -> random.nextDouble() * 6.0; // $1-$7
            default -> 0.3 + random.nextDouble() * 3.0;
        };

        double winPrice = bidPrice * (0.7 + random.nextDouble() + 0.3);

        event.setEventId(UUID.randomUUID().toString());
        event.setEventType(eventType);
        event.setUserId("user_"+ random.nextInt(100000));
        event.setDeviceId("device_" + UUID.randomUUID().toString().substring(0,16));
        event.setPublisherId("pub_" + publisher.toLowerCase());
        event.setPublisherName(publisher);
        event.setAdvertiserId("adv_" + advertiser.toLowerCase());
        event.setAdvertiserName(advertiser);
        event.setCampaignId("camp_" + random.nextInt(5000));
        event.setCreativeId("creative_" + UUID.randomUUID().toString().substring(0, 8));
        event.setBidPrice(Math.round(bidPrice * 100.0) / 100.0);
        event.setWinPrice(Math.round(winPrice * 100.0) / 100.0);
        event.setCurrency("USD");
        event.setDeviceType(deviceType);
        event.setOs(os);
        event.setBrowser(browser);
        event.setCountry(country);
        event.setCity(city);
        event.setTimestamp(System.currentTimeMillis());
        event.setIpAddress(random.nextInt(256) + "." + random.nextInt(256) + "." +
                random.nextInt(256) + "." + random.nextInt(256));


        return event;
    };


}
