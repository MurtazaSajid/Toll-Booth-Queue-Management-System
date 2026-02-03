import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Queue;

public class TollBoothMainFrame extends JFrame {
    private User currentUser;
    private TollBoothLane[] lanes;
    private JPanel[] laneDisplayPanels;
    private JLabel[] queueSizeLabels;
    private JLabel[] revenueLabels;
    private JLabel[] laneTypeLabels;
    private JLabel totalRevenueLabel;
    private JLabel totalVehiclesLabel;
    private JLabel avgWaitTimeLabel;
    private JLabel userLabel;
    private int numberOfLanes = 4;
    private Timer autoProcessTimer;
    private Timer autoAddTimer;
    private boolean autoProcessEnabled = true;
    private boolean autoAddEnabled = true;
    private int autoVehicleCounter = 1;
    private TransactionHistory transactionHistory;

    public TollBoothMainFrame(User user) {
        this.currentUser = user;
        this.transactionHistory = new TransactionHistory();

        setTitle(" Islamabad Expressway Toll Pakistan System " + user.getRole());
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lanes = new TollBoothLane[numberOfLanes];
        laneDisplayPanels = new JPanel[numberOfLanes];
        queueSizeLabels = new JLabel[numberOfLanes];
        revenueLabels = new JLabel[numberOfLanes];
        laneTypeLabels = new JLabel[numberOfLanes];

        lanes[0] = new TollBoothLane(1, "M-Tag Auto");
        lanes[1] = new TollBoothLane(2, "M-Tag Auto");
        lanes[2] = new TollBoothLane(3, "Cash Manual");
        lanes[3] = new TollBoothLane(4, "Cash Manual");

        initComponents();
        startAutoProcessing();
        startAutoAddingVehicles();
    }

    private void startAutoProcessing() {
        autoProcessTimer = new Timer(2000, e -> {
            if (autoProcessEnabled) {
                autoProcessMTagLanes();
            }
        });
        autoProcessTimer.start();
    }

    private void startAutoAddingVehicles() {
        autoAddTimer = new Timer(2000, e -> {
            if (autoAddEnabled) {
                autoAddMTagVehicle();
                int nextDelay = 2000 + (int)(Math.random() * 2000);
                autoAddTimer.setDelay(nextDelay);
            }
        });
        autoAddTimer.start();
    }

    private void autoAddMTagVehicle() {
        String[] types = {"Car", "Truck", "Bus", "Motorcycle"};
        String randomType = types[(int)(Math.random() * types.length)];
        String licensePlate = "AUTO-" + String.format("%04d", autoVehicleCounter++);

        Vehicle vehicle = new Vehicle(licensePlate, randomType, "M-Tag");
        int targetLane = lanes[0].getQueueSize() <= lanes[1].getQueueSize() ? 0 : 1;
        lanes[targetLane].addVehicle(vehicle);

        updateDisplay();
    }

    private void autoProcessMTagLanes() {
        boolean processed = false;

        for (int i = 0; i < 2; i++) {
            if (lanes[i].getQueueSize() > 0) {
                double waitTime = lanes[i].getWaitTime(lanes[i].getVehicleQueue().peek());
                Vehicle vehicle = lanes[i].processVehicle();
                processed = true;

                TransactionRecord record = new TransactionRecord(
                        vehicle, lanes[i].getLaneNumber(), lanes[i].getLaneType(), waitTime
                );
                transactionHistory.addRecord(record);
            }
        }

        if (processed) {
            updateDisplay();
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);
        add(createStatsPanel(), BorderLayout.EAST);

        getContentPane().setBackground(new Color(245, 247, 250));
    }

    private JPanel createHeaderPanel() {
        GradientPanel panel = new GradientPanel(
                new Color(67, 97, 238),
                new Color(76, 201, 240),
                false
        );
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);

        JLabel iconLabel = new JLabel("");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Islamabad Expressway Toll Pakistan System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Automated Queue Management with M-Tag & Cash Services");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        leftPanel.add(iconLabel);
        leftPanel.add(titlePanel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        userLabel = new JLabel(" " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton(" Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutBtn.setForeground(new Color(67, 97, 238));
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setPreferredSize(new Dimension(100, 35));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> logout());

        JButton historyBtn = new JButton(" History");
        historyBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        historyBtn.setForeground(new Color(67, 97, 238));
        historyBtn.setBackground(Color.WHITE);
        historyBtn.setFocusPainted(false);
        historyBtn.setBorderPainted(false);
        historyBtn.setPreferredSize(new Dimension(100, 35));
        historyBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        historyBtn.addActionListener(e -> showHistoryReport());

        rightPanel.add(userLabel);
        rightPanel.add(historyBtn);
        rightPanel.add(logoutBtn);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(1, numberOfLanes, 20, 0));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        for (int i = 0; i < numberOfLanes; i++) {
            panel.add(createLanePanel(i));
        }

        return panel;
    }

    private JPanel createLanePanel(int laneIndex) {
        RoundedPanel lanePanel = new RoundedPanel(Color.WHITE);
        lanePanel.setLayout(new BorderLayout(0, 10));
        lanePanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        String laneType = lanes[laneIndex].getLaneType();
        Color headerColor1 = laneType.contains("M-Tag") ?
                new Color(52, 211, 153) : new Color(251, 146, 60);
        Color headerColor2 = laneType.contains("M-Tag") ?
                new Color(16, 185, 129) : new Color(249, 115, 22);

        GradientPanel headerPanel = new GradientPanel(headerColor1, headerColor2, false);
        headerPanel.setLayout(new BorderLayout(10, 5));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerTop = new JPanel(new BorderLayout());
        headerTop.setOpaque(false);

        JLabel laneLabel = new JLabel("Lane " + lanes[laneIndex].getLaneNumber());
        laneLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        laneLabel.setForeground(Color.WHITE);

        laneTypeLabels[laneIndex] = new JLabel(laneType.contains("M-Tag") ? "⚡" : "");
        laneTypeLabels[laneIndex].setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));

        headerTop.add(laneLabel, BorderLayout.WEST);
        headerTop.add(laneTypeLabels[laneIndex], BorderLayout.EAST);

        JLabel typeLabel = new JLabel(laneType);
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        typeLabel.setForeground(new Color(255, 255, 255, 220));

        queueSizeLabels[laneIndex] = new JLabel("Queue: 0");
        queueSizeLabels[laneIndex].setFont(new Font("Segoe UI", Font.PLAIN, 11));
        queueSizeLabels[laneIndex].setForeground(new Color(255, 255, 255, 200));

        JPanel headerBottom = new JPanel(new BorderLayout());
        headerBottom.setOpaque(false);
        headerBottom.add(typeLabel, BorderLayout.WEST);
        headerBottom.add(queueSizeLabels[laneIndex], BorderLayout.EAST);

        headerPanel.add(headerTop, BorderLayout.NORTH);
        headerPanel.add(headerBottom, BorderLayout.SOUTH);

        laneDisplayPanels[laneIndex] = new JPanel();
        laneDisplayPanels[laneIndex].setLayout(new BoxLayout(laneDisplayPanels[laneIndex], BoxLayout.Y_AXIS));
        laneDisplayPanels[laneIndex].setBackground(new Color(249, 250, 251));

        JScrollPane scrollPane = new JScrollPane(laneDisplayPanels[laneIndex]);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));
        scrollPane.setPreferredSize(new Dimension(280, 400));

        revenueLabels[laneIndex] = new JLabel(" Revenue: Rs.0.00");
        revenueLabels[laneIndex].setFont(new Font("Segoe UI", Font.BOLD, 13));
        revenueLabels[laneIndex].setForeground(new Color(16, 185, 129));
        revenueLabels[laneIndex].setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        lanePanel.add(headerPanel, BorderLayout.NORTH);
        lanePanel.add(scrollPane, BorderLayout.CENTER);
        lanePanel.add(revenueLabels[laneIndex], BorderLayout.SOUTH);

        return lanePanel;
    }

    private JPanel createControlPanel() {
        GradientPanel panel = new GradientPanel(
                new Color(249, 250, 251),
                new Color(243, 244, 246),
                true
        );
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addVehicleBtn = createModernButton(" Add Vehicle", new Color(99, 102, 241), new Color(79, 70, 229));
        JButton processVehicleBtn = createModernButton(" Process Cash", new Color(59, 130, 246), new Color(37, 99, 235));

        JButton toggleAutoAddBtn = createModernButton(" Auto Add: ON", new Color(99, 102, 241), new Color(79, 70, 229));

        JButton toggleAutoBtn = createModernButton(" Auto Process: ON", new Color(16, 185, 129), new Color(5, 150, 105));

        JButton processAllBtn = createModernButton(" Process All", new Color(168, 85, 247), new Color(147, 51, 234));
        JButton clearAllBtn = createModernButton(" Clear All", new Color(239, 68, 68), new Color(220, 38, 38));

        addVehicleBtn.addActionListener(e -> showAddVehicleDialog());
        processVehicleBtn.addActionListener(e -> processCashLaneVehicle());
        processAllBtn.addActionListener(e -> processAllVehicles());

        toggleAutoAddBtn.addActionListener(e -> {
            autoAddEnabled = !autoAddEnabled;
            if (autoAddEnabled) {
                toggleAutoAddBtn.setText(" Auto Add: ON");
                toggleAutoAddBtn.setToolTipText("M-Tag vehicles auto-adding enabled");
            } else {
                toggleAutoAddBtn.setText(" Auto Add: OFF");
                toggleAutoAddBtn.setToolTipText("M-Tag vehicles auto-adding disabled");
            }
        });

        toggleAutoBtn.addActionListener(e -> {
            autoProcessEnabled = !autoProcessEnabled;
            if (autoProcessEnabled) {
                toggleAutoBtn.setText(" Auto Process: ON");
                toggleAutoBtn.setToolTipText("M-Tag lanes auto-processing enabled");
            } else {
                toggleAutoBtn.setText(" Auto Process: OFF");
                toggleAutoBtn.setToolTipText("M-Tag lanes auto-processing disabled");
            }
        });

        clearAllBtn.addActionListener(e -> clearAllQueues());

        panel.add(addVehicleBtn);
        panel.add(toggleAutoAddBtn);
        panel.add(processVehicleBtn);
        panel.add(toggleAutoBtn);
        panel.add(processAllBtn);
        panel.add(clearAllBtn);

        return panel;
    }

    private JButton createModernButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, w, h, 20, 20);
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(160, 50));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createStatsPanel() {
        RoundedPanel panel = new RoundedPanel(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        panel.setPreferredSize(new Dimension(300, 0));

        JLabel statsTitle = new JLabel(" System Results");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statsTitle.setForeground(new Color(31, 41, 55));
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalRevenueLabel = createStatCard("", "Total Revenue", "Rs.0.00", new Color(16, 185, 129));
        totalVehiclesLabel = createStatCard("", "Vehicles Processed", "0", new Color(59, 130, 246));
        avgWaitTimeLabel = createStatCard("", "Avg Wait Time", "0.0s", new Color(168, 85, 247));

        panel.add(statsTitle);
        panel.add(Box.createVerticalStrut(25));
        panel.add(totalRevenueLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(totalVehiclesLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(avgWaitTimeLabel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JLabel createStatCard(String icon, String title, String value, Color accentColor) {
        JPanel container = new JPanel(new BorderLayout(10, 8));
        container.setBackground(new Color(249, 250, 251));
        container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        container.setMaximumSize(new Dimension(260, 95));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(107, 114, 128));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(new Color(31, 41, 55));

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);

        container.add(iconLabel, BorderLayout.WEST);
        container.add(textPanel, BorderLayout.CENTER);

        return valueLabel;
    }

    private void showAddVehicleDialog() {
        JDialog dialog = new JDialog(this, "Add New Vehicle", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        RoundedPanel contentPanel = new RoundedPanel(Color.WHITE);
        contentPanel.setLayout(new BorderLayout(20, 20));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel(" Add New Vehicle");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(31, 41, 55));

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JLabel plateLabel = new JLabel("License Plate");
        plateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JTextField plateField = new JTextField();
        plateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        plateField.setPreferredSize(new Dimension(400, 40));
        plateField.setMaximumSize(new Dimension(400, 40));
        plateField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 2, true),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        JLabel typeLabel = new JLabel("Vehicle Type");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        String[] types = {"Car", "Truck", "Bus", "Motorcycle"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeCombo.setPreferredSize(new Dimension(400, 40));
        typeCombo.setMaximumSize(new Dimension(400, 40));

        JLabel paymentLabel = new JLabel("Payment Method");
        paymentLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        paymentPanel.setOpaque(false);
        paymentPanel.setMaximumSize(new Dimension(400, 40));

        ButtonGroup paymentGroup = new ButtonGroup();
        JRadioButton mTagRadio = new JRadioButton(" M-Tag Auto");
        JRadioButton cashRadio = new JRadioButton(" Cash Manual");

        mTagRadio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cashRadio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mTagRadio.setOpaque(false);
        cashRadio.setOpaque(false);
        mTagRadio.setSelected(true);

        paymentGroup.add(mTagRadio);
        paymentGroup.add(cashRadio);
        paymentPanel.add(mTagRadio);
        paymentPanel.add(cashRadio);

        formPanel.add(plateLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(plateField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(typeLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(typeCombo);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(paymentLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(paymentPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton addBtn = createModernButton("Add Vehicle", new Color(16, 185, 129), new Color(5, 150, 105));
        JButton cancelBtn = createModernButton("Cancel", new Color(156, 163, 175), new Color(107, 114, 128));

        addBtn.setPreferredSize(new Dimension(150, 45));
        cancelBtn.setPreferredSize(new Dimension(150, 45));

        addBtn.addActionListener(e -> {
            String plate = plateField.getText().trim();
            if (plate.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a license plate!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String type = (String) typeCombo.getSelectedItem();
            String paymentMethod = mTagRadio.isSelected() ? "M-Tag" : "Cash";

            Vehicle vehicle = new Vehicle(plate, type, paymentMethod);

            int targetLane = -1;
            if (paymentMethod.equals("M-Tag")) {
                targetLane = lanes[0].getQueueSize() <= lanes[1].getQueueSize() ? 0 : 1;
            } else {
                targetLane = lanes[2].getQueueSize() <= lanes[3].getQueueSize() ? 2 : 3;
            }

            lanes[targetLane].addVehicle(vehicle);
            updateDisplay();

            dialog.dispose();
            JOptionPane.showMessageDialog(this,
                    String.format("Vehicle added to %s Lane %d!\n%s",
                            paymentMethod, lanes[targetLane].getLaneNumber(), vehicle.toString()),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(addBtn);
        buttonPanel.add(cancelBtn);

        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(contentPanel);
        dialog.setVisible(true);
    }

    private void processCashLaneVehicle() {
        int targetLane = -1;
        int maxQueueSize = 0;

        for (int i = 2; i < numberOfLanes; i++) {
            int size = lanes[i].getQueueSize();
            if (size > maxQueueSize) {
                maxQueueSize = size;
                targetLane = i;
            }
        }

        if (targetLane == -1) {
            JOptionPane.showMessageDialog(this,
                    " Cash lanes are empty!\n\nM-Tag lanes process automatically.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        double waitTime = lanes[targetLane].getWaitTime(lanes[targetLane].getVehicleQueue().peek());
        Vehicle processed = lanes[targetLane].processVehicle();

        TransactionRecord record = new TransactionRecord(
                processed, lanes[targetLane].getLaneNumber(), lanes[targetLane].getLaneType(), waitTime
        );
        transactionHistory.addRecord(record);

        updateDisplay();

        JOptionPane.showMessageDialog(this,
                String.format(" Manual Cash Processing - Lane %d\n\n%s",
                        lanes[targetLane].getLaneNumber(), processed.toString()),
                "Vehicle Processed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void processAllVehicles() {
        int totalProcessed = 0;
        for (int i = 0; i < numberOfLanes; i++) {
            while (lanes[i].getQueueSize() > 0) {
                double waitTime = lanes[i].getWaitTime(lanes[i].getVehicleQueue().peek());
                Vehicle vehicle = lanes[i].processVehicle();

                TransactionRecord record = new TransactionRecord(
                        vehicle, lanes[i].getLaneNumber(), lanes[i].getLaneType(), waitTime
                );
                transactionHistory.addRecord(record);

                totalProcessed++;
            }
        }

        updateDisplay();
        JOptionPane.showMessageDialog(this,
                " Successfully processed " + totalProcessed + " vehicles from all lanes!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearAllQueues() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all queues?\nThis action cannot be undone.\n\nNote: Transaction history will be preserved.",
                "Confirm Clear", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            lanes[0] = new TollBoothLane(1, "M-Tag Auto");
            lanes[1] = new TollBoothLane(2, "M-Tag Auto");
            lanes[2] = new TollBoothLane(3, "Cash Manual");
            lanes[3] = new TollBoothLane(4, "Cash Manual");

            updateDisplay();
            JOptionPane.showMessageDialog(this, "All queues have been cleared!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showHistoryReport() {
        JDialog historyDialog = new JDialog(this, "Transaction History Report", true);
        historyDialog.setSize(1100, 700);
        historyDialog.setLocationRelativeTo(this);
        historyDialog.setLayout(new BorderLayout(15, 15));

        GradientPanel headerPanel = new GradientPanel(
                new Color(99, 102, 241),
                new Color(168, 85, 247),
                false
        );
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLabel = new JLabel(" Transaction History Report");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);

        JLabel infoLabel = new JLabel(String.format(
                "Total Transactions: %d  |  Total Revenue: Rs.%.2f",
                transactionHistory.getTotalTransactions(),
                transactionHistory.getTotalRevenue()
        ));
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLabel.setForeground(new Color(255, 255, 255, 200));

        JPanel headerTextPanel = new JPanel();
        headerTextPanel.setOpaque(false);
        headerTextPanel.setLayout(new BoxLayout(headerTextPanel, BoxLayout.Y_AXIS));
        headerTextPanel.add(titleLabel);
        headerTextPanel.add(Box.createVerticalStrut(5));
        headerTextPanel.add(infoLabel);

        headerPanel.add(headerTextPanel, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel filterLabel = new JLabel("Filter by:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        String[] filterOptions = {"All Transactions", "M-Tag Only", "Cash Only",
                "Lane 1", "Lane 2", "Lane 3", "Lane 4"};
        JComboBox<String> filterCombo = new JComboBox<>(filterOptions);
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterCombo.setPreferredSize(new Dimension(180, 35));

        filterPanel.add(filterLabel);
        filterPanel.add(filterCombo);
        filterPanel.add(Box.createHorizontalStrut(20));

        String[] columnNames = {"Time", "License Plate", "Vehicle Type", "Payment",
                "Lane", "Lane Type", "Wait Time", "Toll Tax"};

        JTable historyTable = new JTable() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyTable.setRowHeight(35);
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTable.getTableHeader().setBackground(new Color(243, 244, 246));
        historyTable.getTableHeader().setForeground(new Color(31, 41, 55));
        historyTable.setSelectionBackground(new Color(219, 234, 254));
        historyTable.setSelectionForeground(new Color(31, 41, 55));
        historyTable.setShowGrid(true);
        historyTable.setGridColor(new Color(229, 231, 235));

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        Runnable updateTable = () -> {
            String selected = (String) filterCombo.getSelectedItem();
            java.util.LinkedList<TransactionRecord> records;

            if (selected.equals("M-Tag Only")) {
                records = transactionHistory.getRecordsByPaymentMethod("M-Tag");
            } else if (selected.equals("Cash Only")) {
                records = transactionHistory.getRecordsByPaymentMethod("Cash");
            } else if (selected.startsWith("Lane ")) {
                int lane = Integer.parseInt(selected.substring(5));
                records = transactionHistory.getRecordsByLane(lane);
            } else {
                records = transactionHistory.getAllRecords();
            }

            Object[][] data = new Object[records.size()][8];
            int i = 0;
            for (TransactionRecord record : records) {
                data[i][0] = record.getFormattedTime();
                data[i][1] = record.getLicensePlate();
                data[i][2] = record.getVehicleType();
                data[i][3] = record.getPaymentMethod();
                data[i][4] = "Lane " + record.getLaneNumber();
                data[i][5] = record.getLaneType();
                data[i][6] = String.format("%.1fs", record.getWaitTime());
                data[i][7] = String.format("Rs.%.2f", record.getTollFee());
                i++;
            }

            historyTable.setModel(new javax.swing.table.DefaultTableModel(data, columnNames));
        };

        updateTable.run();
        filterCombo.addActionListener(e -> updateTable.run());

        RoundedPanel summaryPanel = new RoundedPanel(new Color(249, 250, 251));
        summaryPanel.setLayout(new GridLayout(1, 4, 15, 0));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        int mTagCount = transactionHistory.getRecordsByPaymentMethod("M-Tag").size();
        int cashCount = transactionHistory.getRecordsByPaymentMethod("Cash").size();

        summaryPanel.add(createSummaryCard(" M-Tag", mTagCount + " vehicles", new Color(16, 185, 129)));
        summaryPanel.add(createSummaryCard(" Cash", cashCount + " vehicles", new Color(251, 146, 60)));
        summaryPanel.add(createSummaryCard(" Total",
                transactionHistory.getTotalTransactions() + " vehicles", new Color(99, 102, 241)));
        summaryPanel.add(createSummaryCard(" Revenue",
                String.format("Rs.%.2f", transactionHistory.getTotalRevenue()), new Color(168, 85, 247)));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        buttonPanel.setBackground(Color.WHITE);

        JButton closeBtn = createModernButton("Close", new Color(107, 114, 128), new Color(75, 85, 99));
        closeBtn.setPreferredSize(new Dimension(150, 45));
        closeBtn.addActionListener(e -> historyDialog.dispose());

        buttonPanel.add(closeBtn);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);

        historyDialog.add(headerPanel, BorderLayout.NORTH);
        historyDialog.add(mainPanel, BorderLayout.CENTER);
        historyDialog.add(buttonPanel, BorderLayout.SOUTH);

        historyDialog.setVisible(true);
    }

    private JPanel createSummaryCard(String title, String value, Color color) {
        RoundedPanel card = new RoundedPanel(Color.WHITE);
        card.setLayout(new BorderLayout(10, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(new Color(31, 41, 55));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(valueLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private void updateDisplay() {
        double totalRevenue = 0;
        int totalVehicles = 0;
        double totalAvgWaitTime = 0;

        for (int i = 0; i < numberOfLanes; i++) {
            laneDisplayPanels[i].removeAll();

            Queue<Vehicle> queue = lanes[i].getVehicleQueue();
            int position = 1;

            for (Vehicle vehicle : queue) {
                JPanel vehicleCard = new JPanel(new BorderLayout(10, 5));
                vehicleCard.setBackground(Color.WHITE);
                vehicleCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
                vehicleCard.setMaximumSize(new Dimension(260, 70));

                JLabel posLabel = new JLabel(String.valueOf(position++));
                posLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                posLabel.setForeground(new Color(107, 114, 128));

                JPanel infoPanel = new JPanel();
                infoPanel.setOpaque(false);
                infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

                JLabel plateLabel = new JLabel(vehicle.getLicensePlate());
                plateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                plateLabel.setForeground(new Color(31, 41, 55));

                JLabel detailLabel = new JLabel(String.format("%s • Rs.%.2f",
                        vehicle.getType(), vehicle.getTollFee()));
                detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                detailLabel.setForeground(new Color(107, 114, 128));

                infoPanel.add(plateLabel);
                infoPanel.add(detailLabel);

                String paymentIcon = vehicle.getPaymentMethod().equals("M-Tag") ? "⚡" : "";
                JLabel paymentLabel = new JLabel(paymentIcon);
                paymentLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

                vehicleCard.add(posLabel, BorderLayout.WEST);
                vehicleCard.add(infoPanel, BorderLayout.CENTER);
                vehicleCard.add(paymentLabel, BorderLayout.EAST);

                laneDisplayPanels[i].add(vehicleCard);
                laneDisplayPanels[i].add(Box.createVerticalStrut(8));
            }

            laneDisplayPanels[i].revalidate();
            laneDisplayPanels[i].repaint();

            queueSizeLabels[i].setText("Queue: " + lanes[i].getQueueSize());
            revenueLabels[i].setText(String.format(" Revenue: Rs.%.2f", lanes[i].getTotalRevenue()));

            totalRevenue += lanes[i].getTotalRevenue();
            totalVehicles += lanes[i].getProcessedCount();
            totalAvgWaitTime += lanes[i].getAverageWaitingTime();
        }

        totalRevenueLabel.setText(String.format("Rs.%.2f", totalRevenue));
        totalVehiclesLabel.setText(String.valueOf(totalVehicles));
        avgWaitTimeLabel.setText(String.format("%.1fs",
                numberOfLanes > 0 ? totalAvgWaitTime / numberOfLanes : 0));
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (autoProcessTimer != null) {
                autoProcessTimer.stop();
            }
            if (autoAddTimer != null) {
                autoAddTimer.stop();
            }

            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }

    @Override
    public void dispose() {
        if (autoProcessTimer != null) {
            autoProcessTimer.stop();
        }
        if (autoAddTimer != null) {
            autoAddTimer.stop();
        }
        super.dispose();
    }
}