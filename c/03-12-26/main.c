#include <stdio.h>
#include <stdlib.h>
#include <Windows.h>
#include <conio.h>
#include <time.h>


void prumer_min(int objednavky[], int pocetObjednavek, float *prumer, int *min){

    int nejnizsi = objednavky[0];
    int suma = 0;
    for(int i = 0; i<pocetObjednavek; i++){

        suma += objednavky[i];

        if(objednavky[i] < nejnizsi) nejnizsi = objednavky[i];
    }

    *prumer = suma/pocetObjednavek;
    *min = nejnizsi;
}

int sumaObjednavekPrekracujiciHranici(int objednavky[], int pocetObjednavek, int MAX){
    
    int suma = 0;
    
    for(int i = 0; i < pocetObjednavek; i++){
        if(objednavky[i] < MAX){
            suma += objednavky[i];
        }
    }
    return suma;
}
int main(){
    srand(time(NULL));
    
    int pocetObjednavek = 15;
    int trzbyObjednavek[pocetObjednavek];
    /*
    int cenaObjednavky;
    for(int i = 0; i<pocetObjednavek; i++){

        printf("vlozte cenu objednavky: ");
        scanf("%d", &cenaObjednavky);

        trzbyObjednavek[i] = cenaObjednavky;
    }*/

    //inicializace pole
    for(int j = 0; j<pocetObjednavek; j++){
        
        trzbyObjednavek[j] = (rand() % 605) + 46;
        printf("\n%d Kc - cena", trzbyObjednavek[j]);
    }
    printf("\n\nsuma - %d", sumaObjednavekPrekracujiciHranici(trzbyObjednavek, pocetObjednavek, 800));
    
    float prumer = 0; int nejnizsi = 0;
    prumer_min(trzbyObjednavek, pocetObjednavek, &prumer, &nejnizsi);

    printf("\n\nprumer - %.2f Kc\nnejnizsi - %d Kc", prumer, nejnizsi);

    return 0;
}