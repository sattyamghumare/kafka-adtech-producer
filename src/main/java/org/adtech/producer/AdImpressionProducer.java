package org.adtech.producer;
import org.adtech.generator.AdEventGenerator;
import org.adtech.model.AdImpression;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class AdImpressionProducer {

    private static final String IMPRESSION_TOPIC =  "ad-impressions";
    private static final String CLICKS_TOPIC = "ad-clicks";
    private static final String CONVERSION_TOPIC = "ad-conversions";

    private static final String BOOTSTRAP_SERVERS = "localhost:9092";

    // Traffic simulation
    private static final int EVENTS_PER_SECOND = 100;
    private static final int PRODUCER_THREADS = 4;

    private final AdEventGenerator generator = new AdEventGenerator();
    private final KafkaProducer<String, String> producer;
    private final AtomicLong impressionCount = new AtomicLong();
    private final AtomicLong clickCount = new AtomicLong(0);
    private final AtomicLong conversionCount = new AtomicLong(0);
    private volatile boolean running = true;

    public AdImpressionProducer(){
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);

        // Durability - exactly-once semantics
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        // Performance - high throughput config
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 32768);     // 32KB batches
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "snappy");
        props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432); // 32MB

        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 100);

        this.producer = new KafkaProducer<>(props);

    }

    public void start() {
        System.out.println("=".repeat(60));
        System.out.println("🚀 AdTech RTB Event Producer Started");
        System.out.println("=".repeat(60));
        System.out.printf("📍 Bootstrap Servers : %s%n", BOOTSTRAP_SERVERS);
        System.out.printf("📨 Events/sec        : %d%n", EVENTS_PER_SECOND);
        System.out.printf("🧵 Producer Threads  : %d%n", PRODUCER_THREADS);
        System.out.println("=".repeat(60));
        System.out.println();

        ScheduledExecutorService metricsExecutors = Executors.newSingleThreadScheduledExecutor();
        metricsExecutors.scheduleAtFixedRate(this::printMetrics, 5, 5, TimeUnit.SECONDS);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n Shutting down...");
            running = false;
            metricsExecutors.shutdown();

            try {

                Thread.sleep(1000);
                producer.flush();
                producer.close();
                System.out.println("✅ Producer closed. Final stats: ");
                printStats();

            } catch (Exception e) {

                e.printStackTrace();
            }
        }));

        ExecutorService executor = Executors.newFixedThreadPool(PRODUCER_THREADS);

        for (int i = 0; i < PRODUCER_THREADS; i++) {
            final int threadId = i;
            executor.submit(() -> produceEvents(threadId));
        }
    }

       private void produceEvents(int threadId){
        while(running){
            try{
                AdImpression event = generator.generate();

                String json = event.toJson();
                String key = event.getUserId(); // Partition by user for ordering

                // Route to correct topic based on event type
                String topic = switch (event.getEventType()){
                    case "IMPRESSION" -> IMPRESSION_TOPIC;
                    case "CLICK" -> CLICKS_TOPIC;
                    case "CONVERSION" -> CONVERSION_TOPIC;
                    default -> IMPRESSION_TOPIC;
                };

                ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, json);

                producer.send(record, ((metadata, exception) -> {
                    if (exception != null){

                        System.out.printf("✗ Error Sending to %s: %s%n",topic,exception.getMessage());
                    }else{
                        switch (event.getEventType()){
                            case "IMPRESSION" -> impressionCount.incrementAndGet();
                            case "CLICK" -> clickCount.incrementAndGet();
                            case "CONVERSION" -> conversionCount.incrementAndGet();
                        }
                    }

                    if (Math.random() < 0.02) {
                        printSampleEvent(event, topic, metadata);
                    }


                }));

                long sleepMs = (1000L * PRODUCER_THREADS / EVENTS_PER_SECOND);
                Thread.sleep(sleepMs);
            }catch(InterruptedException e){

                Thread.currentThread().interrupt();
                break;
           }catch (Exception e) {
                System.err.printf("✗ Error in thread-%d: %s%n", threadId, e.getMessage());
            }
        }
    }

    private void printSampleEvent(AdImpression event, String topic, RecordMetadata metadata){
        System.out.printf("│ %-12s │ %-12s │ %-15s │ %-15s │ $%6.2f │ part=%d offset=%d%n",
                event.getEventType(),
                abbreviate(event.getPublisherName(), 12),
                abbreviate(event.getAdvertiserName(), 15),
                event.getDeviceType(),
                event.getBidPrice(),
                metadata.partition(),
                metadata.offset()
        );
    }

    private void printMetrics() {
        long total = impressionCount.get() + clickCount.get() + conversionCount.get();
        double clickRate = impressionCount.get() > 0 ?
                (clickCount.get() * 100.0 / impressionCount.get()) : 0;

        System.out.println();
        System.out.println("=".repeat(60));
        System.out.printf("📊 TOTAL: %d | 🖼️ Impressions: %d | 🖱️ Clicks: %d | 💰 Conversions: %d%n",
                total, impressionCount.get(), clickCount.get(), conversionCount.get());
        System.out.printf("📈 CTR (Click-Through Rate): %.2f%%%n", clickRate);
        System.out.println("=".repeat(60));
    }

    private void printStats() {
        long total = impressionCount.get() + clickCount.get() + conversionCount.get();
        System.out.printf("Total Events    : %d%n", total);
        System.out.printf("Impressions     : %d%n", impressionCount.get());
        System.out.printf("Clicks          : %d%n", clickCount.get());
        System.out.printf("Conversions     : %d%n", conversionCount.get());
    }

    private String abbreviate(String str, int maxLen) {
        return str.length() > maxLen ? str.substring(0, maxLen - 1) + "…" : str;
    }

    public static void main(String[] args) {
        AdImpressionProducer producer = new AdImpressionProducer();
        producer.start();
    }
}
