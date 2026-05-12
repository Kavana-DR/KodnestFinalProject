const STORAGE_KEY = "ems_employees";
const SESSION_KEY = "ems_logged_in";

const demoEmployees = [
    {
    id: createEmployeeId(),
    name: "Aisha Rao",
    email: "aisha.rao@company.com",
    department: "Engineering",
    role: "Frontend Developer",
    salary: 62000,
    joinDate: "2024-03-12"
  },
  {
    id: createEmployeeId(),
    name: "Rahul Mehta",
    email: "rahul.mehta@company.com",
    department: "Finance",
    role: "Financial Analyst",
    salary: 58000,
    joinDate: "2023-11-20"
  }
];

document.addEventListener("DOMContentLoaded", () => {
  initLoginPage();
  initDashboardPage();
});

function initLoginPage() {
  const loginForm = document.querySelector("#loginForm");
  if (!loginForm) return;

  loginForm.addEventListener("submit", (event) => {
    event.preventDefault();

    clearErrors(["username", "password"]);

    const username = document.querySelector("#username").value.trim();
    const password = document.querySelector("#password").value.trim();
    let isValid = true;

    if (!username) {
      showError("username", "Username is required.");
      isValid = false;
    }

    if (!password) {
      showError("password", "Password is required.");
      isValid = false;
    }

    if (!isValid) return;

    if (username === "admin" && password === "admin123") {
      localStorage.setItem(SESSION_KEY, "true");
      window.location.href = "dashboard.html";
      return;
    }

    showError("password", "Invalid username or password.");
  });
}

function initDashboardPage() {
  const employeeForm = document.querySelector("#employeeForm");
  if (!employeeForm) return;

  if (localStorage.getItem(SESSION_KEY) !== "true") {
    window.location.href = "index.html";
    return;
  }

  seedEmployees();
  renderEmployees();

  employeeForm.addEventListener("submit", handleEmployeeSubmit);

  document.querySelector("#searchEmployee").addEventListener("input", renderEmployees);

  document.querySelector("#logoutBtn").addEventListener("click", () => {
    localStorage.removeItem(SESSION_KEY);
    window.location.href = "index.html";
  });
}

function seedEmployees() {
  if (!localStorage.getItem(STORAGE_KEY)) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(demoEmployees));
  }
}

function getEmployees() {
  return JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
}

function saveEmployees(employees) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(employees));
}

function handleEmployeeSubmit(event) {
  event.preventDefault();

  const fields = [
    "employeeName",
    "employeeEmail",
    "employeeDepartment",
    "employeeRole",
    "employeeSalary",
    "employeeJoinDate"
  ];
  clearErrors(fields);

  const employee = {
    id: createEmployeeId(),
    name: document.querySelector("#employeeName").value.trim(),
    email: document.querySelector("#employeeEmail").value.trim(),
    department: document.querySelector("#employeeDepartment").value,
    role: document.querySelector("#employeeRole").value.trim(),
    salary: Number(document.querySelector("#employeeSalary").value),
    joinDate: document.querySelector("#employeeJoinDate").value
  };

  if (!validateEmployee(employee)) return;

  const employees = getEmployees();
  const emailExists = employees.some((item) => item.email.toLowerCase() === employee.email.toLowerCase());

  if (emailExists) {
    showError("employeeEmail", "An employee with this email already exists.");
    return;
  }

  employees.push(employee);
  saveEmployees(employees);
  event.target.reset();
  renderEmployees();
}

function validateEmployee(employee) {
  let isValid = true;
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  if (employee.name.length < 3) {
    showError("employeeName", "Name must be at least 3 characters.");
    isValid = false;
  }

  if (!emailPattern.test(employee.email)) {
    showError("employeeEmail", "Enter a valid email address.");
    isValid = false;
  }

  if (!employee.department) {
    showError("employeeDepartment", "Please select a department.");
    isValid = false;
  }

  if (employee.role.length < 2) {
    showError("employeeRole", "Role is required.");
    isValid = false;
  }

  if (!employee.salary || employee.salary <= 0) {
    showError("employeeSalary", "Salary must be greater than zero.");
    isValid = false;
  }

  if (!employee.joinDate) {
    showError("employeeJoinDate", "Joining date is required.");
    isValid = false;
  }

  return isValid;
}

function renderEmployees() {
  const tableBody = document.querySelector("#employeeTableBody");
  const emptyState = document.querySelector("#emptyState");
  const searchTerm = document.querySelector("#searchEmployee").value.trim().toLowerCase();
  const employees = getEmployees();

  const filteredEmployees = employees.filter((employee) => {
    return [employee.name, employee.email, employee.department, employee.role]
      .join(" ")
      .toLowerCase()
      .includes(searchTerm);
  });

  tableBody.innerHTML = filteredEmployees
    .map((employee) => {
      return `
        <tr>
          <td>${escapeHtml(employee.name)}</td>
          <td>${escapeHtml(employee.email)}</td>
          <td>${escapeHtml(employee.department)}</td>
          <td>${escapeHtml(employee.role)}</td>
          <td>${formatCurrency(employee.salary)}</td>
          <td>${formatDate(employee.joinDate)}</td>
          <td>
            <button class="delete-btn" type="button" onclick="deleteEmployee('${employee.id}')">Delete</button>
          </td>
        </tr>
      `;
    })
    .join("");

  emptyState.style.display = filteredEmployees.length ? "none" : "block";
  updateStats(employees);
}

function deleteEmployee(employeeId) {
  const employees = getEmployees().filter((employee) => employee.id !== employeeId);
  saveEmployees(employees);
  renderEmployees();
}

function updateStats(employees) {
  const departments = new Set(employees.map((employee) => employee.department));
  const totalSalary = employees.reduce((sum, employee) => sum + Number(employee.salary), 0);
  const averageSalary = employees.length ? totalSalary / employees.length : 0;

  document.querySelector("#totalEmployees").textContent = employees.length;
  document.querySelector("#totalDepartments").textContent = departments.size;
  document.querySelector("#averageSalary").textContent = formatCurrency(averageSalary);
}

function showError(fieldId, message) {
  const errorElement = document.querySelector(`#${fieldId}Error`);
  const fieldElement = document.querySelector(`#${fieldId}`);

  if (errorElement) errorElement.textContent = message;
  if (fieldElement) fieldElement.setAttribute("aria-invalid", "true");
}

function clearErrors(fieldIds) {
  fieldIds.forEach((fieldId) => {
    const errorElement = document.querySelector(`#${fieldId}Error`);
    const fieldElement = document.querySelector(`#${fieldId}`);

    if (errorElement) errorElement.textContent = "";
    if (fieldElement) fieldElement.removeAttribute("aria-invalid");
  });
}

function formatCurrency(amount) {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 0
  }).format(amount);
}

function formatDate(dateValue) {
  return new Intl.DateTimeFormat("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric"
  }).format(new Date(dateValue));
}

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function createEmployeeId() {
  return `emp-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
}
