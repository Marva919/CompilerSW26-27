package c.Sema;

import c.Stmt.CVarDecl;

/** Ergebnis der Namensaufloesung: zugehoerige Deklaration und Abstand in Scopes. */
public record Resolution(CVarDecl decl, int depth) {}
