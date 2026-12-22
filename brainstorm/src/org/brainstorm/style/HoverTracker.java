package org.brainstorm.style;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.tree.TreeModel;

/**
 * Tracks the row (JTree) or item (JList) under the mouse, for a hover tint painted by Brainstorm's renderers.
 * Style only: it reads mouse positions and repaints; it never consumes events, changes the selection or
 * calls any application callback. The index is stored as a client property of the component.
 *
 * @author Takfarinas Medani
 */
public class HoverTracker extends MouseAdapter {
    /** Client property: index of the hovered row / item (Integer), absent or -1 when none */
    public static final String KEY_INDEX     = "BstHoverIndex";
    private static final String KEY_TRACKER  = "BstHoverTracker";

    /** Install once on a JTree or a JList (no effect on other components, if already installed, or when the theme is off) */
    public static void install(JComponent c) {
        if (!BstTheme.isEnabled() || (c == null) || !((c instanceof JTree) || (c instanceof JList))) {
            return;
        }
        if (c.getClientProperty(KEY_TRACKER) != null) {
            return;
        }
        HoverTracker h = new HoverTracker(c);
        c.putClientProperty(KEY_TRACKER, h);
        c.addMouseListener(h);
        c.addMouseMotionListener(h);
        // The hovered index is cleared when rows move under a still mouse (scrolling, resizing, model changes);
        // the next mouse move sets it again. No mouse wheel listener: scrolling is left to the scroll pane.
        c.addComponentListener(new ComponentAdapter() {
            public void componentMoved(ComponentEvent e)   { clear(e.getComponent()); }
            public void componentResized(ComponentEvent e) { clear(e.getComponent()); }
        });
        if (c.isDisplayable()) {
            h.hookModel();
        }
        // Listen to the model only while the component is displayable, so that a model kept elsewhere
        // never holds a discarded component
        c.addHierarchyListener(new HierarchyListener() {
            public void hierarchyChanged(HierarchyEvent e) {
                if ((e.getChangeFlags() & HierarchyEvent.DISPLAYABILITY_CHANGED) != 0) {
                    if (h.m_comp.isDisplayable()) {
                        h.hookModel();
                    } else {
                        h.unhookModel();
                    }
                }
            }
        });
        c.addPropertyChangeListener("model", new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent e) {
                if (h.m_comp.isDisplayable()) {
                    h.hookModel();
                } else {
                    h.unhookModel();
                }
                clear(h.m_comp);
            }
        });
    }

    private final JComponent m_comp;
    private Object m_hookedModel;
    private final ModelListener m_modelListener = new ModelListener();

    private HoverTracker(JComponent c) {
        m_comp = c;
    }

    /** Stop listening to the data model */
    private void unhookModel() {
        if (m_hookedModel instanceof TreeModel)  ((TreeModel) m_hookedModel).removeTreeModelListener(m_modelListener);
        if (m_hookedModel instanceof ListModel)  ((ListModel) m_hookedModel).removeListDataListener(m_modelListener);
        m_hookedModel = null;
    }

    /** Listen to the current data model of the tree / list (and stop listening to the previous one) */
    private void hookModel() {
        Object model = (m_comp instanceof JTree) ? ((JTree) m_comp).getModel()
                     : (m_comp instanceof JList) ? ((JList) m_comp).getModel() : null;
        if (model == m_hookedModel) {
            return;
        }
        if (m_hookedModel instanceof TreeModel)  ((TreeModel) m_hookedModel).removeTreeModelListener(m_modelListener);
        if (m_hookedModel instanceof ListModel)  ((ListModel) m_hookedModel).removeListDataListener(m_modelListener);
        m_hookedModel = model;
        if (model instanceof TreeModel)  ((TreeModel) model).addTreeModelListener(m_modelListener);
        if (model instanceof ListModel)  ((ListModel) model).addListDataListener(m_modelListener);
    }

    private class ModelListener implements TreeModelListener, ListDataListener {
        public void treeNodesChanged(TreeModelEvent e)     { clear(m_comp); }
        public void treeNodesInserted(TreeModelEvent e)    { clear(m_comp); }
        public void treeNodesRemoved(TreeModelEvent e)     { clear(m_comp); }
        public void treeStructureChanged(TreeModelEvent e) { clear(m_comp); }
        public void intervalAdded(ListDataEvent e)         { clear(m_comp); }
        public void intervalRemoved(ListDataEvent e)       { clear(m_comp); }
        public void contentsChanged(ListDataEvent e)       { clear(m_comp); }
    }

    /** Forget the hovered index (and repaint its row / item) */
    public static void clear(Component c) {
        if (!(c instanceof JComponent)) {
            return;
        }
        JComponent jc = (JComponent) c;
        int oldIndex = getHoverIndex(jc);
        if (oldIndex < 0) {
            return;
        }
        jc.putClientProperty(KEY_INDEX, Integer.valueOf(-1));
        repaintIndex(jc, oldIndex);
    }

    /** Index of the hovered row / item, or -1 */
    public static int getHoverIndex(JComponent c) {
        if (c == null) {
            return -1;
        }
        Object o = c.getClientProperty(KEY_INDEX);
        return (o instanceof Integer) ? ((Integer) o).intValue() : -1;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        update(e.getComponent(), e.getPoint());
    }
    @Override
    public void mouseEntered(MouseEvent e) {
        update(e.getComponent(), e.getPoint());
    }
    @Override
    public void mouseExited(MouseEvent e) {
        update(e.getComponent(), null);
    }

    private static int indexAt(Component c, Point p) {
        if (p == null) {
            return -1;
        }
        if (c instanceof JTree) {
            JTree tree = (JTree) c;
            int row = tree.getClosestRowForLocation(p.x, p.y);
            Rectangle r = (row < 0) ? null : tree.getRowBounds(row);
            return ((r != null) && (p.y >= r.y) && (p.y < r.y + r.height)) ? row : -1;
        } else if (c instanceof JList) {
            JList list = (JList) c;
            int index = list.locationToIndex(p);
            Rectangle r = (index < 0) ? null : list.getCellBounds(index, index);
            return ((r != null) && r.contains(p)) ? index : -1;
        }
        return -1;
    }

    private static void update(Component c, Point p) {
        if (!(c instanceof JComponent)) {
            return;
        }
        JComponent jc = (JComponent) c;
        int oldIndex = getHoverIndex(jc);
        int newIndex = indexAt(c, p);
        if (oldIndex == newIndex) {
            return;
        }
        jc.putClientProperty(KEY_INDEX, Integer.valueOf(newIndex));
        repaintIndex(jc, oldIndex);
        repaintIndex(jc, newIndex);
    }

    /** Repaint one row (full width for trees) or one list item */
    public static void repaintIndex(JComponent c, int index) {
        if (index < 0) {
            return;
        }
        Rectangle r = null;
        if (c instanceof JTree) {
            r = ((JTree) c).getRowBounds(index);
            if (r != null) {
                r = new Rectangle(0, r.y, c.getWidth(), r.height);
            }
        } else if (c instanceof JList) {
            JList list = (JList) c;
            if (index < list.getModel().getSize()) {
                r = list.getCellBounds(index, index);
            }
        }
        if (r != null) {
            c.repaint(r);
        }
    }
}
