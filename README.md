# ArduinoSpringWebController
Project for a classes on creating web applications.

## Logowanie (szkielet)

Strona startowa `/` zawiera przygotowany formularz logowania. Panel Arduino jest
dostępny pod `/arduino.html`. Na tym etapie formularz nie uwierzytelnia
użytkowników, a panel ani API Arduino nie są chronione — nie należy traktować
tego jako gotowego mechanizmu bezpieczeństwa.

`AuthenticationService` definiuje kontrakt do przyszłej implementacji:
administrator będzie mógł tworzyć konta, blokować je, usuwać i resetować hasła.
Reset powinien ustawiać hasło tymczasowe, a konto musi wymagać jego zmiany przed
dostępem do panelu. Logika kont, przechowywanie haseł i połączenie z bazą danych
pozostają do wdrożenia.