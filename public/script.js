const form = document.getElementById("studentForm");
const tableBody = document.getElementById("studentTable");
const message = document.getElementById("formMessage");
const searchInput = document.getElementById("searchInput");
let students = [];

async function loadStudents() {
  try {
    const response = await fetch("/api/students");
    if (!response.ok) throw new Error("Could not load student records.");
    students = await response.json();
    renderStudents();
    updateDashboard();
  } catch (error) {
    message.textContent = "Cannot connect to Java backend. Start the Java server first.";
    message.style.color = "#d65d67";
  }
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(form);
  const body = new URLSearchParams(data);

  try {
    const response = await fetch("/api/students", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body
    });
    const result = await response.json();
    if (!response.ok) throw new Error(result.error || "Unable to add student.");

    form.reset();
    message.textContent = "Student added successfully!";
    message.style.color = "#229b68";
    await loadStudents();
  } catch (error) {
    message.textContent = error.message;
    message.style.color = "#d65d67";
  }
});

searchInput.addEventListener("input", renderStudents);

async function deleteStudent(id) {
  if (!confirm("Are you sure you want to delete this student?")) return;
  try {
    const response = await fetch("/api/students?id=" + encodeURIComponent(id), { method: "DELETE" });
    const result = await response.json();
    if (!response.ok) throw new Error(result.error || "Unable to delete student.");
    await loadStudents();
  } catch (error) {
    alert(error.message);
  }
}

function renderStudents() {
  const query = searchInput.value.trim().toLowerCase();
  const filtered = students.filter(student =>
    student.name.toLowerCase().includes(query) ||
    student.rollNo.toLowerCase().includes(query)
  );

  if (filtered.length === 0) {
    tableBody.innerHTML = `<tr><td colspan="6" class="empty-state">${
      students.length ? "No matching students found." : "No student records yet. Add your first student."
    }</td></tr>`;
  } else {
    tableBody.innerHTML = filtered.map(student => `
      <tr>
        <td><div class="student-name">${escapeHtml(student.name)}</div><div class="student-roll">Roll: ${escapeHtml(student.rollNo)}</div></td>
        <td><span class="marks-pill">${student.mark1}</span><span class="marks-pill">${student.mark2}</span><span class="marks-pill">${student.mark3}</span></td>
        <td><span class="average-pill">${student.average.toFixed(2)}</span></td>
        <td>${student.highest}</td>
        <td>${student.lowest}</td>
        <td><button class="delete-button" data-id="${student.id}">Delete</button></td>
      </tr>
    `).join("");
    tableBody.querySelectorAll(".delete-button").forEach(button => {
      button.addEventListener("click", () => deleteStudent(button.dataset.id));
    });
  }
  document.getElementById("recordCount").textContent =
    `Showing ${filtered.length} of ${students.length} students`;
}

function updateDashboard() {
  document.getElementById("totalStudents").textContent = students.length;
  if (students.length === 0) {
    document.getElementById("classAverage").textContent = "0.00";
    document.getElementById("highestMark").textContent = "0";
    document.getElementById("lowestMark").textContent = "0";
    return;
  }
  const average = students.reduce((sum, s) => sum + s.average, 0) / students.length;
  const highest = Math.max(...students.map(s => s.highest));
  const lowest = Math.min(...students.map(s => s.lowest));
  document.getElementById("classAverage").textContent = average.toFixed(2);
  document.getElementById("highestMark").textContent = highest;
  document.getElementById("lowestMark").textContent = lowest;
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, character => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
  })[character]);
}

loadStudents();
