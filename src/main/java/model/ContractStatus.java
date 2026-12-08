package model;

/**
 * Жизненный цикл договора. Допустимые переходы описаны в canTransitionTo():
 * ACTIVE -> COMPLETED или ACTIVE -> CANCELLED. Из завершённого и отменённого договора переходов нет.
 */
public enum ContractStatus {
    ACTIVE("Действует"),
    COMPLETED("Завершён"),
    CANCELLED("Отменён");

    private final String label;

    ContractStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canTransitionTo(ContractStatus target) {
        return switch (this) {
            case ACTIVE -> target == COMPLETED || target == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
