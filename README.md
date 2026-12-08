🏠 Smart Home Monitoring System

A real-time IoT monitoring app for Android, powered by an ESP32, MQTT, and Jetpack Compose.

Smart Home Monitoring System lets you keep an eye on your home from your phone. An ESP32 reads temperature, humidity, and smoke levels and publishes them over MQTT. The Android app receives the data instantly, shows it on a live dashboard, stores it locally, and alerts you when something needs attention.

📑 Table of Contents
Features
Architecture
Tech Stack
Screenshots
Getting Started
Roadmap
Developer
✨ Features

Monitoring

🌡️ Real-time temperature and humidity readings
🎯 Animated temperature gauge (0–100 °C)
📊 Live sensor dashboard that updates as new data arrives

Safety and automation

🔥 Smoke detection warnings
🔔 Smart notifications and alerts
💡 Automatic light control

Data

🗂️ Historical sensor data stored locally with Room
📈 Statistics over time

Experience

🌙 Modern dark UI built entirely with Jetpack Compose
🏗️ Architecture

Data flows from the sensors up to the app:

┌──────────┐     ┌────────┐     ┌─────────────┐     ┌─────────────┐
│ Sensors  │ ──▶ │ ESP32  │ ──▶ │ MQTT Broker │ ──▶ │ Android App │
│          │     │        │     │  (HiveMQ)   │     │  (Compose)  │
└──────────┘     └────────┘     └─────────────┘     └─────────────┘
Sensors measure temperature, humidity, and smoke.
ESP32 reads the sensors and publishes the values to the broker (written in Arduino C++).
MQTT broker (HiveMQ) relays messages between the device and the app.
Android app subscribes to the data, displays it, saves it to Room, and triggers notifications.

Control commands (for example, switching the lights) travel the opposite way, from the app through the broker to the ESP32.

🛠️ Tech Stack
Layer	Technology
Mobile app	Kotlin, Jetpack Compose, Android Studio
Local storage	Room Database
Messaging	MQTT, HiveMQ
Firmware	ESP32, Arduino C++
Simulation	Wokwi Simulator
📱 Screenshots

Coming soon.

🚀 Getting Started
Prerequisites
Android Studio (latest stable)
An ESP32 board, or a Wokwi project to simulate one
An MQTT broker, such as a free HiveMQ instance
1. Run the firmware
   Open the Arduino sketch in the Arduino IDE (or load it into Wokwi).
   Set your Wi-Fi credentials and MQTT broker address.
   Upload it to the ESP32, or start the Wokwi simulation.
2. Run the Android app
   Clone this repository and open it in Android Studio.
   Set the same MQTT broker address and topics the firmware uses.
   Build and run on a device or emulator.

Once both sides are connected to the same broker, live readings appear on the dashboard.

🗺️ Roadmap
[ ] Add more sensors and devices
[ ] Add remote control for more appliances
[ ] Add charts for long-term trends
👨‍💻 Developer

Berket

Built as a hands-on project combining Android development with IoT hardware.