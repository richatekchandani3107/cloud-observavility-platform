.PHONY: help build test docker-build helm-install clean

APP_NAME := incident-service
VERSION := 1.0.0
DOCKER_REGISTRY := your-registry
NAMESPACE := incident-management

help: ## Show this help
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-20s\033[0m %s\n", $$1, $$2}'

build: ## Build Java application
	mvn clean package -DskipTests

test: ## Run tests
	mvn test

docker-build: build ## Build Docker image
	docker build -t $(DOCKER_REGISTRY)/$(APP_NAME):$(VERSION) .
	docker tag $(DOCKER_REGISTRY)/$(APP_NAME):$(VERSION) $(DOCKER_REGISTRY)/$(APP_NAME):latest

docker-push: docker-build ## Push Docker image
	docker push $(DOCKER_REGISTRY)/$(APP_NAME):$(VERSION)
	docker push $(DOCKER_REGISTRY)/$(APP_NAME):latest

helm-lint: ## Lint Helm chart
	helm lint helm-charts/$(APP_NAME)

helm-install: ## Install Helm chart
	helm upgrade --install $(APP_NAME) ./helm-charts/$(APP_NAME) \
		--namespace $(NAMESPACE) \
		--create-namespace \
		--set image.repository=$(DOCKER_REGISTRY)/$(APP_NAME) \
		--set image.tag=$(VERSION)

helm-uninstall: ## Uninstall Helm chart
	helm uninstall $(APP_NAME) --namespace $(NAMESPACE)

local-db: ## Start local PostgreSQL
	docker run -d \
		--name postgres-incident \
		-p 5432:5432 \
		-e POSTGRES_DB=incident_db \
		-e POSTGRES_USER=postgres \
		-e POSTGRES_PASSWORD=postgres \
		postgres:15-alpine

clean: ## Clean build artifacts
	mvn clean
	docker rmi $(DOCKER_REGISTRY)/$(APP_NAME):$(VERSION) || true