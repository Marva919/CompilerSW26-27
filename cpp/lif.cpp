// Blatt 06, A6.2 Schritt 1:  clang++ -std=c++20 -Wall -o lif lif.cpp && ./lif
#include <iostream>

int main() {
    std::cout << std::boolalpha;  // bool als true/false statt 1/0 ausgeben

    // ---- bool und Vergleiche ----
    bool t = true;
    bool f = false;
    std::cout << "t = " << t << ", f = " << f << '\n';
    std::cout << "4 < 5          = " << (4 < 5) << '\n';            // true
    std::cout << "5 > 2          = " << (5 > 2) << '\n';            // true
    std::cout << "true == true   = " << (true == true) << '\n';     // true
    std::cout << "true != false  = " << (true != false) << '\n';    // true

    // ---- Vorrang: Vergleiche binden schwaecher als Arithmetik, == schwaecher als < > ----
    std::cout << "1 + 2 < 11 * 22    = " << (1 + 2 < 11 * 22) << '\n';    // (3) < (242) -> true
    std::cout << "1 < 2 == 11 > 22   = " << (1 < 2 == 11 > 22) << '\n';   // true == false -> false

    // ---- Abweichung zu Mini-C++: echtes C++ konvertiert bool <-> int implizit ----
    std::cout << "1 == true      = " << (1 == true) << '\n';      // true (true wird zu 1)
    std::cout << "true + 1       = " << (true + 1) << '\n';       // 2
    int fromBool = true;
    bool fromInt = 42;
    std::cout << "int x = true   -> " << fromBool << '\n';        // 1
    std::cout << "bool b = 42    -> " << fromInt << '\n';         // true

    // ---- if / else, Truthiness ----
    int x = 5;
    if (x > 3) {
        std::cout << "if: x > 3\n";
    } else {
        std::cout << "else: x <= 3\n";
    }
    if (0) { std::cout << "nie\n"; } else { std::cout << "if (0) -> else-Zweig\n"; }
    if (7) { std::cout << "if (7) -> then-Zweig\n"; }

    // ---- while ----
    int i = 0;
    int sum = 0;
    while (i < 5) {
        sum = sum + i;
        i = i + 1;
    }
    std::cout << "while: sum(0..4) = " << sum << ", i danach = " << i << '\n';  // 10, 5

    // ---- for: Laufvariable nur in der Schleife sichtbar ----
    int k = 42;
    sum = 0;
    for (int k = 0; k < 5; k = k + 1) {
        sum = sum + k;
    }
    std::cout << "for:   sum(0..4) = " << sum << ", aeusseres k = " << k << '\n';  // 10, 42

    // ---- Schachtelung ----
    int count = 0;
    for (int a = 0; a < 3; a = a + 1) {
        for (int b = 0; b < 4; b = b + 1) {
            count = count + 1;
        }
    }
    std::cout << "verschachtelt: " << count << '\n';  // 12

    return 0;
}
