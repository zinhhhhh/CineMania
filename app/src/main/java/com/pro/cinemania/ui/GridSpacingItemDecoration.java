package com.pro.cinemania.ui;

import android.graphics.Rect;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
    private final int spanCount;
    private final int spacing;
    private final boolean includeEdge;

    public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
        this.spanCount = spanCount; this.spacing = spacing; this.includeEdge = includeEdge;
    }
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        int pos = parent.getChildAdapterPosition(view);
        int col = pos % spanCount;
        if (includeEdge) {
            outRect.left = spacing - col * spacing / spanCount;
            outRect.right = (col + 1) * spacing / spanCount;
            if (pos < spanCount) outRect.top = spacing;
            outRect.bottom = spacing;
        } else {
            outRect.left = col * spacing / spanCount;
            outRect.right = spacing - (col + 1) * spacing / spanCount;
            if (pos >= spanCount) outRect.top = spacing;
        }
    }
}
