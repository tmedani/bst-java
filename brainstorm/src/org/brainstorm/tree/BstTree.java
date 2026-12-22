package org.brainstorm.tree;

import javax.swing.*;
import javax.swing.tree.*;
import javax.swing.plaf.TreeUI;
import java.awt.event.*;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicTreeUI;
import org.brainstorm.style.BstTheme;
import org.brainstorm.style.ChevronIcon;
import java.awt.Color;
import org.brainstorm.style.HoverTracker;
        
/**
 * @author Francois Tadel
 */
public class BstTree extends JTree {
    // "Loading..." node
    BstNode m_nodeLoading = null;
    float interfaceScaling;
    
    // ===== CONSTRUCTOR =====
    public BstTree(float interfaceScaling, int fontSize, String fontName) {
        // Call JTree(treeModel)
        super(new BstTreeModel(new BstNode("root", "Root")));
        // Interface scaling, shared with the other Brainstorm renderers (style package)
        this.interfaceScaling = interfaceScaling;
        BstTheme.setInterfaceScaling(interfaceScaling);
        // Configure Tree
        putClientProperty("JTree.lineStyle", "Angled");
        setShowsRootHandles(false);
        setRootVisible(false);
        setRowHeight(22);       // Style: raised to the scaled minimum, see setRowHeight()
        setToolTipText(".");
        // Create cell renderer
        setCellRenderer(new BstCellRenderer(interfaceScaling, fontSize, fontName));
        // Style: full-row selection and hover (repaint whole rows; selection itself is unchanged)
        HoverTracker.install(this);
        addTreeSelectionListener(new TreeSelectionListener() {
            public void valueChanged(TreeSelectionEvent e) {
                TreePath[] paths = e.getPaths();
                if (paths != null) {
                    for (int i = 0; i < paths.length; i++) {
                        HoverTracker.repaintIndex(BstTree.this, getRowForPath(paths[i]));
                    }
                }
            }
        });
        addTreeExpansionListener(new TreeExpansionListener() {
            public void treeExpanded(TreeExpansionEvent e)  { clearHover(); }
            public void treeCollapsed(TreeExpansionEvent e) { clearHover(); }
        });
        // Style: handles again, now that the interface scaling is known
        styleHandles();
    }

    // ===== STYLE: ROW HEIGHT =====
    // Theme on: rows are at least 22 px (scaled with the interface scaling), for airier rows.
    // Brainstorm sets 20 px (scaled) after creating the tree: it gets 22 px (scaled).
    // A height <= 0 (variable row heights) is kept as is.
    // Row height asked by the application (no initializer: it is first set by the look and feel during super())
    private int m_requestedRowHeight;

    @Override
    public void setRowHeight(int rowHeight) {
        m_requestedRowHeight = rowHeight;
        if ((rowHeight > 0) && BstTheme.isEnabled()) {
            float scaling = (interfaceScaling > 0) ? interfaceScaling : BstTheme.getInterfaceScaling();
            rowHeight = Math.max(rowHeight, Math.round(BstTheme.ROW_HEIGHT * scaling));
        }
        super.setRowHeight(rowHeight);
    }

    // The preferred viewport size still uses the requested row height, so the taller rows
    // do not change how Brainstorm's panels share the window (same layout as before).
    @Override
    public java.awt.Dimension getPreferredScrollableViewportSize() {
        java.awt.Dimension d = super.getPreferredScrollableViewportSize();
        if ((d != null) && isFixedRowHeight() && (m_requestedRowHeight > 0) && (getRowHeight() > m_requestedRowHeight)) {
            d = new java.awt.Dimension(d.width, getVisibleRowCount() * m_requestedRowHeight);
        }
        return d;
    }

    // ===== STYLE: FULL-ROW SELECTION AND HOVER =====
    /** True when the tree paints the selection and hover shapes across the whole row (theme on; BstCellRenderer then paints none) */
    public boolean isFullRowPainting() {
        return BstTheme.isEnabled() && (ui instanceof BasicTreeUI) && !(ui instanceof javax.swing.plaf.synth.SynthUI);
    }

    private void clearHover() {
        HoverTracker.clear(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if ((g == null) || !isFullRowPainting()) {
            super.paintComponent(g);
            return;
        }
        // Same as JComponent.paintComponent (ui.update = background + ui.paint), with the row shapes in between
        Graphics sg = g.create();
        try {
            if (isOpaque()) {
                sg.setColor(getBackground());
                sg.fillRect(0, 0, getWidth(), getHeight());
            }
            paintRowShapes(sg);
            ui.paint(sg, this);
        } finally {
            sg.dispose();
        }
    }

    /**
     * Color painted behind the row at vertical position y (selection, hover or tree background), or null if
     * the tree does not paint full rows. Used by the chevron handles to hide the connector lines under them.
     */
    public Color getRowFillColor(int y) {
        if (!isFullRowPainting()) {
            return null;
        }
        int row = getClosestRowForLocation(0, y);
        Rectangle r = (row >= 0) ? getRowBounds(row) : null;
        if ((r != null) && (y >= r.y) && (y < r.y + r.height)) {
            if (isRowSelected(row)) {
                return BstTheme.SELECTION_BG;
            }
            if (isEnabled() && (row == HoverTracker.getHoverIndex(this))) {
                return BstTheme.HOVER_BG;
            }
        }
        return isOpaque() ? getBackground() : null;
    }

    private void paintRowShapes(Graphics g) {
        int nRows = getRowCount();
        if (nRows <= 0) {
            return;
        }
        Rectangle clip = g.getClipBounds();
        int first = 0, last = nRows - 1;
        if (clip != null) {
            first = Math.max(0, getClosestRowForLocation(0, clip.y));
            last  = Math.min(nRows - 1, getClosestRowForLocation(0, clip.y + clip.height));
        }
        int dx = BstTheme.scale(2);
        int dy = BstTheme.scale(1);
        int w  = getWidth() - 2 * dx;
        // Hover (not on selected rows)
        int hover = HoverTracker.getHoverIndex(this);
        if (isEnabled() && (hover >= first) && (hover <= last) && !isRowSelected(hover)) {
            Rectangle r = getRowBounds(hover);
            if (r != null) {
                BstTheme.paintHover(g, dx, r.y + dy, w, r.height - 2 * dy);
            }
        }
        // Selection
        int[] rows = getSelectionRows();
        if (rows != null) {
            for (int i = 0; i < rows.length; i++) {
                if ((rows[i] < first) || (rows[i] > last)) {
                    continue;
                }
                Rectangle r = getRowBounds(rows[i]);
                if (r != null) {
                    BstTheme.paintSelection(g, dx, r.y + dy, w, r.height - 2 * dy);
                }
            }
        }
    }

    private static boolean isLafIcon(Icon icon, String key) {
        return (icon == null) || (icon instanceof ChevronIcon) || (icon instanceof UIResource) || (icon == UIManager.getIcon(key));
    }

    // ===== STYLE: EXPAND / COLLAPSE HANDLES =====
    // Cross-platform looks (Plastic, Metal): thin chevrons instead of the "+"/"-" boxes, same hit area.
    // Aqua and Windows keep their native handles. Handles set by the application (not UIResource) are kept.
    private void styleHandles() {
        try {
            if (BstTheme.isNativeLook() || !isFullRowPainting()) {
                return;
            }
            BasicTreeUI bui = (BasicTreeUI) ui;
            Icon exp = bui.getExpandedIcon();
            Icon col = bui.getCollapsedIcon();
            // Keep handles set by the application: only replace the look and feel's own icons (or ours)
            if (!isLafIcon(exp, "Tree.expandedIcon") || !isLafIcon(col, "Tree.collapsedIcon")) {
                return;
            }
            int size = BstTheme.scale(9);
            if (exp != null) size = Math.max(size, Math.max(exp.getIconWidth(), exp.getIconHeight()));
            if (col != null) size = Math.max(size, Math.max(col.getIconWidth(), col.getIconHeight()));
            bui.setExpandedIcon(new ChevronIcon(true, size));
            bui.setCollapsedIcon(new ChevronIcon(false, size));
        } catch (Throwable t) {
            // Style only: keep the look and feel handles
        }
    }

    // ===== CALLED BY SYSTEM WHEN A TOOLTIP IS REQUESTED =====
    public JToolTip createToolTip(){
        JToolTip jtt = new JToolTip();
        if (!BstTheme.isEnabled()) {
            jtt.setBackground(new Color(184, 207, 229));
            jtt.setForeground(new Color(51, 51, 51));
            return jtt;
        }
        // Style: light tooltip with a thin frame and some padding (was: blue background, L&F border)
        jtt.setBackground(BstTheme.TOOLTIP_BG);
        jtt.setForeground(BstTheme.TEXT);
        jtt.setBorder(new CompoundBorder(new LineBorder(BstTheme.BORDER_STRONG, 1),
                                         new EmptyBorder(BstTheme.scale(3), BstTheme.scale(5), BstTheme.scale(3), BstTheme.scale(5))));
        return jtt;
    }
        
    // ===== GET TOOLTIP TEXT =====
    public String getToolTipText(MouseEvent e) {
        BstNode node = null;
        TreePath path = getPathForLocation(e.getX(), e.getY());
        if (path != null) {
            node = (BstNode) path.getLastPathComponent();
        }
        return (node == null) ? null : node.toHtml();
    }
  
    // ===== "LOADING" STATE =====
    public void setLoading(boolean isLoading){
        // Get root node
        DefaultMutableTreeNode nodeRoot = (DefaultMutableTreeNode) this.getModel().getRoot();
        // Set tree in "Loading" mode
        if (isLoading){
            // Remove child nodes
            nodeRoot.removeAllChildren();
            // Add a "Loading..." inactive node
            m_nodeLoading = new BstNode("loading", "Loading...");
            nodeRoot.add(m_nodeLoading);
        }else{
            // Remove "Loading..." node
            if (m_nodeLoading != null){
                nodeRoot.remove(m_nodeLoading);
                m_nodeLoading = null;
            }
        } 
        // Reload tree model
        refresh();
    }
    
    // ===== REFRESH MODEL =====
    public void refresh(){
        // Reload tree model
        ((DefaultTreeModel) this.getModel()).reload();
        // Expand root node
        this.expandRow(0);
    }
    
    // ===== REMOVE =====
    public void removeAllNodes(){
        ((BstNode) this.getModel().getRoot()).removeAllChildren();
        this.refresh();
    }
    public void removeSelectedNodes(){
        // Get selected nodes
        TreePath[] treeSelPaths = this.getSelectionPaths();
        if (treeSelPaths == null){
            return;
        }
        // Delete each selected node
        for (int i=0; i<treeSelPaths.length; i++){
            ((DefaultTreeModel) this.getModel()).removeNodeFromParent((MutableTreeNode) treeSelPaths[i].getLastPathComponent());
        }
        this.refresh();
    }

    // Fix setUI bug
    public void setUI(TreeUI newUI) {
        super.setUI(newUI);
        TransferHandler handler = getTransferHandler();
        setTransferHandler(null);
        setTransferHandler(handler);
        // Style: expand/collapse handles
        styleHandles();
    }

    // ===== GET NODES =====
    public BstNode[] getNodes(){
        // Get root
        BstNode root = (BstNode) this.getModel().getRoot();
        // Returned list
        BstNode listNodes[];
        // If no children: return null
        if (root.getChildCount() == 0){
            return null;
        // Else: return the list of all the nodes
        }else{
             listNodes= new BstNode[root.getChildCount()];
             for (int i=0; i<root.getChildCount(); i++){
                 listNodes[i] = (BstNode) root.getChildAt(i);
             }
        }
        return listNodes;
    }

}





