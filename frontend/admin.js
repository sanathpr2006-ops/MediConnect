```javascript
// MediConnect Doctor Management

const API_URL = "http://localhost:8081/api/doctors";

const doctorForm = document.getElementById("doctorForm");
const doctorTable = document.getElementById("doctorTable");
const message = document.getElementById("message");


// Display messages
function showMessage(text, isError = false) {
    message.textContent = text;
    message.style.color = isError ? "#e63946" : "#159b70";
}


// Load all doctors
async function loadDoctors() {

    doctorTable.innerHTML = `
        <tr>
            <td colspan="9">Loading doctors...</td>
        </tr>
    `;

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || `Server error: ${response.status}`);
        }

        const doctors = await response.json();

        if (!Array.isArray(doctors)) {
            throw new Error("The doctors API did not return a list.");
        }

        doctorTable.innerHTML = "";

        if (doctors.length === 0) {

            doctorTable.innerHTML = `
                <tr>
                    <td colspan="9">No doctors registered.</td>
                </tr>
            `;

            showMessage("No doctors registered yet.");
            return;
        }

        doctors.forEach(doctor => {

            const doctorId = doctor.doctorId ?? doctor.doctor_id;

            const row = document.createElement("tr");

            const values = [
                doctorId ?? "-",
                doctor.fullName ?? doctor.full_name ?? "-",
                doctor.email ?? "-",
                doctor.specialization ?? "-",
                doctor.qualification ?? "-",
                doctor.experience ?? "-",
                "₹" + (doctor.consultationFee ?? doctor.consultation_fee ?? "0"),
                doctor.availability ?? "-"
            ];

            values.forEach(value => {

                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);

            });

            const actionCell = document.createElement("td");

            const deleteButton = document.createElement("button");

            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-btn";

            deleteButton.addEventListener("click", () => {

                if (doctorId != null) {
                    deleteDoctor(doctorId);
                } else {
                    showMessage("Doctor ID is missing.", true);
                }

            });

            actionCell.appendChild(deleteButton);
            row.appendChild(actionCell);

            doctorTable.appendChild(row);

        });

        showMessage("Doctors loaded successfully.");

    } catch (error) {

        console.error("Load doctors error:", error);

        doctorTable.innerHTML = `
            <tr>
                <td colspan="9">
                    Unable to load doctors. Check the backend.
                </td>
            </tr>
        `;

        showMessage("Error: " + error.message, true);
    }
}


// Add a new doctor
doctorForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const doctor = {

        fullName: document.getElementById("fullName").value.trim(),

        email: document.getElementById("email").value.trim(),

        specialization: document.getElementById("specialization").value.trim(),

        qualification: document.getElementById("qualification").value.trim(),

        experience: Number(document.getElementById("experience").value),

        consultationFee: Number(document.getElementById("consultationFee").value),

        availability: document.getElementById("availability").value

    };

    try {

        const response = await fetch(API_URL, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(doctor)

        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || `Server error: ${response.status}`);
        }

        showMessage(result || "Doctor added successfully!");

        doctorForm.reset();

        await loadDoctors();

    } catch (error) {

        console.error("Add doctor error:", error);

        showMessage("Error: " + error.message, true);
    }

});


// Delete a doctor
async function deleteDoctor(id) {

    if (!confirm("Are you sure you want to delete this doctor?")) {
        return;
    }

    try {

        const response = await fetch(
            API_URL + "/" + encodeURIComponent(id),
            {
                method: "DELETE"
            }
        );

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || `Server error: ${response.status}`);
        }

        showMessage(result || "Doctor deleted successfully!");

        await loadDoctors();

    } catch (error) {

        console.error("Delete doctor error:", error);

        showMessage("Error: " + error.message, true);
    }
}


// Logout
function logout() {

    sessionStorage.clear();

    window.location.href = "login.html";
}


// Load doctors when page opens
loadDoctors();
```