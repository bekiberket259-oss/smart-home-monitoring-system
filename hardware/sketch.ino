
#include "DHTesp.h"
#include <Wire.h>
#include <LiquidCrystal_I2C.h>
#include <WiFi.h>
#include <PubSubClient.h>
#include <math.h>

// ======================================
// 1. WIFI CONFIGURATION
// ======================================

const char* ssid = "Wokwi-GUEST";
const char* password = "";

// ======================================
// 2. MQTT CONFIGURATION
// ======================================

const char* mqtt_server = "broker.hivemq.com";
const int mqtt_port = 1883;

const char* sensorTopic =
  "ktech/smartroom/demo2019/sensors";

const char* commandTopic =
  "ktech/smartroom/demo2019/commands";

WiFiClient espClient;
PubSubClient client(espClient);

// ======================================
// 3. LCD CONFIGURATION
// ======================================

LiquidCrystal_I2C lcd(0x27, 16, 2);

// ======================================
// 4. SENSOR AND DEVICE PINS
// ======================================

#define DHT_PIN 15
#define PIR_PIN 27
#define LDR_PIN 34
#define MQ2_PIN 35

#define LIGHT_LED 26
#define FAN_LED 14
#define BUZZER_PIN 25

DHTesp dhtSensor;

// ======================================
// 5. THRESHOLDS
// ======================================

#define TEMP_ON 30
#define TEMP_OFF 25

#define GAS_THRESHOLD 2000

// ======================================
// 6. DEVICE STATES
// ======================================

bool fanState = false;
bool lightState = false;

bool manualLightControl = false;
bool manualFanControl = false;

// ======================================
// 7. TIMERS
// ======================================

unsigned long lastPublish = 0;
unsigned long lastLcdUpdate = 0;

unsigned long lastWifiAttempt = 0;
unsigned long lastMqttAttempt = 0;

const unsigned long WIFI_RETRY_INTERVAL = 10000;
const unsigned long MQTT_RETRY_INTERVAL = 5000;

bool lcdPage = false;

// ======================================
// 8. WIFI CONNECTION
// ======================================

bool connectWiFi() {

  Serial.println();
  Serial.println("Connecting to Wokwi WiFi...");

  WiFi.mode(WIFI_STA);
  WiFi.setSleep(false);

  // Same initialization as the successful
  // standalone WiFi test.

  WiFi.begin("Wokwi-GUEST", "", 6);

  int attempts = 0;

  while (
    WiFi.status() != WL_CONNECTED &&
    attempts < 120
  ) {

    delay(500);

    Serial.print(".");

    attempts++;
  }

  Serial.println();

  if (WiFi.status() == WL_CONNECTED) {

    Serial.println("WiFi Connected!");

    Serial.print("IP Address: ");
    Serial.println(WiFi.localIP());

    Serial.print("WiFi Signal: ");
    Serial.println(WiFi.RSSI());

    return true;
  }

  Serial.println("WiFi Connection Failed!");

  Serial.print("WiFi Status: ");
  Serial.println(WiFi.status());

  return false;
}

// ======================================
// 9. MQTT COMMAND CALLBACK
// ======================================

void mqttCallback(
  char* topic,
  byte* payload,
  unsigned int length
) {

  String message = "";

  for (unsigned int i = 0; i < length; i++) {

    message += (char)payload[i];
  }

  Serial.println();
  Serial.println("MQTT Command Received:");
  Serial.println(message);

  bool isLight =
    message.indexOf("\"device\":\"light\"") >= 0;

  bool isFan =
    message.indexOf("\"device\":\"fan\"") >= 0;

  bool isAuto =
    message.indexOf("\"mode\":\"auto\"") >= 0;

  bool isManual =
    message.indexOf("\"mode\":\"manual\"") >= 0;

  bool hasState =
    message.indexOf("\"state\":") >= 0;

  bool requestedState =
    message.indexOf("\"state\":true") >= 0;

  // ====================================
  // LIGHT COMMANDS
  // ====================================

  if (isLight) {

    if (isAuto) {

      manualLightControl = false;

      Serial.println("Light returned to AUTO mode.");
    }

    else if (isManual) {

      manualLightControl = true;

      Serial.println("Light switched to MANUAL mode.");
    }

    if (hasState) {

      manualLightControl = true;

      lightState = requestedState;

      digitalWrite(
        LIGHT_LED,
        lightState ? HIGH : LOW
      );

      Serial.println(
        lightState ? "Manual Light ON" : "Manual Light OFF"
      );
    }
  }

  // ====================================
  // FAN COMMANDS
  // ====================================

  else if (isFan) {

    if (isAuto) {

      manualFanControl = false;

      Serial.println("Fan returned to AUTO mode.");
    }

    else if (isManual) {

      manualFanControl = true;

      Serial.println("Fan switched to MANUAL mode.");
    }

    if (hasState) {

      manualFanControl = true;

      fanState = requestedState;

      digitalWrite(
        FAN_LED,
        fanState ? HIGH : LOW
      );

      Serial.println(
        fanState ? "Manual Fan ON" : "Manual Fan OFF"
      );
    }
  }
}

// ======================================
// 10. MQTT CONNECTION
// ======================================

void connectMQTT() {

  if (WiFi.status() != WL_CONNECTED) {
    return;
  }

  if (client.connected()) {
    return;
  }

  lastMqttAttempt = millis();

  Serial.print("Connecting to MQTT...");

  String clientId =
    "SmartHomeESP32-" +
    String((uint32_t)ESP.getEfuseMac(), HEX);

  if (client.connect(clientId.c_str())) {

    Serial.println("MQTT Connected!");

    if (client.subscribe(commandTopic)) {

      Serial.println("Subscribed to command topic!");

    } else {

      Serial.println("MQTT subscription failed!");
    }

  } else {

    Serial.print("MQTT Failed. State: ");
    Serial.println(client.state());
  }
}

// ======================================
// 11. SETUP
// ======================================

void setup() {

  Serial.begin(115200);

  delay(1000);

  Serial.println();
  Serial.println("Starting Smart Home System...");

  // ====================================
  // CONNECT WIFI FIRST
  // ====================================

  bool wifiConnected = connectWiFi();

  lastWifiAttempt = millis();

  // ====================================
  // INITIALIZE SENSORS
  // ====================================

  Serial.println("Initializing sensors...");

  dhtSensor.setup(DHT_PIN, DHTesp::DHT22);

  pinMode(PIR_PIN, INPUT);

  // ====================================
  // INITIALIZE OUTPUTS
  // ====================================

  pinMode(LIGHT_LED, OUTPUT);
  pinMode(FAN_LED, OUTPUT);
  pinMode(BUZZER_PIN, OUTPUT);

  digitalWrite(LIGHT_LED, LOW);
  digitalWrite(FAN_LED, LOW);

  noTone(BUZZER_PIN);

  // ====================================
  // INITIALIZE LCD
  // ====================================

  Serial.println("Initializing LCD...");

  Wire.begin(21, 22);

  lcd.init();
  lcd.backlight();

  lcd.setCursor(0, 0);
  lcd.print("SMART HOME");

  lcd.setCursor(0, 1);
  lcd.print("SYSTEM READY!");

  delay(2000);

  // ====================================
  // CONFIGURE MQTT
  // ====================================

  client.setServer(mqtt_server, mqtt_port);
  client.setCallback(mqttCallback);

  client.setKeepAlive(60);
  client.setSocketTimeout(5);

  // ====================================
  // CONNECT MQTT
  // ====================================

  if (wifiConnected) {

    connectMQTT();
  }

  Serial.println();
  Serial.println("Smart Home System Started!");
}

// ======================================
// 12. MAIN LOOP
// ======================================

void loop() {

  // ====================================
  // MAINTAIN WIFI CONNECTION
  // ====================================

  if (WiFi.status() != WL_CONNECTED) {

    if (
      millis() - lastWifiAttempt >=
      WIFI_RETRY_INTERVAL
    ) {

      Serial.println();
      Serial.println("WiFi disconnected.");
      Serial.println("Reconnecting WiFi...");

      connectWiFi();

      lastWifiAttempt = millis();
    }
  }

  // ====================================
  // MAINTAIN MQTT CONNECTION
  // ====================================

  if (
    WiFi.status() == WL_CONNECTED &&
    !client.connected()
  ) {

    if (
      millis() - lastMqttAttempt >=
      MQTT_RETRY_INTERVAL
    ) {

      connectMQTT();
    }
  }

  // ====================================
  // PROCESS MQTT MESSAGES
  // ====================================

  if (client.connected()) {

    client.loop();
  }

  // ====================================
  // READ SENSORS
  // ====================================

  TempAndHumidity dhtData =
    dhtSensor.getTempAndHumidity();

  float temperature = dhtData.temperature;
  float humidity = dhtData.humidity;

  int motion = digitalRead(PIR_PIN);

  int lightValue = analogRead(LDR_PIN);

  int gasValue = analogRead(MQ2_PIN);

  bool dhtValid =
    !isnan(temperature) &&
    !isnan(humidity);

  // ====================================
  // AUTOMATIC FAN CONTROL
  // ====================================

  if (!manualFanControl && dhtValid) {

    if (temperature >= TEMP_ON) {

      fanState = true;
    }

    else if (temperature <= TEMP_OFF) {

      fanState = false;
    }

    digitalWrite(
      FAN_LED,
      fanState ? HIGH : LOW
    );
  }

  // ====================================
  // AUTOMATIC LIGHT CONTROL
  // ====================================

  if (!manualLightControl) {

    // Light ON when motion is detected.

    lightState = (motion == HIGH);

    digitalWrite(
      LIGHT_LED,
      lightState ? HIGH : LOW
    );
  }

  // ====================================
  // SMOKE ALARM
  // ====================================

  bool smokeDetected =
    gasValue > GAS_THRESHOLD;

  if (smokeDetected) {

    tone(BUZZER_PIN, 1000);

  } else {

    noTone(BUZZER_PIN);
  }

  // ====================================
  // LCD DISPLAY
  // ====================================

  if (millis() - lastLcdUpdate >= 2500) {

    lastLcdUpdate = millis();

    lcd.clear();

    if (!lcdPage) {

      lcd.setCursor(0, 0);
      lcd.print("TEMP:");

      if (dhtValid) {
        lcd.print(temperature, 1);
      } else {
        lcd.print("--");
      }

      lcd.print(" C");

      lcd.setCursor(0, 1);
      lcd.print("HUM:");

      if (dhtValid) {
        lcd.print(humidity, 1);
      } else {
        lcd.print("--");
      }

      lcd.print(" %");
    }

    else {

      lcd.setCursor(0, 0);
      lcd.print("MOTION:");
      lcd.print(motion ? "YES" : "NO");

      lcd.setCursor(0, 1);

      lcd.print("L:");
      lcd.print(lightState ? "ON" : "OFF");

      lcd.print(" F:");
      lcd.print(fanState ? "ON" : "OFF");

      lcd.print(" S:");
      lcd.print(smokeDetected ? "ON" : "OFF");
    }

    lcdPage = !lcdPage;
  }

  // ====================================
  // PUBLISH SENSOR DATA TO MQTT
  // ====================================

  if (millis() - lastPublish >= 3000) {

    lastPublish = millis();

    if (client.connected() && dhtValid) {

      char message[300];

      snprintf(
        message,
        sizeof(message),

        "{\"temperature\":%.1f,"
        "\"humidity\":%.1f,"
        "\"motion\":%s,"
        "\"light\":%d,"
        "\"gas\":%d,"
        "\"roomLight\":%s,"
        "\"fan\":%s,"
        "\"smoke\":%s}",

        temperature,
        humidity,

        motion ? "true" : "false",

        lightValue,
        gasValue,

        lightState ? "true" : "false",
        fanState ? "true" : "false",
        smokeDetected ? "true" : "false"
      );

      bool published =
        client.publish(sensorTopic, message);

      if (published) {

        Serial.println();
        Serial.println("Sensor Data Published:");
        Serial.println(message);

      } else {

        Serial.println("MQTT Publish Failed!");
      }
    }
  }

  delay(100);
}
