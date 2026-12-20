# RFID-Integrated Library Management System

A web-based library system with RFID-based reservation approval and attendance monitoring.
Students reserve books online. When a registered student taps an RFID card on the reader,
the system records the time in, approves the student's pending reservations, and creates
borrow records. A second tap records the time out.

Project proposal for the Lyceum of St Dominic Inc., College of Business and Computer Studies.

## Features
- Student and administrator web pages
- Book search and online reservation (status: PENDING)
- Automatic approval of up to 3 pending reservations on time in, with a 7-day due date
- Library attendance (time in and time out) using the same RFID card
- Admin pages for books, reservations, borrow records, attendance, and student cards
- Immediate feedback on a 16x2 I2C LCD for every card tap
- Password hashing (bcrypt) and a device key (`X-Device-Key`) for the reader

## Tech stack
| Part | Technology |
|---|---|
| Backend | Java, Spring Boot, Spring Data JPA |
| Database | MySQL |
| Frontend | HTML, CSS, JavaScript |
| Reader unit | ESP32, RC522 RFID module, 16x2 I2C LCD (Arduino IDE) |

## Project structure
```
.
├── src/            Spring Boot application (controller, service, repository, entity, DTO)
├── esp32/          Arduino sketch for the RFID reader unit
├── docs/           Project paper and diagrams
└── pom.xml
```

## How to run the web application
1. Install Java and MySQL.
2. Create an empty database named `library_repository`.
3. Open `src/main/resources/application.properties` and set your MySQL username and password.
   Also change the seeded admin password (`admin.seed.password`).
4. Start the application:
   ```
   ./mvnw spring-boot:run        (Windows: mvnw.cmd spring-boot:run)
   ```
5. Open `http://localhost:8080` in a browser.

## RFID reader unit
Open the sketch in the `esp32` folder with the Arduino IDE and set these values:
```cpp
const char* WIFI_SSID  = "YOUR_WIFI_NAME";
const char* WIFI_PASS  = "YOUR_WIFI_PASSWORD";
const char* SERVER_URL = "http://YOUR_LAPTOP_IP:8080/api/rfid/scan";
const char* DEVICE_KEY = "YOUR_DEVICE_KEY";
```
The ESP32 and the laptop must be on the same 2.4 GHz network.
Libraries needed: MFRC522 and LiquidCrystal I2C.

### Wiring
| RC522 | ESP32 |
|---|---|
| SDA | D5 |
| SCK | D18 |
| MOSI | D23 |
| MISO | D19 |
| RST | D4 |
| 3.3V | 3V3 |
| GND | GND |

| LCD (I2C) | ESP32 |
|---|---|
| VCC | VIN (5V) |
| GND | GND |
| SDA | D32 |
| SCL | D33 |

## API (reader unit)
`POST /api/rfid/scan` with header `X-Device-Key` and body `{"uid": "<card uid>"}`.
The response contains the action (TIME_IN, TIME_OUT, IGNORED) and two lines of text for the LCD.

## Limitations
- One reader unit, works on a local WiFi or hotspot
- Cards are not protected against cloning (no PIN or secure card)
- No fines, renewals, or email/SMS reminders

## Proponents
Bequio, John Lloyd P. · Cerillo, Cyrhel Curt D. · Delejero, Jeffrey A. · Liz, Remuel R. ·
Lazo, Jamaica Aira Mae B. · Moises, Matthew P.
