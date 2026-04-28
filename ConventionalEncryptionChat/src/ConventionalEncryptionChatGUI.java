import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ConventionalEncryptionChatGUI extends JFrame {

    private JComboBox<String> cipherBox;
    private JTextField keyField;
    private JTextArea messageArea, outputArea, historyArea;
    private ArrayList<String> history = new ArrayList<>();

    public ConventionalEncryptionChatGUI() {
        setTitle("Conventional Encryption Chat Program");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        Font titleFont = new Font("Arial", Font.BOLD, 26);
        Font labelFont = new Font("Arial", Font.BOLD, 16);
        Font textFont = new Font("Arial", Font.PLAIN, 16);
        Font buttonFont = new Font("Arial", Font.BOLD, 15);

        JLabel title = new JLabel("CONVENTIONAL ENCRYPTION CHAT PROGRAM", JLabel.CENTER);
        title.setFont(titleFont);
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        cipherBox = new JComboBox<>(new String[]{
                "Caesar Cipher",
                "Vigenere Cipher",
                "Rail Fence Cipher"
        });
        cipherBox.setFont(textFont);

        keyField = new JTextField();
        keyField.setFont(textFont);

        messageArea = new JTextArea(5, 40);
        messageArea.setFont(textFont);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        outputArea = new JTextArea(9, 40);
        outputArea.setFont(textFont);
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        historyArea = new JTextArea(10, 40);
        historyArea.setFont(textFont);
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);

        JButton encryptButton = new JButton("Encrypt and Send Message");
        JButton clearButton = new JButton("Clear Fields");
        JButton clearHistoryButton = new JButton("Clear Chat History");

        encryptButton.setFont(buttonFont);
        clearButton.setFont(buttonFont);
        clearHistoryButton.setFont(buttonFont);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 35, 15, 35));

        JPanel settingsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        settingsPanel.setBorder(BorderFactory.createTitledBorder("Message Settings"));

        JLabel cipherLabel = new JLabel("Choose Cipher:");
        JLabel keyLabel = new JLabel("Enter Key:");

        cipherLabel.setFont(labelFont);
        keyLabel.setFont(labelFont);

        settingsPanel.add(cipherLabel);
        settingsPanel.add(cipherBox);
        settingsPanel.add(keyLabel);
        settingsPanel.add(keyField);

        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
        messagePanel.setBorder(BorderFactory.createTitledBorder("Type Message"));

        JLabel messageLabel = new JLabel("User A Message:");
        messageLabel.setFont(labelFont);

        messagePanel.add(messageLabel, BorderLayout.NORTH);
        messagePanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.add(encryptButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(clearHistoryButton);

        JPanel outputPanel = new JPanel(new BorderLayout(10, 10));
        outputPanel.setBorder(BorderFactory.createTitledBorder("Encrypted and Decrypted Output"));
        outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel historyPanel = new JPanel(new BorderLayout(10, 10));
        historyPanel.setBorder(BorderFactory.createTitledBorder("Chat History"));
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        mainPanel.add(settingsPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(messagePanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(outputPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(historyPanel);

        add(title, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        encryptButton.addActionListener(e -> processMessage());

        clearButton.addActionListener(e -> {
            keyField.setText("");
            messageArea.setText("");
            outputArea.setText("");
        });

        clearHistoryButton.addActionListener(e -> {
            history.clear();
            historyArea.setText("");
        });
    }

    private void processMessage() {
        String cipher = cipherBox.getSelectedItem().toString();
        String key = keyField.getText().trim();
        String message = messageArea.getText().trim();

        if (key.isEmpty() || message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both key and message.");
            return;
        }

        String encrypted = "";
        String decrypted = "";

        try {
            if (cipher.equals("Caesar Cipher")) {
                int shift = Integer.parseInt(key);
                encrypted = caesarEncrypt(message, shift);
                decrypted = caesarDecrypt(encrypted, shift);
            } else if (cipher.equals("Vigenere Cipher")) {
                if (!key.matches("[a-zA-Z]+")) {
                    JOptionPane.showMessageDialog(this, "Vigenere key must contain letters only.");
                    return;
                }
                encrypted = vigenereEncrypt(message, key);
                decrypted = vigenereDecrypt(encrypted, key);
            } else if (cipher.equals("Rail Fence Cipher")) {
                int rails = Integer.parseInt(key);
                if (rails < 2) {
                    JOptionPane.showMessageDialog(this, "Rail Fence key must be 2 or higher.");
                    return;
                }
                encrypted = railFenceEncrypt(message, rails);
                decrypted = railFenceDecrypt(encrypted, rails);
            }

            String result =
                    "Cipher Used: " + cipher + "\n" +
                            "Key Used: " + key + "\n\n" +
                            "User A > " + message + "\n\n" +
                            "Encrypted Message > " + encrypted + "\n\n" +
                            "User B received encrypted message...\n\n" +
                            "Decrypted Message > " + decrypted;

            outputArea.setText(result);
            history.add(result);
            updateHistory();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "This cipher requires a numeric key.");
        }
    }

    private void updateHistory() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < history.size(); i++) {
            sb.append("MESSAGE ").append(i + 1).append("\n");
            sb.append(history.get(i)).append("\n");
            sb.append("------------------------------------------------------------\n\n");
        }

        historyArea.setText(sb.toString());
    }

    private String caesarEncrypt(String text, int key) {
        StringBuilder result = new StringBuilder();
        key = key % 26;

        for (char ch : text.toCharArray()) {
            if (Character.isUpperCase(ch)) {
                result.append((char) ((ch - 'A' + key + 26) % 26 + 'A'));
            } else if (Character.isLowerCase(ch)) {
                result.append((char) ((ch - 'a' + key + 26) % 26 + 'a'));
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    private String caesarDecrypt(String text, int key) {
        return caesarEncrypt(text, -key);
    }

    private String vigenereEncrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        int keyIndex = 0;

        for (char ch : text.toCharArray()) {
            if (Character.isLetter(ch)) {
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                char base = Character.isUpperCase(ch) ? 'A' : 'a';
                result.append((char) ((ch - base + shift) % 26 + base));
                keyIndex++;
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    private String vigenereDecrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        int keyIndex = 0;

        for (char ch : text.toCharArray()) {
            if (Character.isLetter(ch)) {
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                char base = Character.isUpperCase(ch) ? 'A' : 'a';
                result.append((char) ((ch - base - shift + 26) % 26 + base));
                keyIndex++;
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    private String railFenceEncrypt(String text, int rails) {
        StringBuilder[] fence = new StringBuilder[rails];

        for (int i = 0; i < rails; i++) {
            fence[i] = new StringBuilder();
        }

        int rail = 0;
        int direction = 1;

        for (char ch : text.toCharArray()) {
            fence[rail].append(ch);
            rail += direction;

            if (rail == 0 || rail == rails - 1) {
                direction *= -1;
            }
        }

        StringBuilder result = new StringBuilder();

        for (StringBuilder row : fence) {
            result.append(row);
        }

        return result.toString();
    }

    private String railFenceDecrypt(String cipher, int rails) {
        boolean[][] mark = new boolean[rails][cipher.length()];

        int rail = 0;
        int direction = 1;

        for (int i = 0; i < cipher.length(); i++) {
            mark[rail][i] = true;
            rail += direction;

            if (rail == 0 || rail == rails - 1) {
                direction *= -1;
            }
        }

        char[][] fence = new char[rails][cipher.length()];
        int index = 0;

        for (int i = 0; i < rails; i++) {
            for (int j = 0; j < cipher.length(); j++) {
                if (mark[i][j]) {
                    fence[i][j] = cipher.charAt(index++);
                }
            }
        }

        StringBuilder result = new StringBuilder();

        rail = 0;
        direction = 1;

        for (int i = 0; i < cipher.length(); i++) {
            result.append(fence[rail][i]);
            rail += direction;

            if (rail == 0 || rail == rails - 1) {
                direction *= -1;
            }
        }

        return result.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ConventionalEncryptionChatGUI().setVisible(true);
        });
    }
}