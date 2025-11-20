import jade.core.Agent;
import jade.core.AID;
import jade.lang.acl.ACLMessage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AgentUser extends Agent {

    private JTextField fieldA;
    private JTextField fieldB;
    private JComboBox<String> operatorBox;
    private JLabel resultLabel;

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " started.");
        SwingUtilities.invokeLater(this::createUI);
    }

    private void createUI() {

        JFrame frame = new JFrame("Intelligent Calculator");
        frame.setSize(480, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        Font fontTitle = new Font("Arial", Font.BOLD, 28);
        Font fontLabel = new Font("Arial", Font.BOLD, 16);
        Font fontInput = new Font("Arial", Font.PLAIN, 18);
        Font fontResult = new Font("Arial", Font.BOLD, 20);

        Color primary = new Color(0, 150, 136);
        Color background = new Color(240, 240, 240);
        Color textBackground = Color.WHITE;

        frame.setLayout(new BorderLayout(15, 15));
        frame.getContentPane().setBackground(background);
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(background);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 5, 20));

        JLabel title = new JLabel("Intelligent Calculator", SwingConstants.CENTER);
        title.setFont(fontTitle);
        title.setForeground(primary);
        headerPanel.add(title, BorderLayout.NORTH);

        resultLabel = new JLabel("Result : Awaiting calculation...", SwingConstants.CENTER);
        resultLabel.setFont(fontResult);
        resultLabel.setForeground(new Color(50, 50, 50)); // Darker gray for result
        resultLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        headerPanel.add(resultLabel, BorderLayout.CENTER);

        frame.add(headerPanel, BorderLayout.NORTH);


        JPanel center = new JPanel(new GridBagLayout());
        center.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));
        center.setBackground(textBackground);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Runnable styleTextFields = () -> {
            fieldA.setFont(fontInput);
            fieldA.setHorizontalAlignment(JTextField.CENTER);
            fieldA.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primary, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            fieldB.setFont(fontInput);
            fieldB.setHorizontalAlignment(JTextField.CENTER);
            fieldB.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primary, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        };


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        JLabel labelA = new JLabel("First Number:", SwingConstants.RIGHT);
        labelA.setFont(fontLabel);
        center.add(labelA, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        fieldA = new JTextField();
        center.add(fieldA, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        JLabel labelB = new JLabel("Second Number:", SwingConstants.RIGHT);
        labelB.setFont(fontLabel);
        center.add(labelB, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        fieldB = new JTextField();
        center.add(fieldB, gbc);

        styleTextFields.run();

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        JLabel labelOp = new JLabel("Operator:", SwingConstants.RIGHT);
        labelOp.setFont(fontLabel);
        center.add(labelOp, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        operatorBox = new JComboBox<>(new String[]{"+", "-", "*", "/"});
        operatorBox.setFont(fontInput);
        operatorBox.setBackground(textBackground);
        operatorBox.setBorder(BorderFactory.createLineBorder(primary, 1));
        center.add(operatorBox, gbc);

        // 4. Calculate Button
        JButton btn = new JButton("Calculate Result");
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setBackground(primary);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new RoundedBorder(15));

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.ipadx = 50;
        gbc.ipady = 10;
        center.add(btn, gbc);


        frame.add(center, BorderLayout.CENTER);

        frame.setVisible(true);


        btn.addActionListener((ActionEvent e) -> sendCalculation());

        addBehaviour(new jade.core.behaviours.CyclicBehaviour() {
            public void action() {
                ACLMessage message = receive();
                if (message != null) {
                    resultLabel.setText("Result : " + message.getContent());
                } else {
                    block();
                }
            }
        });
    }

    private void sendCalculation() {
        try {
            double a = Double.parseDouble(fieldA.getText());
            double b = Double.parseDouble(fieldB.getText());
            String op = (String) operatorBox.getSelectedItem();

            ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
            msg.addReceiver(new AID("AgentCalcule", AID.ISLOCALNAME));
            msg.setContent(a + ";" + b + ";" + op);
            send(msg);

            resultLabel.setText("Calculating...");
        } catch (Exception ex) {
            resultLabel.setText("Error: invalid input");
        }
    }

    class RoundedBorder implements javax.swing.border.Border {
        private int radius;

        RoundedBorder(int radius) {
            this.radius = radius;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius + 1, this.radius + 1, this.radius + 1, this.radius + 1);
        }

        public boolean isBorderOpaque() {
            return true;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getBackground());
            g2.fillRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.setColor(c.getForeground()); // Use foreground color for the border line if needed
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
}