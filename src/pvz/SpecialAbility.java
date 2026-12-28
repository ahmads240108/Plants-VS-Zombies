package pvz;

/**
 * INTERFACE: a character with a special ability.
 * SpecialCharacter implements it, so Khalid, Sal7a, Omar, Fares and Salma all have one.
 */
public interface SpecialAbility {

    /** Does this character's ability (called every tick by the game). */
    void useAbility(GamePanel game);

    /** A short name for the ability, e.g. "Fire". */
    String describeAbility();
}
