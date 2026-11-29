package crs.ui;

/** Implemented by every page so MainFrame can reload its data each time it is shown. */
public interface Refreshable {
    void refresh();
}
