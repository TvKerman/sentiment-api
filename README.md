# Sentiment API (Java + Kubernetes)

Проект представляет собой Java-приложение (Spring Boot) с mock-анализом тональности текста, упакованное в Docker-контейнер и подготовленное для развертывания в кластере Kubernetes.

## 🛠 Стек технологий
* **Язык:** Java 17, Spring Boot 3.2.3
* **Контейнеризация:** Docker (Multi-stage build, размер образа < 150 МБ)
* **Оркестрация:** Kubernetes (Deployment, Service, Ingress, HPA)
* **Мониторинг:** Prometheus, Grafana (через Prometheus Operator)

## Структура проекта
```text
.
├── src/                     # Исходный код Java (REST-контроллер, настройки)
├── Dockerfile               # Многоэтапная сборка легковесного образа
├── pom.xml                  # Зависимости Maven
├── k8s/                     # Манифесты Kubernetes
│   ├── deployment.yaml      # 3 реплики приложения
│   ├── service.yaml         # Service типа LoadBalancer
│   ├── ingress.yaml         # Маршрутизация по домену sentiment.local
│   ├── hpa.yaml             # Автомасштабирование по CPU (3-10 реплик)
│   └── servicemonitor.yaml  # Интеграция с Prometheus
└── README.md
```

## Сборка приложения

Для сборки Docker-образа выполнить команду в корневой папке проекта:
```bash
docker build -t sentiment-api:v1 .
```

*(После сборки образ необходимо сделать доступным внутри кластера Kubernetes).*

## Развертывание в Kubernetes

Применить все подготовленные манифесты одной командой:
```bash
kubectl apply -f k8s/
```

Проверить статус развертывания (должно создаться 3 пода в статусе `Running`):
```bash
kubectl get pods
kubectl get hpa
```

## Тестирование API

Приложение имеет эндпоинт для анализа тональности. Пример запроса:
```bash
curl "http://sentiment.local/api/sentiment?text=great"
```
`sentiment.local` — это кастомное локальное доменное имя (**hostname**), которое используется в конфигурации **Ingress** (`ingress.yaml`) для маршрутизации входящего трафика на приложение.

Так как это не реальный домен в интернете, для его работы необходимо локально прописать подмену имени на IP адрес **Ingress**.

Ожидаемый ответ:
```json
{"input_text":"This is a great project","sentiment":"positive"}
```

## Мониторинг
В проекте настроена интеграция с Prometheus (через `ServiceMonitor`). Сбор метрик осуществляется с эндпоинта `/actuator/prometheus` на порту `8080`.
