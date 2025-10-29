package InformationManagement;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.prefs.Preferences;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.ImageIcon;
import java.io.*;

public class StudentLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    private JTextField textField;
    private JPasswordField passwordField;
    private JButton btnNewButton;
    private JLabel label;
    private JPanel contentPane;
    private JCheckBox rememberMeCheckBox;
    private Preferences preferences;
   
    /**
     * Launch the application.
     */
    
    
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    StudentLogin frame = new StudentLogin();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    
    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            
            setLocationRelativeTo(null);
        }
        super.setVisible(visible);
    }
    //Login
    public StudentLogin() {  	
    	Font customFont = loadFontFromFile("/Fonts/TT Interphases Pro Trial Regular.ttf", Font.PLAIN, 18);
    	setUndecorated(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    setResizable(true); 
	    setBounds(450, 190, 1210, 637);
	    contentPane = new JPanel();
	    setVisible(true);
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        textField = new JTextField();
        textField.setBorder(null);       
        textField.setBounds(33, 335, 283, 28);
        if (customFont != null) {
        	textField.setFont(customFont.deriveFont(Font.BOLD, 12));
        }        
        textField.setColumns(10);
        textField.setOpaque(false);            
        textField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals("Enter your email")) {
                    textField.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText("Enter your email");
                }
            }
        });            
        contentPane.add(textField);
        
        passwordField = new JPasswordField();
        passwordField.setBorder(null);
        passwordField.setBounds(33, 406, 256, 26);        
        passwordField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (passwordField.getText().equals("Enter your password")) {
                	passwordField.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (passwordField.getText().isEmpty()) {
                	passwordField.setText("Enter your password");
                }
            }
        });
        if (customFont != null) {
        	passwordField.setFont(customFont.deriveFont(Font.BOLD, 12));
        }
        contentPane.add(passwordField);    
        rememberMeCheckBox = new JCheckBox("Remember Me");
        rememberMeCheckBox.setBackground(Color.WHITE);
        rememberMeCheckBox.setFont(new Font("Tahoma", Font.PLAIN, 20));
        rememberMeCheckBox.setBounds(20, 448, 17, 14);
        contentPane.add(rememberMeCheckBox);

        preferences = Preferences.userRoot().node(this.getClass().getName());

       
        if (preferences.getBoolean("rememberMe", false)) {
            String savedUsername = preferences.get("email", "");
            String savedPassword = preferences.get("password", "");

            textField.setText(savedUsername);
            passwordField.setText(savedPassword);
            rememberMeCheckBox.setSelected(false);
        }

        btnNewButton = new RoundButton("Login", 20);
        btnNewButton.setFont(new Font("Arial", Font.PLAIN, 10));
        btnNewButton.setBounds(24, 488, 295, 30);
        btnNewButton.setBorderPainted(true); 
        btnNewButton.setFocusPainted(false);
        btnNewButton.setBackground(new Color(48, 64, 141)); 
        btnNewButton.setForeground(Color.WHITE);
        btnNewButton.setBorder(null);
        
        btnNewButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnNewButton.setBackground(Color.BLACK);
                btnNewButton.setForeground(Color.WHITE);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnNewButton.setBackground(new Color(48, 64, 141)); 
            }
            @Override
            public void mouseClicked(MouseEvent e) {
            	btnNewButton.setBackground(new Color(255, 215, 0)); 
            }
        });
        
        btnNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String userEmail = textField.getText();
                String password = passwordField.getText();
                boolean rememberMe = rememberMeCheckBox.isSelected();
                
                if (userEmail.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(btnNewButton, "Please enter email and password", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }                             
                try {
                    Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/library_management",
                            "root", "uT7$@kY2wPz9");
                    PreparedStatement st = connection.prepareStatement
                    		("SELECT email, password, student_name FROM student WHERE email=? AND password=?");
                    st.setString(1, userEmail);
                    st.setString(2, password);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        
                        dispose();
                        StudentDashboard studentDashboard = new StudentDashboard(userEmail);
                        studentDashboard.retrieveStudentNameFromDatabase(userEmail);
                        studentDashboard.setVisible(true);
                        JOptionPane.showMessageDialog(btnNewButton, "You have successfully logged in");
                        
                        if (rememberMe) {
                            preferences.put("email", userEmail);
                            preferences.put("password", password);
                            preferences.putBoolean("rememberMe", true);
                        } else {
                            
                            preferences.put("email", "");
                            preferences.put("password", "");
                        }
                        
                      
                        
                    } else {
                        JOptionPane.showMessageDialog(btnNewButton, "Wrong Username & Password", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException sqlException) {
                    sqlException.printStackTrace();
                }
            }
        });


        contentPane.add(btnNewButton);
        
      
        JButton showPasswordButton = new JButton("");
        showPasswordButton.setBackground(Color.WHITE);
        showPasswordButton.setIcon(new ImageIcon(StudentLogin.class.getResource("/Pictures/eye.png")));
        showPasswordButton.setBorder(null);
        showPasswordButton.setFont(new Font("Arial", Font.PLAIN, 12));
        showPasswordButton.setBounds(291, 411, 17, 14);
        showPasswordButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (passwordField.getEchoChar() == 0) {
                    passwordField.setEchoChar('*');
                } else {
                    passwordField.setEchoChar((char) 0);
                }
            }
        });
        contentPane.add(showPasswordButton);
        label = new JLabel("");
        label.setIcon(new ImageIcon(StudentLogin.class.getResource("/Pictures/login page student.png")));
        label.setFont(new Font("Tahoma", Font.PLAIN, 20));
        label.setBounds(0, 0, 1210, 668);
        contentPane.add(label);        
        
    }
    //Method Para sa font
    private static Font loadFontFromFile(String path, int style, float size) {
        Font customFont = null;
        try {
            InputStream fontStream = StudentLogin.class.getResourceAsStream(path);
            customFont = Font.createFont(Font.TRUETYPE_FONT, fontStream);
            customFont = customFont.deriveFont(style, size);
        } catch (Exception e) {
            e.printStackTrace();
          
        }
        return customFont;
    }
}
