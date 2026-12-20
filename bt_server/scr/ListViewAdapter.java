package balikbayan.box.bt_server;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ListViewAdapter extends RecyclerView.Adapter<ListViewHolder> {

    private Context context;
    private EventListener listener;
    private ArrayList<Client> arrayList;
    private View view1;
    private int index;

    public ListViewAdapter(Context context, EventListener listener) {
        this.context = context;
        this.listener = listener;
        arrayList = new ArrayList<>();
        view1 = null;
        index = -1;
    }

    @NonNull
    @Override
    public ListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_item_lv, parent, false);
        return new ListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ListViewHolder holder, int position) {
        TextView textView1, textView2;
        ConstraintLayout layout;
        Client item;

        textView1 = holder.getTextView1();
        textView2 = holder.getTextView2();
        layout = holder.getLayout();

        item = arrayList.get(position);

        textView1.setText(item.getName());
        textView2.setText(item.getDate());

        // alisin ang highlight ng selected item
        layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TextView textView1, textView2;
                ImageView imageView;
                int color;

                if (view1 != null) {

                    imageView = view1.findViewById(R.id.imageView);
                    textView1 = view1.findViewById(R.id.textView1);
                    textView2 = view1.findViewById(R.id.textView2);

                    color = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    imageView.setImageTintList(ColorStateList.valueOf(color));
                    textView1.setTextColor(color);
                    textView2.setTextColor(color);

                    view1 = null;
                    index = -1;

                    listener.onItemUnselected();
                }
            }
        });

        // ihighlight ang selected item
        layout.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                TextView textView1, textView2;
                ImageView imageView;
                int color1, color2;

                color1 = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());
                color2 = context.getResources().getColor(R.color.selected_color, context.getResources().newTheme());

                if (view1 != null) {

                    imageView = view1.findViewById(R.id.imageView);
                    textView1 = view1.findViewById(R.id.textView1);
                    textView2 = view1.findViewById(R.id.textView2);

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    imageView.setImageTintList(ColorStateList.valueOf(color1));
                    textView1.setTextColor(color1);
                    textView2.setTextColor(color1);
                }

                imageView = view.findViewById(R.id.imageView);
                textView1 = view.findViewById(R.id.textView1);
                textView2 = view.findViewById(R.id.textView2);

                view.setBackgroundColor(Color.LTGRAY);

                imageView.setImageTintList(ColorStateList.valueOf(color2));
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
                ImageView imageView;
                int i1, i2, color1, color2;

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

                if (index < i1 || i2 < index) {

                    // kung offscreen, alisin ang highlight ng selected item
                    imageView = view1.findViewById(R.id.imageView);
                    textView1 = view1.findViewById(R.id.textView1);
                    textView2 = view1.findViewById(R.id.textView2);

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    imageView.setImageTintList(ColorStateList.valueOf(color1));
                    textView1.setTextColor(color1);
                    textView2.setTextColor(color1);

                } else {

                    // kung visible, ihighlight ng selected item
                    view1 = manager.findViewByPosition(index);

                    imageView = view1.findViewById(R.id.imageView);
                    textView1 = view1.findViewById(R.id.textView1);
                    textView2 = view1.findViewById(R.id.textView2);

                    view1.setBackgroundColor(Color.LTGRAY);

                    imageView.setImageTintList(ColorStateList.valueOf(color2));
                    textView1.setTextColor(color2);
                    textView2.setTextColor(color2);
                }
            }
        });
    }

    public void add(Client client) {
        arrayList.add(client);
    }

    public void remove(Client client) {
        arrayList.remove(client);
    }

    public void remove(int i) {
        arrayList.remove(i);
    }

    public void clear() {
        arrayList.clear();
    }

    public Client getItem() {
        return arrayList.get(index);
    }

    public Client getItem(int i) {
        return arrayList.get(i);
    }

    public int getPosition(Client client) {
        return arrayList.indexOf(client);
    }

    public int getPosition() {
        return index;
    }

    public void unhighlight(RecyclerView recyclerView) {
        LinearLayoutManager manager;
        TextView textView1, textView2;
        ImageView imageView;
        View view;
        int color;

        if (index < 0) return;

        color = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());

        manager = (LinearLayoutManager) recyclerView.getLayoutManager();
        view = manager.findViewByPosition(index);

        if (view == null)  return;

        imageView = view.findViewById(R.id.imageView);
        textView1 = view.findViewById(R.id.textView1);
        textView2 = view.findViewById(R.id.textView2);

        view.setBackgroundColor(Color.TRANSPARENT);

        imageView.setImageTintList(ColorStateList.valueOf(color));
        textView1.setTextColor(color);
        textView2.setTextColor(color);

        index = -1;
        view1 = null;

        listener.onItemUnselected();
    }

    public interface EventListener {
        void onItemSelected(Client client);
        void onItemUnselected();
    }
}
