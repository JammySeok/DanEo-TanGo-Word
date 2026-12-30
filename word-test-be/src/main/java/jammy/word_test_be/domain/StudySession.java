package jammy.word_test_be.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudySession {
    private String id;
    private int nextWordId;
    private TestRule rule;
    private int capacity;
    private TestMode mode;
    private boolean drill;
    private int seq;
    private Map<Integer, Word> words;
    private List<Integer> queue;
    private Rule1State rule1State;

    private StudySession(String id, TestRule rule, int capacity, TestMode mode, boolean drill) {
        this.id = id;
        this.rule = rule;
        this.capacity = capacity;
        this.mode = mode;
        this.drill = drill;
        this.seq = 0;
        this.nextWordId = 1;
        this.words = new HashMap<>();
        this.queue = new ArrayList<>();
    }

    public static StudySession start(String id, TestRule rule, int capacity, TestMode mode, boolean drill, List<WordEntry> entries) {

        validate(rule, capacity, entries);

        StudySession session = new StudySession(id, rule, capacity, mode, drill);
        for (WordEntry entry : entries) {
            session.addWord(entry);
        }
        session.startNextSet();
        return session;
    }

    private static void validate(TestRule rule, int capacity, List<WordEntry> entries) {
        if (entries.size() < StudyPolicy.MIN_WORD_COUNT || entries.size() > StudyPolicy.MAX_WORD_COUNT) {
            throw new IllegalArgumentException("단어 수 체크");
        }

        if (rule == TestRule.RULE1) {
            if (capacity < 1) {
                throw new IllegalArgumentException("잘못 된 용량 값");
            }
            if (entries.size() < capacity) {
                throw new IllegalArgumentException("용량보다 적은 단어수");
            }
        }

        Set<String> seen = new HashSet<>();
        for (WordEntry entry : entries) {

            String word = entry.word();
            String meaning = entry.meaning();

            if (word == null || word.isBlank() || meaning == null || meaning.isBlank()) {
                throw new IllegalArgumentException("비어있는 단어");
            }

            if (!seen.add(entry.word().trim())) {
                throw new IllegalArgumentException("중복된 단어: " + entry.word().trim());
            }
        }
    }

    private void addWord(WordEntry entry) {
        int wordId = nextWordId++;
        String word = entry.word();
        String meaning = entry.meaning();

        words.put(wordId, new Word(wordId, word, meaning));
        queue.add(wordId);
    }

    private void startNextSet() {
        int size = Math.min(capacity, queue.size());
        List<Integer> set = new ArrayList<>(queue.subList(0, size));
        queue.subList(0, size).clear();  // 꺼낸 만큼 큐 앞에서 제거
        rule1State = new Rule1State(set);
    }
}

/*
{
  "id": "3f2a9c1e-7b4d-4e8a-9c2f-1a5b6d7e8f90",
  "nextWordId": 8,
  "rule": "RULE1",
  "capacity": 5,
  "mode": "WORD",
  "drill": false,
  "seq": 1,
  "words": {
    "1": { "id": 1, "word": "食べる", "meaning": "먹다", "count": 1, "totalX": 0, "graduated": false },
    "2": { "id": 2, "word": "飲む", "meaning": "마시다", "count": 0, "totalX": 0, "graduated": false },
    "3": { "id": 3, "word": "見る", "meaning": "보다", "count": 0, "totalX": 0, "graduated": false },
    "4": { "id": 4, "word": "聞く", "meaning": "듣다", "count": 0, "totalX": 0, "graduated": false },
    "5": { "id": 5, "word": "話す", "meaning": "말하다", "count": 0, "totalX": 0, "graduated": false },
    "6": { "id": 6, "word": "読む", "meaning": "읽다", "count": 0, "totalX": 0, "graduated": false },
    "7": { "id": 7, "word": "書く", "meaning": "쓰다", "count": 0, "totalX": 0, "graduated": false }
  },
  "queue": [6, 7, 1],
  "rule1State": {
    "currentSet": [2, 3, 4, 5],
    "round": 1,
    "roundOrder": [1, 2, 3, 4, 5],
    "index": 1
  }
}
*/