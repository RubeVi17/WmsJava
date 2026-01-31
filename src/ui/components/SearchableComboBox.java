package ui.components;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class SearchableComboBox<T> extends JComboBox<T> {
    private List<T> items;
    private boolean isAdjusting = false;
    
    public SearchableComboBox() {
        super();
        this.items = new ArrayList<>();
        setupAutoComplete();
    }
    
    public SearchableComboBox(List<T> items) {
        super();
        this.items = new ArrayList<>(items);
        for (T item : items) {
            addItem(item);
        }
        setupAutoComplete();
    }
    
    private void setupAutoComplete() {
        setEditable(true);
        
        JTextField textField = (JTextField) getEditor().getEditorComponent();
        
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (isAdjusting) return;
                
                if (e.getKeyCode() == KeyEvent.VK_ENTER || 
                    e.getKeyCode() == KeyEvent.VK_UP || 
                    e.getKeyCode() == KeyEvent.VK_DOWN) {
                    return;
                }
                
                SwingUtilities.invokeLater(() -> filterComboBox(textField.getText()));
            }
        });
        
        addActionListener(e -> {
            if (!isAdjusting) {
                isAdjusting = true;
                SwingUtilities.invokeLater(() -> isAdjusting = false);
            }
        });
    }
    
    private void filterComboBox(String searchText) {
        isAdjusting = true;
        
        removeAllItems();
        
        if (searchText.isEmpty()) {
            for (T item : items) {
                addItem(item);
            }
        } else {
            String lowerSearch = searchText.toLowerCase();
            for (T item : items) {
                if (item.toString().toLowerCase().contains(lowerSearch)) {
                    addItem(item);
                }
            }
        }
        
        setPopupVisible(true);
        
        JTextField textField = (JTextField) getEditor().getEditorComponent();
        textField.setText(searchText);
        textField.setCaretPosition(searchText.length());
        
        isAdjusting = false;
    }
    
    public void setItemsList(List<T> newItems) {
        this.items = new ArrayList<>(newItems);
        removeAllItems();
        for (T item : newItems) {
            addItem(item);
        }
    }
    
    public T getSelectedTypedItem() {
        Object selected = getSelectedItem();
        if (selected != null && getItemCount() > 0) {
            for (int i = 0; i < getItemCount(); i++) {
                if (getItemAt(i).toString().equals(selected.toString())) {
                    return getItemAt(i);
                }
            }
        }
        return null;
    }
}