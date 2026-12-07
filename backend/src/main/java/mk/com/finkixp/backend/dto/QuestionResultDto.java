package mk.com.finkixp.backend.dto;

public record QuestionResultDto(
        Long questionId,
        String questionText,
        boolean correct,
        Long chosenOptionId,
        String chosenOptionText,
        Long correctOptionId,
        String correctOptionText,
        String explanation
) {
}
