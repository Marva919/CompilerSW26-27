// Blatt 05, A5.4 Schritt 1:  g++ -std=c++20 -Wall -o var var.cpp && ./var
#include <iostream>

int main() {
    int x = 10;
    std::cout << "vor Zuweisung:   x = " << x << '\n';      // 10

    x = x + 1;
    std::cout << "nach Zuweisung:  x = " << x << '\n';      // 11

    x + 2;  // Wert wird verworfen (g++ -Wall: "statement has no effect")
    std::cout << "x + 2          = " << x + 2 << '\n';      // 13

    {
        int y = 3;
        x + y;
        std::cout << "im Block:        x + y = " << x + y << '\n';  // 14
    }

    // y ist hier nicht mehr sichtbar: std::cout << y;  -> Compilerfehler
    std::cout << "nach dem Block:  x = " << x << '\n';      // 11

    // A5.5: Point of declaration liegt VOR dem Initialisierer.
    // Das x rechts ist schon das neue, noch uninitialisierte innere x -> undefiniertes Verhalten.
    // (g++ -Wall: "'x' is used uninitialized")
    {
        int x = x + 1;
        std::cout << "A5.5: x = " << x << " (undefiniert!)\n";
    }

    return 0;
}
