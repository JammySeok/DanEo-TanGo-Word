package jammy.word_test_be.domain;

import java.time.Duration;

public final class StudyPolicy {

    // 인스턴스 생성 방지
    private StudyPolicy() {}

    // 등록
    public static final int MIN_WORD_COUNT = 5;
    public static final int MAX_WORD_COUNT = 200;
    public static final int DEFAULT_CAPACITY = 5;

    // 졸업 기준
    public static final int GRADUATE_COUNT = 3;  // 규칙1, 규칙2
    public static final int RANDOM_GRADUATE_COUNT = 1;  // 랜덤

    // 규칙1
    public static final int ROUNDS_PER_SET = 3;
    public static final int KNOW_DISTANCE = 20;  // O 받으면 큐에서 이동할 칸 수
    public static final int UNKNOWN_DISTANCE_MIN = 5;  // 세트 종료 시 남은 단어 이동 최소 칸 수
    public static final int UNKNOWN_DISTANCE_MAX = 10;  // 세트 종료 시 남은 단어 이동 최대 칸 수

    // 규칙2
    public static final int BETWEEN_COUNT = 2;  // 집중 단어 사이에 보여줄 카드 수

    // 세션
    public static final Duration SESSION_TTL = Duration.ofHours(6);

    // 뽑기
    public static final int DRILL_MIN_TOTAL_X = 3;
    public static final int DRILL_MIN_WORD_COUNT = 5;
    public static final int DRILL_MAX_WORD_COUNT = 20;
}