package mk.com.finkixp.backend.dto;

import java.util.List;

public record SubmitQuizDto(
        List<AnswerDto> answers
) {
    public record AnswerDto(Long questionId, Long optionId) {
    }
}
