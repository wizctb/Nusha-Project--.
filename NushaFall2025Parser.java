import AST.*;

import java.util.Optional;
import java.util.LinkedList;

public class NushaFall2025Parser {
    TokenManager Bossbaby;
    // constructor
    public NushaFall2025Parser() {

    }
    // main parse method
    public Optional<Nusha> Nusha(LinkedList<Token> tokens) throws SyntaxErrorException {

        Bossbaby = new TokenManager(tokens);
        Nusha ted = new Nusha();
        ted.variables = new Variables();

        while (!Bossbaby.Done()) {
            // Allow empty lines between declarations
            if (Bossbaby.MatchAndRemove(Token.TokenTypes.NEWLINE).isPresent()) {
                // swallow extra blank lines at top-level
                while (Bossbaby.MatchAndRemove(Token.TokenTypes.NEWLINE).isPresent()) { }
                continue;
            }

            if (Bossbaby.MatchAndRemove(Token.TokenTypes.VAR).isPresent()) {
                // Parse exactly ONE variable after 'var'
                Variable v = ParseVariable();
                ted.variables.variable.add(v);
                continue;
            }

            // If we get here, it's neither NEWLINE nor VAR and we're not Done() => syntax error
            throw new SyntaxErrorException("Expecting 'var' or newline", Bossbaby.getLine(), Bossbaby.getColumn());
        }

        return Optional.of(ted);
    }
// parse a single variable declaration
    private Variable ParseVariable() throws SyntaxErrorException {
        Variable dude = new Variable();
        // grab the variable name
        var guy = Bossbaby.MatchAndRemove(Token.TokenTypes.IDENTIFIER);
        if (guy.isPresent()) {
            dude.variableName = guy.get().Value.get();
        } else {
            throw new SyntaxErrorException("Expecting Identifier", Bossbaby.getLine(), Bossbaby.getColumn());
        }
        // need a colon after the name
        if (Bossbaby.MatchAndRemove(Token.TokenTypes.COLON).isEmpty()) {
            throw new SyntaxErrorException("Expecting Colon", Bossbaby.getLine(), Bossbaby.getColumn());
        }
// grab the type of the variable
        guy = Bossbaby.MatchAndRemove(Token.TokenTypes.IDENTIFIER);
        if (guy.isPresent()) {
            dude.type = guy.get().Value.get();
        } else {
            throw new SyntaxErrorException("Expecting Identifier", Bossbaby.getLine(), Bossbaby.getColumn());
        }
        if (Bossbaby.MatchAndRemove(Token.TokenTypes.LEFTBRACE).isPresent()) {
            guy = Bossbaby.MatchAndRemove(Token.TokenTypes.NUMBER);
            if (guy.isPresent()) {
                dude.size = guy.get().Value;
            } else {
                throw new SyntaxErrorException("Expecting Number", Bossbaby.getLine(), Bossbaby.getColumn());
            }
            if (Bossbaby.MatchAndRemove(Token.TokenTypes.RIGHTBRACE).isEmpty()) {
                throw new SyntaxErrorException("Expecting Right brace", Bossbaby.getLine(), Bossbaby.getColumn());
            }
        }
        requireNewline();
        return dude;
    }
    // make sure we end with at least one newline, and skip extras
    private void requireNewline() throws SyntaxErrorException {
        if (Bossbaby.MatchAndRemove(Token.TokenTypes.NEWLINE).isPresent()) {
            while (Bossbaby.MatchAndRemove(Token.TokenTypes.NEWLINE).isPresent()) {

            }
        } else {
            throw new SyntaxErrorException("Expecting Newline", Bossbaby.getLine(), Bossbaby.getColumn());
        }
    }
}
