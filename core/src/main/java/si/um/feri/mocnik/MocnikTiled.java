package si.um.feri.mocnik;

import com.badlogic.gdx.Game;

public class MocnikTiled extends Game {

    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }

    public void startGame() {
        startLevel(1);
    }

    public void startLevel(int level) {
        setScreen(new GameScreen(this, level));
    }

    public void showMenu() {
        setScreen(new MenuScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
