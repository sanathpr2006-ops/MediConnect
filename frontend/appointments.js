
const API_URL = "http://localhost:8081/api/appointments";

const PATIENTS_URL = "http://localhost:8081/api/patients";
const DOCTORS_URL = "http://localhost:8081/api/doctors";

const patientSelect = document.getElementById("patientName");
const doctorSelect = document.getElementById("doctorName");
const dateInput = document.getElementById("appointmentDate");
const timeSelect = document.getElementById("appointmentTime");
const message = document.getElementById("message");

// Generate 10-minute slots from 10:00 AM to 5:50 PM
function generateTimeSlots() {
    const slots = [];

    for (let hour = 10; hour <= 17; hour++) {
        for (let minute = 0; minute < 60; minute += 10) {

            const formattedHour = String(hour).padStart(2, "0");
            const formattedMinute = String(minute).padStart(2, "0");

            slots.push(`${formattedHour}:${formattedMinute}`);
        }
    }

    return slots;
}

// Check weekday
function isWorkingDay(dateString) {
    const date = new Date(dateString + "T00:00:00");
    const day = date.getDay();

    return day !== 0 && day !== 6;
}

// Load available slots for selected doctor and date
async function loadAvailableSlots() {

    const doctor = doctorSelect.value;
    const date = dateInput.value;

    timeSelect.innerHTML = "";

    if (!doctor || !date) {
        timeSelect.innerHTML =
            '<option value="">Select Doctor and Date First</option>';
        return;
    }

    if (!isWorkingDay(date)) {
        timeSelect.innerHTML =
            '<option value="">Weekend - Clinic Closed</option>';

        return;
    }

    timeSelect.innerHTML =
        '<option value="">Loading available slots...</option>';

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to check available appointments.");
        }

        const appointments = await response.json();

        // Find booked slots for this doctor and date
        const bookedSlots = appointments
            .filter(appointment =>
                appointment.doctorName === doctor &&
                appointment.appointmentDate === date &&
                appointment.status?.toUpperCase() === "BOOKED"
            )
            .map(appointment =>
                String(appointment.appointmentTime).substring(0, 5)
            );

        const allSlots = generateTimeSlots();

        const availableSlots = allSlots.filter(
            slot => !bookedSlots.includes(slot)
        );

        timeSelect.innerHTML = "";

        if (availableSlots.length === 0) {
            timeSelect.innerHTML =
                '<option value="">No slots available</option>';
            return;
        }

        const defaultOption = document.createElement("option");
        defaultOption.value = "";
        defaultOption.textContent = "Select Appointment Time";

        timeSelect.appendChild(defaultOption);

        availableSlots.forEach(slot => {

            const option = document.createElement("option");

            option.value = slot;
            option.textContent = slot;

            timeSelect.appendChild(option);
        });

    } catch (error) {

        timeSelect.innerHTML =
            '<option value="">Could not load slots</option>';

        console.error("Slot loading error:", error);
    }
}

// Refresh slots when doctor or date changes
doctorSelect.addEventListener("change", loadAvailableSlots);
dateInput.addEventListener("change", loadAvailableSlots);

// Book appointment
document.getElementById("appointmentForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const appointment = {
            patientName: patientSelect.value.trim(),
            doctorName: doctorSelect.value.trim(),
            appointmentDate: dateInput.value,
            appointmentTime: timeSelect.value,
            reason: document.getElementById("reason").value.trim()
        };

        try {

            const response = await fetch(API_URL, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(appointment)
            });

            const result = await response.text();

            if (!response.ok) {
                throw new Error(result);
            }

            message.textContent = result;
            message.style.color = "#00d4c7";

            document.getElementById("appointmentForm").reset();

            timeSelect.innerHTML =
                '<option value="">Select Doctor and Date First</option>';

            await loadAppointments();

        } catch (error) {

            message.textContent = "Booking failed: " + error.message;
            message.style.color = "#ff7777";

            // Refresh slots in case another request booked the slot
            await loadAvailableSlots();
        }
    });

// Display all appointments
async function loadAppointments() {

    const table = document.getElementById("appointmentTable");

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load appointments.");
        }

        const appointments = await response.json();

        table.innerHTML = "";

        if (appointments.length === 0) {
            table.innerHTML =
                '<tr><td colspan="7">No appointments found.</td></tr>';
            return;
        }

        appointments.forEach(appointment => {

            const row = document.createElement("tr");

            const values = [
                appointment.appointmentId,
                appointment.patientName,
                appointment.doctorName,
                appointment.appointmentDate,
                appointment.appointmentTime,
                appointment.reason,
                appointment.status
            ];

            values.forEach(value => {

                const cell = document.createElement("td");
                cell.textContent = value ?? "";

                row.appendChild(cell);
            });

            table.appendChild(row);
        });

    } catch (error) {

        table.innerHTML =
            '<tr><td colspan="7">Could not load appointments.</td></tr>';

        console.error(error);
    }
}

// Load registered patients and doctors
async function loadDropdowns() {

    try {

        // Load patients
        const patientResponse = await fetch(PATIENTS_URL);

        if (!patientResponse.ok) {
            throw new Error("Could not load patients.");
        }

        const patients = await patientResponse.json();

        patients.forEach(patient => {

            const option = document.createElement("option");

            option.value = patient.fullName;
            option.textContent = patient.fullName;

            patientSelect.appendChild(option);
        });

        // Load doctors
        const doctorResponse = await fetch(DOCTORS_URL);

        if (!doctorResponse.ok) {
            throw new Error("Could not load doctors.");
        }

        const doctors = await doctorResponse.json();

        doctors.forEach(doctor => {

            const option = document.createElement("option");

            option.value = doctor.fullName;
            option.textContent = doctor.fullName;

            doctorSelect.appendChild(option);
        });

    } catch (error) {

        console.error("Dropdown loading error:", error);
    }
}

// Initial page loading
loadAppointments();
loadDropdowns();
