package com.example.assignment2;

import android.widget.ImageView;

/** One fixed hole on the board, indexed from 0 to 8 in row-major order. */
public final class Mole {
    private final int index;
    private final ImageView imageView;
    private boolean isVisible;

    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        setVisible(false);
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
        // Keep the hole on screen even when the mole is hidden.
        imageView.setImageResource(visible
                ? R.drawable.img_with_mole
                : R.drawable.img_without_mole);
        imageView.setSelected(visible);
    }
}