#include <ArduinoWebsockets.h>
#include <WiFi.h>
#include <ArduinoJson.h>

#define INPUT2 23
#define INPUT1 21
#define ENABLE 19


const char* ssid = "NETAMO.PL_842E"; //Enter SSID
const char* password = "81678495"; //Enter Password
const char* websockets_server_host = "192.168.0.103"; //Enter server adress
const uint16_t websockets_server_port = 8080; // Enter server port

using namespace websockets;

WebsocketsClient client;
unsigned long lastReconnectAttempt = 0;
unsigned long lastHeartbeat = 0;
bool isConnected = false;

void connectToWebSocket() {
    Serial.println("Attempting to connect to WebSocket server...");
    isConnected = client.connect(websockets_server_host, websockets_server_port, "/ws/esp");
    if (isConnected) {
        Serial.println("WebSocket Connected!");

        // Setup message handler
        client.onMessage([](WebsocketsMessage message) {

            JsonDocument doc;
            DeserializationError error = deserializeJson(doc, message.data());

             if (error) {
                Serial.print(F("deserializeJson() failed: "));
                Serial.println(error.c_str());
                client.send("{\"type\":\"error\", \"message\":\"Invalid JSON\"}");
                return;
            }

            int amount = doc["amount"] | 0;
            if (amount > 0) {
                Serial.print("Received amount: ");
                Serial.println(amount);
                
                digitalWrite(INPUT1, HIGH);
                
                delay(amount * 700);

                digitalWrite(INPUT1, LOW);

                client.send("{\"type\":\"stop\"}");
                Serial.println("Sent stop command to server.");
            }
        });

        // Setup disconnect handler
        client.onEvent([](WebsocketsEvent event, String data) {
            if (event == WebsocketsEvent::ConnectionClosed) {
                Serial.println("WebSocket connection closed.");
                isConnected = false;
            }
        });
    } else {
        Serial.println("WebSocket Connection Failed!");
        isConnected = false;
    }
}

void sendHeartbeat() {
    if (isConnected) {
        client.send("{\"type\":\"heartbeat\"}");
    }
}

void setup() {
    Serial.begin(9600);

    pinMode(INPUT1, OUTPUT);
    pinMode(INPUT2, OUTPUT);
    pinMode(ENABLE, OUTPUT);

    digitalWrite(ENABLE, HIGH);
    digitalWrite(INPUT1, LOW);
    digitalWrite(INPUT2, LOW);

    WiFi.begin(ssid, password);

    Serial.print("Connecting to WiFi");
    while (WiFi.status() != WL_CONNECTED) {
        Serial.print(".");
        delay(1000);
    }

    Serial.println("\nWiFi connected.");
    Serial.print("IP: ");
    Serial.println(WiFi.localIP());

    connectToWebSocket();
}

void loop() {
    if (WiFi.status() != WL_CONNECTED) {
        Serial.println("WiFi disconnected!");
        return;
    }

    if (isConnected) {
        client.poll();
        unsigned long now = millis();
        if (now - lastHeartbeat > 4000) {
            sendHeartbeat();
            lastHeartbeat = now;
        }
    } else {
        // Try to reconnect every 5 seconds
        unsigned long now = millis();
        if (now - lastReconnectAttempt > 5000) {
            lastReconnectAttempt = now;
            connectToWebSocket();
        }
    }

    delay(100);
}
