# Research Library System

A Java-based library management system that provides separate interfaces for administrators and students. The system helps manage research papers and library resources with an intuitive graphical user interface.

## Features

- Dual login system for administrators and students
- Admin dashboard for managing library resources
- Student dashboard for accessing research materials
- Secure authentication system
- Remember me functionality
- Custom UI components with rounded borders and modern design
- Integration with MySQL database

## Prerequisites

Before running this application, make sure you have the following installed:

1. Java Development Kit (JDK) 8 or higher
2. MySQL Server (5.7 or higher)
3. MySQL Connector/J (included in the `jar` folder)

## Database Setup

1. Install and start MySQL Server
2. Create a new database named `library_management`
3. Configure the database with the following credentials:
   - Username: `root`
   - Password: `uT7$@kY2wPz9`
   
(Note: You can modify the database credentials in the source code if needed)

## Project Structure

```
.
├── bin/              # Compiled class files
├── jar/              # External dependencies
│   └── papers/       # Research papers storage
├── src/              # Source code
│   ├── Fonts/        # Custom fonts
│   ├── Pictures/     # UI resources
│   └── InformationManagement/  # Main application code
└── run.ps1           # PowerShell script to build and run
```

## How to Run

### Using PowerShell Script (Recommended)

1. Open PowerShell in the project directory
2. Run the application using one of these commands:

```powershell
# Run as student (default)
.\run.ps1

# Run as admin
.\run.ps1 -MainClass InformationManagement.AdminLogin

# Run in foreground mode (shows console output)
.\run.ps1 -Foreground

# Force rebuild and run
.\run.ps1 -Rebuild
```

### Manual Compilation and Execution

1. Open a terminal in the project directory
2. Compile the source files:
```bash
javac -d bin -cp "jar/*" src/InformationManagement/*.java
```
3. Run the application:
```bash
# For student login
java -cp "bin;jar/*" InformationManagement.StudentLogin

# For admin login
java -cp "bin;jar/*" InformationManagement.AdminLogin
```

## Login Credentials

Make sure to set up appropriate login credentials in the MySQL database for both administrators and students before using the system.

## Features

### Administrator Interface
- Manage student accounts
- Add/remove research papers
- Monitor system usage
- Generate reports

### Student Interface
- Browse research papers
- Download materials
- View personal borrowing history
- Update profile

## Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a new Pull Request

## Support

For support and queries, please create an issue in the repository.
