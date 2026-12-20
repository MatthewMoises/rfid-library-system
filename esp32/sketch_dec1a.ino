#include <WiFi.h>
#include <HTTPClient.h>
#include <SPI.h>
#include <Wire.h>
#include <MFRC522.h>
#include <LiquidCrystal_I2C.h>

const char* WIFI_SSID  = "YOUR WIFI NAME";
const char* WIFI_PASS  = "WIFI PASSWORD";
const char* SERVER_URL = "http://IP:8080/api/rfid/scan";
const char* DEVICE_KEY = "library-demo-key-123";

#define SS_PIN  5
#define RST_PIN 4
MFRC522 rfid(SS_PIN, RST_PIN);

LiquidCrystal_I2C* lcd = nullptr;
unsigned long lastRefresh = 0;
String lastL1 = "", lastL2 = "";

// Ipakita ang 2 lines sa LCD (16 chars bawat line)
// init() ulit bago sumulat: ibinabalik ang LCD kung nag-reset dahil sa power dip
void lcdShow(String a, String b = "", bool log = true) {
  if (log) {
    Serial.println("LCD: " + a + " | " + b);
    lastL1 = a;
    lastL2 = b;
  }
  if (!lcd) return;

  Wire.beginTransmission(0x27);
  uint8_t err = Wire.endTransmission();
  if (log) Serial.printf("I2C status: %d (0 = LCD sumasagot)\n", err);

  if (err != 0) {            // nawala ang bus, subukang ibalik
    Wire.end();
    Wire.begin(32, 33);
  }
  lcd->init();
  lcd->backlight();
  lcd->setCursor(0, 0);
  lcd->print(a.substring(0, 16));
  lcd->setCursor(0, 1);
  lcd->print(b.substring(0, 16));
}

void lcdIdle() { lcdShow("Library RFID", "Tap your card"); }

void initLcd() {
  Wire.begin(32, 33);   // SDA = D32, SCL = D33

  uint8_t addr = 0x27;  // default na gumana sa test
  for (uint8_t a = 1; a < 127; a++) {
    Wire.beginTransmission(a);
    if (Wire.endTransmission() == 0 && (a == 0x27 || a == 0x3F)) {
      addr = a;
    }
  }

  lcd = new LiquidCrystal_I2C(addr, 16, 2);
  lcd->init();
  lcd->backlight();

  Serial.print("LCD using 0x");
  Serial.println(addr, HEX);
}

// Kumuha ng text value mula sa JSON, hal. "line1":"Welcome"
String jsonField(const String& body, const char* key) {
  String k = "\"" + String(key) + "\":\"";
  int s = body.indexOf(k);
  if (s < 0) return "";
  s += k.length();
  int e = body.indexOf('"', s);
  if (e < 0) return "";
  return body.substring(s, e);
}

void connectWiFi() {
  lcdShow("Connecting WiFi", "Please wait...");
  WiFi.mode(WIFI_STA);
  WiFi.disconnect(true);
  delay(500);

  WiFi.begin(WIFI_SSID, WIFI_PASS);
  Serial.print("Connecting to WiFi");
  int tries = 0;
  while (WiFi.status() != WL_CONNECTED && tries < 40) {
    delay(500);
    Serial.print(".");
    tries++;
  }
  Serial.println();

  if (WiFi.status() == WL_CONNECTED) {
    Serial.print("Connected. ESP32 IP: ");
    Serial.println(WiFi.localIP());
    lcdShow("WiFi connected", WiFi.localIP().toString());
    delay(1500);
  } else {
    Serial.print("FAILED. Status code: ");
    Serial.println(WiFi.status());
    lcdShow("WiFi FAILED", "Check SSID/pass");
    delay(2000);
  }
}

void sendUid(const String& uid) {
  if (WiFi.status() != WL_CONNECTED) connectWiFi();
  lcdShow("Reading card...", uid);

  HTTPClient http;
  http.begin(SERVER_URL);
  http.setTimeout(5000);
  http.addHeader("Content-Type", "application/json");
  http.addHeader("X-Device-Key", DEVICE_KEY);

  int code = http.POST("{\"uid\":\"" + uid + "\"}");
  Serial.print("HTTP ");
  Serial.println(code);

  if (code > 0) {
    String body = http.getString();
    Serial.println(body);
    String l1 = jsonField(body, "line1");
    String l2 = jsonField(body, "line2");
    if (l1 == "") l1 = jsonField(body, "message");   // fallback
    if (l1 == "") l1 = "HTTP " + String(code);
    lcdShow(l1, l2);
  } else {
    Serial.println(http.errorToString(code));
    lcdShow("Server error", "Check network");
  }
  http.end();
}

void setup() {
  Serial.begin(115200);
  initLcd();
  lcdShow("Library RFID", "Starting...");
  SPI.begin(18, 19, 23, SS_PIN);
  rfid.PCD_Init();
  connectWiFi();
  Serial.println("Ready. Tap a card...");
  lcdIdle();
  lastRefresh = millis();
}

void loop() {
  // Pana-panahong redraw para bumalik ang text kahit nag-reset ang LCD
  if (millis() - lastRefresh > 3000) {
    lcdShow("Library RFID", "Tap your card", false);
    lastRefresh = millis();
  }

  if (!rfid.PICC_IsNewCardPresent() || !rfid.PICC_ReadCardSerial()) return;

  String uid = "";
  for (byte i = 0; i < rfid.uid.size; i++) {
    if (rfid.uid.uidByte[i] < 0x10) uid += "0";
    uid += String(rfid.uid.uidByte[i], HEX);
  }
  uid.toUpperCase();
  Serial.println("UID: " + uid);

  sendUid(uid);

  rfid.PICC_HaltA();
  rfid.PCD_StopCrypto1();

  // Ipakita ang mensahe nang ~3 segundo at i-redraw para makabawi kung nag-reset ang LCD
  for (int i = 0; i < 5; i++) {
    delay(600);
    lcdShow(lastL1, lastL2, false);
  }
  lastRefresh = millis();
}