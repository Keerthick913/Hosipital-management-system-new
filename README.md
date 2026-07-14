# Hospital Management System (HMS)
### A Java Swing Desktop Application

---

## Features

| Feature | Details |
|---------|---------|
| **3 Role Logins** | Separate login tabs for Patient, Doctor, Admin |
| **Patient Portal** | Book appointments, view status, view prescriptions & bills |
| **Doctor Portal** | Accept/Reject appointments, write prescriptions, add medicines with prices |
| **Admin Portal** | Add/deactivate doctors & patients, view all records in table format |
| **Pricing** | Consultation fee shown at booking + per-medicine prices in prescriptions |
| **No External DB** | Uses file-based storage (`hms_data/` folder) — no JDBC driver needed |

---

## Requirements

- **Java JDK 17 or higher** (with `javac` compiler)
- No other dependencies

### Install JDK
- **Ubuntu/Debian:** `sudo apt install default-jdk`
- **macOS:** `brew install openjdk@17`  
- **Windows:** Download from https://adoptium.net

---

## How to Run

### Linux / macOS
```bash
chmod +x run.sh
./run.sh
```

### Windows
Double-click `run.bat`  
— or —  
```
run.bat
```

### Manual (any OS)
```bash
mkdir out
javac -d out $(find src -name "*.java")
java -cp out com.hms.Main
```

---

## Default Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Doctor | `drsmith` | `doc123` |
| Doctor | `drpatel` | `doc456` |
| Patient | `patient1` | `pat123` |

New patients can self-register using the **"Register Here"** link on the login screen.

---

## Project Structure

```
HMS/
├── src/main/java/com/hms/
│   ├── Main.java                    ← Entry point
│   ├── model/
│   │   ├── User.java
│   │   ├── Doctor.java
│   │   ├── Patient.java
│   │   ├── Appointment.java
│   │   ├── Prescription.java
│   │   └── Medicine.java
│   ├── dao/
│   │   └── HospitalDAO.java         ← All data operations
│   ├── util/
│   │   └── DataStore.java           ← File-based storage engine
│   └── ui/
│       ├── LoginFrame.java          ← Login (3 tabs: Patient/Doctor/Admin)
│       ├── RegisterFrame.java       ← Patient self-registration
│       ├── PatientDashboard.java    ← Patient portal
│       ├── DoctorDashboard.java     ← Doctor portal
│       ├── AdminDashboard.java      ← Admin portal
│       └── StatusRenderer.java     ← Color-coded appointment status
├── run.sh                           ← Linux/macOS build & run
├── run.bat                          ← Windows build & run
└── README.md
```

---

## Workflow

### Step-by-step User Flow

```
1. PATIENT logs in → Books appointment
        ↓
2. DOCTOR sees pending appointment
        ↓
3. DOCTOR accepts/rejects
        ↓ (if accepted)
4. DOCTOR marks appointment COMPLETED
5. DOCTOR writes prescription + adds medicines (with prices)
        ↓
6. PATIENT views prescription & bill
   (Consultation Fee + Medicine Total = Grand Total)
        ↓
7. ADMIN can view ALL records at any time
   + Add/deactivate doctors and patients
```

---

## Data Storage

Data is stored in the `hms_data/` folder (auto-created on first run):
- `users.csv`
- `doctors.csv`
- `patients.csv`
- `appointments.csv`
- `prescriptions.csv`
- `medicines.csv`

Each file uses `|` as a delimiter. Data persists between runs.

---

## Screenshots (Feature Summary)

**Login Screen** — Three tabs: Patient, Doctor, Admin with sample credential hints

**Patient Dashboard**
- Tab 1: Book Appointment — Select doctor (shows consultation fee), pick date/time/symptoms
- Tab 2: My Appointments — Table view with color-coded status (PENDING/ACCEPTED/REJECTED/COMPLETED)
- Tab 3: My Prescriptions — Formatted prescription view with itemized bill

**Doctor Dashboard**
- Tab 1: Pending Appointments — Accept or Reject buttons
- Tab 2: All Appointments — Mark as Completed
- Tab 3: Write Prescription — Enter diagnosis, add medicines (name, dosage, duration, price)

**Admin Dashboard**
- Tab 1: Overview — Stats cards (# doctors, # patients, # appointments)
- Tab 2: Manage Doctors — Full table + Add Doctor form
- Tab 3: Manage Patients — Full table with toggle active/inactive
- Tab 4: All Appointments — Complete database view
- Tab 5: All Prescriptions — Complete prescriptions with consultation fee, medicine total, grand total
