# Configuration cleanup — October 2021

* Raw Kafka topic **legacy aliases** removed from `reference.conf` (see
  `kafka-topic-legacy-removal.md` for mapping).
* No runtime loader referenced those keys; behavior for consumers is unchanged
  as long as canonical `topics` entries are used in operational scripts.
