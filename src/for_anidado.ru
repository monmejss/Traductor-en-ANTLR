var contador = 0;

for (var a = 0; a <= 5; a++) {
    for (var b = 0; b <= 5; b++) {
        for (var c = 0; c <= 5; c++) {
            for (var d = 0; d <= 5; d++) {
                if (a + b + c + d == 10) {
                    contador = contador + 1;
                }
            }
        }
    }
}

imprime "Total combinaciones que suman 10:";
imprime contador;