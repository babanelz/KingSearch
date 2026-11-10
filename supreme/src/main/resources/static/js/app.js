console.log("NEW APP.JS LOADED");
console.log("KingSearch Loaded");

function showCategoryFields() {

    const category = document.getElementById("category").value;

    document.getElementById("phoneFields").style.display = "none";
    document.getElementById("laptopFields").style.display = "none";
    document.getElementById("vehicleFields").style.display = "none";
    document.getElementById("documentFields").style.display = "none";

    if (category === "PHONE") {

        document.getElementById("phoneFields").style.display = "block";

    }

    else if (category === "LAPTOP") {

        document.getElementById("laptopFields").style.display = "block";

    }

    else if (category === "VEHICLE") {

        document.getElementById("vehicleFields").style.display = "block";

    }

    else if (category === "DOCUMENT") {

        document.getElementById("documentFields").style.display = "block";

    }
}

function searchItems() {

    const searchType = document.getElementById("searchType").value;

    let url = "";

    if (searchType === "name") {

        const name = document.getElementById("searchName").value.trim();

        if (!name) {
            alert("Please enter the item name.");
            return;
        }

        url = "/items/search?name=" + encodeURIComponent(name);

    } else if (searchType === "phone") {

        const imei1 = document.getElementById("searchImei1").value.trim();
        const imei2 = document.getElementById("searchImei2").value.trim();
        const serialNumber = document.getElementById("searchSerial").value.trim();

        if (!imei1 && !imei2 && !serialNumber) {
            alert("Please enter at least one phone identifier.");
            return;
        }

        url = "/items/search/phone"
            + "?imei1=" + encodeURIComponent(imei1)
            + "&imei2=" + encodeURIComponent(imei2)
            + "&serialNumber=" + encodeURIComponent(serialNumber);

    } else if (searchType === "vehicle") {

        const chassisNumber = document.getElementById("searchChassis").value.trim();
        const plateNumber = document.getElementById("searchPlate").value.trim();

        if (!chassisNumber && !plateNumber) {
            alert("Please enter a chassis/VIN or plate number.");
            return;
        }

        url = "/items/search/vehicle"
            + "?chassisNumber=" + encodeURIComponent(chassisNumber)
            + "&plateNumber=" + encodeURIComponent(plateNumber);

    } else if (searchType === "document") {

        const documentNumber = document.getElementById("searchDocumentNumber").value.trim();
        const candidateNumber = document.getElementById("searchCandidateNumber").value.trim();

        if (!documentNumber || !candidateNumber) {
            alert("Please enter both document number and candidate number.");
            return;
        }

        url = "/items/search/document"
            + "?documentNumber=" + encodeURIComponent(documentNumber)
            + "&candidateNumber=" + encodeURIComponent(candidateNumber);
    }

    console.log("Searching URL:", url);

    fetch(url)
        .then(response => {
            if (!response.ok) {
                throw new Error("Search request failed: " + response.status);
            }
            return response.json();
        })
        .then(items => {

            console.log("SEARCH RESULTS:", items);

            let html = "";

            if (items.length === 0) {

                html = "<h3>No item found.</h3>";

            } else {

                items.forEach(item => {

                    html += `
        <div class="card">

            <h3>${item.name ?? ""}</h3>

            <p><b>Description:</b> ${item.description ?? ""}</p>

            <p><b>Category:</b> ${item.category ?? ""}</p>

            <p><b>Location:</b> ${item.location ?? ""}</p>

            <p><b>Status:</b> ${item.status ?? ""}</p>
    `;


                    // PHONE RESULTS
                    if (searchType === "phone") {

                        html += `
            <p><b>IMEI 1:</b> ${item.imei1 ?? ""}</p>

            <p><b>IMEI 2:</b> ${item.imei2 ?? ""}</p>

            <p><b>Serial Number:</b> ${item.serialNumber ?? ""}</p>
        `;
                    }


                    // VEHICLE RESULTS
                    else if (searchType === "vehicle") {

                        html += `
            <p><b>Chassis / VIN Number:</b> ${item.chassisNumber ?? ""}</p>

            <p><b>Plate Number:</b> ${item.plateNumber ?? ""}</p>
        `;
                    }


                    // DOCUMENT RESULTS
                    else if (searchType === "document") {

                        html += `
            <p><b>Document Type:</b> ${item.documentType ?? ""}</p>

            <p><b>Document Number:</b> ${item.documentNumber ?? ""}</p>

            <p><b>Candidate Number:</b> ${item.candidateNumber ?? ""}</p>
        `;
                    }


                    html += `
            <hr>

            ${item.imagePath
                        ? `<img src="/uploads/${item.imagePath}" width="200">`
                        : ""}

        </div>
    `;
                });
            }

            document.getElementById("results").innerHTML = html;

        })
        .catch(error => {

            console.error(error);
            alert("Search failed.");

        });
}
function updateSearchFields() {

    const searchTypeElement = document.getElementById("searchType");
    const nameFields = document.getElementById("nameFields");
    const phoneFields = document.getElementById("phoneFields");
    const vehicleFields = document.getElementById("vehicleFields");
    const documentFields = document.getElementById("documentFields");

    if (!searchTypeElement || !nameFields || !phoneFields ||
        !vehicleFields || !documentFields) {
        return;
    }

    const searchType = searchTypeElement.value;

    nameFields.style.display = "none";
    phoneFields.style.display = "none";
    vehicleFields.style.display = "none";
    documentFields.style.display = "none";

    if (searchType === "name") {
        nameFields.style.display = "block";
    } else if (searchType === "phone") {
        phoneFields.style.display = "block";
    } else if (searchType === "vehicle") {
        vehicleFields.style.display = "block";
    } else if (searchType === "document") {
        documentFields.style.display = "block";
    }
}

document.getElementById("searchType")?.addEventListener("change", updateSearchFields);

if (document.getElementById("searchType")) {
    window.addEventListener("load", updateSearchFields);
}

function reportItem() {

    const image = document.getElementById("image").files[0];

    let reportedItem;

    if (!image) {
        alert("Please select an image.");
        return;
    }

    const uploadData = new FormData();
    uploadData.append("image", image);

    fetch("/upload", {

        method: "POST",
        body: uploadData

    })

        .then(response => response.text())

        .then(filename => {

            console.log("Uploaded image:", filename);


            const item = {
                name: document.getElementById("name")?.value || "",
                description: document.getElementById("description")?.value || "",
                ownerName: document.getElementById("ownerName")?.value || "",
                ownerPhone: document.getElementById("ownerPhone")?.value || "",
                category: document.getElementById("category")?.value || "",
                location: document.getElementById("location")?.value || "",
                date: document.getElementById("date")?.value || "",
                status: document.getElementById("status")?.value || "",
                imei1: document.getElementById("imei1")?.value || "",
                imei2: document.getElementById("imei2")?.value || "",
                serialNumber: document.getElementById("phoneSerial")?.value || "",
                chassisNumber: document.getElementById("chassisNumber")?.value || "",
                plateNumber: document.getElementById("plateNumber")?.value || "",
                documentType: document.getElementById("documentType")?.value || "",
                documentNumber: document.getElementById("documentNumber")?.value || "",
                candidateNumber: document.getElementById("candidateNumber")?.value || "",

                imagePath: filename,
            };
            reportedItem = item;
            return fetch("/items", {

                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(item)

            });

        })

        .then(async response => {
            const text = await response.text();

            let data;
            try {
                data = JSON.parse(text);
            } catch {
                data = text;
            }

            if (!response.ok) {
                throw new Error(
                    typeof data === "string"
                        ? data
                        : JSON.stringify(data)
                );
            }

            return data;
        })



        .then(data => {
            console.log("REPORT RESPONSE:", data);

            let savedItem = data;
            let possibleMatches = [];

            // Handle the new backend response when matches exist.
            if (data && data.savedItem) {
                savedItem = data.savedItem;
                possibleMatches = Array.isArray(data.possibleMatches)
                    ? data.possibleMatches
                    : [];
            }

            // Display possible matches without losing the newly saved report.
            if (possibleMatches.length > 0) {
                let message = "New report saved successfully!\n\n";

                message += "KingSearch Reference: KS-" +
                    (savedItem.id || "Unavailable") + "\n\n";

                message += "Possible matching reports:\n\n";

                possibleMatches.forEach(match => {
                    message +=
                        "Report ID: " + (match.id || "Unavailable") + "\n" +
                        "Name: " + (match.name || "Not provided") + "\n" +
                        "Description: " + (match.description || "Not provided") + "\n" +
                        "Status: " + (match.status || "Not provided") + "\n" +
                        "Location: " + (match.location || "Not provided") + "\n\n";
                });

                alert(message);
                const reportId = savedItem && savedItem.id
                    ? savedItem.id
                    : null;

                if (reportId) {
                    printPoliceReport(savedItem, reportId);
                }
            } else {
                const reportId = savedItem && savedItem.id
                    ? savedItem.id
                    : null;

                if (!reportId) {
                    alert(
                        "The server responded, but no saved report reference was returned. " +
                        "Please check your reports before submitting again."
                    );
                    return;
                }

                alert(
                    "Item reported successfully!\n" +
                    "KingSearch Reference: KS-" + reportId
                );

                printPoliceReport(savedItem, reportId);
            }
        })
        .catch(error => {

            console.error("REPORT ERROR:", error);

            alert("Error: " + error.message);

        });

}



function registerUser() {

    const user = {

        fullName: document.getElementById("fullName").value.trim(),
        email: document.getElementById("email").value.trim(),
        phoneNumber: document.getElementById("phoneNumber").value.trim(),
        password: document.getElementById("password").value

    };

    fetch("/users/register", {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(user)

    })

        .then(async response => {

            const message = await response.text();

            if (!response.ok) {
                throw new Error(message);
            }

            return message;
        })

        .then(message => {

            console.log("Registration successful:", message);

            alert("Registration successful!");

            window.location.href = "/pages/login.html";

        })

        .catch(error => {

            console.error("Registration error:", error);

            alert(error.message || "Registration failed.");

        });

}

function loginUser() {

    const user = {
        email: document.getElementById("loginEmail").value,
        password: document.getElementById("loginPassword").value
    };

    fetch("/users/login", {
        method: "POST",
        credentials: "include",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(user)
    })
    .then(async response => {

        if (!response.ok) {
            throw new Error("Login failed");
        }

        return response.json();

    })
    .then(data => {

        console.log("Logged in user:", data);

        alert("Login successful!");

        window.location.href = "/pages/dashboard.html";

    })
    .catch(error => {

        console.error(error);

        alert("Login failed. Check your email and password.");

    });

}



function printPoliceReport(reportedItem, reportId) {
    const reportWindow = window.open("", "_blank");

    if (!reportWindow) {
        alert("Please allow pop-ups to print the report.");
        return;
    }

    const item = reportedItem || {};

    const safe = value => String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");

    const field = (label, value) => `
        <div class="field">
            <strong>${safe(label)}:</strong>
            <span>${safe(value || "Not provided")}</span>
        </div>`;

    let identificationFields = "";

    if (item.category === "PHONE") {
        identificationFields =
            field("IMEI 1", item.imei1) +
            field("IMEI 2", item.imei2) +
            field("Serial Number", item.serialNumber);

    } else if (item.category === "LAPTOP") {
        identificationFields =
            field("Serial Number", item.serialNumber);

    } else if (item.category === "VEHICLE") {
        identificationFields =
            field("Chassis / VIN Number", item.chassisNumber) +
            field("Plate Number", item.plateNumber);

    } else if (item.category === "DOCUMENT") {
        identificationFields =
            field("Document Type", item.documentType) +
            field("Document Number", item.documentNumber) +
            field("Candidate Number", item.candidateNumber);

    } else {
        identificationFields =
            field("Serial Number", item.serialNumber);
    }

    reportWindow.document.write(`
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>KingSearch Submission Report - KS-${safe(reportId)}</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    max-width: 800px;
                    margin: 30px auto;
                    padding: 20px;
                    color: #222;
                    line-height: 1.5;
                }

                h1, h2 {
                    text-align: center;
                    margin-bottom: 6px;
                }

                h3 {
                    margin-top: 24px;
                    padding-bottom: 5px;
                    border-bottom: 1px solid #777;
                }

                .notice {
                    border: 2px solid #222;
                    padding: 10px;
                    text-align: center;
                    font-weight: bold;
                    margin: 18px 0;
                }

                .reference {
                    font-size: 18px;
                    font-weight: bold;
                    text-align: center;
                    margin: 16px 0;
                }

                .field {
                    display: flex;
                    gap: 10px;
                    padding: 7px 0;
                    border-bottom: 1px solid #ddd;
                    overflow-wrap: anywhere;
                }

                .field strong {
                    min-width: 145px;
                }

                .write-line {
                    height: 30px;
                    border-bottom: 1px solid #555;
                    margin-bottom: 8px;
                }

                .statement-line {
                    height: 34px;
                    border-bottom: 1px solid #555;
                }

                .signature-row {
                    display: flex;
                    gap: 25px;
                    margin-top: 28px;
                }

                .signature-row div {
                    flex: 1;
                    border-bottom: 1px solid #555;
                    padding-bottom: 6px;
                }

                .actions {
                    text-align: center;
                    margin: 25px 0;
                }

                button {
                    padding: 11px 20px;
                    font-size: 16px;
                    cursor: pointer;
                }

                @media print {
                    body {
                        max-width: none;
                        margin: 0;
                        padding: 8mm;
                        font-size: 11pt;
                    }

                    .actions {
                        display: none;
                    }

                    h3 {
                        break-after: avoid;
                    }

                    .field {
                        break-inside: avoid;
                    }
                }
            </style>
        </head>
        <body>
            <h1>KINGSEARCH</h1>
            <h2>Lost or Found Item Report</h2>

            <div class="notice">
                FOR POLICE SUBMISSION — NOT AN OFFICIAL POLICE REPORT
            </div>

            <div class="reference">
                KingSearch Reference: KS-${safe(reportId)}
            </div>

            <h3>Owner and Item Details</h3>
            ${field("Owner", item.ownerName)}
            ${field("Phone", item.ownerPhone)}
            ${field("Item", item.name)}
            ${field("Description", item.description)}
            ${field("Category", item.category)}
            ${field("Status", item.status)}
            ${field("Location", item.location)}
            ${field("Date", item.date)}

            <h3>Item Identification Details</h3>
            ${identificationFields}

            <h3>Police Station Details</h3>
            <p>Police Station</p>
            <div class="write-line"></div>

            <p>Officer's Name</p>
            <div class="write-line"></div>

            <p>Police Reference Number</p>
            <div class="write-line"></div>

            <h3>Owner's Statement / Incident Details</h3>
            <p>Describe how and when the item was lost or found:</p>
            <div class="statement-line"></div>
            <div class="statement-line"></div>
            <div class="statement-line"></div>
            <div class="statement-line"></div>
            <div class="statement-line"></div>

            <div class="signature-row">
                <div>Owner's Signature</div>
                <div>Date</div>
            </div>

            <div class="actions">
                <button onclick="window.print()">Print / Save as PDF</button>
            </div>
        </body>
        </html>
    `);

    reportWindow.document.close();
}
function logoutUser() {

    fetch("/users/logout", {
        method: "POST",
        credentials: "include"
    })
        .then(response => {
            if (!response.ok) {
                throw new Error("Logout failed");
            }

            alert("You have logged out successfully.");
            window.location.href = "/pages/login.html";
        })
        .catch(error => {
            console.error("Logout error:", error);
            alert("Could not log out. Please try again.");
        });
}

