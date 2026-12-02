package balikbayan.box.switch_13;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Locale;

public class LightColorDialog extends DialogFragment {
    private AlertDialog dialog;
    private Context context;
    private OnColorChangeListener listener;
    private int red, green, blue;

    public LightColorDialog(Context context, OnColorChangeListener listener, int color) {
        this.context = context;
        this.listener = listener;

        red = Color.red(color);
        green = Color.green(color);
        blue = Color.blue(color);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View view = getLayoutInflater().inflate(R.layout.light_color_dialog, null);

        SeekBar seekBar1 = view.findViewById(R.id.seekBar1);
        seekBar1.setMin(0);
        seekBar1.setMax(255);
        seekBar1.setProgress(red);

        SeekBar seekBar2 = view.findViewById(R.id.seekBar2);
        seekBar2.setMin(0);
        seekBar2.setMax(255);
        seekBar2.setProgress(green);

        SeekBar seekBar3 = view.findViewById(R.id.seekBar3);
        seekBar3.setMin(0);
        seekBar3.setMax(255);
        seekBar3.setProgress(blue);

        TextView textView1 = view.findViewById(R.id.textView1);
        textView1.setText(String.format(Locale.US,"%-7s%3d", getString(R.string.text_name_3), red));

        TextView textView2 = view.findViewById(R.id.textView2);
        textView2.setText(String.format(Locale.US,"%-7s%3d", getString(R.string.text_name_4), green));

        TextView textView3 = view.findViewById(R.id.textView3);
        textView3.setText(String.format(Locale.US,"%-7s%3d", getString(R.string.text_name_5), blue));

        // Red
        seekBar1.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                textView1.setText(String.format(Locale.US,"%-7s%3d", getString(R.string.text_name_3), i));
                red = i;
                listener.onColorChange(red, green, blue);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // Green
        seekBar2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                textView2.setText(String.format(Locale.US,"%-7s%3d", getString(R.string.text_name_4), i));
                green = i;
                listener.onColorChange(red, green, blue);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        // Blue
        seekBar3.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                textView3.setText(String.format(Locale.US,"%-7s%3d", getString(R.string.text_name_5), i));
                blue = i;
                listener.onColorChange(red, green, blue);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        AlertDialog.Builder builder = getBuilder(view);
        dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);

        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    private AlertDialog.Builder getBuilder(View view) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        TextView textView = new TextView(context);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setHeight(128);
        textView.setPadding(32, 32, 32, 32);
        textView.setText(R.string.text_name_2);

        builder.setCustomTitle(textView);
        builder.setView(view);

        builder.setPositiveButton("close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

            }
        });

        return builder;
    }

    public interface OnColorChangeListener {
        void onColorChange(int red, int green, int blue);
    }

}
