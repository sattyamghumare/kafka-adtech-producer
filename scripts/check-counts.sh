#!/bin/bash
BOOTSTRAP="localhost:9092"
CONTAINER="kafka"

echo "============================================"
echo "📊 KAFKA TOPIC MESSAGE COUNTS"
echo "============================================"

total=0
for topic in ad-impressions ad-clicks ad-conversions; do
  count=$(docker exec $CONTAINER kafka-run-class kafka.tools.GetOffsetShell \
    --broker-list $BOOTSTRAP --topic $topic --time -1 2>/dev/null | \
    awk -F: '{sum+=$3} END {print sum}')
  
  if [ -z "$count" ]; then count=0; fi
  
  case $topic in
    ad-impressions) icon="🖼️" ;;
    ad-clicks)      icon="🖱️" ;;
    ad-conversions) icon="💰" ;;
  esac
  
  printf "%s %-18s: %'d\n" "$icon" "$topic" "$count"
  total=$((total + count))
done

echo "--------------------------------------------"
printf "📊 %-18s: %'d\n" "TOTAL EVENTS" "$total"
echo "============================================"
