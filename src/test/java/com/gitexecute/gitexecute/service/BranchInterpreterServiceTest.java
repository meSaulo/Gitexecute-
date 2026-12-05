package com.gitexecute.gitexecute.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BranchInterpreterServiceTest {

    private final BranchInterpreterService interpreter = new BranchInterpreterService();

    @Test
    void titulosPorTipo() {
        assertEquals("Implementar Login", interpreter.generateTitle("feature/login"));
        assertEquals("Implementar Login form", interpreter.generateTitle("feature/login-form"));
        assertEquals("Corrigir Carrinho", interpreter.generateTitle("fix/carrinho"));
        assertEquals("Corrigir Urgente", interpreter.generateTitle("hotfix/urgente"));
        assertEquals("Documentar Readme", interpreter.generateTitle("docs/readme"));
        assertEquals("Refatorar Service", interpreter.generateTitle("refactor/service"));
        assertEquals("Release 1.2.0", interpreter.generateTitle("release/1.2.0"));
        assertEquals("Manutenção: Deps", interpreter.generateTitle("chore/deps"));
    }

    @Test
    void semPrefixoOuVazio() {
        assertEquals("Nova tarefa", interpreter.generateTitle("minha-branch"));
        assertEquals("Nova tarefa", interpreter.generateTitle("feature/"));
        assertEquals("Nova tarefa", interpreter.generateTitle(null));
    }
}
