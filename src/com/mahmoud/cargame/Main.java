package com.mahmoud.cargame;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;

public class Main extends Activity {
    GameView gv;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gv = new GameView(this);
        setContentView(gv);
    }

    public class GameView extends View implements Runnable {
        Thread t;
        boolean running = true;
        Paint p = new Paint();
        int px = 200, py = 800, pw = 100, ph = 150;
        int cx = 200, cy = 0, cw = 80, ch = 150, cs = 10;
        int score = 0;
        int w, h;
        boolean left, right;

        public GameView(Activity act) {
            super(act);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            this.w = w;
            this.h = h;
            px = w/2 - pw/2;
            py = h - ph - 20;
            resetEnemy();
            t = new Thread(this);
            t.start();
        }

        void resetEnemy() {
            cx = (int)(Math.random()*(w-cw));
            cy = -ch;
            cs = 8 + (int)(Math.random()*6);
        }

        @Override
        public boolean onKeyDown(int keyCode, KeyEvent event) {
            if(keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_A) left = true;
            if(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_D) right = true;
            return true;
        }

        @Override
        public boolean onKeyUp(int keyCode, KeyEvent event) {
            if(keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_A) left = false;
            if(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_D) right = false;
            return true;
        }

        void update() {
            if(left) px -= 12;
            if(right) px += 12;
            if(px < 0) px = 0;
            if(px + pw > w) px = w - pw;

            cy += cs;
            if(cy > h) {
                score++;
                resetEnemy();
            }
            if(px < cx + cw && px + pw > cx && py < cy + ch && py + ph > cy) {
                running = false;
            }
        }

        @Override
        public void run() {
            while(running) {
                update();
                postInvalidate();
                try { Thread.sleep(16); } catch(Exception e) {}
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.parseColor("#111111"));
            p.setColor(Color.parseColor("#3498db"));
            canvas.drawRect(px, py, px+pw, py+ph, p);
            p.setColor(Color.parseColor("#e74c3c"));
            canvas.drawRect(cx, cy, cx+cw, cy+ch, p);
            p.setColor(Color.WHITE);
            p.setTextSize(40);
            canvas.drawText("النقاط: " + score, 20, 60, p);
            if(!running) {
                canvas.drawText("انتهت اللعبة", w/2 - 150, h/2, p);
                canvas.drawText("النقاط النهائية: " + score, w/2 - 180, h/2 + 60, p);
            }
        }
    }
}