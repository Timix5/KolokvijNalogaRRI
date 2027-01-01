package si.um.feri.mocnik;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class MenuScreen implements Screen {

    private static final float WORLD_WIDTH = 960f;
    private static final float WORLD_HEIGHT = 640f;
    private static final int VERTEX_COUNT = 40;
    private static final float BUTTON_CENTER_X = 480f;
    private static final float BUTTON_CENTER_Y = 245f;

    private final MocnikTiled game;
    private final OrthographicCamera camera;
    private final OrthographicCamera mapCamera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;
    private final TiledMap tiledMap;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final float[][] rectangleVertices;
    private final float[][] circleVertices;
    private final float[][] currentVertices;
    private final Vector3 mousePosition = new Vector3();
    private float morphAmount = 0f;
    private boolean hovering = false;
    private final BitmapFont buttonFont;
    private final GlyphLayout titleLayout = new GlyphLayout();
    private final GlyphLayout buttonLayout = new GlyphLayout();

    public MenuScreen(MocnikTiled game) {
        this.game = game;
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        mapCamera = new OrthographicCamera();
        mapCamera.setToOrtho(false, WORLD_WIDTH, WORLD_HEIGHT);
        batch = new SpriteBatch();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/PirataOne-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter titleParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParameter.size = 70;
        titleParameter.color = Color.valueOf("FF0000");
        font = generator.generateFont(titleParameter);

        FreeTypeFontGenerator.FreeTypeFontParameter buttonParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        buttonParameter.size = 36;
        buttonParameter.color = Color.valueOf("#000000");
        buttonFont = generator.generateFont(buttonParameter);
        generator.dispose();

        shapeRenderer = new ShapeRenderer();
        tiledMap = new TmxMapLoader().load("tiled/MyMap.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap);

        MapLayer obstaclesLayer = tiledMap.getLayers().get("Obstacles");
        if (obstaclesLayer != null) {
            obstaclesLayer.setVisible(false);
        }

        mapCamera.position.set(565f, 360f, 0);
        mapCamera.zoom = 0.7f;
        mapCamera.update();

        rectangleVertices = new float[VERTEX_COUNT][2];
        circleVertices = new float[VERTEX_COUNT][2];
        currentVertices = new float[VERTEX_COUNT][2];
        createButtonVertices();
    }

    private void createButtonVertices() {
        for (int i = 0; i < 10; i++) {
            rectangleVertices[i][0] = -90f + i * 18f;
            rectangleVertices[i][1] = -45f;
            rectangleVertices[10 + i][0] = 90f;
            rectangleVertices[10 + i][1] = -45f + i * 9f;
            rectangleVertices[20 + i][0] = 90f - i * 18f;
            rectangleVertices[20 + i][1] = 45f;
            rectangleVertices[30 + i][0] = -90f;
            rectangleVertices[30 + i][1] = 45f - i * 9f;
        }

        for (int i = 0; i < VERTEX_COUNT; i++) {
            float angle = (float) Math.toRadians(i * 9f - 135f);
            circleVertices[i][0] = (float) Math.cos(angle) * 75f;
            circleVertices[i][1] = (float) Math.sin(angle) * 75f;
            currentVertices[i][0] = rectangleVertices[i][0];
            currentVertices[i][1] = rectangleVertices[i][1];
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        camera.update();
        mapCamera.update();
        mapRenderer.setView(mapCamera);
        mapRenderer.render();

        mousePosition.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mousePosition);

        hovering = mousePosition.x >= BUTTON_CENTER_X - 90f && mousePosition.x <= BUTTON_CENTER_X + 90f && mousePosition.y >= BUTTON_CENTER_Y - 45f && mousePosition.y <= BUTTON_CENTER_Y + 45f;

        float target = hovering ? 1f : 0f;
        float interpolation = 1f - (float) Math.exp(-10f * delta);
        morphAmount += (target - morphAmount) * interpolation;

        for (int i = 0; i < VERTEX_COUNT; i++) {
            currentVertices[i][0] = rectangleVertices[i][0] + (circleVertices[i][0] - rectangleVertices[i][0]) * morphAmount;
            currentVertices[i][1] = rectangleVertices[i][1] + (circleVertices[i][1] - rectangleVertices[i][1]) * morphAmount;
        }

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.BLACK);
        Gdx.gl.glLineWidth(3f);

        for (int i = 0; i < VERTEX_COUNT; i++) {
            int next = (i + 1) % VERTEX_COUNT;
            shapeRenderer.line(BUTTON_CENTER_X + currentVertices[i][0], BUTTON_CENTER_Y + currentVertices[i][1], BUTTON_CENTER_X + currentVertices[next][0], BUTTON_CENTER_Y + currentVertices[next][1]);
        }

        shapeRenderer.end();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        titleLayout.setText(font, "RESCUE PIRATES");
        buttonLayout.setText(buttonFont, "PLAY");

        font.draw(batch, titleLayout, (WORLD_WIDTH - titleLayout.width) / 2f, 425f);
        buttonFont.draw(batch, buttonLayout, (WORLD_WIDTH - buttonLayout.width) / 2f, BUTTON_CENTER_Y + buttonLayout.height / 2f);

        batch.end();

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && hovering) {
            game.startGame();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void show() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        mapRenderer.dispose();
        tiledMap.dispose();
        buttonFont.dispose();
    }
}
