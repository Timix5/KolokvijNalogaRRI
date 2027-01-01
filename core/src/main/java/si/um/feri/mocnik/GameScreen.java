package si.um.feri.mocnik;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class GameScreen implements Screen {

    private static final float WORLD_WIDTH = 960f;
    private static final float WORLD_HEIGHT = 640f;
    private static final float SHIP_WIDTH = 99f;
    private static final float SHIP_HEIGHT = 169.5f;
    private static final float ACCELERATION = 200f;
    private static final float MAX_SPEED = 350f;
    private static final float CRUISE_SPEED = 230f;
    private static final float ROTATION_SPEED = 220f;

    private final OrthographicCamera camera;
    private final OrthographicCamera hudCamera;
    private final FitViewport viewport;
    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer tiledMapRenderer;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture shipTexture;
    private Sprite ship;
    private float mapWidth;
    private float mapHeight;
    private final Vector2 velocity = new Vector2();
    private final Vector2 movementInput = new Vector2();
    private float health = 100f;
    private float fireExposure = 0f;
    private TiledMapTileLayer obstaclesLayer;
    private int tileWidth;
    private int tileHeight;
    private MapLayer gameObjectsLayer;
    private final Polygon shipPolygon = new Polygon(new float[8]);
    private float healthTimer = 0f;
    private float fireTimer = 0f;
    private boolean onIsland = false;
    private boolean onFlames = false;
    private Texture shipDamagedTexture;
    private Texture shipAlmostDestroyedTexture;
    private Texture shipDestroyedTexture;
    private boolean gameOver = false;
    private BitmapFont endFont;
    private final GlyphLayout endLayout = new GlyphLayout();

    private static final int BUTTON_VERTEX_COUNT = 40;
    private static final float BUTTON_Y = 220f;
    private static final float RETRY_X = 600f;
    private static final float MENU_X = 360f;

    private final float[][] rectangleVertices = new float[BUTTON_VERTEX_COUNT][2];
    private final float[][] circleVertices = new float[BUTTON_VERTEX_COUNT][2];
    private final float[][] triangleVertices = new float[BUTTON_VERTEX_COUNT][2];
    private final float[][] retryVertices = new float[BUTTON_VERTEX_COUNT][2];
    private final float[][] menuVertices = new float[BUTTON_VERTEX_COUNT][2];
    private float retryMorph = 0f;
    private float menuMorph = 0f;
    private boolean retryHovering = false;
    private boolean menuHovering = false;
    private final Vector3 mousePosition = new Vector3();
    private final GlyphLayout buttonLayout = new GlyphLayout();
    private final MocnikTiled game;
    private BitmapFont buttonFont;
    private TiledMapTileLayer piratesLayer;
    private int piratesCollected = 0;
    private static final int TOTAL_PIRATES = 50;
    private boolean victory = false;
    private Texture heartIcon;
    private Texture fireIcon;
    private Texture pirateIcon;
    private FogOfWar fogOfWar;
    private Music seaMusic;
    private Music fireMusic;
    private Music islandMusic;
    private Sound pirateSound;
    private Music boatMusic;
    private Music seagullMusic;
    private float boatPauseTimer = 0f;
    private Sound victorySound;
    private Sound gameOverSound;
    private final int level;

    public GameScreen(MocnikTiled game, int level) {
        this.game = game;
        this.level = level;
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, WORLD_WIDTH, WORLD_HEIGHT);

        String mapPath = level == 1 ? "tiled/MyMap.tmx" : "tiled/MyMap2.tmx";
        tiledMap = new TmxMapLoader().load(mapPath);
        tiledMapRenderer = new OrthogonalTiledMapRenderer(tiledMap);

        for (TiledMapTileSet tileset : tiledMap.getTileSets()) {
            for (TiledMapTile tile : tileset) {
                tile.getTextureRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
        }

        int mapWidthInTiles = tiledMap.getProperties().get("width", Integer.class);
        int mapHeightInTiles = tiledMap.getProperties().get("height", Integer.class);
        tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);
        mapWidth = mapWidthInTiles * tileWidth;
        mapHeight = mapHeightInTiles * tileHeight;

        obstaclesLayer = (TiledMapTileLayer) tiledMap.getLayers().get("Obstacles");
        gameObjectsLayer = tiledMap.getLayers().get("GameObjects");
        piratesLayer = (TiledMapTileLayer) tiledMap.getLayers().get("Pirates");
        heartIcon = new Texture("icons/heart.png");
        fireIcon = new Texture("icons/fire.png");
        pirateIcon = new Texture("icons/pirate.png");

        if (obstaclesLayer != null) {
            obstaclesLayer.setVisible(false);
        }

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/PirataOne-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter endParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        endParameter.size = 80;
        endParameter.color = Color.BLACK;
        endFont = generator.generateFont(endParameter);

        FreeTypeFontGenerator.FreeTypeFontParameter buttonParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        buttonParameter.size = 36;
        buttonParameter.color = Color.BLACK;
        buttonFont = generator.generateFont(buttonParameter);
        generator.dispose();

        shipTexture = new Texture(Gdx.files.internal("tiled/player/ship.png"));
        shipDamagedTexture = new Texture(Gdx.files.internal("tiled/player/ship_damaged.png"));
        shipAlmostDestroyedTexture = new Texture(Gdx.files.internal("tiled/player/ship_almostDestroyed.png"));
        shipDestroyedTexture = new Texture(Gdx.files.internal("tiled/player/ship_destroyed.png"));
        ship = new Sprite(shipTexture);
        ship.setSize(SHIP_WIDTH, SHIP_HEIGHT);
        ship.setOriginCenter();
        ship.setPosition(mapWidth - SHIP_WIDTH - 500f, 50f);
        ship.setRotation(180f);

        seaMusic = Gdx.audio.newMusic(Gdx.files.internal("effects/sea.mp3"));
        fireMusic = Gdx.audio.newMusic(Gdx.files.internal("effects/fire.mp3"));
        islandMusic = Gdx.audio.newMusic(Gdx.files.internal("effects/island.mp3"));
        pirateSound = Gdx.audio.newSound(Gdx.files.internal("effects/pirate.mp3"));
        boatMusic = Gdx.audio.newMusic(Gdx.files.internal("effects/boat.mp3"));
        boatMusic.setLooping(false);
        boatMusic.setVolume(0.05f);
        seagullMusic = Gdx.audio.newMusic(Gdx.files.internal("effects/seagull.mp3"));
        victorySound = Gdx.audio.newSound(Gdx.files.internal("effects/victory.mp3"));
        gameOverSound = Gdx.audio.newSound(Gdx.files.internal("effects/gameOver.mp3"));

        seaMusic.setLooping(true);
        fireMusic.setLooping(true);
        islandMusic.setLooping(true);
        seagullMusic.setLooping(true);
        seaMusic.setVolume(0.7f);
        fireMusic.setVolume(0.6f);
        islandMusic.setVolume(0.8f);
        seagullMusic.setVolume(0.5f);
        seaMusic.play();
        seagullMusic.play();

        fogOfWar = new FogOfWar((int) mapWidth, (int) mapHeight, 200);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(mapWidth / 2f, mapHeight / 2f, 0);
        camera.update();
        createButtonVertices();
    }

    @Override
    public void render(float delta) {
        float frameDelta = Math.min(delta, 0.05f);
        updateHazards(frameDelta);
        updateMovement(frameDelta);
        updateSounds();

        if (!gameOver && !victory) {
            updateCollectibles();
        }

        updateCamera();
        fogOfWar.update(ship.getX() + SHIP_WIDTH / 2f, ship.getY() + SHIP_HEIGHT / 2f);
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        camera.update();
        tiledMapRenderer.setView(camera);
        tiledMapRenderer.render();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        fogOfWar.render(batch);
        ship.draw(batch);
        batch.end();

        renderHud();

        if (gameOver || victory) {
            renderEndOverlay(frameDelta);
        }
    }

    private void updateMovement(float delta) {
        if (gameOver || victory) {
            return;
        }

        movementInput.setZero();

        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            movementInput.y += 1f;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            movementInput.y -= 1f;//
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            movementInput.x -= 1f;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            movementInput.x += 1f;
        }

        if (movementInput.len2() > 0f) {
            float speedMultiplier = onIsland ? 0.8f : 1f;
            float currentSpeed = velocity.len();
            float targetAngle = movementInput.angleDeg();
            float currentAngle = currentSpeed > 0.001f ? velocity.angleDeg() : targetAngle;
            float angleDifference = MathUtils.atan2(MathUtils.sinDeg(targetAngle - currentAngle), MathUtils.cosDeg(targetAngle - currentAngle)) * MathUtils.radiansToDegrees;
            float turnMultiplier = 1f - 0.08f * MathUtils.clamp(Math.abs(angleDifference) / 180f, 0f, 1f);
            float targetSpeed = MAX_SPEED * speedMultiplier * turnMultiplier;
            float newSpeed = MathUtils.lerp(currentSpeed, targetSpeed, Math.min(1f, ACCELERATION * delta / MAX_SPEED));
            float rotationAmount = MathUtils.clamp(angleDifference, -ROTATION_SPEED * delta, ROTATION_SPEED * delta);

            velocity.set(MathUtils.cosDeg(currentAngle + rotationAmount), MathUtils.sinDeg(currentAngle + rotationAmount));
            velocity.scl(newSpeed);
        } else if (velocity.len2() > 0f) {
            float speedMultiplier = onIsland ? 0.8f : 1f;
            Vector2 targetVelocity = velocity.cpy().nor().scl(CRUISE_SPEED * speedMultiplier);
            velocity.lerp(targetVelocity, Math.min(1f, ACCELERATION * delta / MAX_SPEED));
        }

        if (velocity.len2() > 0f) {
            float desiredRotation = velocity.angleDeg() + 90f;
            float currentRotation = ship.getRotation();
            float rotationDifference = MathUtils.atan2(MathUtils.sinDeg(desiredRotation - currentRotation), MathUtils.cosDeg(desiredRotation - currentRotation)) * MathUtils.radiansToDegrees;
            float rotationChange = MathUtils.clamp(rotationDifference, -ROTATION_SPEED * delta, ROTATION_SPEED * delta);
            ship.rotate(rotationChange);
        }

        float nextX = ship.getX() + velocity.x * delta;
        float nextY = ship.getY() + velocity.y * delta;

        if (!collidesWithObstacles(nextX, ship.getY())) {
            ship.setX(nextX);
        } else {
            velocity.x = 0f;
        }

        clampShipToMap();

        if (!collidesWithObstacles(ship.getX(), nextY)) {
            ship.setY(nextY);
        } else {
            velocity.y = 0f;
        }
    }

    private void renderHud() {
        if (gameOver || victory) {
            return;
        }

        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        float barX = 65f;
        float iconSize = 24f;
        float pirateSize = 48f;
        float iconX = 30f;
        float barWidth = 180f;
        float barHeight = 13f;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.08f, 0.08f, 0.08f, 1f);
        shapeRenderer.rect(barX, 600f, barWidth, barHeight);
        shapeRenderer.rect(barX, 572f, barWidth, barHeight);
        shapeRenderer.setColor(0.85f, 0.12f, 0.15f, 1f);
        shapeRenderer.rect(barX, 600f, barWidth * (health / 100f), barHeight);
        shapeRenderer.setColor(1f, 0.42f, 0.05f, 1f);
        shapeRenderer.rect(barX, 572f, barWidth * (fireExposure / 100f), barHeight);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 0.85f, 0.25f, 1f);
        shapeRenderer.rect(barX + barWidth / 3f - 1f, 570f, 2f, 17f);
        shapeRenderer.rect(barX + barWidth * 2f / 3f - 1f, 570f, 2f, 17f);
        shapeRenderer.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        batch.draw(heartIcon, iconX, 594f, iconSize, iconSize);
        batch.draw(fireIcon, iconX, 566f, iconSize, iconSize);

        String pirateText = piratesCollected + " / " + TOTAL_PIRATES;
        GlyphLayout pirateLayout = new GlyphLayout(buttonFont, pirateText);
        float pirateTextX = WORLD_WIDTH - 150f;
        float pirateTextY = WORLD_HEIGHT - 30f;
        buttonFont.draw(batch, pirateLayout, pirateTextX, pirateTextY);
        batch.draw(pirateIcon, pirateTextX + pirateLayout.width + 10f, pirateTextY - 42f, pirateSize, pirateSize);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera.update();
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
        tiledMapRenderer.dispose();
        tiledMap.dispose();
        shipTexture.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        shipDamagedTexture.dispose();
        shipAlmostDestroyedTexture.dispose();
        shipDestroyedTexture.dispose();
        endFont.dispose();
        buttonFont.dispose();
        heartIcon.dispose();
        fireIcon.dispose();
        pirateIcon.dispose();
        fogOfWar.dispose();
        boatMusic.dispose();
        pirateSound.dispose();
    }

    private boolean collidesWithObstacles(float x, float y) {
        if (obstaclesLayer == null) {
            return false;
        }

        Rectangle shipBounds = new Rectangle(x + 2f, y + 2f, SHIP_WIDTH - 4f, SHIP_HEIGHT - 4f);
        int minTileX = Math.max(0, (int) (shipBounds.x / tileWidth));
        int maxTileX = Math.min(obstaclesLayer.getWidth() - 1, (int) ((shipBounds.x + shipBounds.width - 0.001f) / tileWidth));
        int minTileY = Math.max(0, (int) (shipBounds.y / tileHeight));
        int maxTileY = Math.min(obstaclesLayer.getHeight() - 1, (int) ((shipBounds.y + shipBounds.height - 0.001f) / tileHeight));

        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                if (obstaclesLayer.getCell(tileX, tileY) != null) {
                    return true;
                }
            }
        }

        return false;
    }

    private void updateCamera() {
        float halfWidth = viewport.getWorldWidth() / 2f;
        float halfHeight = viewport.getWorldHeight() / 2f;
        float targetX = ship.getX() + SHIP_WIDTH / 2f;
        float targetY = ship.getY() + SHIP_HEIGHT / 2f;
        float cameraX = MathUtils.clamp(targetX, halfWidth, mapWidth - halfWidth);
        float cameraY = MathUtils.clamp(targetY, halfHeight, mapHeight - halfHeight);

        camera.position.set(Math.round(cameraX), Math.round(cameraY), 0f);
        camera.update();
    }

    private void clampShipToMap() {
        Rectangle bounds = ship.getBoundingRectangle();

        if (bounds.x < 0f) {
            ship.translateX(-bounds.x);
            if (velocity.x < 0f) velocity.x = 0f;
        }

        bounds = ship.getBoundingRectangle();

        if (bounds.x + bounds.width > mapWidth) {
            ship.translateX(mapWidth - (bounds.x + bounds.width));
            if (velocity.x > 0f) velocity.x = 0f;
        }

        bounds = ship.getBoundingRectangle();

        if (bounds.y < 0f) {
            ship.translateY(-bounds.y);
            if (velocity.y < 0f) velocity.y = 0f;
        }

        bounds = ship.getBoundingRectangle();

        if (bounds.y + bounds.height > mapHeight) {
            ship.translateY(mapHeight - (bounds.y + bounds.height));
            if (velocity.y > 0f) velocity.y = 0f;
        }
    }

    private void updateHazards(float delta) {
        if (gameOver || victory) {
            return;
        }

        onIsland = false;
        onFlames = false;

        if (gameObjectsLayer == null) {
            return;
        }

        float[] vertices = ship.getVertices();
        float centerX = ship.getX() + ship.getOriginX();
        float centerY = ship.getY() + ship.getOriginY();

        shipPolygon.setVertices(new float[] {
            centerX + (vertices[0] - centerX) * 0.7f,
            centerY + (vertices[1] - centerY) * 0.7f,
            centerX + (vertices[5] - centerX) * 0.7f,
            centerY + (vertices[6] - centerY) * 0.7f,
            centerX + (vertices[10] - centerX) * 0.7f,
            centerY + (vertices[11] - centerY) * 0.7f,
            centerX + (vertices[15] - centerX) * 0.7f,
            centerY + (vertices[16] - centerY) * 0.7f
        });

        for (MapObject object : gameObjectsLayer.getObjects()) {
            if (!(object instanceof PolygonMapObject)) {
                continue;
            }

            String type = object.getProperties().get("type", String.class);

            if (type == null) {
                continue;
            }

            Polygon hazardPolygon = ((PolygonMapObject) object).getPolygon();

            if (!Intersector.overlapConvexPolygons(shipPolygon, hazardPolygon)) {
                continue;
            }

            if (type.equals("island")) {
                onIsland = true;
            } else if (type.equals("flames")) {
                onFlames = true;
            }
        }

        if (onIsland || onFlames) {
            healthTimer += delta;

            while (healthTimer >= 0.1f) {
                health = Math.max(0f, health - 1f);
                healthTimer -= 0.1f;
            }
        } else {
            healthTimer = 0f;
        }

        if (onFlames) {
            fireTimer += delta;

            while (fireTimer >= 0.05f) {
                fireExposure = Math.min(100f, fireExposure + 1f);
                fireTimer -= 0.05f;
            }
        }

        updateShipAppearance();

        if (health <= 0f || fireExposure >= 100f) {
            gameOver = true;
            gameOverSound.play();
            velocity.setZero();
            seaMusic.stop();
            seagullMusic.stop();
        }
    }

    private void updateShipAppearance() {
        if (fireExposure >= 100f) {
            ship.setTexture(shipDestroyedTexture);
        } else if (fireExposure >= 66.7f) {
            ship.setTexture(shipAlmostDestroyedTexture);
        } else if (fireExposure >= 33.3f) {
            ship.setTexture(shipDamagedTexture);
        } else {
            ship.setTexture(shipTexture);
        }
    }

    private void renderEndOverlay(float delta) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 1f, 1f, 0.5f);
        shapeRenderer.rect(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        String endMessage;

        if (victory && level == 2) {
            endMessage = "GAME COMPLETED";
        } else if (victory) {
            endMessage = "VICTORY";
        } else {
            endMessage = "GAME OVER";
        }

        endLayout.setText(endFont, endMessage);
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        endFont.draw(batch, endLayout, (WORLD_WIDTH - endLayout.width) / 2f, (WORLD_HEIGHT + endLayout.height) / 2f + 150f);
        batch.end();
        renderEndButtons(delta);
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

        for (int i = 0; i < BUTTON_VERTEX_COUNT; i++) {
            float angle = (float) Math.toRadians(i * 9f - 135f);
            circleVertices[i][0] = (float) Math.cos(angle) * 75f;
            circleVertices[i][1] = (float) Math.sin(angle) * 75f;
            float position = i / (float) BUTTON_VERTEX_COUNT * 3f;
            int side = (int) position;
            float progress = position - side;

            float[][] corners = {
                {-90f, 0f},
                {45f, -77.94f},
                {45f, 77.94f}
            };

            float[] start = corners[side];
            float[] end = corners[(side + 1) % 3];
            triangleVertices[i][0] = start[0] + (end[0] - start[0]) * progress;
            triangleVertices[i][1] = start[1] + (end[1] - start[1]) * progress;
        }
    }

    private void renderEndButtons(float delta) {
        mousePosition.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        hudCamera.unproject(mousePosition, viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(), viewport.getScreenHeight());

        retryHovering = mousePosition.x >= RETRY_X - 90f && mousePosition.x <= RETRY_X + 90f && mousePosition.y >= BUTTON_Y - 45f && mousePosition.y <= BUTTON_Y + 45f;
        menuHovering = mousePosition.x >= MENU_X - 90f && mousePosition.x <= MENU_X + 90f && mousePosition.y >= BUTTON_Y - 45f && mousePosition.y <= BUTTON_Y + 45f;

        float interpolation = 1f - (float) Math.exp(-10f * delta);
        retryMorph += ((retryHovering ? 1f : 0f) - retryMorph) * interpolation;
        menuMorph += ((menuHovering ? 1f : 0f) - menuMorph) * interpolation;

        for (int i = 0; i < BUTTON_VERTEX_COUNT; i++) {
            retryVertices[i][0] = rectangleVertices[i][0] + (circleVertices[i][0] - rectangleVertices[i][0]) * retryMorph;
            retryVertices[i][1] = rectangleVertices[i][1] + (circleVertices[i][1] - rectangleVertices[i][1]) * retryMorph;
            menuVertices[i][0] = rectangleVertices[i][0] + (triangleVertices[i][0] - rectangleVertices[i][0]) * menuMorph;
            menuVertices[i][1] = rectangleVertices[i][1] + (triangleVertices[i][1] - rectangleVertices[i][1]) * menuMorph;
        }

        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.BLACK);
        Gdx.gl.glLineWidth(3f);

        if (!(victory && level == 2)) {
            drawButton(RETRY_X, retryVertices);
        }

        drawButton(MENU_X, menuVertices);
        shapeRenderer.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();

        if (!(victory && level == 2)) {
            buttonLayout.setText(buttonFont, victory ? "NEXT LEVEL" : "RETRY");
            buttonFont.draw(batch, buttonLayout, RETRY_X - buttonLayout.width / 2f, BUTTON_Y + buttonLayout.height / 2f);
        }

        buttonLayout.setText(buttonFont, "MENU");
        buttonFont.draw(batch, buttonLayout, MENU_X - buttonLayout.width / 2f, BUTTON_Y + buttonLayout.height / 2f);
        batch.end();

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (retryHovering && !(victory && level == 2)) {
                if (victory && level == 1) {
                    game.startLevel(2);
                } else if (victory) {
                    game.showMenu();
                } else {
                    game.startLevel(level);
                }
            } else if (menuHovering) {
                game.showMenu();
            }
        }
    }

    private void drawButton(float centerX, float[][] vertices) {
        for (int i = 0; i < BUTTON_VERTEX_COUNT; i++) {
            int next = (i + 1) % BUTTON_VERTEX_COUNT;
            shapeRenderer.line(centerX + vertices[i][0], BUTTON_Y + vertices[i][1], centerX + vertices[next][0], BUTTON_Y + vertices[next][1]);
        }
    }

    private void updateCollectibles() {
        if (piratesLayer == null || piratesCollected >= TOTAL_PIRATES) {
            return;
        }

        Rectangle shipBounds = ship.getBoundingRectangle();
        float pickupWidth = shipBounds.width * 0.15f;
        float pickupHeight = shipBounds.height * 0.15f;
        shipBounds.set(shipBounds.x + (shipBounds.width - pickupWidth) / 2f, shipBounds.y + (shipBounds.height - pickupHeight) / 2f, pickupWidth, pickupHeight);

        int minTileX = Math.max(0, (int) (shipBounds.x / tileWidth));
        int maxTileX = Math.min(piratesLayer.getWidth() - 1, (int) ((shipBounds.x + shipBounds.width) / tileWidth));
        int minTileY = Math.max(0, (int) (shipBounds.y / tileHeight));
        int maxTileY = Math.min(piratesLayer.getHeight() - 1, (int) ((shipBounds.y + shipBounds.height) / tileHeight));

        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                TiledMapTileLayer.Cell cell = piratesLayer.getCell(tileX, tileY);

                if (cell == null) {
                    continue;
                }

                Rectangle pirateBounds = new Rectangle(tileX * tileWidth, tileY * tileHeight, tileWidth, tileHeight);

                if (shipBounds.overlaps(pirateBounds)) {
                    piratesLayer.setCell(tileX, tileY, null);
                    piratesCollected++;
                    pirateSound.play(0.4f);
                }
            }
        }

        if (piratesCollected >= TOTAL_PIRATES) {
            piratesCollected = TOTAL_PIRATES;
            victory = true;
            victorySound.play();
            velocity.setZero();
            seaMusic.stop();
            seagullMusic.stop();
        }
    }

    private void updateSounds() {
        if (velocity.len2() > 100f && !gameOver && !victory) {
            if (!boatMusic.isPlaying()) {
                boatPauseTimer += Gdx.graphics.getDeltaTime();

                if (boatPauseTimer >= 0.5f) {
                    boatMusic.play();
                    boatPauseTimer = 0f;
                }
            }
        } else {
            if (boatMusic.isPlaying()) {
                boatMusic.stop();
            }

            boatPauseTimer = 0f;
        }

        if (onFlames && !gameOver && !victory) {
            if (!fireMusic.isPlaying()) {
                fireMusic.play();
            }
        } else {
            if (fireMusic.isPlaying()) {
                fireMusic.stop();
            }
        }

        if (onIsland && !gameOver && !victory) {
            if (!islandMusic.isPlaying()) {
                islandMusic.play();
            }
        } else {
            if (islandMusic.isPlaying()) {
                islandMusic.stop();
            }
        }
    }
}
