package com.astraltactics.mobile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

public final class BattlefieldView extends View {
    private static final int SKY_TOP = 0xff101b37;
    private static final int SKY_BOTTOM = 0xff263a5a;
    private static final int HERO_GLOW = 0x6658a6ff;
    private static final int ENEMY_GLOW = 0x66ff6a62;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean[] enemiesAlive = {true, true, true};

    public BattlefieldView(Context context) {
        super(context);
        setContentDescription("Illustrated battlefield with three heroes facing three shadow creatures.");
    }

    public void setEnemyAlive(int index, boolean alive) {
        if (index < 0 || index >= enemiesAlive.length)
            throw new IndexOutOfBoundsException("Unknown battlefield enemy: " + index);
        if (enemiesAlive[index] == alive)
            return;

        enemiesAlive[index] = alive;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.scale(getWidth() / 360f, getHeight() / 190f);

        paint.setShader(new LinearGradient(0, 0, 0, 190, SKY_TOP, SKY_BOTTOM, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, 360, 190, paint);
        paint.setShader(null);

        drawAtmosphere(canvas);
        drawTerrain(canvas);
        drawMagicRing(canvas);
        drawMage(canvas, 48, 166, 0.67f, 0xff3769ac, 0xff8ed7ff, HERO_GLOW);
        drawMage(canvas, 96, 166, 0.82f, 0xff34528e, 0xffffd477, HERO_GLOW);
        drawMage(canvas, 145, 166, 0.70f, 0xffa64c38, 0xffffac58, HERO_GLOW);
        if (enemiesAlive[0])
            drawWolf(canvas, 218, 166, 0.78f);
        if (enemiesAlive[1])
            drawSentry(canvas, 269, 166, 0.77f);
        if (enemiesAlive[2])
            drawWisp(canvas, 319, 166, 0.76f);

        canvas.restore();
    }

    private void drawAtmosphere(Canvas canvas) {
        paint.setShader(new RadialGradient(180, 103, 105,
                new int[]{0x886ca8ff, 0x226ca8ff, 0x006ca8ff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(180, 103, 105, paint);
        paint.setShader(null);

        float[] stars = {18, 30, 52, 50, 84, 23, 116, 41, 148, 18, 211, 31, 250, 22,
                284, 47, 326, 26, 344, 61, 34, 86, 305, 82, 192, 55};
        paint.setColor(0xffd9e8ff);
        for (int i = 0; i < stars.length; i += 2)
            canvas.drawCircle(stars[i], stars[i + 1], i % 4 == 0 ? 1.4f : 0.8f, paint);

        paint.setShader(new RadialGradient(180, 70, 32,
                new int[]{0x88d1e8ff, 0x2285aaff, 0x0085aaff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(180, 70, 32, paint);
        paint.setShader(null);
        paint.setColor(0xffc7e2ff);
        canvas.drawCircle(180, 70, 9, paint);
    }

    private void drawTerrain(Canvas canvas) {
        Path hills = new Path();
        hills.moveTo(0, 128);
        hills.cubicTo(53, 105, 88, 130, 136, 117);
        hills.cubicTo(196, 99, 222, 129, 271, 111);
        hills.cubicTo(311, 97, 338, 117, 360, 106);
        hills.lineTo(360, 190);
        hills.lineTo(0, 190);
        hills.close();
        paint.setColor(0xff182846);
        canvas.drawPath(hills, paint);

        paint.setShader(new LinearGradient(0, 129, 0, 190,
                new int[]{0xff253b5b, 0xff111c32}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 129, 360, 190, paint);
        paint.setShader(null);

        paint.setColor(0x337bbcff);
        canvas.drawOval(new RectF(6, 154, 168, 179), paint);
        paint.setColor(0x33ff746b);
        canvas.drawOval(new RectF(194, 154, 354, 179), paint);
    }

    private void drawMagicRing(Canvas canvas) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        paint.setColor(0x557ecaff);
        canvas.drawOval(new RectF(146, 144, 214, 174), paint);
        paint.setColor(0x447ecaff);
        canvas.drawOval(new RectF(155, 150, 205, 169), paint);
        canvas.drawLine(152, 159, 208, 159, paint);
        canvas.drawLine(180, 145, 180, 173, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawMage(Canvas canvas, float x, float baseline, float scale,
                          int robeColor, int accentColor, int glowColor) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -72, 39,
                new int[]{glowColor, 0x007bbcff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -72, 39, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-22, -3, 22, 4), paint);

        Path cape = new Path();
        cape.moveTo(-14, -66);
        cape.lineTo(-25, -34);
        cape.lineTo(-8, -20);
        cape.lineTo(4, -33);
        cape.lineTo(20, -23);
        cape.lineTo(16, -66);
        cape.close();
        paint.setColor(robeColor);
        canvas.drawPath(cape, paint);

        Path robe = new Path();
        robe.moveTo(-11, -66);
        robe.lineTo(11, -66);
        robe.lineTo(20, -25);
        robe.lineTo(0, -17);
        robe.lineTo(-19, -25);
        robe.close();
        paint.setColor(robeColor);
        canvas.drawPath(robe, paint);

        paint.setColor(accentColor);
        canvas.drawRoundRect(new RectF(-2, -62, 3, -23), 2, 2, paint);
        canvas.drawCircle(0, -48, 4, paint);

        paint.setColor(0xffe6bd9b);
        canvas.drawCircle(0, -78, 12, paint);
        Path hood = new Path();
        hood.moveTo(-13, -78);
        hood.quadTo(-10, -98, 1, -94);
        hood.quadTo(13, -91, 13, -77);
        hood.lineTo(7, -82);
        hood.lineTo(1, -88);
        hood.lineTo(-6, -81);
        hood.close();
        paint.setColor(accentColor);
        canvas.drawPath(hood, paint);

        paint.setColor(0xff253044);
        canvas.drawCircle(-4, -77, 1.1f, paint);
        canvas.drawCircle(4, -77, 1.1f, paint);

        paint.setColor(0xffd7b676);
        canvas.drawRoundRect(new RectF(13, -80, 16, -14), 1.5f, 1.5f, paint);
        paint.setShader(new RadialGradient(14.5f, -84, 11,
                new int[]{0xfff9f2c5, accentColor, 0x00ffffff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(14.5f, -86, 11, paint);
        paint.setShader(null);

        canvas.restore();
    }

    private void drawWolf(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -45, 37,
                new int[]{ENEMY_GLOW, 0x00ff625c}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -45, 37, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-24, -3, 23, 4), paint);
        paint.setColor(0xff554b61);
        canvas.drawOval(new RectF(-21, -48, 20, -17), paint);
        canvas.drawRoundRect(new RectF(-17, -34, -9, -5), 4, 4, paint);
        canvas.drawRoundRect(new RectF(8, -34, 16, -5), 4, 4, paint);

        Path ears = new Path();
        ears.moveTo(-9, -54);
        ears.lineTo(-13, -76);
        ears.lineTo(0, -64);
        ears.lineTo(10, -78);
        ears.lineTo(13, -52);
        ears.close();
        paint.setColor(0xff6d5d72);
        canvas.drawPath(ears, paint);
        paint.setColor(0xff75677a);
        canvas.drawCircle(1, -54, 17, paint);
        paint.setColor(0xffc1a8a0);
        canvas.drawOval(new RectF(1, -51, 20, -43), paint);
        paint.setColor(0xffffb16d);
        canvas.drawCircle(5, -57, 2, paint);
        canvas.drawCircle(15, -57, 2, paint);
        paint.setColor(0xff251f30);
        canvas.drawCircle(15, -46, 2.5f, paint);

        canvas.restore();
    }

    private void drawSentry(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -55, 37,
                new int[]{ENEMY_GLOW, 0x00ff625c}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -55, 37, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-22, -3, 22, 4), paint);
        paint.setColor(0xff56556a);
        canvas.drawRoundRect(new RectF(-17, -63, 17, -20), 7, 7, paint);
        paint.setColor(0xff77768c);
        canvas.drawRoundRect(new RectF(-14, -83, 14, -59), 8, 8, paint);
        paint.setColor(0xff34364b);
        canvas.drawRect(-14, -72, 14, -68, paint);
        paint.setColor(0xffff796f);
        canvas.drawCircle(-6, -70, 2, paint);
        canvas.drawCircle(6, -70, 2, paint);
        paint.setColor(0xff8f91a7);
        canvas.drawRoundRect(new RectF(-23, -61, -16, -32), 3, 3, paint);
        canvas.drawRoundRect(new RectF(16, -61, 23, -32), 3, 3, paint);
        paint.setColor(0xffaaa5b7);
        canvas.drawRoundRect(new RectF(-14, -24, -7, -5), 3, 3, paint);
        canvas.drawRoundRect(new RectF(7, -24, 14, -5), 3, 3, paint);

        canvas.restore();
    }

    private void drawWisp(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline - 48);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, 0, 33,
                new int[]{0x99ff876c, 0x44ff615e, 0x00ff615e}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, 33, paint);
        paint.setShader(null);

        Path tail = new Path();
        tail.moveTo(-12, 12);
        tail.quadTo(-17, 34, -4, 46);
        tail.quadTo(0, 34, 12, 15);
        tail.close();
        paint.setColor(0xffda685f);
        canvas.drawPath(tail, paint);
        paint.setColor(0xffffb383);
        canvas.drawCircle(0, 0, 18, paint);
        paint.setColor(0xffffe4b6);
        canvas.drawCircle(-6, -4, 4, paint);
        canvas.drawCircle(7, -4, 4, paint);
        paint.setColor(0xff6e3a52);
        canvas.drawCircle(-6, -3, 1.8f, paint);
        canvas.drawCircle(7, -3, 1.8f, paint);

        canvas.restore();
    }
}
