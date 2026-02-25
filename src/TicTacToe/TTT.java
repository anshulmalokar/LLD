package TicTacToe;

import java.util.Scanner;

public class TTT {
    private Player playerx;
    private Player playery;
    private Player currentPlayer;
    private Board board;

    public TTT(Player playerx, Player playery, Board board){
        this.playerx = playerx;
        this.playery = playery;
        this.board = board;
        this.currentPlayer = playerx;
    }

    public void play(){
        while (!isGameOver()){
            this.currentPlayer.makeMove(this.board);
        }
    }

    private boolean isGameOver(){
        if(this.board.currentState() instanceof XWonState ||
                this.board.currentState() instanceof YWonState) return true;
        return false;
    }

}
enum Symbol{
    X,
    O,
    EMPTY
}
class Position{
    public int x;
    private int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }
}
interface PlayerMovingStrategy{
    void makeMove(Board board, String name, Symbol symbol);
}
interface GameState{
    void next(GameContext context, boolean isGameEnded);
}
class XPlayingState implements  GameState{
    @Override
    public void next(GameContext context, boolean isGameEnded) {
        if(isGameEnded){
            context.setState(new XWonState());
        }else{
            context.setState(new YPlayingState());
        }
    }
}
class YPlayingState implements  GameState{
    @Override
    public void next(GameContext context, boolean isGameEnded) {
        if(isGameEnded){
            context.setState(new YWonState());
        }else{
            context.setState(new XPlayingState());
        }
    }
}
class YWonState implements  GameState{
    @Override
    public void next(GameContext context, boolean isGameEnded) {

    }
}
class XWonState implements  GameState{
    @Override
    public void next(GameContext context, boolean isGameEnded) {

    }
}
class GameContext{
    private GameState state;
    GameContext(){
        this.state = new XPlayingState();
    }

    public GameState getState(){
        return this.state;
    }

    public void setState(GameState state){
        this.state = state;
    }
}
class Board{
    private int x;
    private int y;
    private Symbol[][] grid;
    private GameContext context;

    public Board(int x, int y){
        this.x = x;
        this.y = y;
        this.grid = new Symbol[x][y];
        context = new GameContext();
    }

    public GameState currentState(){
        return context.getState();
    }

    public boolean isValidMove(Position position) throws Exception{
        // For validation of position
        // 1) Check if it is within the bound
        // 2) Check if the position is already filled or not
        // on the basis of the two position return true or false as required
        // or else throw some exception
        return true;
    }

    public void addPosition(Position position, Symbol symbol){
        int x = position.getX();
        int y = position.getY();
        grid[x][y] = symbol;
        checkIsGameEnded(symbol, position);
    }

    private void checkIsGameEnded(Symbol symbol, Position position){
        // check from the current position
        // if diagonal condition is satisfied
        // if row condition is satisfied
        // is column condition is satisfied
        boolean ans = true; // condition satisfied state I'm writing
        this.context.getState().next(this.context, true);
    }
}
class HumanePlayerMovingStrategy implements PlayerMovingStrategy{
    Scanner scn;

    HumanePlayerMovingStrategy(){
        this.scn = new Scanner(System.in);
    }

    @Override
    public void makeMove(Board board, String name, Symbol symbol) {
        System.out.println("Enter a number where you want to move x & y");
        int x = scn.nextInt();
        System.out.println("Enter one move number");
        int y = scn.nextInt();
        try{
            board.isValidMove(new Position(x, y));
            System.out.println("It's a valid move do you want to continue if yes press 1 else 0");
            int nxt = scn.nextInt();
            if(nxt == 1){
                board.addPosition(new Position(x,y), symbol);
            }else{
                makeMove(board, name, symbol);
            }
        }catch (Exception e){
            makeMove(board, name, symbol);
        }
    }
}
class Player{
    private String name;
    private PlayerMovingStrategy movingStrategy;
    private Symbol symbol;
    Player(String name, PlayerMovingStrategy movingStrategy, Symbol symbol){
        this.name = name;
        this.movingStrategy = movingStrategy;
        this.symbol = symbol;
    }
    void makeMove(Board board){
        System.out.println("Player " + this.name + " is making a move");
        this.movingStrategy.makeMove(board, this.name, this.symbol);
    }
}



































