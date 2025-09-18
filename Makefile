SERVICE_A = ./food-ordering
SERVICE_B = ./food_order_payment

.PHONY: build run down clean data

data:
	cat ./db-init/init.sql | docker compose exec -T -i postgres psql -U serviceone -d ordering_service
run:
	docker compose up --build
down:
	docker compose down
build:
	@echo "Building Java services..."
	(cd $(SERVICE_A) && ./mvnw clean package -DskipTests)
	(cd $(SERVICE_B) && ./mvnw clean package -DskipTests)
	@echo "Java services built successfully."
clean:
	@echo "Cleaning up build artifacts..."
	(cd $(SERVICE_A) && ./mvnw clean)
	(cd $(SERVICE_B) && ./mvnw clean)
	@echo "Cleanup complete."