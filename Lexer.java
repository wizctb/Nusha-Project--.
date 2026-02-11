import AST.*;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedList;

public class Lexer {
    private final TextManager textManager;
    private final Map<String, Token.TokenTypes> keywords;
    int linePostion = 0;
    int characterPostion = 0;
    int currentLevel = 0;
    LinkedList<Token> tokens = new LinkedList<>();

    public Lexer(String input) {
        this.textManager = new TextManager(input);
        this.keywords = new HashMap<>();
        loadKeywords();
    }


    private void loadKeywords() {
        keywords.put("unique", Token.TokenTypes.UNIQUE);
        keywords.put("var", Token.TokenTypes.VAR);
        keywords.put("yields", Token.TokenTypes.YIELDS);
    }

    // - NEWLINE token for '\n'
    // - skip ' ', '\t', '\r'
    // - words (letter [letter|digit]*) via readWord()
    public LinkedList<Token> Lex() throws SyntaxErrorException {

        while (!textManager.isAtEnd()) {
            char c = textManager.PeekCharacter();

            // 1) NEWLINE -> emit NEWLINE token
            if (c == '\n') {
                textManager.GetCharacter(); // consume newline
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.NEWLINE, linePostion, characterPostion));
                linePostion++;
                characterPostion = 0;

                if (!textManager.isAtEnd()){
                    indentation();
                }
            }
            // 2) Whitespace -> consume & ignore
            else if (c == ' ' || c == '\t' || c == '\r') {
                textManager.GetCharacter();
                characterPostion++;
            }
            // 3) Word start (letter) -> readWord()
            else if (Character.isLetter(c)) {
                tokens.add(readWord());
            } else if (Character.isDigit(c)) {
                tokens.add(readNumber());

                // 4) Everything else (digits/punctuation) -> consume for now
            } else if (c == '{') {
                textManager.GetCharacter(); // left curly logic
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.LEFTCURLY, linePostion, characterPostion));
            } else if (c == '}') {
                textManager.GetCharacter(); // right curly logic
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.RIGHTCURLY, linePostion, characterPostion));
            } else if (c == '[') {
                textManager.GetCharacter(); // left brace logic
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.LEFTBRACE, linePostion, characterPostion));
            } else if (c == ']') {
                textManager.GetCharacter(); // right brace logic
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.RIGHTBRACE, linePostion, characterPostion));
            } else if (c == ',') {
                textManager.GetCharacter(); // consume comma
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.COMMA, linePostion, characterPostion));
            } else if (c == ':') {
                textManager.GetCharacter(); // consume colon
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.COLON, linePostion, characterPostion));
            } else if (c == '.') {
                textManager.GetCharacter(); // consume dot
                characterPostion++;
                tokens.add(new Token(Token.TokenTypes.DOT, linePostion, characterPostion));
            } else if (c == '=') {
                textManager.GetCharacter(); // consume '='
                characterPostion++;
                if (!textManager.isAtEnd() && textManager.PeekCharacter() == '>') {
                    textManager.GetCharacter(); // consume '>'
                    characterPostion++;
                    tokens.add(new Token(Token.TokenTypes.YIELDS, linePostion, characterPostion));
                } else {
                    tokens.add(new Token(Token.TokenTypes.EQUAL, linePostion, characterPostion));
                }
            } else if (textManager.PeekCharacter() == '!') {  // Not equal logic
                textManager.GetCharacter();
                characterPostion++;
                if (!textManager.isAtEnd() && textManager.PeekCharacter() == '=') {
                    // makes sure that notequal is properly working
                    textManager.GetCharacter();
                    characterPostion++;
                    tokens.add(new Token(Token.TokenTypes.NOTEQUAL, linePostion, characterPostion));

                } else { // if it is not != or an excepted  puncutation this error message loads
                    throw new SyntaxErrorException("Error cannot read that Character !!", linePostion, characterPostion);
                }
            } else {
                textManager.GetCharacter(); // avoid infinite loop
                characterPostion++;
                throw new SyntaxErrorException("Error cannot read that Character !!", linePostion, characterPostion);
            }

        }

        // Flush any remaining DEDENTs
        if (currentLevel > 0) {
            for (int j = 0; j < currentLevel; j++) {
                tokens.add(new Token(Token.TokenTypes.DEDENT, linePostion, characterPostion));
            }
            currentLevel = 0;
        }

        tokens.add(new Token (Token.TokenTypes.NEWLINE, linePostion, characterPostion));
        return tokens;
    }
// indentation logic
    private void indentation() throws SyntaxErrorException {
        int i = 0;
        int newLevel = 0;
        while (!textManager.isAtEnd() && (textManager.PeekCharacter() == '\t' || textManager.PeekCharacter() == ' ')) {
            if (textManager.PeekCharacter() == '\t') {
                i += 4;
                textManager.GetCharacter();
                characterPostion += 4;
            } else if (textManager.PeekCharacter() == ' ') {
                i += 1;
                textManager.GetCharacter();
                characterPostion += 1;
            }
        }
        if (i % 4 != 0) {
            throw new SyntaxErrorException("Error incorrect indentation", linePostion, characterPostion);
        }
        newLevel = i / 4;
        if (currentLevel > newLevel) {// dedent logic
            for (int j = 0; j < currentLevel - newLevel; j++) {
                tokens.add(new Token(Token.TokenTypes.DEDENT, linePostion, characterPostion));

            }// amount of dedent tokens
        } else if (currentLevel < newLevel) {//indent logic
            for (int j = 0; j < newLevel - currentLevel; j++)
                tokens.add(new Token(Token.TokenTypes.INDENT, linePostion, characterPostion));

        }
        currentLevel = newLevel;
    }

    private Token readNumber() {
        StringBuilder sb = new StringBuilder();
        sb.append(textManager.GetCharacter());
        characterPostion++;

        while (!textManager.isAtEnd() && Character.isDigit(textManager.PeekCharacter())) {
            sb.append(textManager.GetCharacter());

            characterPostion++;
        }
        String lexeme = sb.toString();
        return new Token(Token.TokenTypes.NUMBER, linePostion, characterPostion, lexeme);

    }


    // Builds a word (letter then letters/digits)
    // Returns a keyword token (no text) or IDENTIFIER (with lexeme)
    private Token readWord() {
        StringBuilder sb = new StringBuilder();

        // first char is a letter
        sb.append(textManager.GetCharacter());
        characterPostion++;

        // consume letters/digits
        while (!textManager.isAtEnd() && Character.isLetterOrDigit(textManager.PeekCharacter())) {
            sb.append(textManager.GetCharacter());

            characterPostion++;
        }


        String lexeme = sb.toString();

        // keyword or identifier
        Token.TokenTypes kw = keywords.get(lexeme);
        if (kw != null) {
            //  keyword token
            return new Token(kw, linePostion, characterPostion);
        } else {
            // IDENTIFIER with text
            return new Token(Token.TokenTypes.IDENTIFIER, linePostion, characterPostion, lexeme);
        }
    }
}
