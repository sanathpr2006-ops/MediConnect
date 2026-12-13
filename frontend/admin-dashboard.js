
const API_URL = "http://localhost:8081/api/admin/dashboard";

// Check the current login session
const loggedIn = sessionStorage.getItem("mediconnectLoggedIn");
const role = sessionStorage.getItem("mediconnectRole");
const adminName = sessionStorage.getItem("mediconnectName");

if (loggedIn !== "true" || role !== "ADMIN") {
    window.location.href = "login.html";
} else {
    document.getElementById("adminName").textContent =
        adminName || "Admin";
}

async function loadDashboard() {

    const message = document.getElementById("dashboardMessage");
    const table = document.getElementById("appointmentsTable");

    message.textContent = "";
    table.innerHTML = "<tr><td colspan='6'>Loading appointments...</td></tr>";

    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load dashboard data. Status: " + response.status);
        }

        const data = await response.json();

        document.getElementById("todayAppointments").textContent =
            data.todayAppointments ?? 0;

        document.getElementById("totalPatients").textContent =
            data.totalPatients ?? 0;

        document.getElementById("totalDoctors").textContent =
            data.totalDoctors ?? 0;

        document.getElementById("totalAppointments").textContent =
            data.totalAppointments ?? 0;

        document.getElementById("totalRevenue").textContent =
            data.totalRevenue == null
                ? "Not available"
                : "₹" + data.totalRevenue;

        displayAppointments(data.appointments || []);

    } catch (error) {
        message.textContent = error.message;
        table.innerHTML =
            "<tr><td colspan='6'>Could not load appointments.</td></tr>";
    }
}

function displayAppointments(appointments) {

    const table = document.getElementById("appointmentsTable");
    table.innerHTML = "";

    if (appointments.length === 0) {
        table.innerHTML =
            "<tr><td colspan='6'>No appointments found.</td></tr>";
        return;
    }

    appointments.forEach(appointment => {

        const row = document.createElement("tr");

        const values = [
            appointment.appointment_id,
            appointment.patient_name,
            appointment.doctor_name,
            formatDate(appointment.appointment_date),
            appointment.appointment_time || "-",
            appointment.status || "Unknown"
        ];

        values.forEach((value, index) => {

            const cell = document.createElement("td");

            if (index === 5) {
                const status = document.createElement("span");
                status.textContent = value;

                const normalizedStatus = String(value).toLowerCase();

                status.className = "status";

                if (normalizedStatus.includes("cancel")) {
                    status.classList.add("cancelled");
                } else if (
                    normalizedStatus !== "booked" &&
                    normalizedStatus !== "confirmed" &&
                    normalizedStatus !== "completed"
                ) {
                    status.classList.add("other");
                }

                cell.appendChild(status);
            } else {
                cell.textContent = value ?? "-";
            }

            row.appendChild(cell);
        });

        table.appendChild(row);
    });
}

function formatDate(dateValue) {

    if (!dateValue) {
        return "-";
    }

    const date = new Date(dateValue);

    if (Number.isNaN(date.getTime())) {
        return dateValue;
    }

    return date.toLocaleDateString("en-IN");
}

function logout() {
    sessionStorage.clear();
    window.location.href = "login.html";
}

// Load dashboard when the page opens
if (loggedIn === "true" && role === "ADMIN") {
    loadDashboard();
}
