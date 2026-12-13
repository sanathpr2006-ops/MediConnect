
const DOCTOR_API = "http://localhost:8081/api/doctors";
const PATIENT_API = "http://localhost:8081/api/patients";

async function loadDashboard() {
    try {
        const [doctorResponse, patientResponse] = await Promise.all([
            fetch(DOCTOR_API),
            fetch(PATIENT_API)
        ]);

        if (!doctorResponse.ok || !patientResponse.ok) {
            throw new Error("Unable to load dashboard information");
        }

        const doctors = await doctorResponse.json();
        const patients = await patientResponse.json();

        document.getElementById("totalDoctors").textContent =
            doctors.length;

        document.getElementById("totalPatients").textContent =
            patients.length;

    } catch (error) {
        console.error("Dashboard error:", error);
        document.getElementById("totalDoctors").textContent = "Error";
        document.getElementById("totalPatients").textContent = "Error";
    }
}

function logout() {
    sessionStorage.clear();
    window.location.href = "login.html";
}

loadDashboard();
