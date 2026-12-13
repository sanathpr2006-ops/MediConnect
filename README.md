# MediConnect – Healthcare Management System

**MediConnect** is a web-based Healthcare Management System designed to simplify communication and appointment management between patients, doctors, and administrators.

The platform provides separate dashboards for patients, doctors, and administrators, making healthcare services more organized, accessible, and efficient.

## 🚀 Features

### 👨‍⚕️ Patient Module
- Patient registration and login.
- Secure authentication.
- Book doctor appointments.
- View appointment history.
- Track appointment status.
- Access personal dashboard.

### 🩺 Doctor Module
- Doctor login and dashboard.
- View assigned appointments.
- Monitor patient appointment details.
- Manage appointment status.

### 🛡️ Admin Module
- Admin dashboard.
- View total patients and doctors.
- Monitor all appointments.
- Manage patient information.
- Manage doctor information.
- View appointment and revenue statistics.

## 🛠️ Technologies Used

### Frontend
- HTML5
- CSS3
- JavaScript
- Responsive Web Design

### Backend
- Java
- Spring Boot
- Spring Security
- REST APIs

### Database
- MySQL

### Development Tools
- Eclipse IDE
- MySQL Workbench
- Git
- GitHub
- Apache Tomcat

## 🗄️ Database

MediConnect uses MySQL for storing and managing application data.

The database contains tables for:
- Users
- Patients
- Doctors
- Appointments
- Medical Records
- Blood Donors

Database name: `mediconnect_db`

## 📂 Project Structure

```text
MediConnect/
│
├── frontend/
│   ├── index.html
│   ├── login.html
│   ├── register.html
│   ├── patient-dashboard.html
│   ├── doctor-dashboard.html
│   ├── admin.html
│   ├── doctor-management.html
│   ├── patient-management.html
│   ├── css/
│   ├── js/
│   └── mediconnect-logo.png
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │
│   └── pom.xml
│
└── README.md
```

*Note: Update the structure above if your actual repository uses a different folder arrangement.*

## ⚙️ Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/sanathpr2006-ops/MediConnect.git
```

### 2. Open the Backend

- Open the backend project in Eclipse IDE.
- Make sure Java 17 or later is installed.
- Install the required Maven dependencies.

### 3. Configure MySQL

Create the database:

```sql
CREATE DATABASE mediconnect_db;
```

Configure your MySQL username and password in the backend application configuration.

### 4. Run the Backend

Run the Spring Boot main application:

`MediconnectBackendApplication.java`

The backend runs at:

```text
http://localhost:8081
```

### 5. Run the Frontend

Navigate to the frontend folder and execute:

```bash
python -m http.server 5500
```

Open your browser:

```text
http://localhost:5500
```

## 🔐 Security

- Password encryption using BCrypt.
- Role-based access for different users.
- Spring Security integration.
- REST API-based communication.

## 🎯 Project Objective

The main objective of MediConnect is to develop a centralized healthcare management platform that reduces manual appointment management and improves coordination between patients, doctors, and administrators.

## 🔮 Future Enhancements

- Online doctor consultations.
- Appointment reminders through notifications.
- Online payment integration.
- Advanced medical record management.
- Improved reporting and analytics.
- Deployment with a cloud-hosted database.

## 👨‍💻 Developer

**Developed by:** Sanath PR

**Project Name:** MediConnect

**Domain:** Healthcare Technology

**GitHub Repository:**  
https://github.com/sanathpr2006-ops/MediConnect

---

⭐ If you find this project interesting, consider giving the repository a star!

**MediConnect – Connecting Patients and Doctors for Better Healthcare.**
