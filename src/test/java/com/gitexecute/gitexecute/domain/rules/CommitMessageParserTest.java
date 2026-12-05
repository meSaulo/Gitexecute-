package com.gitexecute.gitexecute.domain.rules;

import com.gitexecute.gitexecute.domain.rules.CommitMessageParser.Action;
import com.gitexecute.gitexecute.domain.rules.CommitMessageParser.Reference;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommitMessageParserTest {

    @Test
    void wipEIgnorado() {
        assertEquals(List.of(), CommitMessageParser.parse("wip"));
        assertEquals(List.of(), CommitMessageParser.parse(null));
        assertEquals(List.of(), CommitMessageParser.parse("   "));
    }

    @Test
    void refSoVincula() {
        assertEquals(List.of(new Reference(1, Action.REF)),
                CommitMessageParser.parse("ref #1 estrutura da tela"));
        assertEquals(List.of(new Reference(2, Action.REF)),
                CommitMessageParser.parse("#2 wip"));
    }

    @Test
    void doneConclui() {
        assertEquals(List.of(new Reference(2, Action.DONE)),
                CommitMessageParser.parse("done #2 validação pronta"));
        assertEquals(List.of(new Reference(3, Action.DONE)),
                CommitMessageParser.parse("feat: senha (closes #3)"));
        assertEquals(List.of(new Reference(3, Action.DONE)),
                CommitMessageParser.parse("Fixes #3"));
    }

    @Test
    void variasSubtarefasNaMesmaMensagem() {
        assertEquals(
                List.of(new Reference(1, Action.DONE), new Reference(2, Action.REF)),
                CommitMessageParser.parse("done #1, ref #2"));
    }

    @Test
    void doneVenceRefParaOMesmoNumero() {
        assertEquals(List.of(new Reference(2, Action.DONE)),
                CommitMessageParser.parse("ref #2 e depois done #2"));
        assertEquals(List.of(new Reference(2, Action.DONE)),
                CommitMessageParser.parse("done #2 (#2)"));
    }

    @Test
    void commitDeMergeEIgnorado() {
        assertEquals(List.of(),
                CommitMessageParser.parse("Merge pull request #7 from user/feature-login"));
    }

    @Test
    void numeroGiganteNaoQuebra() {
        assertEquals(List.of(), CommitMessageParser.parse("done #99999999999"));
    }
}
