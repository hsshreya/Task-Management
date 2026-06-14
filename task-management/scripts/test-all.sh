#!/bin/sh
set -e
echo "Running all service tests..."

for svc in auth-service task-service file-service notification-service api-gateway; do
  echo "\n=== $svc ==="
  cd services/$svc && ./mvnw test -q && cd ../..
done

echo "\n=== frontend ==="
cd frontend && npm test && cd ..

echo "\nAll tests passed!"
