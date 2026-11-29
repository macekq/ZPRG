const uint8_t TRIG_PIN = A2;
const uint8_t ECHO_PIN = A3;

void setup() {
  Serial.begin(9600);
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);
}

void loop() {

  delay(200);
  Serial.println(readDistance());
}

float readDistance(){
  
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  unsigned long duration = pulseIn(ECHO_PIN, HIGH, 30000);

  if (duration == 0) {
    Serial.println("echo neproslo");
  } else {
    float distance = duration * 0.0343 / 2;   // cm
    
    return distance;
  }
}