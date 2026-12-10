package view;

/** Tema terang: dipanggil sekali sebelum form ditampilkan. */
public class Tema {
    public static void pasang() {
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getCrossPlatformLookAndFeelClassName());
            javax.swing.UIManager.put("swing.boldMetal", Boolean.FALSE);
            javax.swing.UIManager.put("Button.gradient", null);
            javax.swing.UIManager.put("TabbedPane.selected", new java.awt.Color(0xDC, 0xE5, 0xF2));
            javax.swing.UIManager.put("TableHeader.background", new java.awt.Color(0xDC, 0xE5, 0xF2));
            javax.swing.UIManager.put("TableHeader.foreground", new java.awt.Color(0x0F, 0x20, 0x41));
            javax.swing.UIManager.put("Panel.background", java.awt.Color.WHITE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Bungkus isi frame dengan JScrollPane. Saat jendela besar (fullscreen), isi ikut melebar/meninggi
     * sehingga scroll di dalam tiap tab tetap berfungsi; scroll luar hanya aktif bila jendela terlalu kecil.
     */
    public static void pasangScroll(javax.swing.JFrame frame) {
        java.awt.Container isi = frame.getContentPane();
        java.awt.Dimension pref = isi.getPreferredSize();
        final java.awt.Dimension minimal = new java.awt.Dimension(Math.min(pref.width, 1000), Math.min(pref.height, 620));
        PanelPembungkus pembungkus = new PanelPembungkus(minimal);
        pembungkus.add(isi, java.awt.BorderLayout.CENTER);

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(pembungkus);
        scroll.setBorder(null);
        frame.setContentPane(scroll);
        aturScrollMouse(scroll);

        java.awt.Dimension layar = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        java.awt.Dimension ukuran = frame.getSize();
        frame.setSize(Math.min(ukuran.width, layar.width - 40), Math.min(ukuran.height, layar.height - 80));
        frame.setLocationRelativeTo(null);
    }

    /** Panel yang mengikuti ukuran viewport selama tidak lebih kecil dari ukuran minimal. */
    private static class PanelPembungkus extends javax.swing.JPanel implements javax.swing.Scrollable {
        private final java.awt.Dimension minimal;
        PanelPembungkus(java.awt.Dimension minimal) {
            super(new java.awt.BorderLayout());
            this.minimal = minimal;
        }
        @Override public java.awt.Dimension getPreferredSize() { return minimal; }
        @Override public java.awt.Dimension getPreferredScrollableViewportSize() { return minimal; }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() {
            return getParent() != null && getParent().getWidth() >= minimal.width;
        }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() >= minimal.height;
        }
    }

    /**
     * Semua JScrollPane (termasuk tabel & tiap tab): scroll lebih cepat, dan bila sudah mentok
     * atau tidak bisa di-scroll, gerakan mouse/touchpad diteruskan ke scroll pane di luarnya.
     */
    private static void aturScrollMouse(java.awt.Component c) {
        if (c instanceof javax.swing.JScrollPane) {
            javax.swing.JScrollPane sp = (javax.swing.JScrollPane) c;
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.getHorizontalScrollBar().setUnitIncrement(16);
            sp.setWheelScrollingEnabled(false);
            sp.addMouseWheelListener(e -> gulir(sp, e));
        }
        if (c instanceof java.awt.Container) {
            for (java.awt.Component anak : ((java.awt.Container) c).getComponents()) aturScrollMouse(anak);
        }
    }

    private static void gulir(javax.swing.JScrollPane sp, java.awt.event.MouseWheelEvent e) {
        boolean horizontal = e.isShiftDown();
        javax.swing.JScrollBar bar = horizontal ? sp.getHorizontalScrollBar() : sp.getVerticalScrollBar();
        double rot = e.getPreciseWheelRotation();
        int nilai = bar.getValue();
        int maks = bar.getMaximum() - bar.getVisibleAmount();
        boolean bisa = bar.isVisible() && maks > 0 && ((rot < 0 && nilai > 0) || (rot > 0 && nilai < maks));
        if (bisa) {
            int langkah = (int) Math.round(rot * bar.getUnitIncrement() * 3);
            if (langkah == 0) langkah = rot > 0 ? 1 : -1;
            bar.setValue(Math.max(0, Math.min(maks, nilai + langkah)));
            e.consume();
            return;
        }
        // Teruskan ke scroll pane induk
        javax.swing.JScrollPane induk = (javax.swing.JScrollPane)
                javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class, sp);
        if (induk != null) {
            induk.dispatchEvent(javax.swing.SwingUtilities.convertMouseEvent(sp, e, induk));
        }
        e.consume();
    }
}
