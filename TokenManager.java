import AST.Token;

import java.lang.reflect.Type;
import java.util.LinkedList;
import java.util.Optional;

public class TokenManager {
    LinkedList<Token> fine ;

    public TokenManager(LinkedList<Token> tokens) {
       fine = tokens;
    }

    public int getLine() {
        int lineNumber = fine.get(0).LineNumber;
        return lineNumber;

    }

    public int getColumn() {
        int getColumnNumber = fine.get(0).ColumnNumber;
        return getColumnNumber;
    }

    public boolean Done() {
        return fine.isEmpty();
    }

    public Optional<Token> MatchAndRemove(Token.TokenTypes t) {
        if(fine.isEmpty())
            return Optional.empty();
        else if (fine.get(0).Type == t) {
            Token token = fine.removeFirst();
            return Optional.of(token);
        }else
            return Optional.empty();


   }
   public Optional<Token> Peek (int i) {
        if(fine.isEmpty())
            return Optional.empty();
        else if (fine.size() < i) {
            return Optional.empty();
        }else {
            return Optional.of(fine.get(i));
        }

   }
}
