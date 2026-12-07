package mk.com.finkixp.backend.dto;

import mk.com.finkixp.backend.model.domain.Question;
import mk.com.finkixp.backend.model.domain.QuestionOption;

import java.util.List;

public record TakeQuestionDto(
        Long id,
        String text,
        List<TakeOptionDto> options
) {
    public record TakeOptionDto(Long id, String text) {
    }

    public static TakeQuestionDto from(Question question) {
        return new TakeQuestionDto(
                question.getId(),
                question.getText(),
                question.getOptions().stream()
                        .map(option -> new TakeOptionDto(option.getId(), option.getText()))
                        .toList()
        );
    }

    public static List<TakeQuestionDto> from(List<Question> questions) {
        return questions.stream().map(TakeQuestionDto::from).toList();
    }
}
