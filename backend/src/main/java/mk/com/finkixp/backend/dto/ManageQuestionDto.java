package mk.com.finkixp.backend.dto;

import mk.com.finkixp.backend.model.domain.Question;
import mk.com.finkixp.backend.model.domain.QuestionOption;

import java.util.List;

public record ManageQuestionDto(
        Long id,
        String text,
        String explanation,
        List<ManageOptionDto> options
) {
    public record ManageOptionDto(Long id, String text, boolean correct) {
    }

    public static ManageQuestionDto from(Question question) {
        return new ManageQuestionDto(
                question.getId(),
                question.getText(),
                question.getExplanation(),
                question.getOptions().stream()
                        .map(option -> new ManageOptionDto(option.getId(), option.getText(), option.isCorrect()))
                        .toList()
        );
    }

    public static List<ManageQuestionDto> from(List<Question> questions) {
        return questions.stream().map(ManageQuestionDto::from).toList();
    }
}
