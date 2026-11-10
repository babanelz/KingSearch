window.onload = function () {

    fetch("/items/my-reports", {
        credentials: "include"
    })

        .then(response => response.json())

        .then(items => {

            const reportsDiv = document.getElementById("reports");

            if (items.length === 0) {

                reportsDiv.innerHTML = "<h3>No reports found.</h3>";
                return;
            }

            items.forEach(item => {

                reportsDiv.innerHTML += `

                    <div style="border:1px solid gray;
                                padding:15px;
                                margin:10px;">

                        <h3>${item.name}</h3>

                        <p><b>Description:</b> ${item.description}</p>

                        <p><b>Status:</b> ${item.status}</p>

                        <p><b>Location:</b> ${item.location}</p>

                        <img src="/uploads/${item.imagePath}"
                             width="200">

                        <br><br>

                        <button onclick="editItem(${item.id})">
                            Edit
                        </button>

                        <button onclick="deleteItem(${item.id})">
                            Delete
                        </button>

                    </div>

                `;

            });

        })

        .catch(error => {

            console.error(error);

            alert("Failed to load reports.");

        });

};

function editItem(id) {

    window.location.href =
        "/pages/edit-report.html?id=" + id;

}

function deleteItem(id) {

    if (confirm("Delete this report?")) {

        fetch("/items/" + id, {

            method: "DELETE",
            credentials: "include"

        })

            .then(response => response.text())

            .then(message => {

                alert(message);

                location.reload();

            });

    }

}
