//LUKÁŠ MACURA

#include <stdio.h>
#include <stdlib.h>

int vypisObsahPole(){

}
int main(){

    int pole1[4][4] = {
        {1,2,3,4}
        {1,2,3,4}
        {1,2,3,4}
        {1,2,3,4}
    };

    for(int i = 0; i<10; i++){
        printf("%d ,", pole1[i]);
    }

    int pole2[4][4];
    for(int y = 0; y<4; y++){
        
        for(int x = 0; x<4; x++){

            pole2[y][x] = x+1;
        }
    }
}