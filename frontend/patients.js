
const API_URL = "http://localhost:8081/api/patients";

const patientForm = document.getElementById("patientForm");
const patientTable = document.getElementById("patientTable");
const message = document.getElementById("message");

// Load all patients
async function loadPatients() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load patients");
        }

        const patients = await response.json();

        patientTable.innerHTML = "";

        if (patients.length === 0) {
            patientTable.innerHTML =
                '<tr><td colspan="9">No patients registered.</td></tr>';
            return;
        }

        patients.forEach(patient => {
            const row = document.createElement("tr");

            const values = [
                patient.patientId,
                patient.fullName,
                patient.email,
                patient.phone || "-",
                patient.dateOfBirth || "-",
                patient.gender || "-",
                patient.bloodGroup || "-",
                patient.address || "-"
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
                deletePatient(patient.patientId);
            });

            actionCell.appendChild(deleteButton);
            row.appendChild(actionCell);

            patientTable.appendChild(row);
        });

    } catch (error) {
        message.textContent = "Error: " + error.message;
    }
}

// Register a patient
patientForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const patient = {
        fullName: document.getElementById("fullName").value,
        email: document.getElementById("email").value,
        phone: document.getElementById("phone").value,
        dateOfBirth: document.getElementById("dateOfBirth").value || null,
        gender: document.getElementById("gender").value,
        bloodGroup: document.getElementById("bloodGroup").value,
        address: document.getElementById("address").value
    };

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(patient)
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Unable to register patient");
        }

        message.textContent = result;

        patientForm.reset();

        loadPatients();

    } catch (error) {
        message.textContent = "Error: " + error.message;
    }
});

// Delete patient
async function deletePatient(id) {

    if (!confirm("Are you sure you want to delete this patient?")) {
        return;
    }

    try {
        const response = await fetch(API_URL + "/" + id, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Unable to delete patient");
        }

        message.textContent = "Patient deleted successfully!";

        loadPatients();

    } catch (error) {
        message.textContent = "Error: " + error.message;
    }
}

// Logout
function logout() {
    sessionStorage.clear();
    window.location.href = "login.html";
}

// Load patients when page opens
loadPatients();
