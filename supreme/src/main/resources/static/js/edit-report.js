const params = new URLSearchParams(window.location.search);

const itemId = params.get("id");

window.onload = function () {

    fetch("/items/" + itemId + "/edit", {
        credentials: "include"
    })

        .then(async response => {

            if (!response.ok) {

                if (response.status === 401) {
                    alert("Please login first.");
                } else if (response.status === 403) {
                    alert("You are not allowed to edit this report.");
                } else if (response.status === 404) {
                    alert("Report not found.");
                } else {
                    alert("Unable to load this report.");
                }

                window.location.href = "/pages/my-reports.html";

                throw new Error("Unable to load report.");

            }

            return response.json();

        })

        .then(item => {

            document.getElementById("name").value = item.name;
            document.getElementById("description").value = item.description;
            document.getElementById("location").value = item.location;
            document.getElementById("status").value = item.status;

        })

        .catch(error => {

            console.error(error);

        });

};
async function saveChanges() {

    const imageFile = document.getElementById("image").files[0];

    let imagePath = null;

    // If the user selected a new image, upload it first
    if (imageFile) {

        const formData = new FormData();

        formData.append("image", imageFile);

        const uploadResponse = await fetch("/upload", {
            method: "POST",
            credentials: "include",
            body: formData
        });

        if (!uploadResponse.ok) {
            alert("Image upload failed.");
            return;
        }

        imagePath = await uploadResponse.text();
    }

    const updatedItem = {

        name: document.getElementById("name").value,

        description: document.getElementById("description").value,

        location: document.getElementById("location").value,

        status: document.getElementById("status").value,

        imagePath: imagePath

    };

    try {

        const response = await fetch("/items/" + itemId, {
            method: "PUT",
            credentials: "include",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(updatedItem)
        });

        const message = await response.text();

        if (!response.ok) {
            alert(message);
            return;
        }

        alert(message);

        window.location.href = "/pages/my-reports.html";

    } catch (error) {

        console.error(error);

        alert("Failed to edit item.");
    }
}

