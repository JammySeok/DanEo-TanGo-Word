package jammy.word_test_be.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TestRule {
    RULE1("정순·역순 반복"),
    RULE2("집중 단어 반복"),
    RULE3("랜덤 사이클");

    private final String description;
}