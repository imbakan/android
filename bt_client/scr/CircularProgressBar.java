package balikbayan.box.bt_client;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

public class CircularProgressBar extends View {
    private float left, top, right, bottom;
    private float x, y, a;
    private int p;
    private String str;

    private Paint paint1, paint2, paint3;
    private Path path;

    public CircularProgressBar(Context context) {
        super(context);
        initialize(context);
    }

    public CircularProgressBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        canvas.save();

        canvas.drawText(str, 30.0f, 60.0f, paint3);

        path.rewind();
        path.arcTo(left, top, right, bottom, 270.0f, a, true);

        canvas.drawPath(path, paint2);
        canvas.drawText(String.format(Locale.US, "%3d %%", p), x, y + 15.0f, paint1);

        canvas.restore();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float r, width, height;

        width = (float)w;
        height = (float)h;

        // icenter ang position ng circle
        x = width / 2.0f;
        y = height / 2.0f + 50.0f;

        // maglagay ng space sa itaas ng circle
        r = (float)Math.min(width, height) / 2.0f;
        r = 0.6f * r;

        left   = x - r;
        top    = y - r;
        right  = x + r;
        bottom = y + r;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        // 1. Define the ideal intrinsic size your view wants to be (in pixels)
        int desiredWidth = 200;
        int desiredHeight = 300;

        // 2. Resolve the final dimensions by weighing desired size against parent constraints
        int finalWidth = resolveSizeAndState(desiredWidth, widthMeasureSpec, 0);
        int finalHeight = resolveSizeAndState(desiredHeight, heightMeasureSpec, 0);

        // 3. MUST call this to save the calculated dimensions
        setMeasuredDimension(finalWidth, finalHeight);
    }

    private void initialize(Context context) {

        paint1 = new Paint();
        paint1.setTypeface(Typeface.MONOSPACE);
        paint1.setTextAlign(Paint.Align.CENTER);
        paint1.setTextSize(40.0f);
        paint1.setColor(Color.LTGRAY);

        paint2 = new Paint();
        paint2.setColor(Color.YELLOW);
        paint2.setStrokeWidth(5.0f);
        paint2.setStyle(Paint.Style.STROKE);

        paint3 = new Paint();
        paint3.setTypeface(Typeface.MONOSPACE);
        paint3.setTextSize(30.0f);
        paint3.setColor(Color.LTGRAY);

        path = new Path();

        a = 359.0f;
        p = 100;

        str = "";
    }

    public void setText(String str) {
        this.str = str;
    }

    public void setProgress(int i) {
        p = i;
        a = ((float)p / 100.0f) * 360.0f;
    }
}
