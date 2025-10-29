package InformationManagement;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.util.*;
import java.util.Date;
import java.util.Timer;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.sql.*;
import java.text.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

public class AdminDashboard extends JFrame {
	private static final String URL = "jdbc:mysql://127.0.0.1:3306/library_management";
	private static final String USER = "root";
	private static final String PASSWORD = "uT7$@kY2wPz9";
    private JComboBox<String> categoryComboBox, TypeOfResearchComboBox;
	public ButtonGroup radioButtonGroup, libraryradioButtonGroup, bookmarkradioButtonGroup,displaypapersradioButtonGroup;
	private JButton prevButton, nextButton, logoutButton, ChooseFileButton, AddPaperSQL;
	private JTextField pdfFilePathField, publishedDateField, TitleField, publisherField, collegeField,authorsTextField ;
	private JPanel dashboardPanel, searchbarPanel,abstractPanel,boardpanel, homePanel, PapersPanel,suggestionpanel, pdfPanel, teacherPanel, bookmarksPanel, bookmarkedPanel, Scrollbar,displaypapersPanel, bookmarkCountPapers, dashboardCountPapers, pdf, dashboardtaggingPapers, bookmarktaggingPapers, abstractdisplayPanel;
    public JLabel teacherNameLabel, abstractdisplay, informationdisplay, titledisplay, authordisplay, publishdatedisplay,abtsractBookmarkLabel, displaypaperCategory, bookmarkCategory;
    private JScrollPane abstractScrollPane;
    private JTextArea abstractTextArea; 
    private String teacherName, userEmail, selectedOption, ResearchName;	
    private JScrollBar HomeScrollBar, boardpanelScrollBar;
    private int currentPage = 0;
    private PDDocument document;
    private PDFRenderer renderer;
    private Font DBMPL = loadFontFromPackage("/Fonts/TT Interphases Pro Trial Medium.ttf", Font.PLAIN, 18);
     
    public AdminDashboard(String userEmail) {
    	getContentPane().setBackground(Color.WHITE);
    	setUndecorated(true);
    	this.userEmail = userEmail;
        setTitle("teacherdashboard");
        setSize(1210, 940);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        retrieveTeacherNameFromDatabase(userEmail);        
        initComponents();
    }
    // This is the whole program
    private void initComponents() {
   	
    	this.radioButtonGroup = new ButtonGroup();
    	libraryradioButtonGroup = new ButtonGroup();
    	bookmarkradioButtonGroup = new ButtonGroup();
    	displaypapersradioButtonGroup = new ButtonGroup();

    	selectedOption = "all";		
        getContentPane().setLayout(null);
        
		Scrollbar = new JPanel();
		Scrollbar.setOpaque(false);
		getContentPane().add(Scrollbar);

        searchbarPanel = new JPanel();
        searchbarPanel.setVisible(false);
        searchbarPanel.setBackground(Color.WHITE);
        searchbarPanel.setBounds(310, 0, 900, 72);
        
		final JTextField searchTextField = new RoundTextField(50, 10);
		searchTextField.setOpaque(false);
		searchTextField.setBounds(35, 20, 829, 40);
		searchTextField.setForeground(new Color(0, 0, 0));
		if (DBMPL != null) {
			searchTextField.setFont(DBMPL.deriveFont(Font.PLAIN, 12));
        }
		PlaceholderUtility.setPlaceholder(searchTextField, "Search for thesis/capstone paper");
		
		
		searchTextField.setBorder(BorderFactory.createCompoundBorder(
		        searchTextField.getBorder(),
		        BorderFactory.createCompoundBorder(
		                BorderFactory.createEmptyBorder(0, 40, 0, 0),
		                BorderFactory.createEmptyBorder(0, 5, 0, 0)
		        )
		));		
		searchbarPanel.add(searchTextField);
		
		JLabel mgnfyngGlass = new JLabel("");
		mgnfyngGlass.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlass.png")));
		mgnfyngGlass.setBounds(55, 33, 15, 15);
		searchbarPanel.add(mgnfyngGlass);
		
		JLabel lineBlueForStudPanel = new JLabel("");
		lineBlueForStudPanel.setBounds(0, 71, 900, 2);
		lineBlueForStudPanel.setOpaque(true);
		lineBlueForStudPanel.setBackground(new Color(48, 64, 141));
		searchbarPanel.add(lineBlueForStudPanel);		
		getContentPane().add(searchbarPanel);
		
        HomeScrollBar = new JScrollBar(JScrollBar.VERTICAL);
        HomeScrollBar.setBounds(0, 0, 19, 941);
        HomeScrollBar.setBackground(new Color(177, 183, 211)); 
                HomeScrollBar.addAdjustmentListener(new AdjustmentListener() {
                    @Override
                    public void adjustmentValueChanged(AdjustmentEvent e) {
                        int scrollValue = HomeScrollBar.getValue();
                        int panelHeight = homePanel.getHeight();        
                        int visibleHeight = HomeScrollBar.getParent().getHeight();       
                        int scrollableRange = panelHeight - visibleHeight;                        
                        int scrollSpeedFactor = 6;                         
                        scrollValue *= scrollSpeedFactor;       
                        if (scrollValue < 0) {
                            scrollValue = 0;
                        } else if (scrollValue > scrollableRange) {
                            scrollValue = scrollableRange;
                        }       
                        homePanel.setLocation(homePanel.getX(), -scrollValue);
                    }
                });
        
        dashboardPanel = new JPanel();
        dashboardPanel.setBorder(null);
        dashboardPanel.setBackground(Color.WHITE);
        dashboardPanel.setBounds(309, 0, 900, 1500);
        getContentPane().add(dashboardPanel);
        dashboardPanel.setLayout(null);                           
        boardpanel = new JPanel();
        boardpanel.setBorder(null);
        boardpanel.setBackground(Color.WHITE);
        boardpanel.setBounds(0, 0, 879, 1500);
        dashboardPanel.add(boardpanel);
        boardpanel.setLayout(null);
        boardpanel.setPreferredSize(new Dimension(1300, 2000));                
        pdfPanel = new JPanel();       
        pdf = new JPanel(){
        	 @Override
        	    protected void paintComponent(Graphics g) {
        	        super.paintComponent(g);
        	        Graphics2D g2d = (Graphics2D) g.create();  	        
        	        g2d.setClip(0, 0, getWidth(), getHeight());
        	        renderPDF(g2d);
        	        g2d.dispose();
            }
        };
        pdf.setBounds(50, 20, 612, 750);
        pdf.setBackground(Color.GRAY);
        pdf.setBorder(new LineBorder(Color.GRAY));
        pdf.setOpaque(true);
        pdfPanel.add(pdf);
        pdfPanel.setBorder(new LineBorder(Color.GRAY));
        pdfPanel.setBackground(Color.WHITE);
        pdfPanel.setOpaque(true);
        pdfPanel.setSize(720, 825);       
        pdfPanel.setLocation(80, 460);
        boardpanel.add(pdfPanel);
        pdfPanel.setLayout(null);        
        nextButton = new JButton("");
        nextButton.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/nextButton.png")));
        nextButton.setBounds(643, 790 ,19,20);
        pdfPanel.add(nextButton);              
        nextButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showNextPage();
                        }
                });       
        prevButton = new JButton("");
        prevButton.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/prevButton.png")));
        prevButton.setBounds(621, 790,19,20);
        pdfPanel.add(prevButton);
        prevButton.setVisible(true);
        
        prevButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            showPreviousPage();
        }
        });
            
		abstractPanel  = new JPanel();
		abstractPanel.setBorder(new LineBorder(Color.GRAY));
		abstractPanel.setLayout(null);		
		abstractPanel.setOpaque(false);
		abstractPanel.setBounds(80, 0, 720, 460);
		boardpanel.add(abstractPanel);
		
		PapersPanel = new JPanel();
		PapersPanel.setBackground(new Color(255, 255, 255));
		PapersPanel.setOpaque(true);
		PapersPanel.setLayout(new BoxLayout(PapersPanel, BoxLayout.Y_AXIS));
		PapersPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

		displaypapersPanel = new JPanel();
		displaypapersPanel.setBackground(Color.WHITE);
		displaypapersPanel.setOpaque(true);
		displaypapersPanel.setBorder(null);
		displaypapersPanel.setBounds(0, 73, 900, 867);
		dashboardPanel.add(displaypapersPanel);
		displaypapersPanel.setLayout(null);
		
		JLabel PaperPicture = new JLabel("Paper Picture");
		PaperPicture.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/PapersIcon.png")));
		PaperPicture.setBounds(40, 45, 110, 33);
		displaypapersPanel.add(PaperPicture);
										
		JScrollPane displayPapersScrollPane = new JScrollPane(PapersPanel);
		displayPapersScrollPane.setBackground(new Color(177, 183, 211)); 
		displayPapersScrollPane.setWheelScrollingEnabled(false);
		displayPapersScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		displayPapersScrollPane.setOpaque(false);
		displayPapersScrollPane.setBorder(null);

		displayPapersScrollPane.setBounds(40, 169, 837, 670);
		displaypapersPanel.add(displayPapersScrollPane);
				
		JPanel categoryPanel = new JPanel();
		categoryPanel.setBackground(Color.GRAY);
		categoryPanel.setOpaque(false);
		categoryPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
		categoryPanel.setBorder(new RoundedBorder(new Color(151, 146, 146)));
		categoryPanel.setBounds(146, 225, 598, 36);
		
		JLabel Result = new JLabel("   Result From:");        
		Result.setForeground(new Color(126, 115, 115));
		Result.setFont(DBMPL.deriveFont(Font.BOLD, 13));
		categoryPanel.add(Result);
		JRadioButton allbttn = new JRadioButton("All");
		allbttn.setFocusPainted(false);
		
		allbttn.setForeground(new Color(126, 115, 115));
		allbttn.setFont(DBMPL.deriveFont(Font.BOLD, 13));
		allbttn.setOpaque(false);
		categoryPanel.add(allbttn);
		allbttn.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent e) {
		        selectedOption = "all";                          
		    }
		});
		
		        JRadioButton InformationTechnology = new JRadioButton("Information Technology");
		        InformationTechnology.setFocusPainted(false);
		        InformationTechnology.setForeground(new Color(126, 115, 115));
		        InformationTechnology.setFont(DBMPL.deriveFont(Font.BOLD, 13));
		        InformationTechnology.setOpaque(false);
		        InformationTechnology.addActionListener(new ActionListener() {
		            public void actionPerformed(ActionEvent e) {
		                selectedOption = "Information Technology";     
		            }
		        });
		        categoryPanel.add(InformationTechnology);
		        
		                JRadioButton Compscience = new JRadioButton("Computer Science");
		                Compscience.setFocusPainted(false);
		                Compscience.setForeground(new Color(126, 115, 115));
		                Compscience.setFont(DBMPL.deriveFont(Font.BOLD, 13));
		                Compscience.setOpaque(false);
		                Compscience.addActionListener(new ActionListener() {
		                    public void actionPerformed(ActionEvent e) {
		                        selectedOption = "Computer Science";       
		                    }
		                });
		                
		                        categoryPanel.add(Compscience);
		                        
        radioButtonGroup.add(allbttn);
        radioButtonGroup.add(InformationTechnology);
        radioButtonGroup.add(Compscience);
        
        homePanel = new JPanel();
        homePanel.setBorder(null);
        homePanel.setBounds(1, 0, 880, 1500);
        homePanel.setBackground(Color.WHITE);
        dashboardPanel.add(homePanel);
        homePanel.setLayout(null);
        
        final JTextField homesearchTextField = new RoundTextField(50, 10);
        homesearchTextField.setBounds(new Rectangle(143, 258, 605, 50));
        homePanel.add(homesearchTextField);
        homesearchTextField.setForeground(new Color(0, 0, 0));
        homesearchTextField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        PlaceholderUtility.setPlaceholder(homesearchTextField, "Search for thesis/capstone here");
        homesearchTextField.setBorder(BorderFactory.createCompoundBorder(
        		homesearchTextField.getBorder(),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(0, 30, 0, 0),
                        BorderFactory.createEmptyBorder(0, 5, 0, 0)
                )
        ));
        
         suggestionpanel = new JPanel();
         suggestionpanel.setOpaque(false);
         suggestionpanel.setSize(565, 210);        
         suggestionpanel.setLocation(new Point(185, 343));         
         homePanel.add(suggestionpanel);
         suggestionpanel.setLayout(new GridLayout(5, 1));          
         suggestionpanel.setBorder(null);
         
         JPanel ccitpanel = new JPanel();
         ccitpanel.setOpaque(false);
         ccitpanel.setBorder(new LineBorder(Color.GRAY));
         ccitpanel.setBounds(new Rectangle(54, 615, 767, 380));
         ccitpanel.setLayout(new FlowLayout(FlowLayout.CENTER,5 ,5 ));
         homePanel.add(ccitpanel);
         loadInformationTechImageToPanel(ccitpanel);
                 
         JPanel comscipanel = new JPanel();
         comscipanel.setBorder(new LineBorder(Color.GRAY));
         comscipanel.setOpaque(false);
         comscipanel.setBounds(new Rectangle(54, 1040, 767, 380));
         loadComSciPdfImagesToPanel(comscipanel);
         homePanel.add(comscipanel);
         comscipanel.setLayout(new FlowLayout(FlowLayout.CENTER, 1, 5));
         		
		homePanel.setVisible(true);
		homePanel.revalidate();
		homePanel.repaint();
		homePanel.add(categoryPanel);
		
		JLabel bluerightarrowCS = new JLabel("");
		bluerightarrowCS.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bluerightarrow.png")));
		bluerightarrowCS.setBounds(815, 1023, 8, 7);
		homePanel.add(bluerightarrowCS);
		
		JLabel comsci_morepapersLabel = new JLabel("View more papers");
		comsci_morepapersLabel.setForeground(new Color(48, 64, 141)); 
		comsci_morepapersLabel.setFont(DBMPL.deriveFont(Font.BOLD, 12));
		comsci_morepapersLabel.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				String comscicategory = "Computer Science";
				fetchmorepapersFromDatabase(508, comscicategory);
				homePanel.setVisible(false);
                dashboardPanel.setVisible(true);
                displaypapersPanel.setVisible(true);
                
                searchbarPanel.setVisible(true);
			}
			@Override
			public void mouseEntered(MouseEvent e) {
				comsci_morepapersLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); 
				
			}
			@Override
			public void mouseExited(MouseEvent e) {
				comsci_morepapersLabel.setCursor(Cursor.getDefaultCursor()); 
			}
		});		
		comsci_morepapersLabel.setBounds(705, 1004, 140, 40);
		homePanel.add(comsci_morepapersLabel);
		
		JLabel bluerightarrowIT = new JLabel("");
		bluerightarrowIT.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bluerightarrow.png")));
		bluerightarrowIT.setBounds(815, 599, 8, 7);
		homePanel.add(bluerightarrowIT);	
		        
		JLabel IT_morepaperLabel = new JLabel("View more papers");
		IT_morepaperLabel.setForeground(new Color(48, 64, 141)); 
		IT_morepaperLabel.setFont(DBMPL.deriveFont(Font.BOLD, 12));
		IT_morepaperLabel.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				String ITcategory = "Information Technology";
				fetchmorepapersFromDatabase(508, ITcategory);
                homePanel.setVisible(false);
                dashboardPanel.setVisible(true);
                displaypapersPanel.setVisible(true);
                searchbarPanel.setVisible(true);

			}
			@Override
			public void mouseEntered(MouseEvent e) {
			
				IT_morepaperLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				
			}
			@Override
			public void mouseExited(MouseEvent e) {
				IT_morepaperLabel.setCursor(Cursor.getDefaultCursor()); 
			}
		});
		IT_morepaperLabel.setBounds(705, 593, 140, 14);
		homePanel.add(IT_morepaperLabel);
		
		JLabel forPanel_1 = new JLabel("");
		forPanel_1.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/rightpanelMainDesign.png")));
		forPanel_1.setBounds(0, 0, 900, 1500);
		homePanel.add(forPanel_1);
		
		JLabel mgnfyngGlassSmall = new JLabel("");
		mgnfyngGlassSmall.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlassSmall.png")));
		mgnfyngGlassSmall.setBounds(160, 278, 10, 10);
		homePanel.add(mgnfyngGlassSmall);
		
		JLabel mgnfyngGlassSmall1 = new JLabel("");
		mgnfyngGlassSmall1.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlassSmall.png")));
		mgnfyngGlassSmall1.setBounds(160, 360, 10, 10);
		homePanel.add(mgnfyngGlassSmall1);
		
		JLabel mgnfyngGlassSmall2 = new JLabel("");
		mgnfyngGlassSmall2.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlassSmall.png")));
		mgnfyngGlassSmall2.setBounds(160, 402, 10, 10);
		homePanel.add(mgnfyngGlassSmall2);
		
		JLabel mgnfyngGlassSmall3 = new JLabel("");
		mgnfyngGlassSmall3.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlassSmall.png")));
		mgnfyngGlassSmall3.setBounds(160, 444, 10, 10);
		homePanel.add(mgnfyngGlassSmall3);
		
		JLabel mgnfyngGlassSmall4 = new JLabel("");
		mgnfyngGlassSmall4.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlassSmall.png")));
		mgnfyngGlassSmall4.setBounds(160, 486, 10, 10);
		homePanel.add(mgnfyngGlassSmall4);
		
		JLabel mgnfyngGlassSmall5 = new JLabel("");
		mgnfyngGlassSmall5.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlassSmall.png")));
		mgnfyngGlassSmall5.setBounds(160, 528, 10, 10);
		homePanel.add(mgnfyngGlassSmall5);
		
		JLabel AskOrSearch = new JLabel("Try asking or searching for:");		
		AskOrSearch.setBounds(147, 330, 200, 15);
		AskOrSearch.setForeground(Color.GRAY);
		AskOrSearch.setFont(DBMPL.deriveFont(Font.PLAIN, 12));
		homePanel.add(AskOrSearch);
		        
	    boardpanelScrollBar = new JScrollBar(JScrollBar.VERTICAL);
	    boardpanelScrollBar.setBounds(0, 72, 19, 869);
	    boardpanelScrollBar.setBackground(new Color(177, 183, 211)); 
	    boardpanelScrollBar.setVisible(false);
	    boardpanelScrollBar.addAdjustmentListener(new AdjustmentListener() {
	        @Override
	        public void adjustmentValueChanged(AdjustmentEvent e) {
	            int scrollValue = boardpanelScrollBar.getValue();
	            int panelHeight = boardpanel.getHeight();
	            int visibleHeight = boardpanelScrollBar.getParent().getHeight();
	            int scrollableRange = panelHeight - visibleHeight;	            
	            int scrollSpeedFactor = 5; 	            
	            scrollValue *= scrollSpeedFactor;

	            if (scrollValue < 0) {
	                scrollValue = 0;
	            } else if (scrollValue > scrollableRange) {
	                scrollValue = scrollableRange;
	            }

	            boardpanel.setLocation(boardpanel.getX(), -scrollValue);
	        }
	    });
		displaypapersPanel.setVisible(false);
		boardpanel.setVisible(false);
		
		homesearchTextField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String searchTerm = homesearchTextField.getText();
                PapersPanel.removeAll();
	            fetchResearchDataFromDatabase(400, searchTerm, selectedOption);
	            displaypapersPanel.setVisible(true);
                homePanel.setVisible(false);
                searchbarPanel.setVisible(true);
			   }
		});
		homesearchTextField.addKeyListener(new KeyAdapter() {
		    @Override
		    public void keyPressed(KeyEvent e) {
		        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
		            boardpanelScrollBar.setVisible(false);
	                HomeScrollBar.setVisible(false);
	                displaypapersPanel.setVisible(true);
	                dashboardPanel.setBounds(309, 0, 900, 1128);
		            PapersPanel.removeAll();
		            
		        }
		    }
		});
		
        
        getContentPane().add(teacherPanel);
        
        
        
        bookmarksPanel = new JPanel();
        bookmarksPanel.setOpaque(false);
		bookmarksPanel.setBounds(310, 73, 900, 867);
		bookmarksPanel.setLayout(null);
		getContentPane().add(bookmarksPanel);
		
		JLabel MyBookmarks = new JLabel("");
		MyBookmarks.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/MyBookmark.png")));
		MyBookmarks.setBounds(40, 45, 159, 32);
		bookmarksPanel.add(MyBookmarks);
		
		JLabel mgnfyngGlassBookmark = new JLabel("");
		mgnfyngGlassBookmark.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/mgnfyngGlass.png")));
		mgnfyngGlassBookmark.setBounds(520, 53, 15, 15);
		bookmarksPanel.add(mgnfyngGlassBookmark);
		
		JLabel UserLabel = new JLabel("CCIT • Teacher ");
		UserLabel.setBounds(115, 240, 78, 14);
		if (DBMPL != null) {
			UserLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 10));
        }
		getContentPane().add(UserLabel);
	        
        logoutButton = new JButton("Logout");
        logoutButton.setFocusPainted(false);
        if (DBMPL != null) {
        	logoutButton.setFont(DBMPL.deriveFont(Font.PLAIN, 15));
        }
        logoutButton.setBackground(new Color(250, 250, 250));
        logoutButton.setForeground(new Color(128, 128, 128));
        logoutButton.setBorder(null);
        logoutButton.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/logoutbutton.png")));
        logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
        logoutButton.setBounds(40, 505, 80, 30);
        logoutButton.setIconTextGap(10); 
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(AdminDashboard.this,
                        "Are you sure you want to logout?", "Logout Confirmation", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                	AdminLogin frame = new AdminLogin();
                    frame.setVisible(true);
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Logout successful!");
                    dispose(); 
                 
                }
            }
        });
        logoutButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
            	logoutButton.setForeground(new Color(48, 64, 141)); 
            	logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(MouseEvent e) {
            	logoutButton.setForeground(new Color(128, 128, 128)); 
            	logoutButton.setCursor(Cursor.getDefaultCursor()); 
            }
        });
        getContentPane().add(logoutButton);       
        JPanel addpaperPanel = new JPanel();
		addpaperPanel.setBounds(310, 72, 900, 867);
		getContentPane().add(addpaperPanel);
		addpaperPanel.setLayout(null);
	    addpaperPanel.setVisible(false);
		
        JLabel addPaperLabel = new JLabel("Add Paper");
        addPaperLabel.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/AddPaperIcon.png")));
        addPaperLabel.setIconTextGap(10);
        addPaperLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        addPaperLabel.setForeground(Color.GRAY);
        if (DBMPL != null) {
            addPaperLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 15));
        }
        addPaperLabel.setBackground(new Color(250, 250, 250));
        addPaperLabel.setBounds(40, 415, 110, 30);
        addPaperLabel.setHorizontalAlignment(SwingConstants.LEFT); 
        addPaperLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                addPaperLabel.setForeground(new Color(48, 64, 141)); 
                addPaperLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); 
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                dashboardPanel.setVisible(false);
                searchbarPanel.setVisible(true);
                bookmarksPanel.setVisible(false);
                HomeScrollBar.setVisible(false);
                homePanel.setVisible(false);
                boardpanelScrollBar.setVisible(false);
                showPapersByAuthor(400);
                addpaperPanel.setVisible(true);
                
                selectedOption = "all";
            }
            @Override
            public void mouseExited(MouseEvent e) {
                addPaperLabel.setForeground(new Color(128, 128, 128)); 
                addPaperLabel.setCursor(Cursor.getDefaultCursor()); 
            }
        });
        getContentPane().add(addPaperLabel);         
        JLabel bookmarksLabel = new JLabel("Bookmarks");
        bookmarksLabel.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bookmark.png")));
        bookmarksLabel.setIconTextGap(10);
        bookmarksLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        bookmarksLabel.setForeground(Color.GRAY);
        if (DBMPL != null) {
            bookmarksLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 15));
        }
        bookmarksLabel.setBorder(null);
        bookmarksLabel.setBackground(new Color(250, 250, 250));
        bookmarksLabel.setBounds(40, 375, 110, 30);
        bookmarksLabel.setHorizontalAlignment(SwingConstants.LEFT);

        bookmarksLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                bookmarksLabel.setForeground(new Color(48, 64, 141)); 
                bookmarksLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); 
            }
            @Override
            public void mouseExited(MouseEvent e) {
                bookmarksLabel.setForeground(new Color(128, 128, 128)); 
                bookmarksLabel.setCursor(Cursor.getDefaultCursor()); 
            }
        });
        bookmarksLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {            	
                dashboardPanel.setVisible(false);
                addpaperPanel.setVisible(false);
                HomeScrollBar.setVisible(false);
                Scrollbar.setVisible(false);
                searchbarPanel.setVisible(true);
                bookmarksPanel.setVisible(true);
                bookmarkedPanel.setVisible(true);
                fetchBookmarkDataFromDatabase(400, null, null);
                bookmarksPanel.setOpaque(false);
                selectedOption = "all";
            }
        });

        getContentPane().add(bookmarksLabel);

		
        JLabel dashboardLabel = new JLabel("Dashboard");
        
        dashboardLabel.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/dashboardpo.png")));
        dashboardLabel.setIconTextGap(10);
        dashboardLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        dashboardLabel.setForeground(Color.GRAY);
        if (DBMPL != null) {
            dashboardLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 15));
        }

        dashboardLabel.setBorder(null);
        dashboardLabel.setBackground(new Color(250, 250, 250));
        dashboardLabel.setBounds(40, 335, 105, 30);
        dashboardLabel.setHorizontalAlignment(SwingConstants.LEFT);

        dashboardLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                dashboardLabel.setForeground(new Color(48, 64, 141)); 
                dashboardLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); 
            }
            @Override
            public void mouseExited(MouseEvent e) {
                dashboardLabel.setForeground(new Color(128, 128, 128)); 
                dashboardLabel.setCursor(Cursor.getDefaultCursor()); 
            }
            @Override
            public void mouseClicked(MouseEvent e) {
            	loadInformationTechImageToPanel(ccitpanel);
            	loadComSciPdfImagesToPanel(comscipanel);
            	updateSuggestionPanel("");
                dashboardPanel.setVisible(true);
                HomeScrollBar.setVisible(true);
                homePanel.setVisible(true);
                dashboardPanel.setBounds(309, 0 , 900, 1200 );
                addpaperPanel.setVisible(false);
                boardpanel.setVisible(false);
                displaypapersPanel.setVisible(false);
                searchbarPanel.setVisible(false);
                Scrollbar.setVisible(true);
                bookmarksPanel.setVisible(false);
                selectedOption = "all";
                             
            }
        });

        getContentPane().add(dashboardLabel);

        
        teacherPanel = new JPanel();
        teacherPanel.setLayout(null);
        teacherPanel.setBounds(100, 555, 200, 50);				
	    updateSuggestionPanel("");        
        JLabel lblNewLabel_4 = new JLabel("leftpanel");
        lblNewLabel_4.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/leftpanelMain.png")));
        lblNewLabel_4.setBounds(0, 0, 310, 1200);
        getContentPane().add(lblNewLabel_4);
        
        abstractdisplayPanel = new JPanel();
        abstractdisplayPanel.setLayout(new BoxLayout(abstractdisplayPanel, BoxLayout.Y_AXIS)); 
        abstractdisplayPanel.setForeground(Color.GRAY);
        abstractdisplayPanel.setSize(700, 265);
        abstractdisplayPanel.setLocation(10, 180);
        abstractdisplayPanel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        abstractdisplayPanel.setOpaque(false);
        abstractPanel.add(abstractdisplayPanel);
        
        abstractdisplay = new JLabel();
        abstractdisplay.setForeground(Color.GRAY);
        abstractdisplay.setSize(700, 200);
        abstractdisplay.setLocation(0, 0);
        abstractdisplay.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        abstractdisplay.setAlignmentX(Component.LEFT_ALIGNMENT);
        abstractdisplay.setAlignmentY(Component.TOP_ALIGNMENT);
        abstractdisplayPanel.add(abstractdisplay);
        
        informationdisplay = new JLabel();
        informationdisplay.setLocation(10, 20);
        informationdisplay.setSize(600, 20);
        informationdisplay.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        informationdisplay.setForeground(Color.GRAY);
        abstractPanel.add(informationdisplay);

		titledisplay = new JLabel();
		titledisplay.setForeground(Color.BLACK);
		titledisplay.setSize(700, 50);
		titledisplay.setLocation(10, 48);
		titledisplay.setFont(DBMPL.deriveFont(Font.BOLD, 15));
        abstractPanel.add(titledisplay);
              
        authordisplay = new JLabel();
        authordisplay.setForeground(Color.GRAY);
        authordisplay.setSize(700, 24);
        authordisplay.setLocation(10, 120);
        authordisplay.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        abstractPanel.add(authordisplay);
        
        publishdatedisplay = new JLabel();
        publishdatedisplay.setForeground(Color.GRAY);
        publishdatedisplay.setSize(700, 24);
        publishdatedisplay.setLocation(10, 150);
        publishdatedisplay.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        abstractPanel.add(publishdatedisplay);
        
        

		RoundTextField bookmarksearchTextField = new RoundTextField(50, 10);
		bookmarksearchTextField.setBounds(500, 40, 363, 40);
		bookmarksearchTextField.setForeground(new Color(0, 0, 0));
		bookmarksearchTextField.setFont(DBMPL.deriveFont(Font.PLAIN, 12));
        PlaceholderUtility.setPlaceholder(bookmarksearchTextField, "Search for bookmark");
        
        bookmarksearchTextField.setBorder(BorderFactory.createCompoundBorder(
        		bookmarksearchTextField.getBorder(),
		        BorderFactory.createCompoundBorder(
		        BorderFactory.createEmptyBorder(0, 40, 0, 0),
		        BorderFactory.createEmptyBorder(0, 5, 0, 0)
		        )
		));

        bookmarksearchTextField.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent e) {
		        String searchTerm = bookmarksearchTextField.getText();
		        fetchBookmarkDataFromDatabase(400, searchTerm, selectedOption);
		    }
		});
        bookmarksearchTextField.addKeyListener(new KeyAdapter() {
		    @Override
		    public void keyPressed(KeyEvent e) {
		        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
		            String searchTerm = bookmarksearchTextField.getText();
			        fetchBookmarkDataFromDatabase(400, searchTerm, selectedOption);
		        }
		    }
		});
        bookmarksPanel.add(bookmarksearchTextField);
        
        bookmarkedPanel = new JPanel();
        bookmarkedPanel.setBorder(null);
        bookmarkedPanel.setBackground(Color.WHITE);            
        bookmarkedPanel.setOpaque(true);
        
       
		
        JScrollPane bookmarksscrollPane = new JScrollPane(bookmarkedPanel);
        bookmarksscrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        bookmarksscrollPane.setBorder(null);
        bookmarkedPanel.setLayout(new BoxLayout(bookmarkedPanel, BoxLayout.Y_AXIS));
        bookmarksscrollPane.setBounds(40, 169, 837, 670);
        bookmarksscrollPane.setBackground(Color.WHITE);
        bookmarksscrollPane.setOpaque(true);
        bookmarksPanel.add(bookmarksscrollPane);
        
        JPanel bookmarkcategoryPanel = new JPanel();
        bookmarkcategoryPanel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
        bookmarkcategoryPanel.setOpaque(false);
        bookmarkcategoryPanel.setBorder(new LineBorder(Color.BLACK));
        bookmarkcategoryPanel.setBounds(40, 103, 820, 36);
        bookmarksPanel.add(bookmarkcategoryPanel);
        bookmarkcategoryPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        JLabel DividerBookmark = new JLabel("|");
        DividerBookmark.setForeground(Color.GRAY);
        DividerBookmark.setFont(new Font("Tahoma", Font.PLAIN, 20));
        DividerBookmark.setSize(60, 30);
        DividerBookmark.setLocation(150, 104);
        bookmarksPanel.add(DividerBookmark);
        
        JLabel spacer2 = new JLabel("                                     "); 
        bookmarkcategoryPanel.add(spacer2);

        
        bookmarkCategory = new RoundLabel("Bookmarks", 20);
        bookmarkCategory.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        bookmarkCategory.setForeground(Color.WHITE);
        bookmarkCategory.setLocation(50, 110);
        bookmarkCategory.setBackground(new Color(48, 64, 141));
        bookmarkCategory.setOpaque(true);
        bookmarkCategory.setSize(90, 23);
        bookmarkCategory.setHorizontalAlignment(SwingConstants.CENTER);
        bookmarksPanel.add(bookmarkCategory);
        
        JRadioButton bookmarkallbtn = new JRadioButton("All");
        bookmarkallbtn.setOpaque(false);
        bookmarkallbtn.setForeground(new Color(126, 115, 115));
        bookmarkallbtn.setFont(null);
        bookmarkallbtn.setFocusPainted(false);
        bookmarkcategoryPanel.add(bookmarkallbtn);
        bookmarkallbtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedOption = "all";
                fetchBookmarkDataFromDatabase(0,null,selectedOption);

            }
        });
        JRadioButton bookmarkThesis = new JRadioButton("Thesis");
        bookmarkThesis.setOpaque(false);
        bookmarkThesis.setForeground(new Color(126, 115, 115));
        bookmarkThesis.setFont(null);
        bookmarkThesis.setFocusPainted(false);
        bookmarkThesis.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedOption = "Thesis";
                fetchBookmarkDataFromDatabase(0,null,selectedOption);

            }
        });
        bookmarkcategoryPanel.add(bookmarkThesis);
        
        JRadioButton bookmarkCapstone = new JRadioButton("Capstone");
        bookmarkCapstone.setOpaque(false);
        bookmarkCapstone.setForeground(new Color(126, 115, 115));
        bookmarkCapstone.setFont(null);
        bookmarkCapstone.setFocusPainted(false);
        bookmarkCapstone.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedOption = "Capstone";
                fetchBookmarkDataFromDatabase(0,null,selectedOption);

            }
        });
        bookmarkcategoryPanel.add(bookmarkCapstone);
        
        bookmarkradioButtonGroup.add(bookmarkallbtn);
        bookmarkradioButtonGroup.add(bookmarkThesis);
        bookmarkradioButtonGroup.add(bookmarkCapstone);

        searchTextField.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent e) {
		        String searchTerm = searchTextField.getText();
		        fetchResearchDataFromDatabase(400, searchTerm, selectedOption);
		        displaypapersPanel.setVisible(true);
		        dashboardPanel.setVisible(true);
		        homePanel.setVisible(false);
		        boardpanel.setVisible(false);
		        bookmarksPanel.setVisible(false);
		        dashboardPanel.setBounds(309, 0, 900, 1128);
		    }
		});
		searchTextField.addKeyListener(new KeyAdapter() {
		    @Override
		    public void keyPressed(KeyEvent e) {
		        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
		            String searchTerm = searchTextField.getText();
		            PapersPanel.removeAll();
		            boardpanelScrollBar.setVisible(false);
	                HomeScrollBar.setVisible(false);
		        }
		    }
		});
		searchTextField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
            	searchTextField.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            }

            @Override
            public void focusLost(FocusEvent e) {
            	searchTextField.setCursor(Cursor.getDefaultCursor());
            }
        });
		searchbarPanel.setLayout(null);				
		Scrollbar.setLayout(null);
		Scrollbar.add(HomeScrollBar);
		Scrollbar.add(boardpanelScrollBar);
		Scrollbar.setBounds(1191, 0, 20, 940);
        
        dashboardCountPapers = new JPanel(new BorderLayout());
        dashboardCountPapers.setBackground(Color.WHITE);
        dashboardCountPapers.setLocation(40, 139);
        dashboardCountPapers.setSize(465, 30);
        displaypapersPanel.add(dashboardCountPapers); 
        dashboardCountPapers.setAlignmentX(Component.LEFT_ALIGNMENT);

        dashboardtaggingPapers = new JPanel(new BorderLayout());
        dashboardtaggingPapers.setBackground(Color.WHITE);
        dashboardtaggingPapers.setLocation(505 , 139);
        dashboardtaggingPapers.setSize(355, 30);
        displaypapersPanel.add(dashboardtaggingPapers); 
        dashboardtaggingPapers.setAlignmentX(Component.LEFT_ALIGNMENT);
                
        JPanel displaypaperscategoryPanel = new JPanel();
        displaypaperscategoryPanel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
        displaypaperscategoryPanel.setOpaque(false);
        displaypaperscategoryPanel.setBorder(new LineBorder(Color.BLACK));
        displaypaperscategoryPanel.setBounds(40, 103, 820, 36);
        displaypapersPanel.add(displaypaperscategoryPanel);
        displaypaperscategoryPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        JLabel DividerDisplaypaper = new JLabel("|"); 
        DividerDisplaypaper.setForeground(Color.GRAY);
        DividerDisplaypaper.setFont(new Font("Tahoma", Font.PLAIN, 20));
        DividerDisplaypaper.setSize(60, 30);
        DividerDisplaypaper.setLocation(150, 104);
        displaypapersPanel.add(DividerDisplaypaper);
        
        JLabel spacer3 = new JLabel("                                     "); 
        displaypaperscategoryPanel.add(spacer3);

        
        displaypaperCategory = new RoundLabel("Papers", 20);
        displaypaperCategory.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        displaypaperCategory.setForeground(Color.WHITE);
        displaypaperCategory.setLocation(50, 110);
        displaypaperCategory.setBackground(new Color(48, 64, 141));
        displaypaperCategory.setOpaque(true);
        displaypaperCategory.setSize(90, 23);
        displaypaperCategory.setHorizontalAlignment(SwingConstants.CENTER); 
        displaypapersPanel.add(displaypaperCategory);
        
        JRadioButton displaypapersallbttn = new JRadioButton("All");
        displaypapersallbttn.setOpaque(false);
        displaypapersallbttn.setForeground(new Color(126, 115, 115));
        displaypapersallbttn.setFont(null);
        displaypapersallbttn.setFocusPainted(false);
        displaypapersallbttn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedOption = "all";
                fetchResearchDataFromDatabase(0,null,selectedOption);
            }
        });
        displaypaperscategoryPanel.add(displaypapersallbttn);
        
        JRadioButton displaypapersThesis = new JRadioButton("Thesis");
        displaypapersThesis.setOpaque(false);
        displaypapersThesis.setForeground(new Color(126, 115, 115));
        displaypapersThesis.setFont(null);
        displaypapersThesis.setFocusPainted(false);
        displaypapersThesis.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedOption = "Thesis";
                fetchResearchDataFromDatabase(400,null,selectedOption);
            }
        });
        displaypaperscategoryPanel.add(displaypapersThesis);
        
        JRadioButton displaypapersCapstone = new JRadioButton("Capstone");
        displaypapersCapstone.setOpaque(false);
        displaypapersCapstone.setForeground(new Color(126, 115, 115));
        displaypapersCapstone.setFont(null);
        displaypapersCapstone.setFocusPainted(false);
        displaypapersCapstone.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedOption = "Capstone";
                fetchResearchDataFromDatabase(400,null,selectedOption);
            }
        });
       
        
        displaypaperscategoryPanel.add(displaypapersCapstone);
        
        displaypapersradioButtonGroup.add(displaypapersallbttn);
        displaypapersradioButtonGroup.add(displaypapersThesis);
        displaypapersradioButtonGroup.add(displaypapersCapstone);

        bookmarkCountPapers = new JPanel(new BorderLayout());
        bookmarkCountPapers.setBackground(Color.WHITE);
        bookmarkCountPapers.setLocation(40, 139);
        bookmarkCountPapers.setSize(465, 30);
        bookmarksPanel.add(bookmarkCountPapers); 
        bookmarkCountPapers.setAlignmentX(Component.LEFT_ALIGNMENT);

        bookmarktaggingPapers = new JPanel(new BorderLayout());
        bookmarktaggingPapers.setBackground(Color.WHITE);
        bookmarktaggingPapers.setLocation(505 , 139);
        bookmarktaggingPapers.setSize(355, 30);
        bookmarksPanel.add(bookmarktaggingPapers); 
        bookmarktaggingPapers.setAlignmentX(Component.LEFT_ALIGNMENT);
                
        JLabel AddPaper = new JLabel();
        AddPaper.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/AddPaper.png")));
        AddPaper.setBounds(40, 46, 150, 32);
		addpaperPanel.add(AddPaper);
				
		JLabel addfilepathLabel = new JLabel("PDF File Path:");
		addfilepathLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addfilepathLabel.setBounds(40, 690, 100, 15);
		addpaperPanel.add(addfilepathLabel);		
		pdfFilePathField = new JTextField();
		pdfFilePathField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		PlaceholderUtility.setPlaceholder(pdfFilePathField, "The paper must be in PDF format (file Extension.pdf)");
		pdfFilePathField.setBounds(40, 710, 530, 30);	
		addpaperPanel.add(pdfFilePathField);
		ChooseFileButton = new JButton("");
		ChooseFileButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		ChooseFileButton.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/ChooseFile.png")));
		ChooseFileButton.setBounds(123, 687, 93, 20);
		addpaperPanel.add(ChooseFileButton);
		ChooseFileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (e.getSource() == ChooseFileButton) {
                    JFileChooser fileChooser = new JFileChooser("C:\\Users\\Alezzandrei Balbuena\\Downloads\\papers");
                    FileNameExtensionFilter filter = new FileNameExtensionFilter("PDF Files", "pdf");
                    fileChooser.setFileFilter(filter);
                    int returnValue = fileChooser.showOpenDialog(null);
                    if (returnValue == JFileChooser.APPROVE_OPTION) {
                        File selectedFile = fileChooser.getSelectedFile();
                        pdfFilePathField.setText(selectedFile.getAbsolutePath());
                    }
                }
            }
        });
		
		JLabel YearPresentedLabel = new JLabel("Year Presented:");
		YearPresentedLabel.setBounds(40, 430, 100, 15);
		YearPresentedLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addpaperPanel.add(YearPresentedLabel);
		publishedDateField = new JTextField();
		publishedDateField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		PlaceholderUtility.setPlaceholder(publishedDateField, "Enter Year Presented (yyyy-mm-dd)");
		publishedDateField.setBounds(40, 450, 530, 30);		
		addpaperPanel.add(publishedDateField);
		
		JLabel addcategoryLabel = new JLabel("Category:");
		addcategoryLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addcategoryLabel.setBounds(40, 560, 100, 15);
		addpaperPanel.add(addcategoryLabel);
		
		categoryComboBox = new JComboBox<>(new String[] { "Information Technology", "Computer Science" });
		categoryComboBox.setFocusable(false);
		categoryComboBox.setBackground(Color.WHITE);
		categoryComboBox.setOpaque(true);
		categoryComboBox.setFocusTraversalKeysEnabled(false);
		categoryComboBox.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		categoryComboBox.setBounds(40, 580, 530, 30);
		
		addpaperPanel.add(categoryComboBox);

		JLabel addauthorsLabel = new JLabel("Authors:");
		addauthorsLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addauthorsLabel.setBounds(40, 365, 100, 15);
		addpaperPanel.add(addauthorsLabel);

		authorsTextField = new JTextField(); 
		authorsTextField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		authorsTextField.setBounds(40, 385, 530, 30); 
		PlaceholderUtility.setPlaceholder(authorsTextField, "Enter Author");
		addpaperPanel.add(authorsTextField);

		JLabel TitleLabel = new JLabel("Title:");
		TitleLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		TitleLabel.setBounds(40, 165, 100, 15);
		addpaperPanel.add(TitleLabel);
		TitleField = new JTextField();
		TitleField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		PlaceholderUtility.setPlaceholder(TitleField, "Enter Title");
		TitleField.setBounds(40, 185, 530, 30);
		
		addpaperPanel.add(TitleField);

		JLabel addpublisherLabel = new JLabel("Publisher:");
		addpublisherLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addpublisherLabel.setBounds(40, 625, 100, 15);
		addpaperPanel.add(addpublisherLabel);
		publisherField = new JTextField();
		publisherField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		publisherField.setBounds(40, 645, 530, 30);
		PlaceholderUtility.setPlaceholder(publisherField, "Enter Publisher");
		addpaperPanel.add(publisherField);
		
		JLabel addcollegeLabel = new JLabel("College:");
		addcollegeLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addcollegeLabel.setBounds(40, 495, 100, 15);
		addpaperPanel.add(addcollegeLabel);
		
		collegeField = new JTextField();
		collegeField.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		collegeField.setBounds(40, 515, 530, 30);
		PlaceholderUtility.setPlaceholder(collegeField, "Enter College");
		addpaperPanel.add(collegeField);
		
		JLabel TypeOfResearchLabel = new JLabel("Type of Research:");
		TypeOfResearchLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		TypeOfResearchLabel.setBounds(40, 100, 120, 15);
		addpaperPanel.add(TypeOfResearchLabel);

		String[] researchTypes = {"Thesis", "Capstone"};
		TypeOfResearchComboBox = new JComboBox<>(researchTypes);
		TypeOfResearchComboBox.setBackground(Color.WHITE);
		TypeOfResearchComboBox.setFocusTraversalKeysEnabled(false);
		TypeOfResearchComboBox.setFocusable(false);
		TypeOfResearchComboBox.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		TypeOfResearchComboBox.setBounds(40, 120, 530, 30);
		addpaperPanel.add(TypeOfResearchComboBox);
		
		JLabel addabstractLabel = new JLabel("Abstract:");
		addabstractLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		addabstractLabel.setBounds(40, 230, 100, 15);
		addpaperPanel.add(addabstractLabel);

		abstractTextArea = new JTextArea();
		abstractTextArea.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
		abstractTextArea.setBounds(40, 200, 400, 100);
		abstractTextArea.setLineWrap(true); 				
		abstractScrollPane = new JScrollPane(abstractTextArea);
		abstractScrollPane.setBounds(40, 250, 530, 100);
		
		addpaperPanel.add(abstractScrollPane);
		
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (document != null) {
                    try {
                        document.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    
    AddPaperSQL = new JButton("");
	AddPaperSQL.addMouseListener(new MouseAdapter() {
		@Override
		public void mouseClicked(MouseEvent e) {
			addPaper();
			pdfFilePathField.setText("");
			publishedDateField.setText("");
			categoryComboBox.setToolTipText("");
			authorsTextField.setText("");
			TitleField.setText("");
			publisherField.setText("");
			abstractTextArea.setText("");
			collegeField.setText("");
			TypeOfResearchComboBox.setToolTipText("");

		}
		
	});
	AddPaperSQL.setCursor(new Cursor(Cursor.HAND_CURSOR));
	AddPaperSQL.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/AddPaperSQL.png")));
	AddPaperSQL.setBounds(40, 755, 530, 32);
	
	addpaperPanel.add(AddPaperSQL);
	
	        
	        JLabel AddPaperDesign = new JLabel();
	        AddPaperDesign.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bossjames.png")));
	        AddPaperDesign.setBounds(0, 0, 900, 867);
	        AddPaperDesign.setBackground(Color.WHITE);
	        AddPaperDesign.setOpaque(true);
	        addpaperPanel.add(AddPaperDesign);
    }
    // Method para mag add ng paper and direct to database na din
    private void addPaper() {

		String pdfFilePath = pdfFilePathField.getText();
		String publishedDate = (publishedDateField.getText());
		String category = (String) categoryComboBox.getSelectedItem();
		String authors = authorsTextField.getText();
		String paperName = TitleField.getText();
		String publisher = publisherField.getText();
		String abstractText = abstractTextArea.getText(); 
		String College = collegeField.getText();
		String ResearchType = (String) TypeOfResearchComboBox.getSelectedItem();
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");

			try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
				File pdfFile = new File(pdfFilePath);

				try (FileInputStream fileInputStream = new FileInputStream(pdfFile)) {
					String insertQuery = "INSERT INTO research_papers (PublishDate, ResearchData, Category, ResearchName, Authors, Publisher, Abstract, College, ResearchType) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

					try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
						preparedStatement.setString(1, publishedDate);
						preparedStatement.setBinaryStream(2, fileInputStream, (int) pdfFile.length());
						preparedStatement.setString(3, category);
						preparedStatement.setString(4, paperName);
						preparedStatement.setString(5, authors);
						preparedStatement.setString(6, publisher);
						preparedStatement.setString(7, abstractText);
						preparedStatement.setString(8, College);
						preparedStatement.setString(9, ResearchType);

						preparedStatement.executeUpdate();
						JOptionPane.showMessageDialog(this, "PDF file successfully saved to MySQL.");
					}
				}
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error occurred while saving PDF to MySQL: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
    }
    // Next button 
    private void showNextPage() {
        if (document != null && currentPage < document.getNumberOfPages() - 1) {
        	
            currentPage++;
            
            pdfPanel.repaint(); 
            
        }
        if (currentPage != 0 ) {
        	pdfPanel.setLocation(80, 20);
        	abstractPanel.setVisible(false);
        	boardpanelScrollBar.setValue(boardpanelScrollBar.getMinimum());
        	boardpanelScrollBar.setVisible(false);
        	}else{
        		abstractPanel.setVisible(true);
        		pdfPanel.setLocation(80, 461);
        		boardpanelScrollBar.setVisible(true);
            	
        	}
    }
    // Back button
    private void showPreviousPage() {
        if (document != null && currentPage > 0) {
            currentPage--;
            pdfPanel.repaint(); 

        }            
        if (currentPage != 0 ) {
        	pdfPanel.setLocation(80, 20);
        	abstractPanel.setVisible(false);
        	boardpanelScrollBar.setValue(boardpanelScrollBar.getMinimum());
        	boardpanelScrollBar.setVisible(false);
        	
        	
        	}else{
        		abstractPanel.setVisible(true);
        		pdfPanel.setLocation(80, 461);
        		boardpanelScrollBar.setVisible(true);
            	
        	}
    }
    // Method para retrieve yung name using username from the database or once na nag login
    public void retrieveTeacherNameFromDatabase(String teacherUsername) {
        teacherName = getTeacherNameFromDatabase(teacherUsername);
        initializeTeacherPanel(teacherName);
        
    }
    // Method para kunin yung username and para mag madisplay yung name niya kung ano yung ka row niya sa table
    public String getTeacherNameFromDatabase(String userEmail) {
        teacherName = ""; 
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT teacher_name FROM teacher WHERE email = ?";
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, userEmail);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        teacherName = resultSet.getString("teacher_name");
                    } else {
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error retrieving teacher name from the database: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return teacherName;
    }
    // Method para mag appear yung name 
    public void initializeTeacherPanel(String teacherName) {
                
        teacherPanel = new JPanel();
        teacherPanel.setLayout(null);
        teacherPanel.setBounds(29, 200, 250, 40); 
        teacherPanel.setBackground(new Color(250, 250, 250));

        teacherNameLabel = new JLabel("Hi, " + teacherName);
        teacherNameLabel.setFont(new Font("Tahoma", Font.PLAIN, 18));
        teacherNameLabel.setBounds(10, 5, 230, 30); 
        teacherNameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        teacherNameLabel.setBackground(new Color(250, 250, 250));
        teacherPanel.add(teacherNameLabel);

        getContentPane().add(teacherPanel); 
    }
    // Method para mag appear
    private void renderPDF(Graphics g) {
        
        if (document != null) {
            try {
                renderer.renderPageToGraphics(currentPage, (Graphics2D) g);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    // Method para kunin niya yung abstract from database and mag discplay
    private String getAbstractFromDatabase(String researchName) {
    	String Category = "";
    	String College = "";
    	String ResearchType = "";
    	ResearchName = "";
    	String Authors = "";
    	String PublishDate = "";
    	String abstractText = "";
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            String query = "SELECT College, Category, Abstract, ResearchType, PublishDate, Authors, ResearchName FROM research_papers WHERE ResearchName = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, researchName);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                abstractText = resultSet.getString("Abstract");
                College = resultSet.getString("College");
                Category = resultSet.getString("Category");
                ResearchType = resultSet.getString("ResearchType");
                ResearchName = resultSet.getString("ResearchName");
                Authors = resultSet.getString("Authors");
                PublishDate = resultSet.getString("PublishDate");

            }
            SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date date;
            try {
                date = sqlDateFormat.parse(PublishDate);
            } catch (ParseException e) {
                e.printStackTrace(); 
                return query;
            }
            
            SimpleDateFormat desiredFormat = new SimpleDateFormat("MMMM dd, yyyy");
            
            PublishDate= desiredFormat.format(date);
            
            String htmlabstractText = "<html><b style=\"color:black;\">Abstract:</b> " + abstractText.replace("\n", "<br>") + "</html>";
            String htmldisplayTitle = "<html><b</b> " + ResearchName.replace("\n", "<br>") + "</html>";                       
			abstractPanel.revalidate();
			abstractPanel.repaint();
            abstractdisplay.setText(htmlabstractText);
            informationdisplay.setText( College + "  |  " + Category + "  |  " + ResearchType);
            titledisplay.setText(htmldisplayTitle);
            authordisplay.setText(Authors);
            publishdatedisplay.setText(PublishDate);
            resultSet.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        abtsractBookmarkLabel = new JLabel ();
        abtsractBookmarkLabel.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/AbstractBookmark.png")));
        abtsractBookmarkLabel.setLocation(670, 26);
        abtsractBookmarkLabel.setSize(20, 27);
        abtsractBookmarkLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        abtsractBookmarkLabel.addMouseListener(new MouseAdapter() {
        	
    	@Override
    	public void mouseClicked(MouseEvent e) {
            String Research = ResearchName;
    		abtsractBookmarkLabel.removeAll();
    		saveAbstractBookmarkAndUpdateLabel(Research);
    	}
    });
        abstractPanel.add(abtsractBookmarkLabel);       
        return abstractText;
    }    
    // Method para sa SEARCH FOR THESIS/CAPSTONE PAPER
    private void fetchResearchDataFromDatabase(int preferredWidth, String searchTerm, String category) {
    	String researchName = "";
        try {
        	PreparedStatement statement = null;
        	ResultSet resultSet = null;
            int paperCount = 0;

        	PapersPanel.removeAll();
        	dashboardCountPapers.removeAll();              
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            String query;
            if ("all".equals(category) && searchTerm != null) {
            query = "SELECT ResearchID, ResearchType, ResearchName,ResearchData, Authors, Category, College, PublishDate FROM research_papers " +
                    "WHERE ResearchName LIKE '%" + searchTerm + "%' OR Authors LIKE '%" + searchTerm + "%'";
            statement = connection.prepareStatement(query);
            }
            
            if (!"all".equals(category) && searchTerm != null){
            query = "SELECT ResearchID, ResearchName, ResearchType, ResearchData, Authors, Category, College, PublishDate FROM research_papers " +
                         "WHERE Category LIKE '%"+ category +"%' AND (ResearchName LIKE '%"+ searchTerm +"%' OR Authors LIKE '%"+ searchTerm +"%')";
            statement = connection.prepareStatement(query);           
            }	

            if (!"all".equals(category) && searchTerm == null){
                query = "SELECT ResearchID, ResearchName, ResearchType, ResearchData, Authors, Category, College, PublishDate FROM research_papers " +
                             "WHERE ResearchType LIKE '%"+ category +"%' ";
                statement = connection.prepareStatement(query);           
                }	
            if ("all".equals(category) && searchTerm == null){
                query = "SELECT ResearchID, ResearchName, ResearchType, ResearchData, Authors, Category, College, PublishDate FROM research_papers ";
                statement = connection.prepareStatement(query);
                }
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
            	paperCount ++;
                researchName = resultSet.getString("ResearchName");        
                String authors = resultSet.getString("Authors");
                String publishDate = resultSet.getString("PublishDate");
                byte[] pdfData = resultSet.getBytes("ResearchData");

                JPanel rowPanel = new JPanel(new GridLayout(1, 2)); 
                
                rowPanel.setPreferredSize(new Dimension(930, 150)); 
                rowPanel.setMaximumSize(new Dimension(930, 150)); 
                rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date;
                try {
                    date = sqlDateFormat.parse(publishDate);
                } catch (ParseException e) {
                    e.printStackTrace(); 
                    return ;
                }
                
                SimpleDateFormat desiredFormat = new SimpleDateFormat("MMMM dd, yyyy");
                
                publishDate	= desiredFormat.format(date);
                
                JPanel paper = createResearchPanel(researchName, authors, publishDate, 200, pdfData);
                
                String Category = resultSet.getString("Category");
                String college = resultSet.getString("College");
                String reserachType = resultSet.getString("ResearchType");
                JPanel tagging = createTaggingPanel(Category, college,reserachType, preferredWidth);                
                
                int columnMargin = 1 / 2; 
                ((GridLayout) rowPanel.getLayout()).setHgap(columnMargin);
                
                tagging.setPreferredSize(new Dimension(355, tagging.getPreferredSize().height));

                rowPanel.add(paper);
                
                JPanel secondColumnPanel = new JPanel(new BorderLayout());
                secondColumnPanel.add(tagging, BorderLayout.WEST); 
                secondColumnPanel.setBackground(Color.WHITE);
                rowPanel.add(secondColumnPanel); 

                PapersPanel.add(rowPanel);

            }
            
            JLabel papersLabel = new JLabel("   Papers (" + paperCount + ")");
            papersLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            papersLabel.setForeground(Color.BLACK);
            papersLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            dashboardCountPapers.add(papersLabel);
            
            JLabel taggingLabel = new JLabel("   Tagging");
            taggingLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            taggingLabel.setForeground(Color.BLACK);
            taggingLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            dashboardtaggingPapers.add(taggingLabel);
            
            dashboardCountPapers.revalidate();
            dashboardCountPapers.repaint();
            PapersPanel.revalidate();
            PapersPanel.repaint();
            
            resultSet.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }    
    // Method para sa MY LIBRARY
    private void showPapersByAuthor(int preferredWidth) {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            String query = "SELECT ResearchID, ResearchType, ResearchData, ResearchName, Authors, Category, College, PublishDate FROM research_papers " +
                    "WHERE Authors LIKE '%" + teacherName + "%'";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            int paperCount = 0;
            ResultSet countResultSet = connection.createStatement().executeQuery("SELECT COUNT(*) FROM research_papers WHERE Authors LIKE '%" + teacherName + "%'");
            if (countResultSet.next()) {
                paperCount = countResultSet.getInt(1);
            }
            countResultSet.close();            
            JLabel papersLabel = new JLabel("   Papers (" + paperCount + ")");
            papersLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            papersLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            papersLabel.setForeground(Color.BLACK);
            
            // Second column: "Tagging"
            JLabel taggingLabel = new JLabel("   Tagging");
            taggingLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            taggingLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            taggingLabel.setForeground(Color.BLACK);
           
            while (resultSet.next()) {
                String researchName = resultSet.getString("ResearchName");
                String authors = resultSet.getString("Authors");
                String publishDate = resultSet.getString("PublishDate");
                byte[] pdfData = resultSet.getBytes("ResearchData");

                JPanel rowPanel = new JPanel(new GridLayout(1, 2)); 
                rowPanel.setPreferredSize(new Dimension(930, 150)); 
                rowPanel.setMaximumSize(new Dimension(930, 150)); 
                rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date;
                try {
                    date = sqlDateFormat.parse(publishDate);
                } catch (ParseException e) {
                    e.printStackTrace(); 
                    return ;
                }
                
                SimpleDateFormat desiredFormat = new SimpleDateFormat("MMMM dd, yyyy");              
                publishDate	= desiredFormat.format(date);                
                JPanel paper = createResearchPanel(researchName, authors, publishDate, 200, pdfData);
                
                String Category = resultSet.getString("Category");
                String college = resultSet.getString("College");
                String reserachType = resultSet.getString("ResearchType");
                JPanel tagging = createTaggingPanel(Category, college,reserachType, preferredWidth);
                
                int columnMargin = 1 / 2; 
                ((GridLayout) rowPanel.getLayout()).setHgap(columnMargin);
                
                tagging.setPreferredSize(new Dimension(355, tagging.getPreferredSize().height));

                rowPanel.add(paper);
                
                JPanel secondColumnPanel = new JPanel(new BorderLayout());
                secondColumnPanel.add(tagging, BorderLayout.WEST); 
                secondColumnPanel.setBackground(Color.WHITE);
                rowPanel.add(secondColumnPanel);

            }
            resultSet.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }    
    // Method para sa VIEW MORE PAPER
    private void fetchmorepapersFromDatabase(int preferredWidth, String category) {
    		PapersPanel.removeAll();
        	dashboardCountPapers.removeAll();  
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            String query = "SELECT ResearchID, ResearchData, ResearchType, ResearchName, Authors, Category, College, PublishDate FROM research_papers " +
                    "WHERE Category LIKE '%" + category + "%' ";
            
            PreparedStatement statement = connection.prepareStatement(query);
            int paperCount = 0;

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
               	paperCount ++;
               	String researchName = resultSet.getString("ResearchName");
                String authors = resultSet.getString("Authors");
                String publishDate = resultSet.getString("PublishDate");
                byte[] pdfData = resultSet.getBytes("ResearchData");

                JPanel rowPanel = new JPanel(new GridLayout(1, 2)); 
                rowPanel.setPreferredSize(new Dimension(930, 150)); 
                rowPanel.setMaximumSize(new Dimension(930, 150)); 
                rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date;
                try {
                    date = sqlDateFormat.parse(publishDate);
                } catch (ParseException e) {
                    e.printStackTrace(); 
                    return ;
                }                
                SimpleDateFormat desiredFormat = new SimpleDateFormat("MMMM dd, yyyy");                
                publishDate	= desiredFormat.format(date);                
                JPanel paper = createResearchPanel(researchName, authors, publishDate, 200, pdfData);                
                String Category = resultSet.getString("Category");
                String college = resultSet.getString("College");
                String reserachType = resultSet.getString("ResearchType");
                JPanel tagging = createTaggingPanel(Category, college,reserachType, preferredWidth);
                
                int columnMargin = 1 / 2; 
                ((GridLayout) rowPanel.getLayout()).setHgap(columnMargin);               
                tagging.setPreferredSize(new Dimension(355, tagging.getPreferredSize().height));
                rowPanel.add(paper);
                
                JPanel secondColumnPanel = new JPanel(new BorderLayout());
                secondColumnPanel.add(tagging, BorderLayout.WEST);
                secondColumnPanel.setBackground(Color.WHITE);
                rowPanel.add(secondColumnPanel);
			JLabel papersLabel = new JLabel("   Papers (" + paperCount + ")");
            papersLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            papersLabel.setForeground(Color.BLACK);
            papersLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            dashboardCountPapers.add(papersLabel);
            
            JLabel taggingLabel = new JLabel("   Tagging");
            taggingLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            taggingLabel.setForeground(Color.BLACK);
            taggingLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            dashboardtaggingPapers.add(taggingLabel);
            
            PapersPanel.add(rowPanel);
            }

            PapersPanel.revalidate();
            PapersPanel.repaint();
            
            PapersPanel.setVisible(true);
    	    boardpanelScrollBar.setVisible(false);
    		boardpanel.setVisible(false);
    		HomeScrollBar.setVisible(false);
    		homePanel.setVisible(false);

            resultSet.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Method para sa bookmark and nag read from the database
    private void fetchBookmarkDataFromDatabase(int preferredWidth, String searchTerm, String category) {
        try {
            bookmarkedPanel.removeAll();
            bookmarkCountPapers.removeAll();  
            
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            String baseQuery = "SELECT ap.ResearchID, ap.ResearchType, ap.ResearchData, ap.ResearchName, ap.Authors, ap.Category, ap.College, ap.PublishDate " +
                    "FROM research_papers ap " +
                    "JOIN bookmarks b ON ap.ResearchName = b.researchName " +
                    "JOIN teacher s ON b.user_name = s.teacher_name " +
                    "WHERE s.teacher_name = ?";
            
            int paperCount = 0;

            if (searchTerm != null && !searchTerm.isEmpty() && selectedOption.equals("all")) {
                baseQuery += " AND ap.ResearchName LIKE ?";
            }
            
            if (searchTerm == null && !selectedOption.equals("all")) {
                baseQuery += " AND ap.ResearchType LIKE ?";
            }
            
            if (searchTerm != null && !searchTerm.isEmpty() && !selectedOption.equals("all")) {
                baseQuery += " AND ap.ResearchName LIKE ? AND ap.ResearchType LIKE ?";
            }
            
            PreparedStatement statement = connection.prepareStatement(baseQuery);
            statement.setString(1, teacherName);
            
            if (searchTerm == null && !selectedOption.equals("all")) {
                statement.setString(2, "%" + selectedOption + "%");
            }
            if (searchTerm != null && !searchTerm.isEmpty() && selectedOption.equals("all")) {
                statement.setString(2, "%" + searchTerm + "%");
            }
            
            if (searchTerm != null && !searchTerm.isEmpty() && !selectedOption.equals("all")) {
                statement.setString(2, "%" + searchTerm + "%");
                statement.setString(3, "%" + selectedOption + "%");
            }
            
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                paperCount ++;
                String researchName = resultSet.getString("ResearchName");
                String authors = resultSet.getString("Authors");
                String publishDate = resultSet.getString("PublishDate");
                byte[] pdfData = resultSet.getBytes("ResearchData");
                
                JPanel rowPanel = new JPanel(new GridLayout(1, 2)); 
                rowPanel.setPreferredSize(new Dimension(930, 150)); 
                rowPanel.setMaximumSize(new Dimension(930, 150)); 
                rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                                
                SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date;
                try {
                    date = sqlDateFormat.parse(publishDate);
                } catch (ParseException e) {
                    e.printStackTrace(); 
                    return ;
                }
                
                SimpleDateFormat desiredFormat = new SimpleDateFormat("MMMM dd, yyyy");
                
                publishDate	= desiredFormat.format(date);
                JPanel paper = createResearchPanel(researchName, authors, publishDate, 508, pdfData);

                String Category = resultSet.getString("Category");
                String college = resultSet.getString("College");
                String reserachType = resultSet.getString("ResearchType");
                JPanel tagging = createTaggingPanel(Category, college,reserachType, preferredWidth);
                
                int columnMargin = 1 / 2; 
                ((GridLayout) rowPanel.getLayout()).setHgap(columnMargin);
                
                tagging.setPreferredSize(new Dimension(355, tagging.getPreferredSize().height));

                rowPanel.add(paper);
                
                JPanel secondColumnPanel = new JPanel(new BorderLayout());
                secondColumnPanel.add(tagging, BorderLayout.WEST); 
                secondColumnPanel.setBackground(Color.WHITE);
                rowPanel.add(secondColumnPanel);

                bookmarkedPanel.add(rowPanel);
 
            }
            JLabel papersLabel = new JLabel("   Papers (" + paperCount + ")");
            papersLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            papersLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            papersLabel.setForeground(Color.BLACK);
            bookmarkCountPapers.add(papersLabel);
            
            JLabel taggingLabel = new JLabel("   Tagging");
            taggingLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1) );
            taggingLabel.setFont(DBMPL.deriveFont(Font.BOLD, 13));
            taggingLabel.setForeground(Color.BLACK);
            bookmarktaggingPapers.add(taggingLabel);
            bookmarkCountPapers.revalidate();
            bookmarkCountPapers.repaint();
            
            bookmarkedPanel.revalidate();
            bookmarkedPanel.repaint();

            resultSet.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Method para mag create ng research panel
    private JPanel createResearchPanel(String researchName, String authors, String publishDate, int preferredWidth, byte[] pdfData) {
    	int topMargin = 10;
    	int leftMargin = 10;
    	int bottomMargin = 10;
    	int rightMargin = 10;
    	
    	int top = 4;
    	int bottom = 3;

    	Border marginBorder = BorderFactory.createEmptyBorder(topMargin, leftMargin, bottomMargin, rightMargin);
    	Border labelBorder = BorderFactory.createEmptyBorder(top, 0, bottom, 0);

    	JPanel researchPanel = new JPanel();
    	researchPanel.setLayout(new BoxLayout(researchPanel, BoxLayout.Y_AXIS)); 
    	researchPanel.setBackground(Color.WHITE);
    	researchPanel.setOpaque(true);
    	
    	String htmldisplayTitle = "<html><b</b> " + researchName.replace("\n", "<br>") + "</html>";
        JLabel nameLabel = new JLabel();
        nameLabel.setText(htmldisplayTitle);
        nameLabel.setForeground(new Color(48, 64, 141)); // Blue color
        nameLabel.setFont(DBMPL.deriveFont(Font.BOLD, 15));
        
        JLabel authorsLabel = new JLabel("" + authors);
        authorsLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        JLabel publishLabel = new JLabel("" + publishDate);
        publishLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        
        JLabel clickableLabel = createClickableLabel(researchName, pdfData);
        JLabel ClickableBookmarkLabel = createClickableBookmarkLabel(researchName);
        
        researchPanel.setLayout(new BoxLayout(researchPanel, BoxLayout.Y_AXIS));     

        JPanel clickLabels = new JPanel();
        clickLabels.setOpaque(false);
        clickLabels.setLayout(new BoxLayout(clickLabels, BoxLayout.X_AXIS));
        clickLabels.add(clickableLabel);
        clickLabels.add(ClickableBookmarkLabel);
        clickLabels.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel namePanel = new JPanel();
    	researchPanel.add(namePanel);
    	namePanel.add(nameLabel);
    	namePanel.setBackground(Color.WHITE);
    	namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.X_AXIS));

    	researchPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.BLACK, 1), marginBorder));
    	publishLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.WHITE, 0), labelBorder));
    	clickLabels.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.WHITE, 0), labelBorder));
    	researchPanel.add(Box.createVerticalGlue());
    	researchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    	namePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    	authorsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    	publishLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    	clickLabels.setAlignmentX(Component.LEFT_ALIGNMENT);
    	
    	researchPanel.add(Box.createVerticalStrut(3));
        researchPanel.add(authorsLabel);
        researchPanel.add(publishLabel);
        researchPanel.add(clickLabels);

        
        return researchPanel;
    }
    // Method tagging pag nag search
    private JPanel createTaggingPanel(String category, String college, String reserachType, int preferredWidth) {
    	int topMargin = 10;
    	int leftMargin = 10;
    	int bottomMargin = 10;
    	int rightMargin = 10;

    	Border marginBorder = BorderFactory.createEmptyBorder(topMargin, leftMargin, bottomMargin, rightMargin);
    	JPanel taggingPanel = new JPanel();
    	taggingPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.BLACK, 1), marginBorder));

    	taggingPanel.setLayout(new BoxLayout(taggingPanel, BoxLayout.Y_AXIS));
    	taggingPanel.setBackground(Color.WHITE);
    	taggingPanel.setOpaque(true);

    	JLabel categoryLabel = new JLabel("• "  +category);
        categoryLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13)); 
        categoryLabel.setForeground(Color.GRAY);
        JLabel reserachTypeLabel = new JLabel("• "  +reserachType);
        reserachTypeLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        reserachTypeLabel.setForeground(Color.GRAY);
        JLabel collegeLabel = new JLabel(college);
        collegeLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        collegeLabel.setForeground(Color.GRAY);
        
        taggingPanel.add(Box.createVerticalStrut(20));
        taggingPanel.add(categoryLabel);      
        taggingPanel.add(Box.createVerticalStrut(5));
        taggingPanel.add(reserachTypeLabel);
        taggingPanel.add(Box.createVerticalStrut(10));
        taggingPanel.add(collegeLabel);

        return taggingPanel;
    }
    // Method suggested research para sa dashboard
    private void updateSuggestionPanel(String searchTerm) {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            String query = "SELECT ResearchName, ResearchData FROM research_papers WHERE ResearchName LIKE ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, "%" + searchTerm + "%");

            ResultSet resultSet = statement.executeQuery();
            
            for (int i = 0; i < 10; i++) {
                resultSet.next();
            }

            suggestionpanel.removeAll();

            int rowCount = 0;
            do {
                if (!resultSet.next() || rowCount >= 5) {
                    break; 
                }
                
                String researchName = resultSet.getString("ResearchName");
                byte[] pdfData = resultSet.getBytes("ResearchData");

                JLabel researchLabel = new JLabel("<html><u>" + researchName + "</u></html>");
                researchLabel.setForeground(new Color(48, 64, 141)); // Blue color
                Font DBMPL = loadFontFromPackage("/Fonts/TT Interphases Pro Trial Medium.ttf", Font.BOLD, 18);
                if (DBMPL != null) {
                	researchLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 12));
                }
                researchLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                researchLabel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        showPdfFromByteArray(pdfData);
                        boardpanel.setVisible(true);
                        homePanel.setVisible(false);
                        HomeScrollBar.setVisible(false);
                        boardpanelScrollBar.setVisible(true);
                        searchbarPanel.setVisible(true);
                        displaypapersPanel.setVisible(false);
                        abstractPanel.setVisible(true);
                        dashboardPanel.setBounds(309, 72, 900, 1128);
                        getAbstractFromDatabase(researchName);
                        
                    }

                    public void mouseEntered(MouseEvent e) {
                        researchLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); 
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        researchLabel.setCursor(Cursor.getDefaultCursor()); 
                    }
                });

                suggestionpanel.add(researchLabel);
                rowCount++;
            } while (rowCount < 5);

            if (rowCount > 0) {
                suggestionpanel.revalidate();
                suggestionpanel.repaint();
            } else {
                suggestionpanel.setVisible(false);
            }

            resultSet.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Method para mag load yung Information Technology Pdf to image panel or yung naka display sa dashboard 
    private void loadInformationTechImageToPanel(JPanel panel) {	
	    try {
	        Connection connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/library_management", "root", "uT7$@kY2wPz9");

	        String category = "Information Technology";
	        String query = "SELECT ResearchName, ResearchData, PublishDate FROM research_papers WHERE Category = '" + category + "' LIMIT 5";
	        PreparedStatement statement = connection.prepareStatement(query);
	        ResultSet resultSet = statement.executeQuery();          
	        panel.removeAll();

	        if (resultSet.next()) {
	            do {	            	
	                String researchName = resultSet.getString("ResearchName");
	                String htmlResearchName = "<html>" + researchName.replace("\n", "<br>") + "</html>";
	                String publishdate = resultSet.getString("PublishDate");
	                byte[] pdfData = resultSet.getBytes("ResearchData");
	                JLabel clickableLabel = createClickableLabel(researchName, pdfData);
	                JLabel ClickableBookmarkLabel = createClickableBookmarkLabel(researchName);

	                try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfData))) {
	                    PDFRenderer pdfRenderer = new PDFRenderer(document);

	                    int pageIndex = 0;

	                    BufferedImage originalImage = pdfRenderer.renderImage(pageIndex);

	                    int newWidth = 135;  
	                    int newHeight = 193;
	                    Image resizedImage = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

	                    ImageIcon resizedIcon = new ImageIcon(resizedImage);

	                    JLabel imageLabel = new JLabel(resizedIcon);  	                    
	                    imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
	                    JPanel imagepanel = new JPanel();
	                    imagepanel.setBackground(Color.WHITE);
	                    imagepanel.setOpaque(false);
	                    imagepanel.add(imageLabel);

	                    JPanel mixpanel = new JPanel();
	                    mixpanel.setOpaque(false);   	                    
	                    mixpanel.setLayout(new BoxLayout(mixpanel, BoxLayout.Y_AXIS));
	                    mixpanel.setAlignmentX(Component.LEFT_ALIGNMENT);
	                    
	                    JLabel researchNameLabel = new JLabel(htmlResearchName);
                        researchNameLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 10));
                        researchNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        researchNameLabel.setAlignmentY(Component.TOP_ALIGNMENT);
                        researchNameLabel.setPreferredSize(null);
                        
                        JLabel publishDateLabel = new JLabel(publishdate);
                        publishDateLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 10));             
                        JPanel publishDatePanel = new JPanel();
                        publishDatePanel.add(publishDateLabel);
                        publishDatePanel.add(Box.createHorizontalStrut(77));   
                        publishDatePanel.setOpaque(false);
                        
	                    JPanel NamePanel = new JPanel();
	                    NamePanel.setLayout(new BoxLayout(NamePanel, BoxLayout.X_AXIS));
	                    NamePanel.setOpaque(true);
	                    NamePanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0)); 
	                    NamePanel.setPreferredSize(new Dimension(100, 100));
	                    NamePanel.add(researchNameLabel);
	                    NamePanel.setOpaque(false);

	                    JPanel clickLabels = new JPanel();
	                    clickLabels.setLayout(new BoxLayout(clickLabels, BoxLayout.X_AXIS));	
	                    clickLabels.add(clickableLabel);
	                    clickLabels.add(ClickableBookmarkLabel);
	                    clickLabels.add(Box.createHorizontalStrut(100));   	                    
	                    clickLabels.setOpaque(false);
                   
	                    mixpanel.add(imagepanel);
	                    mixpanel.add(Box.createVerticalStrut(3));
	                    mixpanel.add(NamePanel);
	                    mixpanel.add(Box.createVerticalStrut(10));
	                    mixpanel.add(publishDatePanel);
	                    mixpanel.add(Box.createVerticalStrut(3));
	                    mixpanel.add(clickLabels);
	                    	                    	                    
	                    panel.add(mixpanel);
	                    NamePanel.repaint();

	                } catch (Exception e) {
	                    e.printStackTrace();
	                }
	            } while (resultSet.next());  
	        }

	        panel.revalidate();
	        panel.repaint();

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
    // Method para mag load yung computer science Pdf to image panel or yung naka display sa dashboard  
    private void loadComSciPdfImagesToPanel(JPanel panel) {	
	    try {
	        Connection connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/library_management", "root", "uT7$@kY2wPz9");

	        String category = "Computer Science";
	        String query = "SELECT ResearchName, ResearchData, PublishDate FROM research_papers WHERE Category = '" + category + "' LIMIT 5";
	        PreparedStatement statement = connection.prepareStatement(query);
	        ResultSet resultSet = statement.executeQuery();          
	        panel.removeAll();

	        if (resultSet.next()) {
	            do {	            	
	                String researchName = resultSet.getString("ResearchName");
	                String htmlResearchName = "<html>" + researchName.replace("\n", "<br>") + "</html>";
	                String publishdate = resultSet.getString("PublishDate");
	                byte[] pdfData = resultSet.getBytes("ResearchData");
	                JLabel clickableLabel = createClickableLabel(researchName, pdfData);
	                JLabel ClickableBookmarkLabel = createClickableBookmarkLabel(researchName);

	                try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfData))) {
	                    PDFRenderer pdfRenderer = new PDFRenderer(document);

	                    int pageIndex = 0;

	                    BufferedImage originalImage = pdfRenderer.renderImage(pageIndex);

	                    int newWidth = 135;  
	                    int newHeight = 193;
	                    Image resizedImage = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

	                    ImageIcon resizedIcon = new ImageIcon(resizedImage);

	                    JLabel imageLabel = new JLabel(resizedIcon);  	                    
	                    imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
	                    JPanel imagepanel = new JPanel();
	                    imagepanel.setBackground(Color.WHITE);
	                    imagepanel.setOpaque(false);
	                    imagepanel.add(imageLabel);

	                    JPanel mixpanel = new JPanel();
	                    mixpanel.setOpaque(false);   	                    
	                    mixpanel.setLayout(new BoxLayout(mixpanel, BoxLayout.Y_AXIS));
	                    mixpanel.setAlignmentX(Component.LEFT_ALIGNMENT);
	                    
	                    JLabel researchNameLabel = new JLabel(htmlResearchName);
                        researchNameLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 10));
                        researchNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        researchNameLabel.setAlignmentY(Component.TOP_ALIGNMENT);
                        researchNameLabel.setPreferredSize(null);
                        
                        JLabel publishDateLabel = new JLabel(publishdate);
                        publishDateLabel.setFont(DBMPL.deriveFont(Font.PLAIN, 10));             
                        JPanel publishDatePanel = new JPanel();
                        publishDatePanel.add(publishDateLabel);
                        publishDatePanel.add(Box.createHorizontalStrut(77));   
                        publishDatePanel.setOpaque(false);
                        
	                    JPanel NamePanel = new JPanel();
	                    NamePanel.setLayout(new BoxLayout(NamePanel, BoxLayout.X_AXIS));
	                    NamePanel.setOpaque(true);
	                    NamePanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0)); 
	                    NamePanel.setPreferredSize(new Dimension(100, 100));
	                    NamePanel.add(researchNameLabel);
	                    NamePanel.setOpaque(false);

	                    JPanel clickLabels = new JPanel();
	                    clickLabels.setLayout(new BoxLayout(clickLabels, BoxLayout.X_AXIS));	
	                    clickLabels.add(clickableLabel);
	                    clickLabels.add(ClickableBookmarkLabel);
	                    clickLabels.add(Box.createHorizontalStrut(100));   	                    
	                    clickLabels.setOpaque(false);
                   
	                    mixpanel.add(imagepanel);
	                    mixpanel.add(Box.createVerticalStrut(3));
	                    mixpanel.add(NamePanel);
	                    mixpanel.add(Box.createVerticalStrut(10));
	                    mixpanel.add(publishDatePanel);
	                    mixpanel.add(Box.createVerticalStrut(3));
	                    mixpanel.add(clickLabels);
	                    	                    	                    
	                    panel.add(mixpanel);
	                    NamePanel.repaint();

	                } catch (Exception e) {
	                    e.printStackTrace();
	                }
	            } while (resultSet.next());  
	        }

	        panel.revalidate();
	        panel.repaint();

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
    // Method para mag show yung PDF Document
    private void showPdfFromByteArray(byte[] pdfData) {
        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(pdfData)) {
            document = PDDocument.load(byteArrayInputStream);
            renderer = new PDFRenderer(document);
            currentPage = 0;         
            pdf.removeAll();            
            revalidate();
            repaint();

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading PDF data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    // Method para sa VIEW PAPER
    private JLabel createClickableLabel(String researchName, byte[] data) {
        JLabel clickableLabel = new JLabel(new ImageIcon(AdminDashboard.class.getResource("/Pictures/ViewPaperMini.png")));
        clickableLabel.setSize(20,20);
        clickableLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clickableLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            	
            	boardpanel.setVisible(true);
            	bookmarksPanel.setVisible(false);
            	dashboardPanel.setVisible(true);
                showPdfFromByteArray(data);
				boardpanel.setVisible(true);
                homePanel.setVisible(false);
                HomeScrollBar.setVisible(false);
                boardpanelScrollBar.setVisible(true);
                searchbarPanel.setVisible(true);
                displaypapersPanel.setVisible(false);
                abstractPanel.setVisible(true);
                dashboardPanel.setBounds(309, 72, 900, 1128);
                getAbstractFromDatabase(researchName);
                
}
        });

        return clickableLabel;
    }
    // Method para gumawa ng button
    private JLabel createClickableBookmarkLabel(String researchName) {
        JLabel ClickableBookmarkLabel;        
        if (checkBookmarkStatus(researchName, teacherName)) {
            ClickableBookmarkLabel = new JLabel(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bookmarkMiniBlue.png")));
 
        } else {
            ClickableBookmarkLabel = new JLabel(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bookmarkMini.png")));                     
        } 
        ClickableBookmarkLabel.setSize(20,20);
        ClickableBookmarkLabel.repaint();
        ClickableBookmarkLabel.revalidate();
        ClickableBookmarkLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ClickableBookmarkLabel.addMouseListener(new MouseAdapter() {
        	@Override
        	public void mouseClicked(MouseEvent e) {
        		saveBookmarkAndUpdateLabel(researchName, ClickableBookmarkLabel);
        	    
        	}

        });

        return ClickableBookmarkLabel;
        
    }
    // Method para cheker if nakabookmark nasa Mysql or Database
    private boolean checkBookmarkStatus(String researchName, String name) {
        boolean isBookmarked = false;
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            // Check if the bookmark exists for the teacher and researchName
            String checkExistsQuery = "SELECT COUNT(*) AS count FROM bookmarks WHERE user_name = ? AND ResearchName = ?";
            try (PreparedStatement checkExistsStatement = connection.prepareStatement(checkExistsQuery)) {
                checkExistsStatement.setString(1, name);
                checkExistsStatement.setString(2, researchName);


                ResultSet countResultSet = checkExistsStatement.executeQuery();
                countResultSet.next();
                int bookmarkCount = countResultSet.getInt("count");

                if (bookmarkCount > 0) {
                    isBookmarked = true;
                    
                }
            }

            connection.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return isBookmarked;
    }
    // Method para sa button na maliit sa bookmark
    private void saveBookmarkAndUpdateLabel(String researchName, JLabel labelToUpdate) {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            String checkExistsQuery = "SELECT COUNT(*) AS count FROM bookmarks WHERE user_name = ? AND researchName = ?";
            try (PreparedStatement checkExistsStatement = connection.prepareStatement(checkExistsQuery)) {
                checkExistsStatement.setString(1, teacherName);
                checkExistsStatement.setString(2, researchName);

                ResultSet countResultSet = checkExistsStatement.executeQuery();
                countResultSet.next();
                int bookmarkCount = countResultSet.getInt("count");

                if (bookmarkCount == 0) {
                    String insertQuery = "INSERT INTO bookmarks (user_name, researchName) VALUES (?, ?)";
                    try (PreparedStatement insertStatement = connection.prepareStatement(insertQuery)) {
                        insertStatement.setString(1, teacherName);
                        insertStatement.setString(2, researchName);
                        insertStatement.executeUpdate();
                        labelToUpdate.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bookmarkMiniBlue.png")));

                    }
                } else {
                    String deleteQuery = "DELETE FROM bookmarks WHERE user_name = ? AND ResearchName = ?";
                    PreparedStatement statement = connection.prepareStatement(deleteQuery);
                                        
                    statement.setString(1, teacherName); 
                    statement.setString(2, researchName); 
                    statement.executeUpdate();
                    labelToUpdate.setIcon(new ImageIcon(AdminDashboard.class.getResource("/Pictures/bookmarkMini.png")));
                }
          }
            connection.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    // Method para mag save sa abstract and update the label
    private void saveAbstractBookmarkAndUpdateLabel(String researchName) {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            String checkExistsQuery = "SELECT COUNT(*) AS count FROM bookmarks WHERE user_name = ? AND researchName = ?";
            try (PreparedStatement checkExistsStatement = connection.prepareStatement(checkExistsQuery)) {
                checkExistsStatement.setString(1, teacherName);
                checkExistsStatement.setString(2, researchName);

                ResultSet countResultSet = checkExistsStatement.executeQuery();
                countResultSet.next();
                int bookmarkCount = countResultSet.getInt("count");

                if (bookmarkCount == 0) {
                    String insertQuery = "INSERT INTO bookmarks (user_name, researchName) VALUES (?, ?)";
                    try (PreparedStatement insertStatement = connection.prepareStatement(insertQuery)) {
                        insertStatement.setString(1, teacherName);
                        insertStatement.setString(2, researchName);
                        insertStatement.executeUpdate();
                        showTimedMessage("Bookmark Added", "Success", JOptionPane.INFORMATION_MESSAGE, 2000);
						abtsractBookmarkLabel.removeAll();
                    }
                } 
                if (bookmarkCount != 0){
                    String deleteQuery = "DELETE FROM bookmarks WHERE user_name = ? AND ResearchName = ?";
                    PreparedStatement statement = connection.prepareStatement(deleteQuery);                                       
                    statement.setString(1, teacherName); 
                    statement.setString(2, researchName); 
                    statement.executeUpdate();
			        showTimedMessage("Bookmark Removed!", "Success", JOptionPane.INFORMATION_MESSAGE, 2000);
					abtsractBookmarkLabel.removeAll();
                }
          }
            connection.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    // Method may lalabas na toast message para sa bookmark abstract
    private void showTimedMessage(String message, String title, int messageType, int displayTime) {
        JDialog dialog = new JDialog();
        dialog.setUndecorated(true); 
        dialog.setSize(300, 100);
        dialog.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new LineBorder(Color.GRAY));
        panel.setOpaque(true);
        panel.setLayout(new BorderLayout());

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(DBMPL.deriveFont(Font.PLAIN, 13));
        panel.add(label, BorderLayout.CENTER);
        dialog.getContentPane().add(panel);

        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                dialog.dispose();
                timer.cancel();
            }
        }, displayTime);

        dialog.setVisible(true);
    }
    // Method para mag load yung font from package
    private Font loadFontFromPackage(String path, int style, float size) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, getClass().getResourceAsStream(path)).deriveFont(style, size);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    //Main method connected to login
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        	AdminLogin frame = new AdminLogin();
            frame.setVisible(true);
        });
    }
}
