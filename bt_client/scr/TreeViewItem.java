package balikbayan.box.bt_client;

public class TreeViewItem {
    private TreeViewItem parent;
    private String str;
    private int icon, depth, padding;
    private boolean is_expanded;
    private long id;

    public TreeViewItem(TreeViewItem parent, String str, int icon, int padding, int depth, long id) {
        this.parent = parent;
        this.str = str;
        this.icon = icon;
        this.padding = padding;
        this.depth = depth;
        is_expanded = false;
        this.id = id;
    }

    public TreeViewItem getParent() {
        return parent;
    }

    public String getString() {
        return str;
    }

    public void setString(String str) {
        this.str = str;
    }

    public int getIcon() {
        return icon;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public int getComplementaryIcon() {
        int icon2;

        if (icon == R.drawable.baseline_computer_24)
            icon2 = R.drawable.twotone_computer_24;
        else if (icon == R.drawable.twotone_computer_24)
            icon2 = R.drawable.baseline_computer_24;
        else if (icon == R.drawable.outline_hard_drive_2_24)
            icon2 = R.drawable.outline_hard_drive_24;
        else if (icon == R.drawable.outline_hard_drive_24)
            icon2 = R.drawable.outline_hard_drive_2_24;
        else if (icon == R.drawable.outline_folder_24)
            icon2 = R.drawable.outline_folder_open_24;
        else if (icon == R.drawable.outline_folder_open_24)
            icon2 = R.drawable.outline_folder_24;
        else
            icon2 = R.drawable.outline_docs_24;

        return icon2;
    }

    public int getPadding() {
        return padding;
    }

    public int getDepth() {
        return depth;
    }

    public boolean isExpanded() {
        return is_expanded;
    }

    public void setExpandedState(boolean expand) {
        is_expanded = expand;
    }


    public long getId() {
        return id;
    }
}
