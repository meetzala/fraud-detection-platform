# Contributing to fraud-detection-platform

## Setup

1. Fork the repository
2. Clone: `git clone https://github.com/meetzala/fraud-detection-platform.git`
3. Start local stack: `docker-compose up -d`
4. Java service: `cd java-service && mvn spring-boot:run`
5. Python service: `cd python-service && pip install -r requirements.txt && uvicorn src.main:app --port 8001`

## Testing

```bash
# Java tests
cd java-service && mvn test

# Python tests
cd python-service && pip install pytest pytest-asyncio && pytest src/test/ -v

# Load test
k6 run k6/load-test.js
```

## Pull Request Process

1. Ensure all tests pass
2. Update README if changing API
3. Add ADR for architectural changes
4. Update Limitations if behavior changes
5. Submit PR with clear description