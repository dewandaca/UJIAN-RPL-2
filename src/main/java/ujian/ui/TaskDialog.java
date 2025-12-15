package ujian.ui;

import ujian.entity.Task;
import ujian.entity.TaskStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;

/**
 * Dialog untuk menambah atau mengedit tugas
 */
public class TaskDialog extends JDialog {

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JCheckBox urgentCheckBox;
    private JCheckBox importantCheckBox;
    private JTextField dueDateField;
    private JComboBox<TaskStatus> statusComboBox;
    
    private boolean confirmed = false;
    private Task task;

    public TaskDialog(JFrame parent, String title, Task existingTask) {
        super(parent, title, true);
        this.task = existingTask != null ? existingTask : new Task();
        initializeUI();
        if (existingTask != null) {
            populateFields(existingTask);
        }
    }

    private void initializeUI() {
        setSize(500, 450);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(250, 250, 250));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(250, 250, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Judul
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(createLabel("Judul *:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        titleField = new JTextField(25);
        titleField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(titleField, gbc);

        // Deskripsi
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createLabel("Deskripsi:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        descriptionArea = new JTextArea(4, 25);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        formPanel.add(descScrollPane, gbc);

        // Tingkat Urgensi & Kepentingan
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(createLabel("Klasifikasi:"), gbc);
        
        gbc.gridx = 1;
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        checkPanel.setBackground(new Color(250, 250, 250));
        
        urgentCheckBox = new JCheckBox("Urgent (Mendesak)");
        urgentCheckBox.setFont(new Font("Arial", Font.PLAIN, 13));
        urgentCheckBox.setBackground(new Color(250, 250, 250));
        
        importantCheckBox = new JCheckBox("Important (Penting)");
        importantCheckBox.setFont(new Font("Arial", Font.PLAIN, 13));
        importantCheckBox.setBackground(new Color(250, 250, 250));
        
        checkPanel.add(urgentCheckBox);
        checkPanel.add(importantCheckBox);
        formPanel.add(checkPanel, gbc);

        // Kuadran preview
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Kuadran:"), gbc);
        
        gbc.gridx = 1;
        JLabel quadrantPreviewLabel = new JLabel("Kuadran 4: HAPUS/ABAIKAN");
        quadrantPreviewLabel.setFont(new Font("Arial", Font.BOLD, 13));
        quadrantPreviewLabel.setForeground(new Color(52, 73, 94));
        formPanel.add(quadrantPreviewLabel, gbc);

        // Update kuadran preview saat checkbox berubah
        urgentCheckBox.addActionListener(e -> updateQuadrantPreview(quadrantPreviewLabel));
        importantCheckBox.addActionListener(e -> updateQuadrantPreview(quadrantPreviewLabel));

        // Tanggal Jatuh Tempo dengan Date Picker
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Batas Waktu:"), gbc);
        
        gbc.gridx = 1;
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.setBackground(new Color(250, 250, 250));
        dueDateField = new JTextField(12);
        dueDateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dueDateField.setToolTipText("Format: dd/MM/yyyy (contoh: 25/12/2024)");
        
        // Tombol kalender
        JButton calendarButton = createCalendarButton();
        calendarButton.addActionListener(e -> showDatePicker());
        
        datePanel.add(dueDateField);
        datePanel.add(calendarButton);
        datePanel.add(new JLabel("  (dd/MM/yyyy)"));
        formPanel.add(datePanel, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createLabel("Status:"), gbc);
        
        gbc.gridx = 1;
        statusComboBox = new JComboBox<>(TaskStatus.values());
        statusComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        statusComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TaskStatus) {
                    setText(((TaskStatus) value).getDisplayName());
                }
                return this;
            }
        });
        formPanel.add(statusComboBox, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(250, 250, 250));

        JButton cancelButton = createStyledButton("Batal", new Color(231, 76, 60), "cancel");
        JButton saveButton = createStyledButton("Simpan", new Color(46, 204, 113), "save");

        saveButton.addActionListener(e -> saveTask());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }
    
    private JButton createCalendarButton() {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(52, 152, 219).darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(52, 152, 219).brighter());
                } else {
                    g2.setColor(new Color(52, 152, 219));
                }
                
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                
                // Draw calendar icon
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                // Calendar body
                g2.drawRoundRect(6, 8, 16, 14, 2, 2);
                // Calendar top
                g2.drawLine(9, 5, 9, 10);
                g2.drawLine(19, 5, 19, 10);
                // Calendar lines
                g2.drawLine(6, 13, 22, 13);
                // Calendar dots (dates)
                g2.fillRect(9, 16, 2, 2);
                g2.fillRect(13, 16, 2, 2);
                g2.fillRect(17, 16, 2, 2);
                
                g2.dispose();
            }
        };
        button.setPreferredSize(new Dimension(28, 28));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText("Pilih tanggal dari kalender");
        return button;
    }
    
    private void showDatePicker() {
        JDialog dateDialog = new JDialog(this, "Pilih Tanggal", true);
        dateDialog.setSize(300, 320);
        dateDialog.setLocationRelativeTo(this);
        dateDialog.setResizable(false);
        
        JPanel calendarPanel = new JPanel(new BorderLayout(5, 5));
        calendarPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        calendarPanel.setBackground(Color.WHITE);
        
        // Get current date or date from field
        LocalDate currentDate;
        try {
            String dateStr = dueDateField.getText().trim();
            if (!dateStr.isEmpty()) {
                currentDate = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } else {
                currentDate = LocalDate.now();
            }
        } catch (Exception e) {
            currentDate = LocalDate.now();
        }
        
        final int[] currentYear = {currentDate.getYear()};
        final int[] currentMonth = {currentDate.getMonthValue()};
        
        // Header with month/year navigation
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 73, 94));
        headerPanel.setBorder(new EmptyBorder(8, 10, 8, 10));
        
        JButton prevButton = createNavButton("\u25C0"); // Left arrow
        JButton nextButton = createNavButton("\u25B6"); // Right arrow
        JLabel monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        monthYearLabel.setForeground(Color.WHITE);
        
        headerPanel.add(prevButton, BorderLayout.WEST);
        headerPanel.add(monthYearLabel, BorderLayout.CENTER);
        headerPanel.add(nextButton, BorderLayout.EAST);
        
        // Days panel
        JPanel daysPanel = new JPanel(new GridLayout(7, 7, 2, 2));
        daysPanel.setBackground(Color.WHITE);
        
        // Day labels
        String[] dayNames = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
        for (String day : dayNames) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
            dayLabel.setForeground(new Color(52, 73, 94));
            daysPanel.add(dayLabel);
        }
        
        // Populate calendar
        Runnable updateCalendar = () -> {
            // Remove old day buttons
            Component[] components = daysPanel.getComponents();
            for (int i = components.length - 1; i >= 7; i--) {
                daysPanel.remove(i);
            }
            
            YearMonth yearMonth = YearMonth.of(currentYear[0], currentMonth[0]);
            monthYearLabel.setText(getMonthName(currentMonth[0]) + " " + currentYear[0]);
            
            LocalDate firstDay = yearMonth.atDay(1);
            int startDay = firstDay.getDayOfWeek().getValue() % 7; // Sunday = 0
            int daysInMonth = yearMonth.lengthOfMonth();
            
            // Empty cells before first day
            for (int i = 0; i < startDay; i++) {
                daysPanel.add(new JLabel(""));
            }
            
            // Day buttons
            for (int day = 1; day <= daysInMonth; day++) {
                final int d = day;
                final String dayText = String.valueOf(day);
                JButton dayBtn = new JButton(dayText) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        
                        // Draw background
                        if (getModel().isPressed()) {
                            g2.setColor(new Color(46, 204, 113));
                        } else if (getModel().isRollover()) {
                            g2.setColor(new Color(200, 230, 255));
                        } else {
                            g2.setColor(getBackground());
                        }
                        g2.fill(new RoundRectangle2D.Float(2, 2, getWidth()-4, getHeight()-4, 8, 8));
                        
                        // Draw text manually
                        g2.setColor(getForeground());
                        g2.setFont(getFont());
                        FontMetrics fm = g2.getFontMetrics();
                        int textX = (getWidth() - fm.stringWidth(dayText)) / 2;
                        int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                        g2.drawString(dayText, textX, textY);
                        
                        g2.dispose();
                    }
                };
                dayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                dayBtn.setForeground(new Color(52, 73, 94));
                dayBtn.setFocusPainted(false);
                dayBtn.setBorderPainted(false);
                dayBtn.setContentAreaFilled(false);
                dayBtn.setOpaque(false);
                dayBtn.setBackground(Color.WHITE);
                dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
                // Check if this is today
                LocalDate today = LocalDate.now();
                if (d == today.getDayOfMonth() && currentMonth[0] == today.getMonthValue() 
                        && currentYear[0] == today.getYear()) {
                    dayBtn.setBackground(new Color(230, 240, 255));
                    dayBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                }
                
                dayBtn.addActionListener(e -> {
                    LocalDate selectedDate = LocalDate.of(currentYear[0], currentMonth[0], d);
                    dueDateField.setText(selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    dateDialog.dispose();
                });
                
                daysPanel.add(dayBtn);
            }
            
            // Fill remaining cells
            int totalCells = startDay + daysInMonth;
            int remaining = (7 - (totalCells % 7)) % 7;
            for (int i = 0; i < remaining; i++) {
                daysPanel.add(new JLabel(""));
            }
            
            daysPanel.revalidate();
            daysPanel.repaint();
        };
        
        updateCalendar.run();
        
        prevButton.addActionListener(e -> {
            currentMonth[0]--;
            if (currentMonth[0] < 1) {
                currentMonth[0] = 12;
                currentYear[0]--;
            }
            updateCalendar.run();
        });
        
        nextButton.addActionListener(e -> {
            currentMonth[0]++;
            if (currentMonth[0] > 12) {
                currentMonth[0] = 1;
                currentYear[0]++;
            }
            updateCalendar.run();
        });
        
        // Today button
        JButton todayButton = new JButton("Hari Ini") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(52, 152, 219).darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(52, 152, 219).brighter());
                } else {
                    g2.setColor(new Color(52, 152, 219));
                }
                
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        todayButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        todayButton.setForeground(Color.WHITE);
        todayButton.setFocusPainted(false);
        todayButton.setBorderPainted(false);
        todayButton.setContentAreaFilled(false);
        todayButton.setOpaque(false);
        todayButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        todayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        todayButton.addActionListener(e -> {
            dueDateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            dateDialog.dispose();
        });
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(todayButton);
        
        calendarPanel.add(headerPanel, BorderLayout.NORTH);
        calendarPanel.add(daysPanel, BorderLayout.CENTER);
        calendarPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        dateDialog.setContentPane(calendarPanel);
        dateDialog.setVisible(true);
    }
    
    private JButton createNavButton(String text) {
        final String btnText = text;
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Draw hover background
                if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 50));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                }
                
                // Draw arrow icon
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                
                if (btnText.equals("\u25C0")) { // Left arrow
                    g2.drawLine(cx + 4, cy - 6, cx - 4, cy);
                    g2.drawLine(cx - 4, cy, cx + 4, cy + 6);
                } else { // Right arrow
                    g2.drawLine(cx - 4, cy - 6, cx + 4, cy);
                    g2.drawLine(cx + 4, cy, cx - 4, cy + 6);
                }
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(35, 25));
        return button;
    }
    
    private String getMonthName(int month) {
        String[] months = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
                          "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
        return months[month - 1];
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
                
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
                
                super.paintComponent(g);
            }
            
            @Override
            protected void paintBorder(Graphics g) {
                // No border
            }
        };
        
        button.setIcon(createDialogButtonIcon(iconType, Color.WHITE));
        button.setIconTextGap(8);
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private Icon createDialogButtonIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                switch (type) {
                    case "save":
                        // Floppy disk / checkmark icon
                        g2.drawLine(x + 3, y + 8, x + 7, y + 12);
                        g2.drawLine(x + 7, y + 12, x + 13, y + 4);
                        break;
                    case "cancel":
                        // X icon
                        g2.drawLine(x + 3, y + 3, x + 13, y + 13);
                        g2.drawLine(x + 13, y + 3, x + 3, y + 13);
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

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(52, 73, 94));
        return label;
    }

    private void updateQuadrantPreview(JLabel label) {
        boolean urgent = urgentCheckBox.isSelected();
        boolean important = importantCheckBox.isSelected();
        
        String quadrantText;
        Color color;
        
        if (urgent && important) {
            quadrantText = "Kuadran 1: LAKUKAN";
            color = new Color(192, 57, 43);
        } else if (!urgent && important) {
            quadrantText = "Kuadran 2: JADWALKAN";
            color = new Color(41, 128, 185);
        } else if (urgent && !important) {
            quadrantText = "Kuadran 3: DELEGASIKAN";
            color = new Color(230, 126, 34);
        } else {
            quadrantText = "Kuadran 4: HAPUS/ABAIKAN";
            color = new Color(127, 140, 141);
        }
        
        label.setText(quadrantText);
        label.setForeground(color);
    }

    private void populateFields(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        urgentCheckBox.setSelected(task.getIsUrgent() != null && task.getIsUrgent());
        importantCheckBox.setSelected(task.getIsImportant() != null && task.getIsImportant());
        
        if (task.getDueDate() != null) {
            dueDateField.setText(task.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        
        if (task.getStatus() != null) {
            statusComboBox.setSelectedItem(task.getStatus());
        }
    }

    private void saveTask() {
        // Validasi
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Judul tugas tidak boleh kosong!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE);
            titleField.requestFocus();
            return;
        }

        // Set nilai ke task
        task.setTitle(title);
        task.setDescription(descriptionArea.getText().trim());
        task.setIsUrgent(urgentCheckBox.isSelected());
        task.setIsImportant(importantCheckBox.isSelected());
        task.setStatus((TaskStatus) statusComboBox.getSelectedItem());

        // Parse tanggal
        String dateStr = dueDateField.getText().trim();
        if (!dateStr.isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                task.setDueDate(date);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this,
                    "Format tanggal tidak valid! Gunakan format dd/MM/yyyy",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
                dueDateField.requestFocus();
                return;
            }
        } else {
            task.setDueDate(null);
        }

        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Task getTask() {
        return task;
    }
}
