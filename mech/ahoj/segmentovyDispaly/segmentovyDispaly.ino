#include <SevSeg.h>

SevSeg sevseg;

const uint8_t NUM_DIGITS = 4;
const uint8_t digitPins[NUM_DIGITS] = {13, 12, 11, 10};
const uint8_t segmentPins[8]        = {2, 3, 4, 5, 6, 7, 8, 9};

char displayText[NUM_DIGITS + 1] = "    ";


void showDigit(uint8_t digit, uint8_t number) {
  displayText[digit - 1] = '0' + number;
  sevseg.setChars(displayText);
}

void setup() {
  sevseg.begin(COMMON_CATHODE, NUM_DIGITS, digitPins, segmentPins, true);
  sevseg.setBrightness(90);

  showDigit(1, 1);
  showDigit(2, 2);
  showDigit(3, 3);
  showDigit(4, 4);
}

void loop() {
  sevseg.refreshDisplay();
}