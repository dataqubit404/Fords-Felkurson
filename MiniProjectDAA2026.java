import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class MiniProjectDAA2026 extends JFrame {

    private static final int MAX_NODES = 50;
    private int nodeCount = 0;
    private int[][] capacity = new int[MAX_NODES][MAX_NODES];
    private int[][] flow = new int[MAX_NODES][MAX_NODES];
    private int[][] resGraph = new int[MAX_NODES][MAX_NODES];
    
    private List<Point> nodeCoords = new ArrayList<>();
    private List<String> nodeNames = new ArrayList<>();
    
    private List<Integer> currentPath = null;
    private int totalMaxFlow = 0;
    private int selectedNodeIndex = -1; 

    private GraphPanel graphPanel;
    private JTextArea logArea;
    private JButton btnNext, btnAddNode, btnAddEdge, btnLoadExample, btnClearGraph, btnResetFlow, btnClearLog;
    private JComboBox<String> cbSource, cbSink;
    private boolean addingNodeMode = false;

    public MiniProjectDAA2026() {
        setTitle("Interactive Water Flow - Ford-Fulkerson");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        setupToolbar();
        
        graphPanel = new GraphPanel();
        graphPanel.setBackground(Color.WHITE);
        
        setupMouseListeners();
        
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setPreferredSize(new Dimension(300, 0));
        logPanel.setBorder(BorderFactory.createTitledBorder("Execution Trace"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        btnNext = new JButton("Next Step");
        btnNext.setFont(new Font("Arial", Font.BOLD, 14));
        btnNext.addActionListener(e -> stepFordFulkerson());

        btnClearLog = new JButton("Clear Log");
        btnClearLog.addActionListener(e -> logArea.setText(""));

        JPanel logButtons = new JPanel(new GridLayout(2, 1));
        logButtons.add(btnNext);
        logButtons.add(btnClearLog);

        logPanel.add(logButtons, BorderLayout.NORTH);
        logPanel.add(scrollPane, BorderLayout.CENTER);

        add(graphPanel, BorderLayout.CENTER);
        add(logPanel, BorderLayout.EAST);

        loadExample();
    }

    private void setupToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnLoadExample = new JButton("Load Example");
        btnClearGraph = new JButton("Clear Graph");
        btnAddNode = new JButton("Add Node");
        btnAddEdge = new JButton("Add Edge");
        btnResetFlow = new JButton("Reset Flow");
        cbSource = new JComboBox<>();
        cbSink = new JComboBox<>();
        
        toolbar.add(btnLoadExample);
        toolbar.add(btnClearGraph);
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        toolbar.add(btnAddNode);
        toolbar.add(btnAddEdge);
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        toolbar.add(new JLabel("Source:"));
        toolbar.add(cbSource);
        toolbar.add(new JLabel("Sink:"));
        toolbar.add(cbSink);
        toolbar.add(btnResetFlow);
        
        add(toolbar, BorderLayout.NORTH);

        btnLoadExample.addActionListener(e -> loadExample());
        btnClearGraph.addActionListener(e -> clearAll());
        btnAddNode.addActionListener(e -> {
            addingNodeMode = true;
            btnAddNode.setText("Click Canvas...");
            graphPanel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        });
        btnAddEdge.addActionListener(e -> showAddEdgeDialog());
        btnResetFlow.addActionListener(e -> resetFlow());
    }

    private void setupMouseListeners() {
        graphPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (addingNodeMode) {
                    String name = JOptionPane.showInputDialog(MiniProjectDAA2026.this, "Node Name:");
                    if (name != null && !name.trim().isEmpty()) {
                        nodeCoords.add(e.getPoint());
                        nodeNames.add(name);
                        nodeCount++;
                        updateDropdowns();
                        resetFlow();
                    }
                    addingNodeMode = false;
                    btnAddNode.setText("Add Node");
                    graphPanel.setCursor(Cursor.getDefaultCursor());
                } else {
                    for (int i = 0; i < nodeCount; i++) {
                        if (nodeCoords.get(i).distance(e.getPoint()) < 25) {
                            selectedNodeIndex = i;
                            break;
                        }
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                selectedNodeIndex = -1;
            }
        });

        graphPanel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (selectedNodeIndex != -1) {
                    nodeCoords.set(selectedNodeIndex, e.getPoint());
                    graphPanel.repaint();
                }
            }
        });
    }

    private void updateDropdowns() {
        cbSource.removeAllItems();
        cbSink.removeAllItems();
        for (String name : nodeNames) {
            cbSource.addItem(name);
            cbSink.addItem(name);
        }
        if (nodeCount > 0) cbSource.setSelectedIndex(0);
        if (nodeCount > 1) cbSink.setSelectedIndex(nodeCount - 1);
    }

    private void clearAll() {
        nodeCount = 0;
        nodeCoords.clear();
        nodeNames.clear();
        capacity = new int[MAX_NODES][MAX_NODES];
        updateDropdowns();
        resetFlow();
        logArea.setText("Graph Cleared.\n");
    }

    private void loadExample() {
        nodeCoords.clear();
        nodeNames.clear();
        capacity = new int[MAX_NODES][MAX_NODES];
        
        nodeCoords.add(new Point(60, 300));   
        nodeCoords.add(new Point(200, 150));  
        nodeCoords.add(new Point(200, 300));  
        nodeCoords.add(new Point(450, 150));  
        nodeCoords.add(new Point(200, 500));  
        nodeCoords.add(new Point(450, 300));  
        nodeCoords.add(new Point(450, 500));  
        nodeCoords.add(new Point(700, 300));  

        String[] names = {"S", "C1", "C2", "C3", "C4", "C5", "C6", "T"};
        nodeNames.addAll(Arrays.asList(names));
        nodeCount = 8;

        capacity[0][1] = 12; capacity[0][2] = 8;  capacity[0][4] = 15;
        capacity[1][3] = 9;  capacity[1][5] = 6;
        capacity[2][3] = 7;  capacity[2][5] = 10; capacity[2][4] = 5; capacity[2][6] = 5;
        capacity[3][7] = 11; capacity[4][6] = 18; capacity[5][7] = 14; capacity[6][7] = 9;

        updateDropdowns();
        resetFlow();
        logArea.setText("Example Loaded.\nYou can drag nodes to rearrange!\n\n");
    }

    private void resetFlow() {
        totalMaxFlow = 0;
        currentPath = null;
        flow = new int[MAX_NODES][MAX_NODES];
        for (int i = 0; i < nodeCount; i++) 
            System.arraycopy(capacity[i], 0, resGraph[i], 0, nodeCount);
        btnNext.setEnabled(true);
        graphPanel.repaint();
    }

    private void stepFordFulkerson() {
        int s = cbSource.getSelectedIndex();
        int t = cbSink.getSelectedIndex();
        if (s == -1 || t == -1 || s == t) return;

        int[] parent = new int[nodeCount];
        if (bfs(resGraph, s, t, parent)) {
            int pathFlow = Integer.MAX_VALUE;
            currentPath = new ArrayList<>();
            for (int v = t; v != s; v = parent[v]) {
                pathFlow = Math.min(pathFlow, resGraph[parent[v]][v]);
                currentPath.add(0, v);
            }
            currentPath.add(0, s);

            for (int v = t; v != s; v = parent[v]) {
                int u = parent[v];
                resGraph[u][v] -= pathFlow;
                resGraph[v][u] += pathFlow;
                if (capacity[u][v] > 0) flow[u][v] += pathFlow;
                else flow[v][u] -= pathFlow;
            }

            totalMaxFlow += pathFlow;
            logArea.append("Path: " + getPathString() + "\n");
            logArea.append("Flow: +" + pathFlow + " Million Litres per Day | Total: " + totalMaxFlow + "\n\n");
            logArea.setCaretPosition(logArea.getDocument().getLength()); 
        } else {
            btnNext.setEnabled(false);
            logArea.append("\n--- FINAL RESIDUAL GRAPH ---\n");
            logArea.append("[Remaining Forward Capacity]\n");
            for (int i = 0; i < nodeCount; i++) {
                for (int j = 0; j < nodeCount; j++) {
                    if (resGraph[i][j] > 0 && capacity[i][j] > 0) {
                        logArea.append(nodeNames.get(i) + " -> " + nodeNames.get(j) + ": " + resGraph[i][j] + "\n");
                    }
                }
            }

            logArea.append("\n[Reverse/Undo Capacity]\n");
            for (int i = 0; i < nodeCount; i++) {
                for (int j = 0; j < nodeCount; j++) {
                    if (resGraph[i][j] > 0 && capacity[i][j] == 0) {
                        logArea.append(nodeNames.get(i) + " -> " + nodeNames.get(j) + ": " + resGraph[i][j] + "\n");
                    }
                }
            }

            logArea.append("\n[Saturated Pipes (Min-Cut Candidates)]\n");
            for (int i = 0; i < nodeCount; i++) {
                for (int j = 0; j < nodeCount; j++) {
                    if (capacity[i][j] > 0 && resGraph[i][j] == 0) {
                        logArea.append(nodeNames.get(i) + " -> " + nodeNames.get(j) + " (Maxed out at " + capacity[i][j] + ")\n");
                    }
                }
            }
            logArea.append("----------------------------\n");
            logArea.append("\nMAX FLOW REACHED: " + totalMaxFlow + " Million Litres per Day\n");
        }
        graphPanel.repaint();
    }

    private String getPathString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < currentPath.size(); i++) {
            sb.append(nodeNames.get(currentPath.get(i)));
            if (i < currentPath.size() - 1) sb.append("->");
        }
        return sb.toString();
    }

    private boolean bfs(int[][] rGraph, int s, int t, int[] parent) {
        boolean[] visited = new boolean[nodeCount];
        Queue<Integer> q = new LinkedList<>();
        q.add(s); visited[s] = true; parent[s] = -1;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v = 0; v < nodeCount; v++) {
                if (!visited[v] && rGraph[u][v] > 0) {
                    parent[v] = u;
                    if (v == t) return true;
                    q.add(v); visited[v] = true;
                }
            }
        }
        return false;
    }

    private void showAddEdgeDialog() {
        if (nodeCount < 2) return;
        JComboBox<String> from = new JComboBox<>(nodeNames.toArray(new String[0]));
        JComboBox<String> to = new JComboBox<>(nodeNames.toArray(new String[0]));
        JTextField cap = new JTextField("10");
        Object[] msg = {"From:", from, "To:", to, "Capacity:", cap};
        if (JOptionPane.showConfirmDialog(this, msg, "Add Edge", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            capacity[from.getSelectedIndex()][to.getSelectedIndex()] = Integer.parseInt(cap.getText());
            resetFlow();
        }
    }

    class GraphPanel extends JPanel {
        private final int NODE_RADIUS = 20;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (int u = 0; u < nodeCount; u++) {
                for (int v = 0; v < nodeCount; v++) {
                    if (capacity[u][v] > 0) {
                        boolean highlight = false;
                        if (currentPath != null) {
                            for (int i = 0; i < currentPath.size() - 1; i++) {
                                if (currentPath.get(i) == u && currentPath.get(i+1) == v) {
                                    highlight = true;
                                    break;
                                }
                            }
                        }
                        drawEdge(g2, u, v, capacity[u][v], flow[u][v], highlight);
                    }
                }
            }

            for (int i = 0; i < nodeCount; i++) {
                g2.setColor(new Color(245, 158, 66));
                g2.fillOval(nodeCoords.get(i).x - NODE_RADIUS, nodeCoords.get(i).y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(nodeCoords.get(i).x - NODE_RADIUS, nodeCoords.get(i).y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int textX = nodeCoords.get(i).x - fm.stringWidth(nodeNames.get(i)) / 2;
                int textY = nodeCoords.get(i).y + fm.getAscent() / 2 - 2;
                g2.drawString(nodeNames.get(i), textX, textY);
            }
        }

        private void drawEdge(Graphics2D g2, int u, int v, int cap, int currentFlow, boolean highlight) {
            Point p1 = nodeCoords.get(u);
            Point p2 = nodeCoords.get(v);

            boolean isBidirectional = capacity[v][u] > 0;
            int offsetDist = isBidirectional ? 12 : 0;

            double dx = p2.x - p1.x;
            double dy = p2.y - p1.y;
            double length = Math.sqrt(dx * dx + dy * dy);
            
            double nx = -dy / length; 
            double ny = dx / length;  
            double baseX1 = p1.x + nx * offsetDist;
            double baseY1 = p1.y + ny * offsetDist;
            double baseX2 = p2.x + nx * offsetDist;
            double baseY2 = p2.y + ny * offsetDist;

            double angle = Math.atan2(baseY2 - baseY1, baseX2 - baseX1);

            int startX = (int) (baseX1 + NODE_RADIUS * Math.cos(angle));
            int startY = (int) (baseY1 + NODE_RADIUS * Math.sin(angle));
            int endX = (int) (baseX2 - NODE_RADIUS * Math.cos(angle));
            int endY = (int) (baseY2 - NODE_RADIUS * Math.sin(angle));

            g2.setColor(highlight ? Color.RED : new Color(34, 139, 34));
            g2.setStroke(new BasicStroke(highlight ? 6.0f : 3.0f)); 
            g2.drawLine(startX, startY, endX, endY);

            int arrowLen = 14;
            int x3 = (int) (endX - arrowLen * Math.cos(angle - Math.PI / 6));
            int y3 = (int) (endY - arrowLen * Math.sin(angle - Math.PI / 6));
            int x4 = (int) (endX - arrowLen * Math.cos(angle + Math.PI / 6));
            int y4 = (int) (endY - arrowLen * Math.sin(angle + Math.PI / 6));
            g2.fillPolygon(new int[]{endX, x3, x4}, new int[]{endY, y3, y4}, 3);

            int midX = (startX + endX) / 2;
            int midY = (startY + endY) / 2;
            
            midX += (int) (nx * 15);
            midY += (int) (ny * 15);

            g2.setFont(new Font("Arial", Font.BOLD, 14)); 
            String text = currentFlow + "/" + cap;
            FontMetrics fm = g2.getFontMetrics();
            
            g2.setColor(new Color(255, 255, 255, 220)); 
            g2.fillRect(midX - 2, midY - fm.getAscent(), fm.stringWidth(text) + 4, fm.getHeight());
            
            g2.setColor(highlight ? Color.RED : Color.BLACK);
            g2.drawString(text, midX, midY);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MiniProjectDAA2026().setVisible(true));
    }
}