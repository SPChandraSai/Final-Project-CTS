(function () {
    var loginSection = document.getElementById("loginSection");
    var appSection = document.getElementById("appSection");
    var loginForm = document.getElementById("loginForm");
    var loginStatusText = document.getElementById("loginStatus");
    var logoutButton = document.getElementById("logoutButton");
    var createForm = document.getElementById("createForm");
    var form = document.getElementById("filterForm");
    var usernameInput = document.getElementById("adminUsername");
    var passwordInput = document.getElementById("adminPassword");
    var dateInput = document.getElementById("joinDate");
    var createDateInput = document.getElementById("dateOfJoining");
    var photoInput = document.getElementById("photo");
    var createStatusText = document.getElementById("createStatus");
    var statusText = document.getElementById("status");
    var table = document.getElementById("resultTable");
    var tableBody = document.getElementById("resultBody");
    var authHeader = null;

    dateInput.value = new Date().toISOString().split("T")[0];
    createDateInput.value = dateInput.value;

    usernameInput.addEventListener("input", clearLoginError);
    passwordInput.addEventListener("input", clearLoginError);

    loginForm.addEventListener("submit", function (event) {
        event.preventDefault();
        login();
    });

    createForm.addEventListener("submit", function (event) {
        event.preventDefault();
        addEmployee();
    });

    form.addEventListener("submit", function (event) {
        event.preventDefault();
        loadEmployees(dateInput.value);
    });

    logoutButton.addEventListener("click", function () {
        authHeader = null;
        passwordInput.value = "";
        loginStatusText.textContent = "Logged out.";
        showLogin();
    });

    function login() {
        var adminUsername = usernameInput.value.trim();
        var adminPassword = passwordInput.value;
        loginStatusText.textContent = "Signing in...";
        authHeader = "Basic " + btoa(adminUsername + ":" + adminPassword);

        fetch("/employees/new-joiners?date=" + encodeURIComponent(dateInput.value), {
            headers: {Authorization: authHeader}
        })
            .then(function (response) {
                if (!response.ok) {
                    throw new Error(response.status === 401 || response.status === 403
                        ? "Invalid credentials."
                        : "Login failed with status " + response.status);
                }
                return response.json();
            })
            .then(function (employees) {
                showApp();
                loginStatusText.textContent = "";
                renderRows(employees || []);
                if (!employees || employees.length === 0) {
                    statusText.textContent = "No employees joined on " + dateInput.value + ".";
                    table.classList.add("hidden");
                    return;
                }
                statusText.textContent = "Found " + employees.length + " employee(s).";
                table.classList.remove("hidden");
            })
            .catch(function (error) {
                authHeader = null;
                showLoginError(error.message);
            });
    }

    function showLoginError(message) {
        loginStatusText.innerHTML =
            '<span class="error-icon">&#9888;</span> ' + safe(message);
        loginStatusText.classList.add("error-box");
        var form = document.getElementById("loginSection");
        form.classList.remove("shake");
        void form.offsetWidth;
        form.classList.add("shake");
    }

    function clearLoginError() {
        loginStatusText.textContent = "";
        loginStatusText.classList.remove("error-box");
    }

    function loadEmployees(date) {
        statusText.textContent = "Loading...";
        table.classList.add("hidden");

        fetch("/employees/new-joiners?date=" + encodeURIComponent(date), {
            headers: buildAuthHeaders()
        })
            .then(function (response) {
                if (!response.ok) {
                    if (response.status === 401 || response.status === 403) {
                        showLogin();
                        throw new Error("Session expired. Please login again.");
                    }
                    throw new Error("Request failed with status " + response.status);
                }
                return response.json();
            })
            .then(function (employees) {
                renderRows(employees || []);
                if (!employees || employees.length === 0) {
                    statusText.textContent = "No employees joined on " + date + ".";
                    return;
                }

                statusText.textContent = "Found " + employees.length + " employee(s).";
                table.classList.remove("hidden");
            })
            .catch(function (error) {
                statusText.textContent = "Unable to load data: " + error.message;
            });
    }

    function addEmployee() {
        var photoFile = photoInput.files && photoInput.files[0];
        if (!photoFile) {
            createStatusText.textContent = "Please choose a passport photo.";
            return;
        }

        var formData = new FormData();
        formData.append("employeeCode", document.getElementById("employeeCode").value.trim());
        formData.append("firstName", document.getElementById("firstName").value.trim());
        formData.append("lastName", document.getElementById("lastName").value.trim());
        formData.append("dateOfJoining", createDateInput.value);
        formData.append("department", document.getElementById("department").value.trim());
        formData.append("photo", photoFile);

        if (!authHeader) {
            createStatusText.textContent = "Please login first.";
            showLogin();
            return;
        }

        createStatusText.textContent = "Saving employee...";

        fetch("/employees", {
            method: "POST",
            headers: buildAuthHeaders(),
            body: formData
        })
            .then(function (response) {
                if (!response.ok) {
                    if (response.status === 401 || response.status === 403) {
                        showLogin();
                        throw new Error("Admin authentication failed. Check username/password.");
                    }
                    return response.text().then(function (message) {
                        var errorMessage = message && message.trim().length > 0
                            ? message
                            : "Create failed with status " + response.status;
                        throw new Error(errorMessage);
                    });
                }
                return response.json();
            })
            .then(function () {
                createStatusText.textContent = "Employee added successfully.";
                createForm.reset();
                createDateInput.value = dateInput.value;
                loadEmployees(dateInput.value);
            })
            .catch(function (error) {
                createStatusText.textContent = "Unable to add employee: " + error.message;
            });
    }

    function buildAuthHeaders() {
        return authHeader ? {Authorization: authHeader} : {};
    }

    function showLogin() {
        appSection.classList.add("hidden");
        loginSection.classList.remove("hidden");
    }

    function showApp() {
        loginSection.classList.add("hidden");
        appSection.classList.remove("hidden");
    }

    function renderRows(employees) {
        tableBody.innerHTML = "";

        employees.forEach(function (employee) {
            var row = document.createElement("tr");
            row.innerHTML = "<td>" + safe(employee.employeeCode) + "</td>"
                + "<td>" + safe(employee.firstName) + "</td>"
                + "<td>" + safe(employee.lastName) + "</td>"
                + "<td>" + safe(employee.dateOfJoining) + "</td>"
                + "<td>" + safe(employee.department) + "</td>"
                + "<td>" + photoCell(employee) + "</td>";
            tableBody.appendChild(row);
        });
    }

    function photoCell(employee) {
        if (!employee || !employee.photo) {
            return "Not uploaded";
        }

        var mimeType = employee.photoContentType && employee.photoContentType.trim().length > 0
            ? employee.photoContentType
            : "image/jpeg";

        return '<img class="photo-thumb" alt="Employee photo" src="data:'
            + safe(mimeType)
            + ';base64,'
            + safe(employee.photo)
            + '">';
    }

    function safe(value) {
        return value == null ? "" : String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }
})();

