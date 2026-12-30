package jammy.word_test_be.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;

class StudySessionTest {

    @Test
    @DisplayName("StudySession 객체 생성 (정상)")
    void Create_StudySession_정상1() {

        StudySession start = StudySession.start(
                "TEST-uuid",
                TestRule.RULE1,
                5,
                TestMode.WORD,
                true,
                List.of(
                        new WordEntry("one", "1"),
                        new WordEntry("two", "2"),
                        new WordEntry("three", "3"),
                        new WordEntry("four", "4"),
                        new WordEntry("five", "5"),
                        new WordEntry("six", "6"),
                        new WordEntry("seven", "7"),
                        new WordEntry("eight", "8"),
                        new WordEntry("nine", "9")
                )
        );

        assertThat(start.getId()).isEqualTo("TEST-uuid");
        assertThat(start.getRule()).isEqualTo(TestRule.RULE1);
        assertThat(start.getCapacity()).isEqualTo(5);
        assertThat(start.getMode()).isEqualTo(TestMode.WORD);
        assertThat(start.isDrill()).isTrue();

        assertThat(start.getQueue()).containsExactly(6, 7, 8, 9);  // 순서까지 확인
        assertThat(start.getRule1State().getCurrentSet()).containsExactly(1, 2, 3, 4, 5);
        assertThat(start.getRule1State().getRoundOrder()).containsExactly(1, 2, 3, 4, 5);
        assertThat(start.getRule1State().getRound()).isEqualTo(1);
        assertThat(start.getRule1State().getIndex()).isZero();

        assertThat(start.getNextWordId()).isEqualTo(10);
        assertThat(start.getSeq()).isZero();

        assertThat(start.getWords()).hasSize(9);  // Map 크기
        assertThat(start.getWords()).containsKeys(1, 9);  // 첫 번째와 마지막 ID가 있는지

        Word first = start.getWords().get(1);
        assertThat(first.getWord()).isEqualTo("one");
        assertThat(first.getMeaning()).isEqualTo("1");
        assertThat(first.getCount()).isZero();
    }


    @Test
    @DisplayName("StudySession 객체 생성 ('최소값 경계' 및 '단어 수 = 용량' 및 공백)")
    void Create_StudySession_정상2() {

        StudySession start = StudySession.start(
                "TEST-uuid",
                TestRule.RULE1,
                5,
                TestMode.WORD,
                true,
                List.of(
                        new WordEntry("one", "1"),
                        new WordEntry("two ", "2"),
                        new WordEntry("three", "  3"),
                        new WordEntry("four", "4"),
                        new WordEntry("five", "5")
                )
        );

        // 단어 수 = 용량: 전부 첫 세트에 들어가서 큐가 비어야 함
        assertThat(start.getQueue()).isEmpty();
        assertThat(start.getRule1State().getCurrentSet()).containsExactly(1, 2, 3, 4, 5);
        assertThat(start.getRule1State().getRoundOrder()).containsExactly(1, 2, 3, 4, 5);

        // 최소값 경계: 5개가 정상적으로 등록됨
        assertThat(start.getWords()).hasSize(5);
        assertThat(start.getNextWordId()).isEqualTo(6);

        // 앞뒤 공백 제거
        assertThat(start.getWords().get(2).getWord()).isEqualTo("two");
        assertThat(start.getWords().get(3).getMeaning()).isEqualTo("3");
    }

    @Test
    @DisplayName("StudySession 객체 생성 (단어 등록 200개)")
    void Create_StudySession_정상3() {

        List<WordEntry> words = IntStream.rangeClosed(1, 200)
                .mapToObj(i -> new WordEntry("word" + i, "뜻"+i))
                .toList();

        StudySession start = StudySession.start(
                "TEST-uuid",
                TestRule.RULE1,
                5,
                TestMode.WORD,
                true,
                words
        );

        assertThat(start.getWords()).hasSize(200);
    }


    @Test
    @DisplayName("StudySession 객체 생성 (최소 등록 보다 작음)")
    void Create_StudySession_실패1() {

        List<WordEntry> words = List.of(
                new WordEntry("one", "1"),
                new WordEntry("two", "2")
        );

        assertThatThrownBy(() -> StudySession.start("test-id", TestRule.RULE1, 5, TestMode.WORD, false, words))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("단어 수 체크");
    }

    @Test
    @DisplayName("StudySession 객체 생성 (최대 등록보다 많음)")
    void Create_StudySession_실패2() {

        List<WordEntry> words = IntStream.rangeClosed(1, 201)
                .mapToObj(i -> new WordEntry("word" + i, "뜻"+i))
                .toList();

        assertThatThrownBy(() -> StudySession.start("test-id", TestRule.RULE1, 5, TestMode.WORD, false, words))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("단어 수 체크");
    }

    @Test
    @DisplayName("StudySession 객체 생성 (잘못된 용량 값)")
    void Create_StudySession_실패3() {

        List<WordEntry> words = List.of(
                new WordEntry("one", "1"),
                new WordEntry("two", "2"),
                new WordEntry("three", "3"),
                new WordEntry("four", "4"),
                new WordEntry("five", "5"),
                new WordEntry("six", "6")
        );

        assertThatThrownBy(() -> StudySession.start("test-id", TestRule.RULE1, 0, TestMode.WORD, false, words))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("잘못 된 용량 값");
    }

    @Test
    @DisplayName("StudySession 객체 생성 (용량보다 적은 단어수)")
    void Create_StudySession_실패4() {

        List<WordEntry> words = List.of(
                new WordEntry("one", "1"),
                new WordEntry("two", "2"),
                new WordEntry("three", "3"),
                new WordEntry("four", "4"),
                new WordEntry("five", "5")
        );

        assertThatThrownBy(() -> StudySession.start("test-id", TestRule.RULE1, 6, TestMode.WORD, false, words))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("용량보다 적은 단어수");
    }

    @Test
    @DisplayName("StudySession 객체 생성 (비어있는 단어(공백 포함))")
    void Create_StudySession_실패5() {

        List<WordEntry> words = List.of(
                new WordEntry("one", "1"),
                new WordEntry("   ", "2"),
                new WordEntry("three", "3"),
                new WordEntry("four", "4"),
                new WordEntry("five", "5")
        );

        assertThatThrownBy(() -> StudySession.start("test-id", TestRule.RULE1, 3, TestMode.WORD, false, words))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("비어있는 단어");
    }

    @Test
    @DisplayName("StudySession 객체 생성 (중복 단어)")
    void Create_StudySession_실패6() {
        List<WordEntry> words = List.of(
                new WordEntry("one", "1"),
                new WordEntry("one", "2"),
                new WordEntry("three", "3"),
                new WordEntry("four", "4"),
                new WordEntry("five", "5")
        );

        assertThatThrownBy(() -> StudySession.start("test-id", TestRule.RULE1, 3, TestMode.WORD, false, words))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("중복된 단어: one");
    }
}