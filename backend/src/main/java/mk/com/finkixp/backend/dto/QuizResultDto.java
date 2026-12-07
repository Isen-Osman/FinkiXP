package mk.com.finkixp.backend.dto;

import java.util.List;

public record QuizResultDto(
        int scorePercent,
        int correctAnswers,
        int totalQuestions,
        int xpAwarded,
        boolean leveledUp,
        int level,
        int xpPoints,
        List<QuestionResultDto> results
) {
}
