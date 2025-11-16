# Start PostgreSQL container
docker-compose up -d

# Run Maven tests (unit + integration)
mvn clean test

# Generate JaCoCo coverage report
mvn jacoco:report

Write-Host "All steps completed. Open target/site/jacoco/index.html to view coverage."
