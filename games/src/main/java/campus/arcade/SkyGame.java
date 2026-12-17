package campus.arcade;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

public final class SkyGame extends ArcadeGame {
    private Preferences records;

    @Override
    void start() {
        records = Gdx.app.getPreferences("campus-canyon-post");
        show(new Landing(this, -1));
    }

    private int best() {
        return records.getInteger("best", 0);
    }

    private void finish(int score) {
        if (score > best()) {
            records.putInteger("best", score).flush();
        }
        show(new Landing(this, score));
    }

    private abstract static class CanyonScreen extends ArcadeScreen {
        private static final Color SKY_TOP = Color.valueOf("675882");
        private static final Color SKY_BOTTOM = Color.valueOf("fdb78e");
        private static final Color SUN = Color.valueOf("ffdf9d");
        private static final Color RIDGE_FAR = Color.valueOf("986987");
        private static final Color RIDGE_NEAR = Color.valueOf("684d70");
        private static final Color GROUND = Color.valueOf("302b45");
        private static final Color PLUME = Color.valueOf("f8ead2");
        private static final Color WING = Color.valueOf("39a9a0");
        private static final Color WING_SHADOW = Color.valueOf("237a79");
        private static final Color BILL = Color.valueOf("f0a563");
        private static final Color STONE = Color.valueOf("534260");
        private static final Color STONE_FACE = Color.valueOf("795974");
        private static final Color STONE_LINE = Color.valueOf("b57d86");
        static final Color PANEL = Color.valueOf("222139f4");
        static final float FLOOR = 64;

        CanyonScreen(SkyGame game) {
            super(game);
        }

        final void landscape(float distance) {
            beginFrame(GROUND);
            fill();
            shapes.rect(0, 0, WIDTH, HEIGHT, SKY_BOTTOM, SKY_BOTTOM, SKY_TOP, SKY_TOP);
            shapes.setColor(SUN);
            shapes.circle(303, 503, 56, 48);
            for (int i = 0; i < 3; i++) {
                float x = 128 + 154 * i - (distance * 0.06f % 154);
                box(x, 455 - i * 19, 51, 2, PAPER);
                box(x + 16, 462 - i * 19, 37, 2, PAPER);
            }
            ridge(distance * 0.17f, 136, 173, 130, RIDGE_FAR);
            ridge(distance * 0.37f, 55, 121, 104, RIDGE_NEAR);
            box(0, 0, WIDTH, FLOOR, GROUND);
            box(0, FLOOR - 2, WIDTH, 2, STONE_LINE);
            for (int i = 0; i < 12; i++) {
                float x = i * 42 - distance % 42;
                box(x, 20, 19, 2, STONE_FACE);
                box(x + 11, 34, 11, 2, STONE_FACE);
            }
        }

        private void ridge(float offset, float base, float stride, float tall, Color ridgeColor) {
            box(0, 0, WIDTH, base, ridgeColor);
            for (int i = -1; i < 6; i++) {
                float x = i * stride - offset % (2 * stride);
                float height = tall * (i % 2 == 0 ? 1f : .76f);
                shapes.triangle(x, base, x + stride * .53f, base + height, x + stride * 1.25f, base);
            }
        }

        final void bird(float x, float y, float phase) {
            shapes.setColor(WING_SHADOW);
            shapes.triangle(x - 9, y + 1, x - 27, y + 9, x - 17, y - 9);
            shapes.setColor(PLUME);
            shapes.ellipse(x - 16, y - 10, 34, 22, 24);
            shapes.circle(x + 10, y + 5, 12, 24);
            shapes.setColor(WING);
            shapes.ellipse(x - 15, y - 6, 25, 16, 20);
            shapes.triangle(x - 13, y + 2, x - 6, y + 2 + MathUtils.sin(phase) * 16, x + 5, y + 5);
            shapes.setColor(BILL);
            shapes.triangle(x + 20, y + 5, x + 29, y + 1, x + 20, y - 2);
            shapes.setColor(INK);
            shapes.circle(x + 13, y + 8, 2.2f, 12);
        }

        final void column(float x, float y, float width, float height, boolean top) {
            float edge = top ? y : y + height - 8;
            box(x, y, width, height, STONE);
            box(x + 4, y, width * .32f, height, STONE_FACE);
            box(x - 3, edge, width + 6, 8, STONE_FACE);
            box(x - 3, top ? edge : edge + 6, width + 6, 2, STONE_LINE);
        }
    }

    private static final class Landing extends CanyonScreen {
        private final SkyGame sky;
        private final int score;
        private final Rectangle launch = new Rectangle(81, 233, 258, 46);
        private float time;

        Landing(SkyGame game, int score) {
            super(game);
            sky = game;
            this.score = score;
        }

        @Override
        public void render(float delta) {
            if (pressed(launch) || accept()) {
                sky.show(new Flight(sky));
                return;
            }
            time += Math.min(delta, .05f);
            landscape(time * 16);
            bird(210, 537 + MathUtils.sin(time * 3) * 8, time * 10);
            box(29, 139, 362, 338, PANEL);
            box(29, 475, 362, 2, GOLD);
            panel(launch, GOLD);
            shapes.end();
            game.batch.begin();
            centered(game.large, score < 0 ? "Почта над ущельем" : "Рейс завершён", 437, PAPER);
            centered(game.small, score < 0 ? "Пронеси почту через каменные врата." : "Счёт за рейс: " + score,
                382, PAPER);
            centered(game.small, "Рекорд: " + sky.best(), 344, GOLD);
            centered(game.small, "Конверт в проходе даёт +2 очка", 314, PAPER);
            buttonText(launch, score < 0 ? "Начать рейс" : "Лететь снова", INK);
            centered(game.small, "Касание или пробел — взмах крыльями", 198, PAPER);
            game.batch.end();
        }
    }

    private static final class Flight extends CanyonScreen {
        private static final float BIRD_X = 106;
        private static final float GATE_WIDTH = 56;
        private static final float STEP = 1f / 120f;
        private static final float GATE_SPACING = 176;
        private final SkyGame sky;
        private final Courier courier = new Courier();
        private final Gate[] gates = {new Gate(), new Gate(), new Gate()};
        private final Rectangle exit = new Rectangle(324, 646, 76, 35);
        private float distance;
        private float elapsed;
        private float accumulator;
        private int score;
        private int passed;
        private int nextGate = gates.length;

        Flight(SkyGame game) {
            super(game);
            sky = game;
            for (int i = 0; i < gates.length; i++) {
                gates[i].reset(311 + GATE_SPACING * i, i, 0);
            }
            courier.flap();
        }

        @Override
        public void render(float delta) {
            if (pressed(exit) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                sky.finish(score);
                return;
            }
            if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
                courier.flap();
            }
            accumulator += Math.min(delta, .08f);
            while (accumulator >= STEP) {
                accumulator -= STEP;
                if (!update()) {
                    sky.finish(score);
                    return;
                }
            }

            landscape(distance);
            for (Gate gate : gates) {
                float middle = gate.middle(elapsed);
                float low = middle - gate.gap / 2;
                float high = middle + gate.gap / 2;
                column(gate.x, FLOOR, GATE_WIDTH, low - FLOOR, false);
                column(gate.x, high, GATE_WIDTH, HEIGHT - high, true);
                if (gate.envelope) {
                    float x = gate.x + GATE_WIDTH / 2;
                    box(x - 10, middle - 7, 20, 14, GOLD);
                    shapes.setColor(INK);
                    shapes.rectLine(x - 9, middle + 5, x, middle - 1, 1);
                    shapes.rectLine(x, middle - 1, x + 9, middle + 5, 1);
                }
            }
            bird(BIRD_X, courier.y, elapsed * 16);
            box(19, 646, 151, 35, PANEL);
            panel(exit, PANEL);
            shapes.end();
            game.batch.begin();
            text(game.small, "Счёт  " + score, 32, 670, 138, Align.left, PAPER);
            buttonText(exit, "Меню", PAPER);
            game.batch.end();
        }

        private boolean update() {
            elapsed += STEP;
            float travel = Math.min(205, 137 + passed * 3.2f) * STEP;
            distance += travel;
            courier.update(STEP);
            if (courier.y - 9 < FLOOR || courier.y + 9 > HEIGHT) {
                return false;
            }
            for (Gate gate : gates) {
                gate.x -= travel;
                float middle = gate.middle(elapsed);
                if (BIRD_X + 13 > gate.x - 3 && BIRD_X - 13 < gate.x + GATE_WIDTH + 3
                    && Math.abs(courier.y - middle) + 9 > gate.gap / 2) {
                    return false;
                }
                if (gate.envelope && Math.abs(BIRD_X - gate.x - GATE_WIDTH / 2) < 20
                    && Math.abs(courier.y - middle) < 16) {
                    score += 2;
                    gate.envelope = false;
                }
                if (!gate.passed && gate.x + GATE_WIDTH + 3 < BIRD_X - 13) {
                    gate.passed = true;
                    passed++;
                    score++;
                }
                if (gate.x < -GATE_WIDTH - 8) {
                    gate.reset(gate.x + GATE_SPACING * gates.length, nextGate++, passed);
                }
            }
            return true;
        }
    }

    private static final class Courier {
        private float y = 339;
        private float velocity;

        void flap() {
            velocity = 239;
        }

        void update(float step) {
            velocity -= 767 * step;
            y += velocity * step;
        }
    }

    private static final class Gate {
        private float x;
        private float base;
        private float gap;
        private float motion;
        private float phase;
        private boolean passed;
        private boolean envelope;

        void reset(float x, int sequence, int progress) {
            this.x = x;
            base = sequence == 0 ? 338 : MathUtils.random(223, 469);
            gap = Math.max(130, 178 - progress * 2.1f);
            motion = progress >= 5 && sequence % 3 == 0 ? 24 : 0;
            phase = MathUtils.random(MathUtils.PI2);
            passed = false;
            envelope = sequence % 2 == 0;
        }

        float middle(float time) {
            return base + MathUtils.sin(time * 1.75f + phase) * motion;
        }
    }
}
