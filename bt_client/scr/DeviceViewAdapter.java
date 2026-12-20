package balikbayan.box.bt_client;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class DeviceViewAdapter extends RecyclerView.Adapter<DeviceViewHolder> {

    private Context context;
    private EventListener listener;
    private ArrayList<BluetoothDevice> arrayList;
    private View view1;
    private int index;

    public DeviceViewAdapter(Context context, EventListener listener) {
        this.context = context;
        this.listener = listener;
        arrayList = new ArrayList<>();
        view1 = null;
        index = -1;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_item_dv, parent, false);
        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        TextView textView1, textView2;
        ConstraintLayout layout;
        BluetoothDevice device;

        textView1 = holder.getTextView1();
        textView2 = holder.getTextView2();
        layout = holder.getLayout();

        device = arrayList.get(position);

        textView1.setText(device.getName());
        textView2.setText(device.getAddress());

        layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TextView textView1, textView2;
                int color;

                // kung nakahighlight, alisin ang highlight ng selected item
                if (view1 != null) {

                    textView1 = view1.findViewById(R.id.textDView1);
                    textView2 = view1.findViewById(R.id.textDView2);

                    color = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    textView1.setTextColor(color);
                    textView2.setTextColor(color);

                    view1 = null;
                    index = -1;

                    listener.onItemUnselected();
                }
            }
        });

        layout.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                TextView textView1, textView2;
                int color1, color2;

                color1 = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());
                color2 = context.getResources().getColor(R.color.selected_color, context.getResources().newTheme());

                // kung may nakahighlight, alisin ang highlight
                if (view1 != null) {

                    textView1 = view1.findViewById(R.id.textDView1);
                    textView2 = view1.findViewById(R.id.textDView2);

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    textView1.setTextColor(color1);
                    textView2.setTextColor(color1);
                }

                // ihighlight ang selected item
                textView1 = view.findViewById(R.id.textDView1);
                textView2 = view.findViewById(R.id.textDView2);

                view.setBackgroundColor(Color.LTGRAY);

                textView1.setTextColor(color2);
                textView2.setTextColor(color2);

                view1 = view;
                index = holder.getAbsoluteAdapterPosition();

                listener.onItemSelected(arrayList.get(index));

                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    // Kapag hinightlight ang cell, ang ibang cell na offscreen ay nahihilight din.
    // Makikita lang 'to kapag iniscroll. Ang function onScroll ay para ayusin to.
    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                TextView textView1, textView2;
                int i1, i2, color1, color2;

                // kung ang index ay negative walang nakaselect
                if (index < 0) return;

                color1 = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());
                color2 = context.getResources().getColor(R.color.selected_color, context.getResources().newTheme());

                LinearLayoutManager manager = (LinearLayoutManager) recyclerView.getLayoutManager();

                // ito ay para sa partially visible
                i1 = manager.findFirstVisibleItemPosition();
                i2 = manager.findLastVisibleItemPosition();

                // ito ay para sa completely visible
                //i1 = manager.findFirstCompletelyVisibleItemPosition();
                //i2 = manager.findLastCompletelyVisibleItemPosition();

                // alamin kung offscreen ang selected item
                if (index < i1 || i2 < index) {

                    // kung offscreen, alisin ang highlight ng selected item
                    textView1 = view1.findViewById(R.id.textDView1);
                    textView2 = view1.findViewById(R.id.textDView2);

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    textView1.setTextColor(color1);
                    textView2.setTextColor(color1);

                } else {

                    // kung hindi offscreen, ihighlight ng selected item
                    view1 = manager.findViewByPosition(index);

                    textView1 = view1.findViewById(R.id.textDView1);
                    textView2 = view1.findViewById(R.id.textDView2);

                    view1.setBackgroundColor(Color.LTGRAY);

                    textView1.setTextColor(color2);
                    textView2.setTextColor(color2);
                }

            }
        });
    }

    public void add(BluetoothDevice device) {
        arrayList.add(device);
    }

    public interface EventListener {
        void onItemSelected(BluetoothDevice device);
        void onItemUnselected();
    }
}
