docker exec -it kafka bash -lc "kafka-topics --bootstrap-server localhost:9092 --create --topic login-events --partitions 1 --replication-factor 1"

# cmd start producer & sent message