opensearch_url := "http://localhost:9200"
dev_index := "tutkinto"
test_data := "verrokki-backend/src/test/resources/opensearch/tutkinto-testidata.ndjson"

[working-directory: 'verrokki-index']
start-opensearch:
    @echo "Starting OpenSearch..."
    @docker compose up -d

wait-for-opensearch:
    @echo "Waiting for OpenSearch to be ready..."
    @until curl -s {{opensearch_url}}/_cluster/health > /dev/null 2>&1; do \
        echo "Still waiting..."; \
        sleep 5; \
    done
    @echo "OpenSearch is ready!"

# Lataa testidatan kehitysindeksiin
seed-dev-index: wait-for-opensearch
    @until curl -sf -o /dev/null --head {{opensearch_url}}/{{dev_index}}; do \
        echo "Waiting for index '{{dev_index}}'..."; \
        sleep 2; \
    done
    @curl -sf -X POST "{{opensearch_url}}/{{dev_index}}/_bulk?refresh=true" -H 'Content-Type: application/x-ndjson' --data-binary @{{test_data}} > /dev/null
    @echo "Index '{{dev_index}}' seeded"

[working-directory: 'verrokki-backend']
start-dev-backend:
    ./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Duser.timezone=UTC" -Dspring-boot.run.arguments="--spring.profiles.active=dev --spring.config.additional-location=classpath:/oph-configuration/application.properties"

start-all:
    just start-opensearch
    just seed-dev-index
    just start-dev-backend
