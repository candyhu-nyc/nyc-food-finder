const boroughSelect = document.getElementById("borough");
const resultsDiv = document.getElementById("results");
function loadResources() {
    console.log(boroughSelect.value);
    const url = boroughSelect.value === "" ? "/resources" : "/resources?borough=" + encodeURIComponent(boroughSelect.value);
    fetch(url)
    .then(response => response.json())
        .then(data => {
            resultsDiv.replaceChildren();
            if (data.length === 0) {
                resultsDiv.textContent = "No food resources found in this borough.";
                return;
            }

            data.forEach(resource => {
                const p = document.createElement("p");
                p.textContent = resource.name;
                resultsDiv.appendChild(p);
            });
        });
        }
        boroughSelect.addEventListener("change", loadResources);
        loadResources();