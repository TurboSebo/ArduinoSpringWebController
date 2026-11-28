# ArduinoSpringWebController

Aplikacja webowa w Spring Boot do sterowania Arduino z poziomu przeglądarki.
Projekt na zajęcia z tworzenia aplikacji webowych.

Aplikacja wykrywa Arduino podłączone przez USB (port szeregowy), weryfikuje je
komendą identyfikacyjną i pozwala włączać oraz wyłączać diodę LED. Dostęp do
panelu jest chroniony logowaniem, a konta użytkowników zarządzane są przez
administratora.

## Funkcje

- logowanie na kontach przechowywanych w bazie danych (hasła haszowane BCrypt),
  sesja po stronie serwera, wylogowanie,
- role: **administrator** i zwykły użytkownik,
- panel administratora (`/admin.html`): tworzenie kont, blokowanie i
  odblokowywanie, usuwanie, reset hasła (hasło tymczasowe),
- wymuszona zmiana hasła tymczasowego przed dostępem do panelu,
- panel Arduino (`/arduino.html`): lista portów, połączenie i rozłączenie,
  identyfikator urządzenia, stan połączenia, sterowanie diodą LED,
- **tryb symulacji** – wirtualne Arduino, dzięki któremu aplikację można
  pokazać bez podłączonego sprzętu.

## Wymagania

- Java 17 lub nowsza,
- (opcjonalnie) Arduino Uno z wgranym szkicem z katalogu `arduino/`,
- Maven nie jest potrzebny – w repozytorium jest Maven Wrapper (`mvnw`).

## Uruchomienie

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Aplikacja startuje pod adresem <http://localhost:8080>.

Można też zbudować plik JAR i uruchomić go samodzielnie:

```bash
./mvnw clean package
java -jar target/ArduinoSpringWebController-0.0.1-SNAPSHOT.jar
```

### Domyślne konto administratora

Przy pierwszym uruchomieniu, gdy konto jeszcze nie istnieje, tworzony jest
administrator:

| Login   | Hasło       |
|---------|-------------|
| `admin` | `admin1234` |

Hasło warto zmienić zaraz po zalogowaniu. Dane domyślnego konta można ustawić w
`src/main/resources/application.properties`:

```properties
fesg.admin.username=admin
fesg.admin.password=admin1234
```

Zmiana tych wartości działa tylko przy pierwszym utworzeniu konta, czyli przy
pustej bazie.

## Konfiguracja

Ustawienia w `src/main/resources/application.properties`:

| Właściwość                | Domyślnie                      | Opis                                      |
|---------------------------|--------------------------------|-------------------------------------------|
| `fesg.simulation.enabled` | `true`                         | dodaje wirtualny port do symulacji Arduino |
| `spring.datasource.url`   | `jdbc:h2:file:./data/arduinodb` | baza H2 zapisywana w katalogu `./data/`    |

W trybie symulacji na liście portów pojawia się pozycja
`VIRTUAL_COM_FESG – Wirtualny Emulator Arduino (FESG Mock)`. Po jej wybraniu
aplikacja odpowiada tak, jakby była podłączona do prawdziwej płytki. Na
prawdziwym sprzęcie wybierz port z listy, np. `ttyACM0` lub `COM3`.

## Arduino

Szkic znajduje się w `arduino/arduino_fesg/arduino_fesg.ino`. Wgraj go przez
Arduino IDE (płytka Arduino Uno), a następnie **zamknij Serial Monitor**, bo
port może obsługiwać tylko jeden program naraz.

Protokół komunikacji: UART, 9600 baud, komendy i odpowiedzi kończone znakiem
nowej linii.

| Komenda | Odpowiedź                   | Działanie                    |
|---------|-----------------------------|------------------------------|
| `*IDN?` | `MY_FESG_ARDUINO_V1.1_WAVE` | identyfikacja urządzenia     |
| `LED:1` | `OK:LED_ON`                 | włącza diodę (pin 13)        |
| `LED:0` | `OK:LED_OFF`                | wyłącza diodę                |

Aplikacja uznaje urządzenie za właściwe Arduino, jeśli odpowiedź na `*IDN?`
zgadza się z oczekiwanym identyfikatorem.

Na Linuksie dostęp do portu szeregowego wymaga zwykle przynależności do grupy
`dialout`:

```bash
sudo usermod -aG dialout $USER   # potem wyloguj się i zaloguj ponownie
```

## API

Wszystkie endpointy wymagają zalogowania. Endpointy `/api/admin/**` wymagają
roli administratora.

| Metoda | Ścieżka                              | Opis                              |
|--------|--------------------------------------|-----------------------------------|
| POST   | `/api/auth/login`                    | logowanie                         |
| POST   | `/api/auth/logout`                   | wylogowanie                       |
| GET    | `/api/auth/me`                       | dane zalogowanego użytkownika     |
| POST   | `/api/auth/change-password`          | zmiana hasła                      |
| GET    | `/api/arduino/ports`                 | lista dostępnych portów           |
| GET    | `/api/arduino/status`                | stan połączenia i ostatnia odpowiedź |
| POST   | `/api/arduino/connect?port=NAZWA`    | połączenie z urządzeniem          |
| POST   | `/api/arduino/disconnect`            | rozłączenie                       |
| POST   | `/api/arduino/led/{0\|1}`            | wyłącza (0) lub włącza (1) diodę  |
| GET    | `/api/admin/users`                   | lista kont                        |
| POST   | `/api/admin/users`                   | utworzenie konta                  |
| POST   | `/api/admin/users/{id}/block`        | zablokowanie konta                |
| POST   | `/api/admin/users/{id}/unblock`      | odblokowanie konta                |
| POST   | `/api/admin/users/{id}/reset-password` | reset hasła (hasło tymczasowe)  |
| DELETE | `/api/admin/users/{id}`              | usunięcie konta                   |

## Struktura projektu

```
src/main/java/.../auth/         logowanie, konta, Spring Security
src/main/java/.../controller/   kontrolery REST (Arduino, uwierzytelnianie, admin)
src/main/java/.../service/      obsługa portu szeregowego i połączenia z Arduino
src/main/resources/static/      interfejs: index, arduino, admin, change-password
arduino/arduino_fesg/           szkic dla Arduino
```

## Technologie

Java 17, Spring Boot, Spring Security, Spring Data JPA, baza H2,
[jSerialComm](https://fazecast.github.io/jSerialComm/) do obsługi portu
szeregowego, HTML/CSS/JavaScript po stronie przeglądarki.

## Licencja

Zobacz plik `LICENSE`.