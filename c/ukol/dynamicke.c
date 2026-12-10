//LUKÁŠ MACURA

#include <stdio.h>
#include <stdlib.h>

void vypisObsahPole(int **pole, int velikost){
    for(int y = 0; y<velikost; y++){
        
        printf("[");
        for(int x = 0; x<velikost; x++){
            
            printf("%d", pole[y][x]);
            if(x!=velikost-1) printf(" ,");
        }
        printf("]\n");
    }
}

int main(){

    //deklarace dynamickeho 2D pole
    int velikost = 5;
    int **Array = (int **)malloc(sizeof(int *) * velikost);

    //inicializace dynamickeho 2D pole
    int counter = 1;
    for(int i = 0; i<velikost; i++){

        Array[i] = (int *)malloc(sizeof(int) * velikost);

        for(int j = 0; j<velikost; j++){
            Array[i][j] = counter;
            counter++;
        }
    }

    vypisObsahPole(Array, velikost);

    //delokace pameti
    free(Array);
    Array = NULL;
}