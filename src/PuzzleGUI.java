package src;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PuzzleGUI extends JFrame {

    // ---- Color Palette --------------------------------------------------------
    static final Color BG_DARK      = new Color(9, 14, 23);
    static final Color BG_CARD      = new Color(20, 31, 48);
    static final Color ACCENT_BLUE  = new Color(96, 184, 255);
    static final Color ACCENT_CYAN  = new Color(35, 214, 188);
    static final Color ACCENT_GREEN = new Color(100, 236, 172);
    static final Color ACCENT_WARM  = new Color(255, 136, 92);
    static final Color TILE_COLOR   = new Color(74, 128, 223);
    static final Color TEXT_PRIMARY = new Color(235, 243, 255);
    static final Color TEXT_MUTED   = new Color(154, 172, 197);

    // ---- Fonts ---------------------------------------------------------------
    static final Font FONT_TITLE  = new Font("Montserrat", Font.BOLD, 30);
    static final Font FONT_BODY   = new Font("Aptos", Font.PLAIN, 13);
    static final Font FONT_BOLD   = new Font("Aptos", Font.BOLD, 13);
    static final Font FONT_TILE   = new Font("Montserrat", Font.BOLD, 34);
    static final Font FONT_SMALL  = new Font("Aptos", Font.PLAIN, 11);
    static final Font FONT_STAT   = new Font("Montserrat", Font.BOLD, 22);
    static final Font FONT_MONO   = new Font("Cascadia Mono", Font.PLAIN, 12);

    // ---- State ---------------------------------------------------------------
    private Board board;
    private TilePanel[] tilePanels = new TilePanel[9];
    private Solver.Result currentResult;
    private int playbackStep = 0;
    private javax.swing.Timer animTimer;
    private boolean isAnimating = false;
    private static final int PLAYBACK_DELAY_MS = 700;

    // ---- UI refs -------------------------------------------------------------
    private JPanel gridContainer;
    private JLabel statusLabel;
    private JLabel stepLabel;
    private JProgressBar stepProgress;
    private JTextArea logArea;
    private JComboBox<String> algoCombo;
    private JButton solveBtn, shuffleBtn, prevBtn, nextBtn, playBtn;
    private StatCard statNodes, statTime, statSteps, statMemory;
    private JTextField[] inputFields = new JTextField[9];
    private AuroraPanel rootPanel;

    // =========================================================================
    public PuzzleGUI() {
        super("8-Puzzle AI Solver");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        setBackground(BG_DARK);
        buildUI();
        board = Board.randomSolvable();
        refreshGrid(board, false);
        setVisible(true);
    }

    // =========================================================================
    // UI CONSTRUCTION
    // =========================================================================
    private void buildUI() {
        rootPanel = new AuroraPanel();
        rootPanel.setLayout(new BorderLayout(0, 0));
        setContentPane(rootPanel);
        rootPanel.add(buildHeader(), BorderLayout.NORTH);
        rootPanel.add(buildCenter(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new GradientPanel(new Color(26, 48, 80), new Color(13, 23, 40));
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(20, 28, 18, 28));

        JLabel title = new JLabel("  8-Puzzle AI Solver");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("   Interactive Search Visualizer  -  BFS / A* Manhattan / A* Hamming");
        sub.setFont(FONT_BODY);
        sub.setForeground(TEXT_MUTED);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);
        header.add(left, BorderLayout.WEST);

        statusLabel = new JLabel("Ready - Shuffle and Solve!");
        statusLabel.setFont(FONT_BOLD);
        statusLabel.setForeground(ACCENT_GREEN);
        statusLabel.setBorder(new EmptyBorder(0, 14, 0, 14));
        header.add(statusLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Left column
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(390, 0));
        left.add(buildGridCard());
        left.add(Box.createVerticalStrut(12));
        left.add(buildControlCard());
        left.add(Box.createVerticalStrut(12));
        left.add(buildInputCard());

        // Right column
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);
        right.add(buildStatsPanel(),    BorderLayout.NORTH);
        right.add(buildLogPlayback(),   BorderLayout.CENTER);

        center.add(left,  BorderLayout.WEST);
        center.add(right, BorderLayout.CENTER);
        return center;
    }

    private JPanel buildGridCard() {
        JPanel card = createCard("Active Puzzle Board");

        gridContainer = new JPanel(new GridLayout(3, 3, 10, 10));
        gridContainer.setOpaque(false);
        gridContainer.setBorder(new EmptyBorder(10, 10, 10, 10));
        gridContainer.setMaximumSize(new Dimension(320, 320));
        gridContainer.setPreferredSize(new Dimension(320, 320));

        for (int i = 0; i < 9; i++) {
            TilePanel tp = new TilePanel(0);
            tilePanels[i] = tp;
            gridContainer.add(tp);
        }

        JPanel stepPanel = new JPanel(new BorderLayout(8, 0));
        stepPanel.setOpaque(false);

        stepLabel = new JLabel("Step: 0 / 0");
        stepLabel.setFont(FONT_BODY);
        stepLabel.setForeground(TEXT_MUTED);
        stepLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        stepProgress = new JProgressBar(0, 100);
        stepProgress.setValue(0);
        stepProgress.setForeground(ACCENT_CYAN);
        stepProgress.setBackground(new Color(40, 55, 78));
        stepProgress.setBorderPainted(false);
        stepProgress.setPreferredSize(new Dimension(120, 8));
        stepProgress.setBorder(new EmptyBorder(12, 0, 0, 0));

        stepPanel.add(stepLabel, BorderLayout.WEST);
        stepPanel.add(stepProgress, BorderLayout.CENTER);

        card.add(gridContainer, BorderLayout.CENTER);
        card.add(stepPanel,     BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildControlCard() {
        JPanel card = createCard("Select Algorithm");

        String[] algos = {
            "A* - Manhattan Distance (Best)",
            "A* - Hamming Distance",
            "BFS - Breadth First Search"
        };
        algoCombo = new JComboBox<>(algos);
        styleCombo(algoCombo);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(10, 0, 0, 0));

        shuffleBtn = makePrimaryBtn("Shuffle Board", ACCENT_BLUE);
        solveBtn   = makePrimaryBtn("Solve Now", ACCENT_WARM);

        shuffleBtn.addActionListener(e -> doShuffle());
        solveBtn.addActionListener(e -> doSolve());

        btnRow.add(shuffleBtn);
        btnRow.add(solveBtn);
        card.add(algoCombo, BorderLayout.CENTER);
        card.add(btnRow,    BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildInputCard() {
        JPanel card = createCard("Custom Board Input  (0 = empty tile)");

        JPanel inputGrid = new JPanel(new GridLayout(3, 3, 6, 6));
        inputGrid.setOpaque(false);
        inputGrid.setBorder(new EmptyBorder(8, 0, 8, 0));

        for (int i = 0; i < 9; i++) {
            JTextField tf = new JTextField();
            tf.setHorizontalAlignment(SwingConstants.CENTER);
            tf.setFont(FONT_BOLD.deriveFont(18f));
            tf.setBackground(new Color(23, 34, 54));
            tf.setForeground(TEXT_PRIMARY);
            tf.setCaretColor(ACCENT_WARM);
            tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(84, 121, 162), 1, true),
                new EmptyBorder(4, 4, 4, 4)
            ));
            tf.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(ACCENT_WARM, 2, true),
                        new EmptyBorder(3, 3, 3, 3)
                    ));
                }

                @Override
                public void focusLost(FocusEvent e) {
                    tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(84, 121, 162), 1, true),
                        new EmptyBorder(4, 4, 4, 4)
                    ));
                }
            });
            inputFields[i] = tf;
            inputGrid.add(tf);
        }

        JButton loadBtn = makePrimaryBtn("Load Custom Board", ACCENT_GREEN);
        loadBtn.addActionListener(e -> doLoadCustom());

        card.add(inputGrid, BorderLayout.CENTER);
        card.add(loadBtn,   BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildStatsPanel() {
        JPanel p = new JPanel(new GridLayout(1, 4, 12, 0));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 100));

        statNodes  = new StatCard("Nodes Explored",  "--", ACCENT_BLUE);
        statTime   = new StatCard("Time (ms)",        "--", ACCENT_CYAN);
        statSteps  = new StatCard("Solution Steps",   "--", ACCENT_GREEN);
        statMemory = new StatCard("Max Queue Size",   "--", new Color(255, 197, 102));

        p.add(statNodes);
        p.add(statTime);
        p.add(statSteps);
        p.add(statMemory);
        return p;
    }

    private JPanel buildLogPlayback() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);

        // --- Playback bar ---
        JPanel playCard = createCard("Step-by-Step Playback");
        playCard.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 4));
        playCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        prevBtn = makePrimaryBtn("Prev", ACCENT_BLUE);
        nextBtn = makePrimaryBtn("Next", ACCENT_BLUE);
        playBtn = makePrimaryBtn("Play", ACCENT_WARM);

        prevBtn.addActionListener(e -> goStep(-1));
        nextBtn.addActionListener(e -> goStep(+1));
        playBtn.addActionListener(e -> togglePlay());

        playCard.add(prevBtn);
        playCard.add(playBtn);
        playCard.add(nextBtn);

        // --- Log area ---
        JPanel logCard = createCard("Solution Log & Path Details");
        logArea = new JTextArea("Solve a puzzle to see detailed results here...\n");
        logArea.setEditable(false);
        logArea.setFont(FONT_MONO);
        logArea.setBackground(new Color(10, 16, 28));
        logArea.setForeground(new Color(185, 220, 255));
        logArea.setCaretColor(ACCENT_WARM);
        logArea.setMargin(new Insets(10, 10, 10, 10));
        logArea.setLineWrap(false);

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 98, 133), 1));
        scroll.getViewport().setBackground(new Color(10, 16, 28));

        logCard.setLayout(new BorderLayout());
        logCard.add(scroll, BorderLayout.CENTER);

        wrapper.add(playCard, BorderLayout.NORTH);
        wrapper.add(logCard,  BorderLayout.CENTER);
        return wrapper;
    }

    // =========================================================================
    // ACTIONS
    // =========================================================================
    private void doShuffle() {
        stopAnim();
        currentResult = null;
        playbackStep = 0;
        board = Board.randomSolvable();
        refreshGrid(board, true);
        resetStats();
        setStatus("Board shuffled. Press Solve.", ACCENT_BLUE);
        updateStepIndicator(0, 0);
        logArea.setText("Board shuffled. Press 'SOLVE' to begin.\n");
        rootPanel.flash(ACCENT_BLUE);
    }

    private void doSolve() {
        if (!board.isSolvable()) {
            setStatus("This board is not solvable.", ACCENT_WARM);
            rootPanel.flash(ACCENT_WARM);
            return;
        }
        stopAnim();
        playbackStep = 0;

        String algo      = (String) algoCombo.getSelectedItem();
        boolean isBFS      = algo != null && algo.contains("BFS");
        boolean isManhattan = algo != null && algo.contains("Manhattan");

        setStatus("Solving with " + algo + " ...", ACCENT_CYAN);
        solveBtn.setEnabled(false);

        SwingWorker<Solver.Result, Void> worker = new SwingWorker<>() {
            @Override
            protected Solver.Result doInBackground() {
                if (isBFS)        return Solver.solveBFS(board);
                if (isManhattan)  return Solver.solveAStar(board, Solver.Heuristic.MANHATTAN);
                return Solver.solveAStar(board, Solver.Heuristic.HAMMING);
            }

            @Override
            protected void done() {
                solveBtn.setEnabled(true);
                try {
                    currentResult = get();
                    if (currentResult.solved) {
                        int len = currentResult.stats.getSolutionLength();
                        setStatus("Solved in " + len + " steps  |  " + currentResult.stats.getTimeMs() + " ms", ACCENT_GREEN);
                        updateStats(currentResult.stats);
                        displayLog(currentResult);
                        playbackStep = 0;
                        refreshGrid(currentResult.path.get(0).board, false);
                        updateStepIndicator(0, currentResult.path.size() - 1);
                        rootPanel.flash(ACCENT_GREEN);
                    } else {
                        setStatus("No solution found.", ACCENT_WARM);
                        rootPanel.flash(ACCENT_WARM);
                    }
                } catch (Exception ex) {
                    setStatus("Error: " + ex.getMessage(), ACCENT_WARM);
                    rootPanel.flash(ACCENT_WARM);
                }
            }
        };
        worker.execute();
    }

    private void doLoadCustom() {
        try {
            int[] tiles = new int[9];
            boolean[] seen = new boolean[9];
            for (int i = 0; i < 9; i++) {
                String txt = inputFields[i].getText().trim();
                if (txt.isEmpty()) throw new Exception("Cell " + (i + 1) + " is empty.");
                int v = Integer.parseInt(txt);
                if (v < 0 || v > 8 || seen[v]) throw new Exception("Invalid / duplicate: " + v);
                seen[v] = true;
                tiles[i] = v;
            }
            board = new Board(tiles);
            if (!board.isSolvable()) {
                setStatus("Custom board is not solvable.", ACCENT_WARM);
                rootPanel.flash(ACCENT_WARM);
                return;
            }
            currentResult = null;
            playbackStep  = 0;
            stopAnim();
            resetStats();
            refreshGrid(board, true);
            updateStepIndicator(0, 0);
            setStatus("Custom board loaded. Press Solve.", ACCENT_CYAN);
            logArea.setText("Custom board loaded.\n");
            rootPanel.flash(ACCENT_CYAN);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Invalid input: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goStep(int delta) {
        if (currentResult == null || !currentResult.solved) return;
        int max = currentResult.path.size() - 1;
        playbackStep = Math.max(0, Math.min(max, playbackStep + delta));
        refreshGrid(currentResult.path.get(playbackStep).board, true);
        updateStepIndicator(playbackStep, max);
    }

    private void togglePlay() {
        if (isAnimating) {
            stopAnim();
            playBtn.setText("Play");
        } else {
            if (currentResult == null || !currentResult.solved) return;
            if (playbackStep >= currentResult.path.size() - 1) playbackStep = 0;
            isAnimating = true;
            playBtn.setText("Pause");
            animTimer = new javax.swing.Timer(PLAYBACK_DELAY_MS, null);
            animTimer.addActionListener(e -> {
                if (playbackStep < currentResult.path.size() - 1) {
                    goStep(+1);
                } else {
                    stopAnim();
                    playBtn.setText("Play");
                }
            });
            animTimer.start();
        }
    }

    private void stopAnim() {
        isAnimating = false;
        if (animTimer != null) animTimer.stop();
    }

    // =========================================================================
    // DISPLAY HELPERS
    // =========================================================================
    private void refreshGrid(Board b, boolean animate) {
        int[] t = b.getTiles();
        for (int i = 0; i < 9; i++) {
            boolean correct = (t[i] != 0 && Board.GOAL[i] == t[i]);
            tilePanels[i].setValue(t[i], correct, animate);
        }
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private void updateStepIndicator(int step, int max) {
        stepLabel.setText("Step: " + step + " / " + max);
        int progress = max <= 0 ? 0 : (int) Math.round((step * 100.0) / max);
        stepProgress.setValue(progress);
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }

    private void updateStats(Statistics s) {
        statNodes.setValue(String.format("%,d", s.getNodesExplored()));
        statTime.setValue(s.getTimeMs() + " ms");
        statSteps.setValue(String.valueOf(s.getSolutionLength()));
        statMemory.setValue(String.format("%,d", s.getMaxMemory()));
    }

    private void resetStats() {
        statNodes.setValue("--");
        statTime.setValue("--");
        statSteps.setValue("--");
        statMemory.setValue("--");
    }

    private void displayLog(Solver.Result result) {
        StringBuilder sb = new StringBuilder();
        sb.append("===========================================\n");
        sb.append("  SOLUTION FOUND!\n");
        sb.append("===========================================\n");
        sb.append(result.stats.toString()).append("\n\n");
        sb.append("STEP-BY-STEP MOVE SEQUENCE:\n");
        sb.append("-------------------------------------------\n");

        List<Node> path = result.path;
        for (int i = 1; i < path.size(); i++) {
            Node n = path.get(i);
            String dir;
            switch (n.move) {
                case "UP":    dir = "^ UP";    break;
                case "DOWN":  dir = "v DOWN";  break;
                case "LEFT":  dir = "< LEFT";  break;
                case "RIGHT": dir = "> RIGHT"; break;
                default:      dir = n.move;    break;
            }
            sb.append(String.format("  Step %3d : %-10s  g=%d  h=%d  f=%d\n",
                i, dir, n.g, n.h, n.f));
        }
        sb.append("===========================================\n");
        logArea.setText(sb.toString());
        logArea.setCaretPosition(0);
    }

    // =========================================================================
    // COMPONENT BUILDERS
    // =========================================================================
    private JPanel createCard(String title) {
        JPanel card = new GlassCard(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lbl = new JLabel(title.toUpperCase());
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));
        card.add(lbl, BorderLayout.NORTH);
        return card;
    }

    private JButton makePrimaryBtn(String text, Color bg) {
        JButton btn = new FancyButton(text, bg);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(170, 40));
        return btn;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("▼");
                arrow.setFont(FONT_BOLD.deriveFont(11f));
                arrow.setForeground(TEXT_PRIMARY);
                arrow.setBackground(new Color(33, 49, 74));
                arrow.setBorder(new CompoundBorder(
                    new MatteBorder(0, 1, 0, 0, new Color(84, 121, 162)),
                    new EmptyBorder(0, 8, 0, 8)
                ));
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(true);
                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(new Color(23, 35, 54));
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        combo.setOpaque(true);
        combo.setFont(FONT_BODY);
        combo.setBackground(new Color(23, 35, 54));
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(new CompoundBorder(
            new LineBorder(new Color(84, 121, 162), 1, true),
            new EmptyBorder(5, 7, 5, 7)
        ));
        combo.setFocusable(false);
        combo.setEditable(false);

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                JLabel c = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
                );
                c.setFont(FONT_BODY);
                c.setOpaque(true);
                c.setBorder(new EmptyBorder(5, 7, 5, 7));
                if (index == -1) {
                    c.setBackground(new Color(23, 35, 54));
                    c.setForeground(TEXT_PRIMARY);
                } else if (isSelected) {
                    c.setBackground(new Color(45, 73, 108));
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(new Color(24, 35, 54));
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
    }

    private static Color blend(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        int al = (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t);
        return new Color(r, g, bl, al);
    }

    // =========================================================================
    // INNER COMPONENTS
    // =========================================================================

    /** A single rendered tile on the 3x3 grid */
    static class TilePanel extends JPanel {
        private int value;
        private boolean isCorrect = false;
        private int previousValue;
        private boolean previousCorrect;
        private float morph = 1f;
        private float pulse = 0f;
        private final javax.swing.Timer fxTimer;

        TilePanel(int v) {
            value = v;
            previousValue = v;
            setOpaque(false);
            setPreferredSize(new Dimension(92, 92));

            fxTimer = new javax.swing.Timer(16, e -> {
                boolean changed = false;
                if (morph < 1f) {
                    morph = Math.min(1f, morph + 0.11f);
                    changed = true;
                }
                if (pulse > 0f) {
                    pulse = Math.max(0f, pulse - 0.08f);
                    changed = true;
                }
                if (changed) repaint();
                else ((javax.swing.Timer) e.getSource()).stop();
            });
        }

        void setValue(int v, boolean correct, boolean animate) {
            boolean changed = (this.value != v) || (this.isCorrect != correct);
            if (!changed) return;

            previousValue = this.value;
            previousCorrect = this.isCorrect;
            this.value = v;
            this.isCorrect = correct;
            morph = animate ? 0f : 1f;
            if (correct && !previousCorrect && v != 0) pulse = 1f;
            if (!fxTimer.isRunning()) fxTimer.start();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (morph < 1f) {
                drawTile(g2, previousValue, previousCorrect, 1f - morph, 1f - 0.08f * morph);
                drawTile(g2, value, isCorrect, morph, 0.92f + 0.08f * morph);
            } else {
                drawTile(g2, value, isCorrect, 1f, 1f);
            }

            if (pulse > 0f && value != 0) {
                int w = getWidth();
                int h = getHeight();
                float grow = 10f * (1f - pulse);
                int alpha = (int) (pulse * 100);
                g2.setColor(new Color(110, 245, 185, alpha));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(
                    7 - grow / 2f, 7 - grow / 2f, w - 14 + grow, h - 14 + grow, 16, 16
                ));
            }
            g2.dispose();
        }

        private void drawTile(Graphics2D g2, int tileValue, boolean correct, float alpha, float scale) {
            if (alpha <= 0.01f) return;

            int w = getWidth();
            int h = getHeight();
            AffineTransform oldTx = g2.getTransform();
            Composite oldComp = g2.getComposite();

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.translate(w * (1 - scale) / 2f, h * (1 - scale) / 2f);
            g2.scale(scale, scale);

            RoundRectangle2D rr = new RoundRectangle2D.Float(4, 4, w - 8, h - 8, 14, 14);

            if (tileValue == 0) {
                g2.setColor(new Color(7, 12, 20));
                g2.fill(rr);
                g2.setColor(new Color(62, 97, 140, 110));
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[] {5, 4}, 0));
                g2.draw(rr);
            } else {
                Color top = correct ? new Color(58, 215, 158) : blend(TILE_COLOR.brighter(), Color.WHITE, 0.1f);
                Color bot = correct ? new Color(34, 138, 102) : TILE_COLOR.darker();
                g2.setPaint(new GradientPaint(0, 3, top, 0, h, bot));
                g2.fill(rr);

                g2.setPaint(new GradientPaint(0, 3,
                    new Color(255, 255, 255, 55), 0, h / 2,
                    new Color(255, 255, 255, 0)));
                g2.fill(new RoundRectangle2D.Float(4, 4, w - 8, (h - 8) / 2, 14, 14));

                g2.setColor(correct ? new Color(122, 255, 203) : new Color(143, 207, 255));
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(rr);

                g2.setFont(FONT_TILE);
                FontMetrics fm = g2.getFontMetrics();
                String txt = String.valueOf(tileValue);
                g2.setColor(new Color(0, 0, 0, 90));
                g2.drawString(txt,
                    (w - fm.stringWidth(txt)) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent() + 2);
                g2.setColor(Color.WHITE);
                g2.drawString(txt,
                    (w - fm.stringWidth(txt)) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
            }

            g2.setTransform(oldTx);
            g2.setComposite(oldComp);
        }
    }

    /** A stat card with large value display and animated values */
    static class StatCard extends JPanel {
        private final JLabel valueLabel;
        private long displayedValue = 0;
        private javax.swing.Timer countTimer;

        StatCard(String title, String initial, Color accent) {
            setOpaque(false);
            setBorder(new EmptyBorder(12, 12, 10, 12));
            setLayout(new BorderLayout(0, 4));

            valueLabel = new JLabel(initial, SwingConstants.CENTER);
            valueLabel.setFont(FONT_STAT);
            valueLabel.setForeground(accent);

            JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
            titleLabel.setFont(FONT_SMALL);
            titleLabel.setForeground(TEXT_MUTED);

            add(valueLabel, BorderLayout.CENTER);
            add(titleLabel, BorderLayout.SOUTH);
        }

        void setValue(String v) {
            NumberParts parts = parseNumber(v);
            if (parts == null) {
                valueLabel.setText(v);
                displayedValue = 0;
                if (countTimer != null) countTimer.stop();
                return;
            }
            animateTo(parts.value, parts.suffix, parts.grouped);
        }

        private void animateTo(long target, String suffix, boolean grouped) {
            if (countTimer != null && countTimer.isRunning()) countTimer.stop();
            long start = displayedValue;
            long diff = target - start;
            long t0 = System.currentTimeMillis();
            int duration = 420;

            countTimer = new javax.swing.Timer(16, e -> {
                long elapsed = System.currentTimeMillis() - t0;
                float t = Math.min(1f, elapsed / (float) duration);
                float eased = 1f - (float) Math.pow(1f - t, 3);
                displayedValue = start + (long) (diff * eased);
                String digits = grouped ? String.format("%,d", displayedValue) : String.valueOf(displayedValue);
                valueLabel.setText(digits + suffix);
                if (t >= 1f) {
                    displayedValue = target;
                    String end = grouped ? String.format("%,d", target) : String.valueOf(target);
                    valueLabel.setText(end + suffix);
                    countTimer.stop();
                }
            });
            countTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D rr = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 16, 16);

            g2.setColor(new Color(5, 11, 20, 70));
            g2.fill(new RoundRectangle2D.Float(3, 4, w - 6, h - 4, 16, 16));
            g2.setPaint(new GradientPaint(0, 0, new Color(25, 38, 58, 230), 0, h, new Color(18, 27, 42, 230)));
            g2.fill(rr);
            g2.setColor(new Color(118, 174, 220, 120));
            g2.draw(rr);

            g2.dispose();
            super.paintComponent(g);
        }

        private NumberParts parseNumber(String raw) {
            Matcher m = Pattern.compile("^\\s*([0-9][0-9,]*)\\s*(.*)$").matcher(raw);
            if (!m.matches()) return null;

            long n;
            try {
                n = Long.parseLong(m.group(1).replace(",", ""));
            } catch (NumberFormatException ex) {
                return null;
            }

            NumberParts p = new NumberParts();
            p.value = n;
            p.suffix = m.group(2);
            p.grouped = m.group(1).contains(",");
            return p;
        }

        static class NumberParts {
            long value;
            String suffix;
            boolean grouped;
        }
    }

    /** Glass effect card */
    static class GlassCard extends JPanel {
        private float hover = 0f;
        private float target = 0f;

        GlassCard(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    target = 1f;
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    target = 0f;
                }
            });
            new javax.swing.Timer(16, e -> {
                if (Math.abs(hover - target) > 0.01f) {
                    hover += (target - hover) * 0.2f;
                    repaint();
                }
            }).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D rr = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 20, 20);

            g2.setColor(new Color(4, 9, 17, 70 + (int) (hover * 25)));
            g2.fill(new RoundRectangle2D.Float(3, 5, w - 6, h - 5, 20, 20));
            g2.setPaint(new GradientPaint(0, 0, new Color(25, 37, 57, 225), 0, h, new Color(18, 27, 42, 220)));
            g2.fill(rr);
            g2.setColor(new Color(111, 166, 214, 95 + (int) (hover * 60)));
            g2.draw(rr);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Animated button with hover and press feedback */
    static class FancyButton extends JButton {
        private final Color base;
        private float hover = 0f;
        private float target = 0f;

        FancyButton(String text, Color base) {
            super(text);
            this.base = base;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    target = 1f;
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    target = 0f;
                }
            });
            new javax.swing.Timer(16, e -> {
                if (Math.abs(hover - target) > 0.01f) {
                    hover += (target - hover) * 0.2f;
                    repaint();
                }
            }).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            float scale = getModel().isPressed() ? 0.985f : 1f + hover * 0.01f;
            float shift = getModel().isPressed() ? 1.2f : 0f;

            AffineTransform at = g2.getTransform();
            g2.translate(w * (1 - scale) / 2f, h * (1 - scale) / 2f + shift);
            g2.scale(scale, scale);

            RoundRectangle2D rr = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 12, 12);
            Color top = !isEnabled() ? new Color(70, 87, 111) : blend(base.brighter(), Color.WHITE, hover * 0.18f);
            Color bottom = !isEnabled() ? new Color(56, 68, 89) : blend(base.darker(), new Color(17, 23, 36), 0.2f);

            g2.setColor(new Color(0, 0, 0, 80));
            g2.fill(new RoundRectangle2D.Float(2, 4, w - 5, h - 4, 12, 12));
            g2.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
            g2.fill(rr);
            g2.setPaint(new GradientPaint(0, 1, new Color(255, 255, 255, 70), 0, h / 2f, new Color(255, 255, 255, 0)));
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h / 2f, 11, 11));
            g2.setColor(new Color(255, 255, 255, 110));
            g2.draw(rr);

            String txt = getText();
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(txt)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(new Color(0, 0, 0, 90));
            g2.drawString(txt, tx, ty + 1);
            g2.setColor(getForeground());
            g2.drawString(txt, tx, ty);

            g2.setTransform(at);
            g2.dispose();
        }
    }

    /** Gradient strip for the top header */
    static class GradientPanel extends JPanel {
        private final Color c1;
        private final Color c2;

        GradientPanel(Color c1, Color c2) {
            this.c1 = c1;
            this.c2 = c2;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Animated background layer with soft aurora blobs */
    static class AuroraPanel extends JPanel {
        private float phase = 0f;
        private float flash = 0f;
        private Color flashColor = ACCENT_BLUE;

        AuroraPanel() {
            setOpaque(true);
            new javax.swing.Timer(40, e -> {
                phase += 0.015f;
                if (phase > 1000f) phase = 0f;
                if (flash > 0f) flash = Math.max(0f, flash - 0.03f);
                repaint();
            }).start();
        }

        void flash(Color color) {
            flashColor = color;
            flash = 0.5f;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setPaint(new GradientPaint(0, 0, new Color(13, 20, 34), 0, getHeight(), BG_DARK));
            g2.fillRect(0, 0, getWidth(), getHeight());

            drawBlob(g2, getWidth() * 0.2 + Math.sin(phase) * 80, getHeight() * 0.25 + Math.cos(phase * 1.2) * 55, 410, new Color(255, 152, 110, 78));
            drawBlob(g2, getWidth() * 0.8 + Math.cos(phase * 1.1) * 92, getHeight() * 0.2 + Math.sin(phase * 0.85) * 62, 360, new Color(81, 214, 212, 72));
            drawBlob(g2, getWidth() * 0.64 + Math.sin(phase * 0.7) * 120, getHeight() * 0.82 + Math.cos(phase * 1.1) * 68, 460, new Color(128, 187, 255, 60));

            if (flash > 0f) {
                g2.setColor(new Color(flashColor.getRed(), flashColor.getGreen(), flashColor.getBlue(), (int) (flash * 85)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            g2.dispose();
        }

        private void drawBlob(Graphics2D g2, double cx, double cy, int size, Color color) {
            float radius = size / 2f;
            Point2D center = new Point2D.Float((float) cx, (float) cy);
            float[] dist = {0f, 1f};
            Color[] colors = {
                new Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()),
                new Color(color.getRed(), color.getGreen(), color.getBlue(), 0)
            };

            RadialGradientPaint rgp = new RadialGradientPaint(center, radius, dist, colors);
            g2.setPaint(rgp);
            g2.fill(new Ellipse2D.Double(cx - radius, cy - radius, size, size));
        }
    }

    // =========================================================================
    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale", "1.0");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new PuzzleGUI();
        });
    }
}


