#!/bin/bash

case "$1" in
  up)
    docker compose up -d
    echo "Kafka UI available at: http://localhost:8080"
    ;;
  down)
    docker compose down
    ;;
  logs)
    docker compose logs -f
    ;;
  *)
    echo "Usage: $0 {up|down|logs}"
    ;;
esac
