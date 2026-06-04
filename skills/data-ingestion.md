# Data Ingestion Requirements

Schedule:

Every 12 hours:
- Download fixtures
- Download odds
- Download standings

Every 24 hours:
- Update completed matches

Requirements:

- Retry on failures
- Log API usage
- Deduplicate matches
- Validate incoming data

Framework:

Spring Scheduler