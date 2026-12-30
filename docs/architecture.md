# Arkitektura e ScholarFlow

## 1. Përshkrimi

ScholarFlow është një aplikacion web me arkitekturë
monolitike të organizuar në shtresa.

## 2. Teknologjitë

- Java 21
- Spring Boot 4.2.1
- Spring MVC
- Thymeleaf
- Spring Data JPA
- PostgreSQL
- Spring Security
- Maven Wrapper

Spring Data JPA, PostgreSQL dhe Spring Security
do të integrohen në fazat pasuese.

## 3. Shtresat e aplikacionit

- Controller: trajton kërkesat HTTP.
- Service: implementon logjikën e biznesit.
- Repository: komunikon me bazën e të dhënave.
- Entity: përfaqëson entitetet e bazës së të dhënave.
- DTO: transferon dhe validon të dhënat.
- Config: përmban konfigurimet e aplikacionit.
- Exception: menaxhon përjashtimet dhe gabimet.

## 4. Rrjedha e komunikimit

Përdoruesi -> Controller -> Service -> Repository
-> PostgreSQL

## 5. Arsyetimi

Arkitektura me shtresa është zgjedhur për ndarjen
e përgjegjësive, mirëmbajtjen, testimin dhe
zhvillimin paralel nga dy anëtaret e ekipit.