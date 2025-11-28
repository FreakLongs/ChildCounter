package com.example.childcounter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.Arrays;

public class CounterView extends View {
    private static final int COLUMN_COUNT = 5; // 5列：万位、千位、百位、十位、个位
    private static final int BEADS_PER_COLUMN = 10;
    private static final int BEAD_RADIUS = 25;
    private static final int COLUMN_SPACING = 15;
    private static final int HEADER_HEIGHT = 60;
    private static final int FOOTER_HEIGHT = 40;

    private int[] columnValues = new int[COLUMN_COUNT];
    private Paint beadPaint, columnPaint, textPaint, bgPaint;
    private int viewWidth, viewHeight;
    private int columnWidth;
    private OnCounterChangeListener listener;

    // 列标题 - 从左到右排列：万位、千位、百位、十位、个位
    private String[] placeNames = {"万位", "千位", "百位", "十位", "个位"};

    public CounterView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // 初始化画笔
        beadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        beadPaint.setColor(Color.RED);

        columnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        columnPaint.setColor(Color.GRAY);
        columnPaint.setStrokeWidth(3);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(24);
        textPaint.setTextAlign(Paint.Align.CENTER);

        bgPaint = new Paint();
        bgPaint.setColor(Color.WHITE);

        reset();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        viewWidth = w;
        viewHeight = h;
        columnWidth = (viewWidth - (COLUMN_COUNT + 1) * COLUMN_SPACING) / COLUMN_COUNT;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 绘制背景
        canvas.drawRect(0, 0, viewWidth, viewHeight, bgPaint);

        // 绘制列标题 - 从左到右排列
        for (int i = 0; i < COLUMN_COUNT; i++) {
            int columnX = COLUMN_SPACING + i * (columnWidth + COLUMN_SPACING) + columnWidth / 2;
            canvas.drawText(placeNames[i], columnX, HEADER_HEIGHT - 10, textPaint);
        }

        // 绘制列和珠子
        for (int i = 0; i < COLUMN_COUNT; i++) {
            int columnX = COLUMN_SPACING + i * (columnWidth + COLUMN_SPACING) + columnWidth / 2;

            // 绘制列线
            canvas.drawLine(columnX, HEADER_HEIGHT, columnX, viewHeight - FOOTER_HEIGHT, columnPaint);

            // 绘制珠子
            int beadSpacing = (viewHeight - HEADER_HEIGHT - FOOTER_HEIGHT) / BEADS_PER_COLUMN;
            for (int j = 0; j < BEADS_PER_COLUMN; j++) {
                int beadY = HEADER_HEIGHT + j * beadSpacing + beadSpacing / 2;

                // 根据当前列的值确定珠子颜色
                if (j < columnValues[i]) {
                    beadPaint.setColor(Color.RED); // 已计数的珠子
                } else {
                    beadPaint.setColor(Color.LTGRAY); // 未计数的珠子
                }

                canvas.drawCircle(columnX, beadY, BEAD_RADIUS, beadPaint);

                // 绘制珠子上的数字
                textPaint.setColor(j < columnValues[i] ? Color.WHITE : Color.DKGRAY);
                canvas.drawText(String.valueOf(j + 1), columnX, beadY + 8, textPaint);
                textPaint.setColor(Color.BLACK);
            }
        }

        // 绘制底部说明
        textPaint.setTextSize(18);
        canvas.drawText("点击珠子选择，再次点击取消", viewWidth / 2, viewHeight - 15, textPaint);
        textPaint.setTextSize(24);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            handleTouch(event.getX(), event.getY());
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void handleTouch(float x, float y) {
        for (int i = 0; i < COLUMN_COUNT; i++) {
            int columnX = COLUMN_SPACING + i * (columnWidth + COLUMN_SPACING) + columnWidth / 2;

            // 检查是否点击了该列
            if (Math.abs(x - columnX) <= BEAD_RADIUS * 1.5) {
                int beadSpacing = (viewHeight - HEADER_HEIGHT - FOOTER_HEIGHT) / BEADS_PER_COLUMN;
                int beadIndex = (int) ((y - HEADER_HEIGHT) / beadSpacing);

                if (beadIndex >= 0 && beadIndex < BEADS_PER_COLUMN) {
                    // 新功能：点击选择，再次点击取消
                    int clickedValue = beadIndex + 1;

                    // 如果点击的是当前选中的珠子，则取消选择（设置为0）
                    // 否则设置为点击的珠子位置
                    if (columnValues[i] == clickedValue) {
                        columnValues[i] = 0;
                    } else {
                        columnValues[i] = clickedValue;
                    }

                    invalidate();

                    if (listener != null) {
                        listener.onCounterChange(getValue());
                    }
                    break;
                }
            }
        }
    }

    public int getValue() {
        int value = 0;
        for (int i = 0; i < COLUMN_COUNT; i++) {
            // 第0列是万位，第1列是千位，第2列是百位，第3列是十位，第4列是个位
            int power = COLUMN_COUNT - 1 - i;
            value += columnValues[i] * (int) Math.pow(10, power);
        }
        return value;
    }

    public void reset() {
        Arrays.fill(columnValues, 0);
        invalidate();
        if (listener != null) {
            listener.onCounterChange(0);
        }
    }

    public void setOnCounterChangeListener(OnCounterChangeListener listener) {
        this.listener = listener;
    }

    public interface OnCounterChangeListener {
        void onCounterChange(int value);
    }
}