package com.example.pr31_levenec;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.Collections;

public class GridAdapter extends BaseAdapter {

    private final Context mContext;
    private final int mCols, mRows;
    private final ArrayList<String> arrPict = new ArrayList<>();
    private final ArrayList<Status> arrStatus = new ArrayList<>();
    private final String PictureCollection;
    private final Resources mRes;
    private final int bgColor;

    private enum Status { CELL_OPEN, CELL_CLOSE, CELL_DELETE }

    public GridAdapter(Context context, int cols, int rows,
                       String pictureCollection, int bgColor) {
        this.mContext = context;
        this.mCols = cols;
        this.mRows = rows;
        this.PictureCollection = pictureCollection;
        this.bgColor = bgColor;
        this.mRes = context.getResources();
        makePictArray();
        closeAllCells();
    }

    private void makePictArray() {
        arrPict.clear();
        for (int i = 0; i < (mCols * mRows) / 2; i++) {
            arrPict.add(PictureCollection + i);
            arrPict.add(PictureCollection + i);
        }
        Collections.shuffle(arrPict);
    }

    private void closeAllCells() {
        arrStatus.clear();
        for (int i = 0; i < mCols * mRows; i++) arrStatus.add(Status.CELL_CLOSE);
    }

    @Override public int getCount() { return mCols * mRows; }
    @Override public Object getItem(int position) { return arrPict.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView view;
        if (convertView == null) {
            view = new ImageView(mContext);
            view.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            // Главное: вписываем картинку в ячейку с сохранением пропорций,
            // а не растягиваем на всю площадь
            view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            // Отступы внутри клетки — картинка не прилипает к краям.
            // 8dp с каждой стороны — на глаз даёт "воздух" в маленьком квадрате.
            int pad = (int) (8 * mContext.getResources().getDisplayMetrics().density);
            view.setPadding(pad, pad, pad, pad);
        } else {
            view = (ImageView) convertView;
        }

        view.setBackgroundColor(bgColor);

        switch (arrStatus.get(position)) {
            case CELL_OPEN: {
                int id = mRes.getIdentifier(arrPict.get(position),
                        "drawable", mContext.getPackageName());
                view.setVisibility(View.VISIBLE);
                view.setImageResource(id != 0 ? id : R.drawable.none);
                break;
            }
            case CELL_CLOSE:
                view.setVisibility(View.VISIBLE);
                view.setImageResource(R.drawable.close1);
                break;
            default:
                view.setVisibility(View.INVISIBLE);
                break;
        }
        return view;
    }

    public boolean openCell(int position) {
        if (arrStatus.get(position) != Status.CELL_CLOSE) return false;
        arrStatus.set(position, Status.CELL_OPEN);
        notifyDataSetChanged();
        return true;
    }
    public int getOpenCount() {
        int count = 0;
        for (Status s : arrStatus) {
            if (s == Status.CELL_OPEN) count++;
        }
        return count;
    }

    public void checkOpenCells() {
        int first = arrStatus.indexOf(Status.CELL_OPEN);
        int second = arrStatus.lastIndexOf(Status.CELL_OPEN);
        if (first == -1 || first == second) return;

        if (arrPict.get(first).equals(arrPict.get(second))) {
            arrStatus.set(first, Status.CELL_DELETE);
            arrStatus.set(second, Status.CELL_DELETE);
        } else {
            arrStatus.set(first, Status.CELL_CLOSE);
            arrStatus.set(second, Status.CELL_CLOSE);
        }
        notifyDataSetChanged();
    }

    public boolean checkGameOver() {
        for (Status s : arrStatus) {
            if (s == Status.CELL_CLOSE || s == Status.CELL_OPEN) return false;
        }
        return true;
    }
}