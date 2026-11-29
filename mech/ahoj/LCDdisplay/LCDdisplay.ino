#include <U8g2lib.h>
#include <DHT.h>

#define DHT_PIN  A1
#define DHT_TYPE DHT11 //typ ctecky kterou pouzit

DHT dht(DHT_PIN, DHT_TYPE);
U8G2_SSD1306_128X64_NONAME_1_HW_I2C u8g2(U8G2_R0, U8X8_PIN_NONE);

void setup() {
  u8g2.setI2CAddress(0x3C * 2);
  u8g2.begin();
  dht.begin();
}

void loop() {
  delay(2000);

  readAndDisplayDHTvalue();
}

void readAndDisplayDHTvalue(){
  
  //cteni vracene hodnoty
  float h = dht.readHumidity();
  float t = dht.readTemperature();
  bool error = isnan(h) || isnan(t);

  //vypis prectenych hodnot na display
  u8g2.firstPage();
  do {
    u8g2.setFont(u8g2_font_ncenB12_tf);

    if (error) {
      u8g2.drawStr(0, 35, "Sensor error");
    } else {
      u8g2.drawStr(0, 14, "DHT sensor");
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