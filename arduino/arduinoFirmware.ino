/*
 * ArduinoSpringWebController - szkic dla Arduino (Uno)
 * Etap 1: sterowanie diodą LED z aplikacji webowej.
 *
 * Protokół: UART 9600 baud, komendy i odpowiedzi kończone znakiem nowej linii
 *   *IDN?  -> MY_FESG_ARDUINO_V1.1_WAVE  (wymagane przez weryfikator w Javie)
 *   LED:1  -> OK:LED_ON
 *   LED:0  -> OK:LED_OFF
 *   inne   -> ERR:UNKNOWN
 */
 
const char DEVICE_ID[] = "MY_FESG_ARDUINO_V1.1_WAVE";
const uint8_t LED_PIN = LED_BUILTIN;   // pin 13 na Uno
 
const uint8_t BUF_SIZE = 32;
char    buf[BUF_SIZE];
uint8_t len = 0;
bool    overflow = false;
 
void handleCommand(const char *cmd) {
  if (strcmp(cmd, "*IDN?") == 0) {
    Serial.println(DEVICE_ID);
  } else if (strcmp(cmd, "LED:1") == 0) {
    digitalWrite(LED_PIN, HIGH);
    Serial.println(F("OK:LED_ON"));
  } else if (strcmp(cmd, "LED:0") == 0) {
    digitalWrite(LED_PIN, LOW);
    Serial.println(F("OK:LED_OFF"));
  } else {
    Serial.println(F("ERR:UNKNOWN"));
  }
}
 
void setup() {
  pinMode(LED_PIN, OUTPUT);
  digitalWrite(LED_PIN, LOW);
  Serial.begin(9600);
}
 
void loop() {
  while (Serial.available() > 0) {
    char c = (char)Serial.read();
 
    if (c == '\r') continue;           // obsługa \r\n
 
    if (c == '\n') {
      if (overflow) {
        Serial.println(F("ERR:TOO_LONG"));
      } else if (len > 0) {
        buf[len] = '\0';
        handleCommand(buf);
      }
      len = 0;
      overflow = false;
    } else if (len < BUF_SIZE - 1) {
      buf[len++] = c;
    } else {
      overflow = true;               // za długa linia - odrzucamy do końca
    }
  }
}
 
