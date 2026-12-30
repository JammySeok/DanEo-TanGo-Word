package jammy.word_test_be.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Word {
    private int id;
    private String word;
    private String meaning;
    private int count;
    private int totalX;
    private boolean graduated;

    public Word(int id, String word, String meaning) {
        this.id = id;
        this.word = word.trim();
        this.meaning = meaning.trim();
        this.count = 0;
        this.totalX = 0;
        this.graduated = false;
    }

    public void markCorrect(int graduateCount) {
        this.count++;
        if (this.count >= graduateCount) this.graduated = true;
    }

    public void markWrong() {
        this.count = 0;
        this.totalX++;
    }
}