package mk.com.finkixp.backend.dto;

import mk.com.finkixp.backend.model.domain.User;

public record UserLevelDto(
        String username,
        String name,
        String surname,
        Integer level,
        Integer xpPoints,
        Integer totalXp
) {

    public static UserLevelDto from(User user) {
        int level = user.getLevel() != null ? user.getLevel() : 1;
        int xpPoints = user.getXpPoints() != null ? user.getXpPoints() : 0;
        int totalXp = 100 * level * (level - 1) / 2 + xpPoints;
        return new UserLevelDto(
                user.getUsername(),
                user.getName(),
                user.getSurname(),
                level,
                xpPoints,
                totalXp
        );
    }
}
