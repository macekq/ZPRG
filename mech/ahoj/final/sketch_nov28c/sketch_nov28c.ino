#include <SevSeg.h>
#include <U8g2lib.h>
#include <DHT.h>

//DHT sensor const
#define DHT_PIN  A1
#define DHT_TYPE DHT11

DHT dht(DHT_PIN, DHT_TYPE);
U8G2_SSD1306_128X64_NONAME_1_HW_I2C u8g2(U8G2_R0, U8X8_PIN_NONE);

SevSeg sevseg;
//segmentovy display const
const uint8_t NUM_DIGITS = 4;
// const uint8_t digitPins[NUM_DIGITS] = {13, 12, 11, 10};
const uint8_t digitPins[NUM_DIGITS] = {10, 11, 12, 13};
const uint8_t segmentPins[8]        = {2, 3, 4, 5, 6, 7, 8, 9};

//supersonic sensor const
const uint8_t TRIG_PIN = A2;
const uint8_t ECHO_PIN = A3;

char displayText[NUM_DIGITS + 1] = "    ";

void setup() {
  Serial.begin(9600);
  
  //OLED display setup
  u8g2.setI2CAddress(0x3C * 2);
  u8g2.begin();
  dht.begin();
  
  //segmentovy display setup
  sevseg.begin(COMMON_CATHODE, NUM_DIGITS, digitPins, segmentPins, true);
  sevseg.setBrightness(90);

  //supersonic sensor setup
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);
}

long distaceTimer = 0, DHTtimer = 0;
long timer = 0;
int DHTcycle = 0, smiley = 0;
void loop() {

  if(millis() >= timer+250){
  
    float distance = readDistance();
    
    Serial.println(distance);
    sevseg.setNumberF(distance, 1);
    
    timer = millis();
    
    if(DHTcycle == 8){
      
      if(smiley == 3){

        drawSmiley();
        smiley = 0;
      }else{

        readAndDisplayDHTvalue();
        smiley++;
      } 

      DHTcycle = 0;
    }else DHTcycle++;
  }
  sevseg.refreshDisplay();
}

void drawSmiley(){
  u8g2.firstPage();
  do {
    u8g2.drawCircle(64, 32, 31);
    u8g2.drawCircle(64, 32, 30);

    // eyes
    u8g2.drawDisc(52, 21, 5);
    u8g2.drawDisc(76, 21, 5);

    // mouth: only the lower half of a circle, drawn 3 times for thickness
    for (uint8_t i = 0; i < 3; i++) {
      u8g2.drawCircle(64, 33 + i, 18,
                      U8G2_DRAW_LOWER_LEFT | U8G2_DRAW_LOWER_RIGHT);
    }
  } while (u8g2.nextPage());
}

void readAndDisplayDHTvalue(){
  
  //cteni vracene hodnoty
  float h = dht.readHumidity();
  float t = dht.readTemperature();
  bool error = isnan(h) || isnan(t);
  Serial.println(t);

  //vypis prectenych hodnot na display
  u8g2.firstPage();
  do {
    u8g2.setFont(u8g2_font_6x12_te);

    if (error) {
      u8g2.drawStr(0, 35, "Sensor error");
    } else {
      u8g2.drawStr(0, 14, "pojd na prestiz bro");
      u8g2.drawHLine(0, 19, 128);

      u8g2.setCursor(0, 40);
      u8g2.print("Teplota: ");
      u8g2.print(t, 1);
      u8g2.print(" \xb0");
      u8g2.print("C");

      u8g2.setCursor(0, 60);
      u8g2.print("Vlhkost:  ");
      u8g2.print(h, 1);
      u8g2.print(" %");
    }
  } while (u8g2.nextPage());
}

float lastGoodVal = 0;
float readDistance(){

  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  unsigned long duration = pulseIn(ECHO_PIN, HIGH, 30000);

  if(duration != 0){
    lastGoodVal = duration * 0.0343 / 2;   // cm
  }
  return lastGoodVal;
}