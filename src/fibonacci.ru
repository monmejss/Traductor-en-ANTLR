var n = 10;
var a = 0;
var b = 1;
var i = 0;

imprime "Serie Fibonacci:";

for (i = 0; i < n; i++) {
    imprime a;
    var temp = a + b;
    a = b;
    b = temp;
}
