package song.contract

import ui.IUserInteraction

interface ISongMatcher {
    /**
     * Chooses a comparator method.
     *
     * @param choice The user's choice for the comparator method.
     * @return A function that compares two strings according to the chosen method.
     * @throws IllegalStateException if an invalid choice is provided.
     */
    fun choiceComparatorMethod(choice: Int): (String, String) -> Double

    /**
     * Confirms the matches.
     *
     * @param matches The matches found.
     * @param choice The user's choice for the comparator method.
     * @param userInteraction The user's input.
     * @return A list of strings that have been confirmed as matches.
     */
    fun confirmMatches(
        matches: Set<Triple<String, String, Double>>, choice: Int, userInteraction: IUserInteraction
    ): Set<String>
}
