package ujian.ui;

import ujian.entity.Task;
import ujian.entity.TaskStatus;
import ujian.service.TaskService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Frame utama aplikasi Matriks Eisenhower
 * Menampilkan empat kuadran dan daftar tugas
 */
public class MainFrame extends JFrame {

    private final TaskService taskService;
    
    // Panel untuk setiap kuadran
    private JPanel quadrant1Panel;
    private JPanel quadrant2Panel;
    private JPanel quadrant3Panel;
    private JPanel quadrant4Panel;
    
    // List model untuk setiap kuadran
    private DefaultListModel<Task> quadrant1Model;
    private DefaultListModel<Task> quadrant2Model;
    private DefaultListModel<Task> quadrant3Model;
    private DefaultListModel<Task> quadrant4Model;
    
    // JList untuk setiap kuadran
    private JList<Task> quadrant1List;
    private JList<Task> quadrant2List;
    private JList<Task> quadrant3List;
    private JList<Task> quadrant4List;
    
    // Search fields dan filter untuk setiap kuadran
    private JTextField search1Field, search2Field, search3Field, search4Field;
    private JComboBox<String> filter1Combo, filter2Combo, filter3Combo, filter4Combo;
    
    // Original data untuk filtering
    private List<Task> originalQ1Tasks = new ArrayList<>();
    private List<Task> originalQ2Tasks = new ArrayList<>();
    private List<Task> originalQ3Tasks = new ArrayList<>();
    private List<Task> originalQ4Tasks = new ArrayList<>();

    // Warna untuk setiap kuadran
    private static final Color QUADRANT_1_COLOR = new Color(255, 102, 102); // Merah - Lakukan
    private static final Color QUADRANT_2_COLOR = new Color(102, 178, 255); // Biru - Jadwalkan
    private static final Color QUADRANT_3_COLOR = new Color(255, 178, 102); // Orange - Delegasikan
    private static final Color QUADRANT_4_COLOR = new Color(178, 178, 178); // Abu-abu - Hapus

    public MainFrame(TaskService taskService) {
        this.taskService = taskService;
        initializeUI();
        loadTasks();
    }

    private void initializeUI() {
        setTitle("Matriks Eisenhower - Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Main panel dengan BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Header panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Matrix panel (2x2 grid)
        JPanel matrixPanel = createMatrixPanel();
        mainPanel.add(matrixPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 73, 94));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("MATRIKS EISENHOWER");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitleLabel = new JLabel("Kelola tugas Anda berdasarkan Urgensi dan Kepentingan");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(189, 195, 199));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(new Color(52, 73, 94));
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        headerPanel.add(titlePanel, BorderLayout.CENTER);
        return headerPanel;
    }

    private JPanel createMatrixPanel() {
        JPanel matrixPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        matrixPanel.setBackground(new Color(240, 240, 240));

        // Inisialisasi list model
        quadrant1Model = new DefaultListModel<>();
        quadrant2Model = new DefaultListModel<>();
        quadrant3Model = new DefaultListModel<>();
        quadrant4Model = new DefaultListModel<>();

        // Kuadran 1: Urgent & Important - LAKUKAN
        quadrant1Panel = createQuadrantPanel(
            "KUADRAN 1: LAKUKAN",
            "Urgent & Important",
            QUADRANT_1_COLOR,
            quadrant1Model,
            1
        );
        quadrant1List = getListFromPanel(quadrant1Panel);
        search1Field = getSearchFieldFromPanel(quadrant1Panel);
        filter1Combo = getFilterComboFromPanel(quadrant1Panel);

        // Kuadran 2: Not Urgent & Important - JADWALKAN
        quadrant2Panel = createQuadrantPanel(
            "KUADRAN 2: JADWALKAN",
            "Not Urgent & Important",
            QUADRANT_2_COLOR,
            quadrant2Model,
            2
        );
        quadrant2List = getListFromPanel(quadrant2Panel);
        search2Field = getSearchFieldFromPanel(quadrant2Panel);
        filter2Combo = getFilterComboFromPanel(quadrant2Panel);

        // Kuadran 3: Urgent & Not Important - DELEGASIKAN
        quadrant3Panel = createQuadrantPanel(
            "KUADRAN 3: DELEGASIKAN",
            "Urgent & Not Important",
            QUADRANT_3_COLOR,
            quadrant3Model,
            3
        );
        quadrant3List = getListFromPanel(quadrant3Panel);
        search3Field = getSearchFieldFromPanel(quadrant3Panel);
        filter3Combo = getFilterComboFromPanel(quadrant3Panel);

        // Kuadran 4: Not Urgent & Not Important - HAPUS
        quadrant4Panel = createQuadrantPanel(
            "KUADRAN 4: HAPUS/ABAIKAN",
            "Not Urgent & Not Important",
            QUADRANT_4_COLOR,
            quadrant4Model,
            4
        );
        quadrant4List = getListFromPanel(quadrant4Panel);
        search4Field = getSearchFieldFromPanel(quadrant4Panel);
        filter4Combo = getFilterComboFromPanel(quadrant4Panel);

        matrixPanel.add(quadrant1Panel);
        matrixPanel.add(quadrant2Panel);
        matrixPanel.add(quadrant3Panel);
        matrixPanel.add(quadrant4Panel);

        return matrixPanel;
    }

    private JPanel createQuadrantPanel(String title, String subtitle, Color color, DefaultListModel<Task> model, int quadrantNum) {
        // Outer panel dengan rounded corners (hanya untuk visual)
        JPanel outerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                // Border
                g2.setColor(color.darker());
                g2.setStroke(new BasicStroke(2));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 18, 18));
                g2.dispose();
            }
        };
        outerPanel.setOpaque(false);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        
        // Inner panel untuk konten
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(false);

        // Header kuadran dengan rounded corners di atas
        JPanel headerPanel = new JPanel(new GridLayout(2, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                // Rounded top corners only
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 15, 15, 15);
                g2.fillRect(0, getHeight() - 5, getWidth(), 10);
                g2.dispose();
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBackground(color);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        subtitleLabel.setForeground(new Color(255, 255, 255, 220));

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        
        // Search and Filter Panel
        JPanel searchFilterPanel = new JPanel(new BorderLayout(5, 0));
        searchFilterPanel.setBackground(new Color(248, 248, 248));
        searchFilterPanel.setBorder(new EmptyBorder(8, 10, 8, 10));
        
        // Search field dengan ikon
        JTextField searchField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Color.GRAY);
                    g2.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                    g2.drawString("Cari tugas...", 8, 16);
                    g2.dispose();
                }
            }
        };
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        searchField.setPreferredSize(new Dimension(120, 26));
        
        // Filter combo
        String[] filterOptions = {"Semua", "To Do", "In Progress", "Done"};
        JComboBox<String> filterCombo = new JComboBox<>(filterOptions);
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        filterCombo.setPreferredSize(new Dimension(90, 26));
        filterCombo.setBackground(Color.WHITE);
        
        // Search icon panel
        JPanel searchIconPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(150, 150, 150));
                g2.setStroke(new BasicStroke(1.5f));
                // Magnifying glass
                g2.drawOval(3, 3, 10, 10);
                g2.drawLine(11, 11, 15, 15);
                g2.dispose();
            }
        };
        searchIconPanel.setOpaque(false);
        searchIconPanel.setPreferredSize(new Dimension(20, 26));
        
        JPanel searchContainer = new JPanel(new BorderLayout(3, 0));
        searchContainer.setOpaque(false);
        searchContainer.add(searchIconPanel, BorderLayout.WEST);
        searchContainer.add(searchField, BorderLayout.CENTER);
        
        searchFilterPanel.add(searchContainer, BorderLayout.CENTER);
        searchFilterPanel.add(filterCombo, BorderLayout.EAST);
        
        // Add listeners for search and filter
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applyFilter(quadrantNum); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyFilter(quadrantNum); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyFilter(quadrantNum); }
        });
        
        filterCombo.addActionListener(e -> applyFilter(quadrantNum));

        // JList untuk tugas
        JList<Task> taskList = new JList<>(model);
        taskList.setCellRenderer(new TaskListCellRenderer());
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFixedCellHeight(55);
        
        // Double click untuk edit
        taskList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    Task selectedTask = taskList.getSelectedValue();
                    if (selectedTask != null) {
                        showEditDialog(selectedTask);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 5));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        // Custom minimalist scrollbar
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setPreferredSize(new Dimension(14, 0));
        verticalBar.setUnitIncrement(16);
        verticalBar.setUI(new MinimalistScrollBarUI(color));
        
        // Top panel untuk header + search/filter
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchFilterPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Add inner panel to outer panel
        outerPanel.add(panel, BorderLayout.CENTER);

        // Simpan referensi ke outer panel
        outerPanel.putClientProperty("taskList", taskList);
        outerPanel.putClientProperty("searchField", searchField);
        outerPanel.putClientProperty("filterCombo", filterCombo);

        return outerPanel;
    }
    
    private void applyFilter(int quadrantNum) {
        DefaultListModel<Task> model;
        List<Task> originalTasks;
        JTextField searchField;
        JComboBox<String> filterCombo;
        
        switch (quadrantNum) {
            case 1:
                model = quadrant1Model;
                originalTasks = originalQ1Tasks;
                searchField = search1Field;
                filterCombo = filter1Combo;
                break;
            case 2:
                model = quadrant2Model;
                originalTasks = originalQ2Tasks;
                searchField = search2Field;
                filterCombo = filter2Combo;
                break;
            case 3:
                model = quadrant3Model;
                originalTasks = originalQ3Tasks;
                searchField = search3Field;
                filterCombo = filter3Combo;
                break;
            case 4:
                model = quadrant4Model;
                originalTasks = originalQ4Tasks;
                searchField = search4Field;
                filterCombo = filter4Combo;
                break;
            default:
                return;
        }
        
        String searchText = searchField.getText().toLowerCase().trim();
        String filterStatus = (String) filterCombo.getSelectedItem();
        
        model.clear();
        
        for (Task task : originalTasks) {
            boolean matchesSearch = searchText.isEmpty() || 
                task.getTitle().toLowerCase().contains(searchText) ||
                (task.getDescription() != null && task.getDescription().toLowerCase().contains(searchText));
            
            boolean matchesFilter = filterStatus.equals("Semua") ||
                (filterStatus.equals("To Do") && task.getStatus() == TaskStatus.TODO) ||
                (filterStatus.equals("In Progress") && task.getStatus() == TaskStatus.IN_PROGRESS) ||
                (filterStatus.equals("Done") && task.getStatus() == TaskStatus.DONE);
            
            if (matchesSearch && matchesFilter) {
                model.addElement(task);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private JList<Task> getListFromPanel(JPanel panel) {
        return (JList<Task>) panel.getClientProperty("taskList");
    }
    
    private JTextField getSearchFieldFromPanel(JPanel panel) {
        return (JTextField) panel.getClientProperty("searchField");
    }
    
    @SuppressWarnings("unchecked")
    private JComboBox<String> getFilterComboFromPanel(JPanel panel) {
        return (JComboBox<String>) panel.getClientProperty("filterCombo");
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(new Color(240, 240, 240));

        JButton addButton = createStyledButton("Tambah Tugas", new Color(46, 204, 113), "add");
        JButton editButton = createStyledButton("Edit Tugas", new Color(52, 152, 219), "edit");
        JButton deleteButton = createStyledButton("Hapus Tugas", new Color(231, 76, 60), "delete");
        JButton refreshButton = createStyledButton("Refresh", new Color(155, 89, 182), "refresh");

        addButton.addActionListener(e -> showAddDialog());
        editButton.addActionListener(e -> editSelectedTask());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        refreshButton.addActionListener(e -> loadTasks());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        return buttonPanel;
    }

    private JButton createStyledButton(String text, Color bgColor, String iconType) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(getBackground().darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(getBackground().brighter());
                } else {
                    g2.setColor(getBackground());
                }
                
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.dispose();
                
                super.paintComponent(g);
            }
            
            @Override
            protected void paintBorder(Graphics g) {
                // No border painting - we have rounded corners
            }
        };
        
        // Set custom icon based on type
        button.setIcon(createButtonIcon(iconType, Color.WHITE));
        button.setIconTextGap(8);
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private Icon createButtonIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                switch (type) {
                    case "add":
                        // Plus icon dengan lingkaran
                        g2.drawOval(x + 1, y + 1, 14, 14);
                        g2.drawLine(x + 8, y + 4, x + 8, y + 12);
                        g2.drawLine(x + 4, y + 8, x + 12, y + 8);
                        break;
                    case "edit":
                        // Pencil icon
                        g2.drawLine(x + 2, y + 14, x + 6, y + 10);
                        g2.drawLine(x + 6, y + 10, x + 14, y + 2);
                        g2.drawLine(x + 14, y + 2, x + 14, y + 5);
                        g2.drawLine(x + 14, y + 5, x + 9, y + 10);
                        g2.fillPolygon(new int[]{x + 2, x + 5, x + 6}, new int[]{y + 14, y + 14, y + 11}, 3);
                        break;
                    case "delete":
                        // Trash icon
                        g2.drawLine(x + 3, y + 4, x + 13, y + 4);
                        g2.drawLine(x + 6, y + 2, x + 10, y + 2);
                        g2.drawRoundRect(x + 4, y + 4, 8, 10, 2, 2);
                        g2.drawLine(x + 6, y + 7, x + 6, y + 11);
                        g2.drawLine(x + 8, y + 7, x + 8, y + 11);
                        g2.drawLine(x + 10, y + 7, x + 10, y + 11);
                        break;
                    case "refresh":
                        // Circular refresh arrow
                        g2.drawArc(x + 2, y + 2, 12, 12, 45, 270);
                        g2.fillPolygon(new int[]{x + 11, x + 15, x + 11}, new int[]{y + 2, y + 5, y + 8}, 3);
                        break;
                }
                
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() {
                return 16;
            }
            
            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    private void loadTasks() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Clear semua model
                quadrant1Model.clear();
                quadrant2Model.clear();
                quadrant3Model.clear();
                quadrant4Model.clear();

                // Load tasks untuk setiap kuadran
                List<Task> q1Tasks = taskService.getQuadrant1Tasks();
                List<Task> q2Tasks = taskService.getQuadrant2Tasks();
                List<Task> q3Tasks = taskService.getQuadrant3Tasks();
                List<Task> q4Tasks = taskService.getQuadrant4Tasks();
                
                // Simpan original tasks untuk filtering
                originalQ1Tasks = new ArrayList<>(q1Tasks);
                originalQ2Tasks = new ArrayList<>(q2Tasks);
                originalQ3Tasks = new ArrayList<>(q3Tasks);
                originalQ4Tasks = new ArrayList<>(q4Tasks);

                for (Task task : q1Tasks) quadrant1Model.addElement(task);
                for (Task task : q2Tasks) quadrant2Model.addElement(task);
                for (Task task : q3Tasks) quadrant3Model.addElement(task);
                for (Task task : q4Tasks) quadrant4Model.addElement(task);
                
                // Reset search dan filter
                if (search1Field != null) {
                    search1Field.setText("");
                    filter1Combo.setSelectedIndex(0);
                }
                if (search2Field != null) {
                    search2Field.setText("");
                    filter2Combo.setSelectedIndex(0);
                }
                if (search3Field != null) {
                    search3Field.setText("");
                    filter3Combo.setSelectedIndex(0);
                }
                if (search4Field != null) {
                    search4Field.setText("");
                    filter4Combo.setSelectedIndex(0);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Gagal memuat tugas: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }

    private void showAddDialog() {
        TaskDialog dialog = new TaskDialog(this, "Tambah Tugas Baru", null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Task newTask = dialog.getTask();
            try {
                taskService.createTask(newTask);
                loadTasks();
                JOptionPane.showMessageDialog(this,
                    "Tugas berhasil ditambahkan!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Gagal menambahkan tugas: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditDialog(Task task) {
        TaskDialog dialog = new TaskDialog(this, "Edit Tugas", task);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Task updatedTask = dialog.getTask();
            try {
                taskService.updateTask(updatedTask);
                loadTasks();
                JOptionPane.showMessageDialog(this,
                    "Tugas berhasil diupdate!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Gagal mengupdate tugas: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedTask() {
        Task selectedTask = getSelectedTask();
        if (selectedTask != null) {
            showEditDialog(selectedTask);
        } else {
            JOptionPane.showMessageDialog(this,
                "Pilih tugas yang akan diedit terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteSelectedTask() {
        Task selectedTask = getSelectedTask();
        if (selectedTask != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus tugas:\n\"" + selectedTask.getTitle() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    taskService.deleteTask(selectedTask.getId());
                    loadTasks();
                    JOptionPane.showMessageDialog(this,
                        "Tugas berhasil dihapus!",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this,
                        "Gagal menghapus tugas: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Pilih tugas yang akan dihapus terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private Task getSelectedTask() {
        // Cek semua kuadran untuk task yang dipilih
        if (quadrant1List.getSelectedValue() != null) return quadrant1List.getSelectedValue();
        if (quadrant2List.getSelectedValue() != null) return quadrant2List.getSelectedValue();
        if (quadrant3List.getSelectedValue() != null) return quadrant3List.getSelectedValue();
        if (quadrant4List.getSelectedValue() != null) return quadrant4List.getSelectedValue();
        return null;
    }

    /**
     * Minimalist scrollbar UI - modern dengan rounded corners dan tombol panah
     */
    private static class MinimalistScrollBarUI extends BasicScrollBarUI {
        private Color barColor;
        
        public MinimalistScrollBarUI(Color accentColor) {
            this.barColor = accentColor;
        }
        
        @Override
        protected void configureScrollBarColors() {
            this.trackColor = new Color(240, 240, 240);
        }
        
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createArrowButton(orientation);
        }
        
        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createArrowButton(orientation);
        }
        
        private JButton createArrowButton(final int orientation) {
            JButton button = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Background
                    if (getModel().isPressed()) {
                        g2.setColor(barColor);
                    } else if (getModel().isRollover()) {
                        g2.setColor(new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 100));
                    } else {
                        g2.setColor(new Color(230, 230, 230));
                    }
                    g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 6, 6);
                    
                    // Arrow
                    g2.setColor(getModel().isPressed() ? Color.WHITE : barColor.darker());
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    int size = 3;
                    
                    if (orientation == SwingConstants.NORTH) {
                        // Up arrow
                        g2.drawLine(cx - size, cy + 1, cx, cy - size + 1);
                        g2.drawLine(cx, cy - size + 1, cx + size, cy + 1);
                    } else {
                        // Down arrow
                        g2.drawLine(cx - size, cy - 1, cx, cy + size - 1);
                        g2.drawLine(cx, cy + size - 1, cx + size, cy - 1);
                    }
                    
                    g2.dispose();
                }
            };
            button.setPreferredSize(new Dimension(12, 14));
            button.setMinimumSize(new Dimension(12, 14));
            button.setMaximumSize(new Dimension(12, 14));
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            return button;
        }
        
        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(245, 245, 245));
            g2.fillRoundRect(trackBounds.x + 1, trackBounds.y, trackBounds.width - 2, trackBounds.height, 8, 8);
            g2.dispose();
        }
        
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Warna thumb berdasarkan state
            if (isDragging) {
                g2.setColor(barColor.darker());
            } else if (isThumbRollover()) {
                g2.setColor(barColor);
            } else {
                g2.setColor(new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 180));
            }
            
            // Gambar rounded thumb
            int arc = 10;
            int margin = 2;
            g2.fillRoundRect(thumbBounds.x + margin, thumbBounds.y + 2, 
                thumbBounds.width - margin * 2, thumbBounds.height - 4, arc, arc);
            
            g2.dispose();
        }
    }

    /**
     * Custom cell renderer untuk menampilkan task di JList
     */
    private class TaskListCellRenderer extends JPanel implements ListCellRenderer<Task> {
        private JLabel titleLabel;
        private JLabel descLabel;
        private JLabel statusLabel;
        private JPanel datePanel;
        private JLabel dateLabel;

        public TaskListCellRenderer() {
            setLayout(new BorderLayout(5, 2));
            setBorder(new EmptyBorder(5, 10, 5, 10));

            titleLabel = new JLabel();
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

            descLabel = new JLabel();
            descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            descLabel.setForeground(Color.GRAY);

            statusLabel = new JLabel();
            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));

            // Date panel dengan ikon custom
            datePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
            datePanel.setOpaque(false);
            
            dateLabel = new JLabel();
            dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            dateLabel.setForeground(Color.GRAY);

            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setOpaque(false);
            topPanel.add(titleLabel, BorderLayout.WEST);
            topPanel.add(statusLabel, BorderLayout.EAST);

            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setOpaque(false);
            bottomPanel.add(descLabel, BorderLayout.WEST);
            bottomPanel.add(datePanel, BorderLayout.EAST);

            add(topPanel, BorderLayout.NORTH);
            add(bottomPanel, BorderLayout.SOUTH);
        }
        
        private Icon createCalendarIcon() {
            return new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.GRAY);
                    g2.setStroke(new BasicStroke(1.2f));
                    
                    // Calendar body
                    g2.drawRoundRect(x, y + 2, 10, 8, 2, 2);
                    // Calendar top hooks
                    g2.drawLine(x + 3, y, x + 3, y + 3);
                    g2.drawLine(x + 7, y, x + 7, y + 3);
                    // Calendar line
                    g2.drawLine(x, y + 5, x + 10, y + 5);
                    
                    g2.dispose();
                }
                
                @Override
                public int getIconWidth() { return 12; }
                
                @Override
                public int getIconHeight() { return 12; }
            };
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Task> list, Task task,
                int index, boolean isSelected, boolean cellHasFocus) {
            
            // Clear date panel
            datePanel.removeAll();
            
            if (task != null) {
                titleLabel.setText(task.getTitle());
                
                String desc = task.getDescription();
                if (desc != null && desc.length() > 50) {
                    desc = desc.substring(0, 47) + "...";
                }
                descLabel.setText(desc != null ? desc : "");
                
                TaskStatus status = task.getStatus();
                statusLabel.setText(status != null ? status.getDisplayName() : "TODO");
                
                // Warna status
                if (status == TaskStatus.DONE) {
                    statusLabel.setForeground(new Color(46, 204, 113));
                } else if (status == TaskStatus.IN_PROGRESS) {
                    statusLabel.setForeground(new Color(241, 196, 15));
                } else {
                    statusLabel.setForeground(new Color(52, 152, 219));
                }
                
                LocalDate dueDate = task.getDueDate();
                if (dueDate != null) {
                    JLabel iconLabel = new JLabel(createCalendarIcon());
                    dateLabel.setText(dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    datePanel.add(iconLabel);
                    datePanel.add(dateLabel);
                } else {
                    dateLabel.setText("");
                }
            }

            if (isSelected) {
                setBackground(new Color(200, 220, 255));
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
            }

            return this;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 10, 10);
            g2.dispose();
        }
    }
}
