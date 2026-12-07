package mk.com.finkixp.backend.dto;

import java.util.List;

public record QuestionInputDto(
        String text,
        String explanation,
        List<OptionInputDto> options
) {
    public record OptionInputDto(String text, boolean correct) {
    }
}
