# Travel Agency Reservation System

Acesta este proiectul meu pentru cursul de Programare Modulara si Paralela (MPP). Sistemul este o aplicatie client-server care ajuta o agentie de turism sa isi gestioneze rezervarile si calatoriile.

## Despre proiect

Aplicatia permite unui agent de turism sa:
- Se logheze in sistem
- Vada toate cursele si calatoriile disponibile
- Creeze si sa gestioneze rezervari pentru clienti
- Caute calatorii in functie de destinatie si de data
- Comunice cu serverul printr-un protocol de retea bazat pe JSON

Am construit proiectul folosind o arhitectura multi-modul in Gradle pentru a separa responsabilitatile si a pastra codul organizat. Baza de date integrata este SQLite, iar pentru interfata grafica a clientului principal am ales JavaFX.

## Structura proiectului

Proiectul este impartit in urmatoarele module:

- AgencyModel: Aici sunt definite entitatile principale (Trip, Reservation, OfficePerson).
- AgencyServices: Contine interfetele serviciilor pentru business logic.
- AgencyPersistence: Partea de repository, care implementeaza lucrul cu baza de date folosind JDBC.
- AgencyNetworking: Codul legat de retea, request/response si protocolul de comunicare JSON dintre client si server.
- AgencyServer: Serverul aplicatiei, gandit sa ruleze pe portul 55556.
- AgencyClientFX: Aplicatia propriu-zisa de pe care lucreaza utilizatorul final (clientul desktop de JavaFX).

Pe langa acestea, in workspace mai sunt cateva module adaugate ca alternative sau teste:
- AgencyRESTServices: O varianta de API REST implementata cu Spring Boot.
- React-Client: O varianta web opționala, scrisa in React.
- Proiect1: Cod adaugat ca un experiment anterior.

Acestea din urma nu sunt necesare pentru functionarea aplicatiei de desktop.

## Cum rulezi aplicatia

Ai nevoie sa ai pe calculator Java 11 (sau o versiune mai noua).

Ca sa rulezi programul, trebuie sa parcurgi doi pasi simpli.

1. Porneste serverul intr-un terminal folosind Gradle:
./gradlew :AgencyServer:run

2. Porneste interfata clientului grafic in alt terminal:
./gradlew :AgencyClientFX:run

Asta porneste serverul local (pe localhost:55556) si apoi lanseaza aplicatia desktop de unde un agent se poate loga. Credentials-urile de legare se iau direct din baza de date.

## Baza de date si fisiere de configurare

Aplicatia isi ia datele din "mpp.db" (situat in radacina proiectului, e vorba de o baza de date SQLite).  
Baza contine tabelele office_persons, trips si reservations.

Daca ai probleme cu porturile asigurate, fisierul de configurare al serverului este la:
AgencyServer/src/main/resources/agencyserver.properties  
Iar clientul este directionat catre acelasi port aici:
AgencyClientFX/src/main/resources/agencyclient.properties

## Detalii tehnice
Am folosit cateva sabloane de proiectare (Design Patterns) pe parcurs:
- Repository Pattern pentru a izola partea de acces la date.
- Observer Pattern pentru update-urile de pe UI din JavaFX atunci cand starea se schimba.
- Proxy Pattern pentru abstractizarea lucrului prin retea (networking).
In plus, pentru loguri folosesc Log4j2.

Autor: Farcas Gabriel
Proiect scolar pentru cursul MPP.
