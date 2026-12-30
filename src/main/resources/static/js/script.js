// Backend API URL (Netlify hosts the static frontend and calls the Render API)
const API_URL =
  (location.hostname.endsWith(".netlify.app")
    ? "https://student-management-system-2ywr.onrender.com"
    : "") + "/api/students";

// HTML Elements
const studentForm = document.getElementById("studentForm");
const studentTableBody = document.getElementById("studentTableBody");
const totalStudents = document.getElementById("totalStudents");
const submitBtn = document.getElementById("submitBtn");
const cancelBtn = document.getElementById("cancelBtn");
const formTitle = document.getElementById("formTitle");
const searchInput = document.getElementById("searchInput");
const dateOfBirthInput = document.getElementById("dateOfBirth");

let students = [];

async function getErrorMessage(response, fallbackMessage) {
    const data = await response.json().catch(() => null);

    if (data && data.message) {
        return data.message;
    }

    return fallbackMessage;
}

// 1. Fetch All Students
async function loadStudents() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error(await getErrorMessage(response, "Failed to fetch students"));
        }

        students = await response.json();

        displayStudents(students);

        totalStudents.textContent = students.length;

    } catch (error) {
        console.error("Error:", error);
        alert(error.message || "Unable to load students. Check backend connection.");
    }
}

// 2. Display Students
function displayStudents(studentList) {

    studentTableBody.innerHTML = "";

    if (studentList.length === 0) {
        studentTableBody.innerHTML = `
            <tr>
                <td colspan="7">No students found</td>
            </tr>
        `;
        return;
    }

    studentList.forEach(student => {

        const row = document.createElement("tr");

        const values = [
            student.studentId,
            `${student.firstName} ${student.lastName}`,
            student.email,
            student.phone || "-",
            student.gender || "-",
            student.course
        ];

        values.forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value ?? "-";
            row.appendChild(cell);
        });

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");
        editButton.textContent = "Edit";
        editButton.style.backgroundColor = "#2563eb";
        editButton.style.color = "white";
        editButton.onclick = () => editStudent(student.studentId);

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.style.backgroundColor = "#dc2626";
        deleteButton.style.color = "white";
        deleteButton.style.marginLeft = "5px";
        deleteButton.onclick = () => deleteStudent(student.studentId);

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        studentTableBody.appendChild(row);
    });
}

// 3. Add or Update Student
studentForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const studentId = document.getElementById("studentId").value;

    const student = {
        firstName: document.getElementById("firstName").value.trim(),
        lastName: document.getElementById("lastName").value.trim(),
        email: document.getElementById("email").value.trim(),
        phone: document.getElementById("phone").value.trim(),
        gender: document.getElementById("gender").value,
        dateOfBirth: document.getElementById("dateOfBirth").value || null,
        course: document.getElementById("course").value.trim(),
        address: document.getElementById("address").value.trim()
    };

    try {

        let response;

        if (studentId) {

            // Update Student
            response = await fetch(`${API_URL}/${studentId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(student)
            });

        } else {

            // Add Student
            response = await fetch(API_URL, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(student)
            });
        }

        if (!response.ok) {
            throw new Error(await getErrorMessage(response, "Operation failed"));
        }

        alert(studentId
            ? "Student updated successfully!"
            : "Student added successfully!");

        resetForm();
        await loadStudents();

    } catch (error) {
        console.error("Error:", error);
        alert(error.message || "Something went wrong!");
    }
});

// 4. Edit Student
async function editStudent(id) {

    try {

        const response = await fetch(`${API_URL}/${id}`);

        if (!response.ok) {
            throw new Error(await getErrorMessage(response, "Student not found"));
        }

        const student = await response.json();

        document.getElementById("studentId").value = student.studentId;
        document.getElementById("firstName").value = student.firstName || "";
        document.getElementById("lastName").value = student.lastName || "";
        document.getElementById("email").value = student.email || "";
        document.getElementById("phone").value = student.phone || "";
        document.getElementById("gender").value = student.gender || "";
        document.getElementById("dateOfBirth").value = student.dateOfBirth || "";
        document.getElementById("course").value = student.course || "";
        document.getElementById("address").value = student.address || "";

        formTitle.textContent = "Update Student";
        submitBtn.textContent = "Update Student";

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });

    } catch (error) {
        console.error("Error:", error);
        alert(error.message || "Unable to get student details!");
    }
}

// 5. Delete Student
async function deleteStudent(id) {

    const confirmation = confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmation) {
        return;
    }

    try {

        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error(await getErrorMessage(response, "Delete failed"));
        }

        alert("Student deleted successfully!");

        await loadStudents();

    } catch (error) {
        console.error("Error:", error);
        alert(error.message || "Unable to delete student!");
    }
}

// 6. Reset Form
function resetForm() {

    studentForm.reset();

    document.getElementById("studentId").value = "";

    formTitle.textContent = "Add New Student";
    submitBtn.textContent = "Add Student";
}

// Cancel Button
cancelBtn.addEventListener("click", resetForm);

// 7. Search Students
searchInput.addEventListener("input", function () {

    const searchText = this.value.toLowerCase();

    const filteredStudents = students.filter(student => {

        return (
            (student.firstName || "").toLowerCase().includes(searchText) ||
            (student.lastName || "").toLowerCase().includes(searchText) ||
            (student.email || "").toLowerCase().includes(searchText) ||
            (student.course || "").toLowerCase().includes(searchText)
        );

    });

    displayStudents(filteredStudents);
});

if (dateOfBirthInput) {
    const now = new Date();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");

    dateOfBirthInput.max = `${now.getFullYear()}-${month}-${day}`;
}

// Load students when page opens
loadStudents();
