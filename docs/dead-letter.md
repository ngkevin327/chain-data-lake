# Dead Letter Handling

Malformed events should be preserved instead of dropped.

Initial dead-letter handling captures:

- topic
- dataset
- error code
- human-readable message
- original payload
- receive timestamp
