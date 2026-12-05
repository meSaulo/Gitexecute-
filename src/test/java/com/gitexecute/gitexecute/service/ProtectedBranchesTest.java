package com.gitexecute.gitexecute.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProtectedBranchesTest {

    private final ProtectedBranches branches = new ProtectedBranches(" main , Master,develop ,,");

    @Test
    void reconheceIgnorandoMaiusculasEEspacos() {
        assertTrue(branches.isProtected("main"));
        assertTrue(branches.isProtected("MASTER"));
        assertTrue(branches.isProtected(" develop "));
    }

    @Test
    void outrasBranchesNaoSaoProtegidas() {
        assertFalse(branches.isProtected("feature/main"));
        assertFalse(branches.isProtected("main2"));
        assertFalse(branches.isProtected(null));
    }

    @Test
    void listaOrdenadaSemVazios() {
        assertEquals(java.util.List.of("develop", "main", "master"), branches.names());
    }
}
