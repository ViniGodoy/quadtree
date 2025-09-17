package br.pucpr.quadtree.ui;

import javax.swing.*;
import java.awt.*;

public class QuadTreeFrame extends JFrame {
    private JPanel pnlNorth;
    private JPanel pnlSouth;
    private final JQuadTree quadTree = new JQuadTree();

    public QuadTreeFrame() {
        setSize(new Dimension(800, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("QuadTree demonstration - by Vinícius G. Mendonça");
        setLayout(new BorderLayout());
        add(getPnlNorth(), BorderLayout.NORTH);
        add(getPnlSouth(), BorderLayout.SOUTH);
        add(quadTree, BorderLayout.CENTER);
    }

    private JPanel getPnlNorth() {
        if (pnlNorth != null) {
            return pnlNorth;
        }

        pnlNorth = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlNorth.add(new JLabel("Click to add / remove circles. Shift+click to test collision."));
        return pnlNorth;
    }

    private JPanel getPnlSouth() {
        if (pnlSouth != null) {
            return pnlSouth;
        }

        JButton btnRandom = new JButton("Random");
        btnRandom.addActionListener(_ -> quadTree.random(200));
        JButton btnClear = new JButton("Clear");
        btnClear.addActionListener(_ -> quadTree.clear());

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(_ -> System.exit(0));

        pnlSouth = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlSouth.add(btnRandom);
        pnlSouth.add(btnClear);
        pnlSouth.add(btnClose);
        return pnlSouth;
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new QuadTreeFrame().setVisible(true));
    }
}
