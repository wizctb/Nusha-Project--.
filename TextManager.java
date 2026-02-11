public class TextManager {
    private String sequence;
    private int position = 0;

    public TextManager(String input) {
        sequence = input;

    }

    public boolean isAtEnd() {
        return position == sequence.length();
    }

    public char PeekCharacter() {
        char currentCharacter = sequence.charAt(position);
        return currentCharacter;
    }

    public char PeekCharacter(int dist) {
        char nextCharacter = sequence.charAt(position + dist);
        return nextCharacter;
    }

    public char GetCharacter() {
        char character = sequence.charAt(position);
        position++;
        return character;
    }
}
