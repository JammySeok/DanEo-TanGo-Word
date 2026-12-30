package jammy.word_test_be.service;

import jammy.word_test_be.repository.RedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class WordService {

    private final RedisRepository redisRepository;

    public void addWords(Map<String, String> words) {

    }

    public void getWords() {

    }
}
