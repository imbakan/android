package balikbayan.box.switch_13;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class SleepDialog extends DialogFragment {
    private AlertDialog dialog;
    private Context context;
    private OnTimeOutChangeListener listener;
    private int timeout;
    private int[] delay;

    public SleepDialog(Context context, OnTimeOutChangeListener listener, int timeout) {
        this.context = context;
        this.listener = listener;
        this.timeout = timeout;

        delay = new int[8];

        delay[0] =   15000;    // 15 seconds       15 * 1000     =   15000 milliseconds
        delay[1] =   30000;    // 30 seconds       30 * 1000     =   30000 milliseconds
        delay[2] =   60000;    //  1 minute        1 * 60 * 1000 =   60000 milliseconds
        delay[3] =  120000;    //  2 minutes       2 * 60 * 1000 =  120000 milliseconds
        delay[4] =  300000;    //  5 minutes       5 * 60 * 1000 =  300000 milliseconds
        delay[5] =  600000;    // 10 minutes      10 * 60 * 1000 =  600000 milliseconds
        delay[6] = 1800000;    // 30 minutes      30 * 60 * 1000 = 1800000 milliseconds
        delay[7] = Integer.MAX_VALUE;   // Never
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View view = getLayoutInflater().inflate(R.layout.sleep_dialog, null);

        RadioGroup radioGroup = view.findViewById(R.id.radioGroup);

        if (timeout == delay[0])
            radioGroup.check(R.id.radioButton1);
        else if(timeout == delay[1])
            radioGroup.check(R.id.radioButton2);
        else if(timeout == delay[2])
            radioGroup.check(R.id.radioButton3);
        else if(timeout == delay[3])
            radioGroup.check(R.id.radioButton4);
        else if(timeout == delay[4])
            radioGroup.check(R.id.radioButton5);
        else if(timeout == delay[5])
            radioGroup.check(R.id.radioButton6);
        else if(timeout == delay[6])
            radioGroup.check(R.id.radioButton7);
        else if(timeout == delay[7])
            radioGroup.check(R.id.radioButton8);

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull RadioGroup radioGroup, int i) {
                Log.d("KLGYN", String.format("%30d%30d", i, R.id.radioButton1));

                if (i == R.id.radioButton1)
                    listener.onTimeOutChange(delay[0]);
                else if (i == R.id.radioButton2)
                    listener.onTimeOutChange(delay[1]);
                else if (i == R.id.radioButton3)
                    listener.onTimeOutChange(delay[2]);
                else if (i == R.id.radioButton4)
                    listener.onTimeOutChange(delay[3]);
                else if (i == R.id.radioButton5)
                    listener.onTimeOutChange(delay[4]);
                else if (i == R.id.radioButton6)
                    listener.onTimeOutChange(delay[5]);
                else if (i == R.id.radioButton7)
                    listener.onTimeOutChange(delay[6]);
                else if (i == R.id.radioButton8)
                    listener.onTimeOutChange(delay[7]);
            }
        });

        AlertDialog.Builder builder = getBuilder(view);
        dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);

        return dialog;
    }

    private AlertDialog.Builder getBuilder(View view) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        TextView textView = new TextView(context);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setHeight(128);
        textView.setPadding(32, 32, 32, 32);
        textView.setText(R.string.text_name_6);

        builder.setCustomTitle(textView);
        builder.setView(view);

        builder.setPositiveButton("close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });

        return builder;
    }

    public interface OnTimeOutChangeListener {
        void onTimeOutChange(int timeout);
    }
}
