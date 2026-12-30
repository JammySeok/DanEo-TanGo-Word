package jammy.word_test_be.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Rule1State {
    private List<Integer> currentSet;
    private int round;
    private List<Integer> roundOrder;
    private int index;

    public Rule1State(List<Integer> currentSet) {
        this.currentSet = new ArrayList<>(currentSet);
        this.round = 1;
        this.roundOrder = new ArrayList<>(currentSet);
        this.index = 0;
    }

    public void increment() {
        this.round++;
    }
}