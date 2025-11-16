# Makefile for SDET assignment

# Default target
.PHONY: all
all: clean build test coverage

# Clean project
.PHONY: clean
clean:
	mvn clean

# Build project
.PHONY: build
build:
	mvn compile

# Run all tests (unit + integration)
.PHONY: test
test:
	mvn test

# Generate Jacoco coverage report
.PHONY: coverage
coverage:
	mvn jacoco:report

# Run app in background (optional)
.PHONY: run
run:
	mvn spring-boot:run

# Stop Docker containers (if using Postgres)
.PHONY: docker-down
docker-down:
	docker-compose down

# Start Docker containers (if using Postgres)
.PHONY: docker-up
docker-up:
	docker-compose up -d

# Shortcut: Run everything (docker + tests + coverage)
.PHONY: all-docker
all-docker: docker-up test coverage
