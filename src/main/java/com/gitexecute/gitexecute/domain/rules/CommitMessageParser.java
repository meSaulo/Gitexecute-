package com.gitexecute.gitexecute.domain.rules;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class CommitMessageParser {

    public enum Action { REF, DONE }

    public record Reference(int number, Action action) {}

    private static final Set<String> DONE_WORDS =
            Set.of("done", "close", "closes", "closed", "fix", "fixes", "fixed");


    private static final Pattern WITH_KEYWORD =
            Pattern.compile("\\b(\\p{L}+)\\s+#(\\d{1,6})\\b");


    private static final Pattern ANY_REFERENCE =
            Pattern.compile("#(\\d{1,6})\\b");

    private CommitMessageParser() {}

    public static List<Reference> parse(String message) {

        if (message == null || message.isBlank()) {
            return List.of();
        }


        if (message.startsWith("Merge ")) {
            return List.of();
        }

        Map<Integer, Action> found = new LinkedHashMap<>();

        Matcher withKeyword = WITH_KEYWORD.matcher(message);
        while (withKeyword.find()) {
            String word = withKeyword.group(1).toLowerCase(Locale.ROOT);
            int number = Integer.parseInt(withKeyword.group(2));

            if (DONE_WORDS.contains(word)) {
                found.put(number, Action.DONE);          // DONE sempre vence
            } else {
                found.putIfAbsent(number, Action.REF);
            }
        }

        // #N solto: só vincula
        Matcher any = ANY_REFERENCE.matcher(message);
        while (any.find()) {
            found.putIfAbsent(Integer.parseInt(any.group(1)), Action.REF);
        }

        return found.entrySet().stream()
                .map(e -> new Reference(e.getKey(), e.getValue()))
                .toList();
    }
}
