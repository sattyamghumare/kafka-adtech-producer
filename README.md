# 🚀 AdTech RTB Event Producer with Apache Kafka

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Kafka](https://img.shields.io/badge/Kafka-3.6.0-blue.svg)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

Production-grade **Real-Time Bidding (RTB)** event producer simulating programmatic advertising traffic at scale. Built to mirror systems at companies like **The Trade Desk, Criteo, and Google Ads**.

---

## 📊 Overview

Simulates a live ad exchange producing **100 events/second** across 3 Kafka topics — just like a real Demand-Side Platform (DSP):

| Event Type | Topic | Partitions | Real-World Purpose |
|-----------|-------|------------|-------------------|
| 🖼️ **Impressions** | `ad-impressions` | 12 | Ad view tracking & billing |
| 🖱️ **Clicks** | `ad-clicks` | 6 | Click-through rate (CTR) |
| 💰 **Conversions** | `ad-conversions` | 6 | ROI & campaign performance |

---

## 🏗️ Architecture
┌─────────────────────────────────────────────────────────┐
│ AdEventGenerator │
│ • 10 Publishers (ESPN, YouTube, TikTok...) │
│ • 10 Advertisers (Nike, Apple, Uber...) │
│ • 4 Device Types (Mobile, Desktop, CTV, Tablet) │
│ • Realistic bid prices ($0.50 - $20 CPM) │
└──────────────────────┬──────────────────────────────────┘
│ 100 events/sec
▼
┌─────────────────────────────────────────────────────────┐
│ KafkaProducer (Multi-threaded) │
│ • Exactly-once semantics (acks=all + idempotent) │
│ • Snappy compression (70% bandwidth savings) │
│ • User-ID partitioning (ordered events per user) │
│ • 4 producer threads, 32KB batch size │
└──────────────────────┬──────────────────────────────────┘
│
┌─────────────┼─────────────┐
▼ ▼ ▼
┌──────────┐ ┌──────────┐ ┌──────────────┐
│ 📥 │ │ 📥 │ │ 📥 │
│ad-impres │ │ad-clicks │ │ad-conversions│
│ -sions │ │ │ │ │
│ 12 parts │ │ 6 parts │ │ 6 parts │
└──────────┘ └──────────┘ └──────────────┘


---

## 🎯 AdTech Domain Concepts

### Programmatic Advertising Flow

User visits publisher → Ad slot available → Real-time auction (RTB)
→ Winning bid serves ad → Impression tracked → User clicks → Conversion tracked



### Key Metrics
- **CTR (Click-Through Rate)** = Clicks ÷ Impressions × 100
- **eCPM** = (Total Earnings ÷ Impressions) × 1000
- **Conversion Rate** = Conversions ÷ Clicks × 100
- **Win Rate** = Winning Bids ÷ Total Bids

### Bid Pricing Model (Realistic)
| Device | CPM Range | Why |
|--------|-----------|-----|
| 📺 **CTV** | $8 - $20 | Premium, full-screen, engaged |
| 💻 **Desktop** | $1 - $7 | Standard display |
| 📱 **Mobile** | $0.50 - $5 | Smaller screen, lower intent |
| 📋 **Tablet** | $0.30 - $3 | Mixed engagement |

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| **Java 17** | Core language |
| **Apache Kafka 3.6.0** | Distributed streaming platform |
| **Docker** | Containerized Kafka (Confluent image) |
| **Jackson** | JSON serialization |
| **SLF4J + Logback** | Logging |
| **Maven Shade** | Fat JAR packaging |

---
## 🚀 Quick Start

### Prerequisites
- Java 17+
- Docker Desktop
- Maven 3.8+

### 1. Clone & Start Kafka
```bash
git clone git@github.com:sattyamghumare/kafka-adtech-producer.git
cd kafka-adtech-producer
./scripts/start-kafka.sh


./scripts/create-topics.sh

Open project → Navigate to:
src/main/java/com/adtech/producer/AdImpressionProducer.java
→ Right-click → Run 'AdImpressionProducer.main()'


mvn clean package -DskipTests
java -jar target/kafka-adtech-producer-1.0-SNAPSHOT.jar

docker compose up --build -d
docker compose logs -f ad-producer

./scripts/consume-live.sh
