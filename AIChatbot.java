/*
 AIChatbot.java
 Java Swing-based chatbot with a professional GUI and simple NLP (rule-based + lightweight learning).

 Features:
 - Modern Swing GUI with chat bubbles (left = bot, right = user)
 - Quick-reply buttons placed above the typing area
 - Simple NLP using keyword matching + token-overlap similarity
 - Trainable responses stored in faq.txt
 - Timestamped messages for real chat-like feeling
*/

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class AIChatbot extends JFrame {
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField userInput;
    private JButton sendButton;
    private JPanel quickRepliesPanel;
    private IntentClassifier classifier;
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");

    // Modern color palette
    private final Color PRIMARY = new Color(25, 118, 210);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color BOT_BUBBLE = new Color(236, 239, 241);
    private final Color USER_BUBBLE = new Color(25, 118, 210);
    private final Color BORDER_GRAY = new Color(210, 210, 210);

    public AIChatbot() {
        super("AI Chatbot");
        classifier = new IntentClassifier();
        classifier.loadFaqFromFile("faq.txt");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 580);
        setMinimumSize(new Dimension(520, 420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        setContentPane(root);

        // HEADER
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY.darker(), getWidth(), getHeight(), PRIMARY.brighter());
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(0, 70));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        // JLabel title = new JLabel("🤖 Sumit's AI Chatbot");
        // title.setForeground(Color.WHITE);
        // title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        // header.add(title, BorderLayout.WEST);

        JLabel title = new JLabel("Sumit's AI Chatbot");

        // Load icon and resize
        ImageIcon icon = new ImageIcon("C:/Users/Sumit kumar/OneDrive/Desktop/Intership/CodeAlpha/AIChatbotProject/robot_icon1.png");
        Image img = icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(img));

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);


        JLabel subtitle = new JLabel("Chat with your virtual assistant — train me with new replies!");
        subtitle.setForeground(new Color(220, 230, 255));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        header.add(subtitle, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);

        // CHAT AREA
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(BACKGROUND);
        chatPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scrollPane, BorderLayout.CENTER);

        // BOTTOM PANEL
        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBorder(new EmptyBorder(10, 15, 15, 15));
        bottom.setBackground(BACKGROUND);

        // Quick replies panel (TOP of bottom)
        quickRepliesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        quickRepliesPanel.setBackground(BACKGROUND);
        String[] defaults = {"Hello", "Your skills?", "Show Java projects", "Help with code", "Contact"};
        for (String q : defaults) addQuickReply(q);
        bottom.add(quickRepliesPanel, BorderLayout.NORTH);

        // Input and buttons
        userInput = new JTextField();
        userInput.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        userInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        userInput.setOpaque(true);
        userInput.setBackground(Color.WHITE);
        userInput.setForeground(Color.BLACK);
        userInput.setCaretColor(Color.BLACK);

        // sendButton = new JButton("Send ➤");
        // sendButton.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        // sendButton.setBackground(PRIMARY);
        // sendButton.setForeground(Color.WHITE);
        // sendButton.setFocusPainted(false);
        // sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // sendButton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        // sendButton.setOpaque(true);

        sendButton = new JButton("Send ->");
        sendButton.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        sendButton.setBackground(PRIMARY);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendButton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        sendButton.setContentAreaFilled(true);   // ✅ Ensure background is visible
        sendButton.setOpaque(true);              // ✅ Make sure color paints fully
        sendButton.setBorderPainted(false);      // ✅ Remove gray border

        
        sendButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                sendButton.setBackground(PRIMARY.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                sendButton.setBackground(PRIMARY);
            }
        });


        JPanel inputBar = new JPanel(new BorderLayout(8, 8));
        inputBar.setBackground(BACKGROUND);
        inputBar.add(userInput, BorderLayout.CENTER);
        inputBar.add(sendButton, BorderLayout.EAST);

        // Small control buttons
        // JButton trainBtn = new JButton("Train");
        // JButton clearBtn = new JButton("Clear");
        // styleMiniButton(trainBtn);
        // styleMiniButton(clearBtn);
        // JPanel smallBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        // smallBtns.setBac;kground(BACKGROUND);
        // smallBtns.add(trainBtn);
        // smallBtns.add(clearBtn)

        JButton trainBtn = new JButton("Train");
        JButton clearBtn = new JButton("Clear");
        styleMiniButton(trainBtn);
        styleMiniButton(clearBtn);

        JPanel smallBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        smallBtns.setBackground(BACKGROUND);
        smallBtns.add(trainBtn);
        smallBtns.add(clearBtn);


        JPanel inputWrap = new JPanel(new BorderLayout(6, 6));
        inputWrap.setBackground(BACKGROUND);
        inputWrap.add(smallBtns, BorderLayout.WEST);
        inputWrap.add(inputBar, BorderLayout.CENTER);

        bottom.add(inputWrap, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        // Events
        sendButton.addActionListener(e -> sendUserMessage());
        userInput.addActionListener(e -> sendUserMessage());
        trainBtn.addActionListener(e -> trainFromInput());
        clearBtn.addActionListener(e -> userInput.setText(""));

        addBotMessage("Hi there! I'm your personal chatbot. Try asking something or click a quick reply below.");
        setVisible(true);
    }

    // private void styleMiniButton(JButton b) {
    //     b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    //     b.setBackground(Color.WHITE);
    //     b.setFocusPainted(false);
    //     b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    //     b.setBorder(BorderFactory.createCompoundBorder(
    //             BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
    //             BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    //     b.addMouseListener(new java.awt.event.MouseAdapter() {
    //         public void mouseEntered(java.awt.event.MouseEvent evt) {
    //             b.setBackground(new Color(230, 240, 255));
    //         }

    //         public void mouseExited(java.awt.event.MouseEvent evt) {
    //             b.setBackground(Color.WHITE);
    //         }
    //     });
    // }

    private void styleMiniButton(JButton b) {
    b.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
    b.setBackground(Color.WHITE);
    b.setForeground(PRIMARY);
    b.setFocusPainted(false);
    b.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // Rounded border
    b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY, 1, true),
            BorderFactory.createEmptyBorder(6, 14, 6, 14)
    ));

    // Hover effect: subtle background and shadow-like effect
    b.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            b.setBackground(new Color(220, 235, 255)); // light blue hover
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            b.setBackground(Color.WHITE);
        }
    });
}


    private void addQuickReply(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setBackground(Color.WHITE);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        b.addActionListener(e -> {
            userInput.setText(text);
            userInput.requestFocus();
        });
        quickRepliesPanel.add(b);
    }

    private void sendUserMessage() {
        String text = userInput.getText().trim();
        if (text.isEmpty()) return;
        addUserMessage(text);
        userInput.setText("");
        String reply = classifier.getResponse(text);
        addBotMessage(reply);
    }

    private void trainFromInput() {
        String q = userInput.getText().trim();
        if (q.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Type your question first!", "Train FAQ", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String a = JOptionPane.showInputDialog(this,
                "Enter the bot reply:", "Train FAQ",
                JOptionPane.PLAIN_MESSAGE);
        if (a != null && !a.trim().isEmpty()) {
            classifier.addFaq(q, a.trim());
            classifier.saveFaqToFile("faq.txt");
            JOptionPane.showMessageDialog(this,
                    "✅ Trained and saved to faq.txt", "Train FAQ",
                    JOptionPane.INFORMATION_MESSAGE);
            addQuickReply(q);
            userInput.setText("");
        }
    }

    private void addUserMessage(String text) {
        addMessageBubble(text, true);
    }

    private void addBotMessage(String text) {
        addMessageBubble(text, false);
    }

    private void addMessageBubble(String text, boolean isUser) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(6, 6, 6, 6));

        JTextArea msg = new JTextArea(text);
        msg.setWrapStyleWord(true);
        msg.setLineWrap(true);
        msg.setEditable(false);
        msg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msg.setOpaque(false);

        JPanel bubble = new JPanel(new BorderLayout());
        bubble.add(msg, BorderLayout.CENTER);
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        bubble.setMaximumSize(new Dimension(480, Integer.MAX_VALUE));
        bubble.setOpaque(true);

        if (isUser) {
            bubble.setBackground(USER_BUBBLE);
            msg.setForeground(Color.WHITE);
            wrapper.add(bubble, BorderLayout.EAST);
        } else {
            bubble.setBackground(BOT_BUBBLE);
            msg.setForeground(Color.DARK_GRAY);
            wrapper.add(bubble, BorderLayout.WEST);
        }

        JLabel time = new JLabel(timeFmt.format(new Date()));
        time.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        time.setForeground(isUser ? Color.WHITE : Color.GRAY);
        bubble.add(time, BorderLayout.SOUTH);

        chatPanel.add(wrapper);
        chatPanel.revalidate();
        SwingUtilities.invokeLater(() ->
                scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum()));
    }

    // --- Simple NLP / FAQ Logic ---
    private static class IntentClassifier {
        private java.util.List<FaqPair> faqList = new ArrayList<>();

        public void addFaq(String q, String a) {
            faqList.add(new FaqPair(normalize(q), a));
        }

        public void loadFaqFromFile(String filename) {
            faqList.clear();
            Path p = Paths.get(filename);
            if (!Files.exists(p)) {
                addFaq("hello", "Hello! How can I help you today?");
                addFaq("who are you", "I'm a Java-based AI chatbot created by Sumit.");
                addFaq("project", "I can tell you about Java, Python, and web projects.");
                return;
            }
            try (BufferedReader br = Files.newBufferedReader(p)) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|\\|\\|", 2);
                    if (parts.length == 2) addFaq(parts[0], parts[1]);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public void saveFaqToFile(String filename) {
            try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(filename))) {
                for (FaqPair f : faqList) {
                    bw.write(f.question + "|||" + f.answer);
                    bw.newLine();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public String getResponse(String userText) {
            String nq = normalize(userText);
            for (FaqPair f : faqList) {
                if (nq.equals(f.question) || nq.contains(f.question) || f.question.contains(nq))
                    return f.answer;
            }

            // Token overlap
            String best = null;
            double bestScore = 0;
            Set<String> tokensUser = new HashSet<>(Arrays.asList(nq.split("\\s+")));
            for (FaqPair f : faqList) {
                Set<String> tokensFaq = new HashSet<>(Arrays.asList(f.question.split("\\s+")));
                int common = 0;
                for (String t : tokensUser) if (tokensFaq.contains(t)) common++;
                double score = common / (double) Math.max(tokensFaq.size(), tokensUser.size());
                if (score > bestScore) {
                    bestScore = score;
                    best = f.answer;
                }
            }
            if (bestScore > 0.35) return best;
            return "Sorry, I don't have an answer yet. You can train me using the 'Train' button!";
        }

        private static String normalize(String s) {
            return s.trim().toLowerCase().replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ");
        }

        private static class FaqPair {
            String question, answer;
            FaqPair(String q, String a) {
                question = q;
                answer = a;
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(AIChatbot::new);
    }
}
