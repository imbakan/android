package balikbayan.box.bt_client;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.Log;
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

public class TreeViewAdapter extends RecyclerView.Adapter<TreeViewHolder> {

    public static final int INDENT = 32;

    private Context context;
    private EventListener listener;
    private ArrayList<TreeViewItem> array;
    private View view1;
    private int index, index2;

    public TreeViewAdapter(Context context, EventListener listener) {
        this.context = context;
        this.listener = listener;
        array = new ArrayList<>();
        view1 = null;
        index = -1;
    }

    @NonNull
    @Override
    public TreeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_item_tv, parent, false);
        return new TreeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TreeViewHolder holder, int position) {
        ImageView imageView;
        TextView textView;
        ConstraintLayout layout;
        TreeViewItem item;

        imageView = holder.getImageView();
        textView = holder.getTextView();
        layout = holder.getLayout();

        item = array.get(position);

        imageView.setImageResource(item.getIcon());
        imageView.setPadding(item.getPadding(), 0, 0,0);

        textView.setText(item.getString());

        // click
        layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                TextView textView;
                ImageView imageView;
                TreeViewItem item;
                int color;

                if (view1 == null) {

                    // expand/collapse folder
                    index2 = holder.getAbsoluteAdapterPosition();
                    item = array.get(index2);

                    if (item.isExpanded())
                        collapse(item);
                    else
                        listener.onItemChanged(item);

                } else {

                    // alisin ang highlight ng selected item
                    imageView = view1.findViewById(R.id.imageTView);
                    textView = view1.findViewById(R.id.textTView);

                    color = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    imageView.setImageTintList(ColorStateList.valueOf(color));
                    textView.setTextColor(color);

                    view1 = null;
                    index = -1;

                    listener.onItemUnselected();
                }
            }
        });

        // long click
        layout.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                TextView textView;
                ImageView imageView;
                int color1, color2;

                color1 = context.getResources().getColor(R.color.unselected_color, context.getResources().newTheme());
                color2 = context.getResources().getColor(R.color.selected_color, context.getResources().newTheme());

                // kung may nakahighlight, alisin ang highlight
                if (view1 != null) {

                    imageView = view1.findViewById(R.id.imageTView);
                    textView = view1.findViewById(R.id.textTView);

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    imageView.setImageTintList(ColorStateList.valueOf(color1));
                    textView.setTextColor(color1);
                }

                // ihighlight ang selected item
                imageView = view.findViewById(R.id.imageTView);
                textView = view.findViewById(R.id.textTView);

                view.setBackgroundColor(Color.LTGRAY);

                imageView.setImageTintList(ColorStateList.valueOf(color2));
                textView.setTextColor(color2);

                view1 = view;
                index = holder.getAbsoluteAdapterPosition();

                listener.onItemSelected(array.get(index));

                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return array.size();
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
                TextView textView;
                ImageView imageView;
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
                    imageView = view1.findViewById(R.id.imageTView);
                    textView = view1.findViewById(R.id.textTView);

                    view1.setBackgroundColor(Color.TRANSPARENT);

                    imageView.setImageTintList(ColorStateList.valueOf(color1));
                    textView.setTextColor(color1);

                } else {

                    // kung hindi offscreen, ihighlight ng selected item
                    view1 = manager.findViewByPosition(index);

                    imageView = view1.findViewById(R.id.imageTView);
                    textView = view1.findViewById(R.id.textTView);

                    view1.setBackgroundColor(Color.LTGRAY);

                    imageView.setImageTintList(ColorStateList.valueOf(color2));
                    textView.setTextColor(color2);
                }
            }
        });
    }

    public void add(TreeViewItem item) {
        array.add(item);
    }

    public void insert(TreeViewItem item, int i) {
        array.add(i, item);
    }

    public void addAll(ArrayList<TreeViewItem> items) {
        array.addAll(items);
    }

    public void remove(TreeViewItem item) {
        array.remove(item);
    }

    public void remove(int i) {
        array.remove(i);
    }

    public void expand(TreeViewItem item, ArrayList<String> arrayList, int icon, long id) {
        int padding, depth, pos, count;
        String str;

        // kunin ang mga attribute para sa mga ilalagay na item
        // ilagay ang mga item sa tree view
        padding = item.getPadding() + TreeViewAdapter.INDENT;
        depth = item.getDepth() + 1;
        pos = getPosition(item);

        count = arrayList.size();

        while (!arrayList.isEmpty()) {
            str = arrayList.remove(0);
            insert(new TreeViewItem(item, str, icon, padding, depth, id), ++pos);
        }

        pos = getPosition(item) + 1;
        notifyItemRangeInserted(pos, count);

        // baguhin ang mga attribute ng parent item
        icon = item.getComplementaryIcon();
        item.setIcon(icon);
        item.setExpandedState(true);

        pos = getPosition(item);
        notifyItemChanged(pos);
    }

    public void collapse(TreeViewItem item) {
        ArrayList<TreeViewItem> arrayList = new ArrayList<>();
        TreeViewItem a;
        int i, pos, n, depth, icon;

        // ilagay sa array list ang mga ireremove
        n = getItemCount();
        pos = getPosition(item) + 1;
        depth = item.getDepth();

        for(i=pos; i<n; i++) {
            a = getItem(i);
            if(depth >= a.getDepth()) break;
            arrayList.add(a);
        }

        // kung walang nakuha, walang gagawin
        if (arrayList.isEmpty()) return;

        // isa-isahing iremove ang mga item
        n = arrayList.size();

        while (!arrayList.isEmpty()) {
            a = arrayList.remove(0);
            remove(a);
        }

        notifyItemRangeRemoved(pos, n);

        // baguhin ang icon ng parent item
        icon = item.getComplementaryIcon();
        item.setIcon(icon);
        item.setExpandedState(false);
        pos = getPosition(item);
        notifyItemChanged(pos);
    }

    public void clear() {
        array.clear();
    }

    public TreeViewItem getItem() {
        return array.get(index);
    }

    public TreeViewItem getItem(int i) {
        return array.get(i);
    }

    public TreeViewItem getItemClicked() {
        return array.get(index2);
    }

    public int getPosition() {
        return index;
    }

    public int getPosition(TreeViewItem item) {
        return array.indexOf(item);
    }

    public interface EventListener {
        void onItemChanged(TreeViewItem item);
        void onItemSelected(TreeViewItem item);
        void onItemUnselected();
    }
}
