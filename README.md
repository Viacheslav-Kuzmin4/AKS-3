# AKS-3
RESTful веб-сервис

|Критерий|JAX-RS|Spring REST|
|---|---|---|
|Стандарт|Да, Jakarta EE|Нет, часть Spring MVC|
|Реализации|Jersey, RESTEasy|Spring MVC|
|Настройка|Нужен Application, провайдеры, сервер|Автоконфигурация Spring Boot|
|XML/JSON|Через Jackson/JAXB-провайдеры|Через jackson-dataformat-xml|
|Наработки|Уже есть Jakarta-проект с JPA/JSF|Уже есть repository, service, controller|

Для практической работы выбираю Spring REST и развиваю my-spring-app, так как в проекте уже есть слои repository/service/controller, Spring Boot проще настроить, легче сделать content negotiation JSON/XML, XSL и тесты.


## REST API

Приложение: my-spring-app
Ресурс: Item
Префикс: /api/v1

### Эндпоинты

| Метод | URL | Код | Тело |
|---|---|---|---|
| GET | /api/v1/items | 200 | ItemListDto |
| GET | /api/v1/items/{id} | 200/404 | ItemDto |
| POST | /api/v1/items | 201 | ItemDto |
| PUT | /api/v1/items/{id} | 200/404 | ItemDto |
| DELETE | /api/v1/items/{id} | 204/404 | — |

### Форматы
- JSON: `Accept: application/json`
- XML: `Accept: application/xml`
- XSL: `/xsl/items.xsl`, `/xsl/item.xsl`
