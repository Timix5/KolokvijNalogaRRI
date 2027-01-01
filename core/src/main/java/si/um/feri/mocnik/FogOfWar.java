package si.um.feri.mocnik;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class FogOfWar {

    private final int mapWidth;
    private final int mapHeight;
    private final int revealRadius;
    private final Pixmap fogPixmap;
    private final Texture fogTexture;
    private float lastX = Float.NaN;
    private float lastY = Float.NaN;

    public FogOfWar(int mapWidth, int mapHeight, int revealRadius) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.revealRadius = revealRadius;

        fogPixmap = new Pixmap(mapWidth, mapHeight, Pixmap.Format.RGBA8888);
        fogPixmap.setBlending(Pixmap.Blending.None);
        fogPixmap.setColor(0.65f, 0.68f, 0.72f, 1f);
        fogPixmap.fill();

        fogTexture = new Texture(fogPixmap);
        fogTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    public void update(float worldX, float worldY) {
        if (!Float.isNaN(lastX) && Math.abs(worldX - lastX) < 4f && Math.abs(worldY - lastY) < 4f) {
            return;
        }

        int x = Math.round(worldX);
        int y = Math.round(mapHeight - worldY);

        x = Math.max(0, Math.min(mapWidth - 1, x));
        y = Math.max(0, Math.min(mapHeight - 1, y));

        fogPixmap.setColor(0f, 0f, 0f, 0f);
        fogPixmap.fillCircle(x, y, revealRadius);
        fogTexture.draw(fogPixmap, 0, 0);

        lastX = worldX;
        lastY = worldY;
    }

    public void render(SpriteBatch batch) {
        batch.draw(fogTexture, 0f, 0f, mapWidth, mapHeight);
    }

    public void dispose() {
        fogTexture.dispose();
        fogPixmap.dispose();
    }
}
