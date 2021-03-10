# Bronze Schema Descriptors

Bronze outputs use explicit schema descriptors so Spark write logic and Glue registration stay aligned.

The initial descriptor covers:

- chain
- event identifier
- event timestamp
- raw payload
