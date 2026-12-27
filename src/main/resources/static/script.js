const boroughSelect = document.getElementById("borough");
const resultsDiv = document.getElementById("results");

function createResourceCard(resource) {
    const resourceCard = document.createElement("div");
    resourceCard.className = "resource-card";
    const resourceName = document.createElement("h3");
    resourceName.textContent = resource.name;
    const resourceAddress = document.createElement("p");
    resourceAddress.textContent = resource.address;
    resourceCard.appendChild(resourceName);
    resourceCard.appendChild(resourceAddress);
    if (typeof resource.distance === "number") {
        const resourceDistance = document.createElement("p");
        resourceDistance.textContent =resource.distance.toFixed(1) + " miles away";
        resourceCard.appendChild(resourceDistance);
    }

    if (resource.type) {
        const resourceType = document.createElement("p");
        resourceType.textContent = "Type: " + resource.type;
        resourceCard.appendChild(resourceType);
    }

    if (resource.days) {
        const resourceDays = document.createElement("p");
        resourceDays.textContent = "Days: " + resource.days;
        resourceCard.appendChild(resourceDays);
    }

    if (resource.hours) {
        const resourceHours = document.createElement("p");
        resourceHours.textContent = "Hours: " + resource.hours;
        resourceCard.appendChild(resourceHours);
    }

    const resourcePhone = document.createElement("p");
    if (resource.phone) {
        resourcePhone.textContent = "Phone: " + resource.phone;
    } else {
        resourcePhone.textContent = "Phone: Not available";
    }
        resourceCard.appendChild(resourcePhone);

    return resourceCard;

}
function loadResources() {
    const url = boroughSelect.value === "" ? "/resources" : "/resources?borough=" + encodeURIComponent(boroughSelect.value);
    fetch(url)
        .then(response => response.json())
        .then(data => {
            resultsDiv.replaceChildren();
            resourceMarkers.clearLayers();

            if (data.length === 0) {
                resultsDiv.textContent = "No food resources found in this borough.";
                return;
            }

            data.forEach(resource => {
                const resourceCard = createResourceCard(resource);
                resultsDiv.appendChild(resourceCard);
                const popup = document.createElement("div");
                popup.textContent = `${resource.name} - ${resource.address}`;
                L.marker([resource.latitude,resource.longitude])
                    .addTo(resourceMarkers)
                    .bindPopup(popup);
            });
        });
}

boroughSelect.addEventListener("change", loadResources);
const aiQuestion = document.getElementById("ai-question");
const askAiButton = document.getElementById("ask-ai");
const aiResponse = document.getElementById("ai-response");

async function askAI() {
    const question = aiQuestion.value.trim();
    if (!question) {
        aiResponse.textContent = "Please enter a question.";
        return;
    }
    aiResponse.textContent = "Finding food resources...";
    askAiButton.disabled = true;
    try {
        const response = await fetch("/api/ask", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({question})
        });

        if (response.status === 429) {
            aiResponse.textContent =
                "Too many requests. Please try again later.";
            return;
        }

        if (!response.ok) {
            throw new Error("Request failed");
        }

        const answer = await response.text();
        aiResponse.innerHTML = DOMPurify.sanitize(marked.parse(answer));

    } catch (error) {
        aiResponse.textContent = "Something went wrong. Please try again.";
    } finally {
        askAiButton.disabled = false;
    }

}

askAiButton.addEventListener("click", askAI);

const findNearbyButton = document.getElementById("find-nearby");
const radiusSelect = document.getElementById("radius");

function findNearbyResources() {
    if(!navigator.geolocation) {
       resultsDiv.textContent = "Geolocation is not supported by your browser.";
       return;
    }
    navigator.geolocation.getCurrentPosition(
        position => {
            const latitude = position.coords.latitude;
            const longitude = position.coords.longitude;
            userLocationLayer.clearLayers();
            L.circleMarker([latitude, longitude], {
                radius: 8,
                color:"red",
                fillColor:"red",
                fillOpacity:1
            }).addTo(userLocationLayer)
                .bindPopup("Your Location");

            const radius = radiusSelect.value;
            const radiusInMeters = radius * 1609.344;
            const searchCircle = L.circle([latitude, longitude], {
                radius: radiusInMeters,
                color: "green",
                fillColor: "green",
                fillOpacity: 0.15,
                interactive: false
            }).addTo(userLocationLayer);

            map.fitBounds(searchCircle.getBounds());



            const url = `/resources/nearby?latitude=${latitude}&longitude=${longitude}&radius=${radius}`;
            fetch(url)
                .then(response => {
                    if(!response.ok) {
                       throw new Error("Request failed");
                    }
                    return response.json();
                })
                .then(data => {
                    resultsDiv.replaceChildren();
                    resourceMarkers.clearLayers();

                    if (data.length === 0) {
                        resultsDiv.textContent = "No food resources found within the selected radius.";
                        return;

                }
                data.forEach(resource => {
                    const resourceCard = createResourceCard(resource);
                    resultsDiv.appendChild(resourceCard);

                   const popupDiv = document.createElement("div");
                   popupDiv.textContent = `${resource.name} - ${resource.address}`;
                   L.marker([resource.latitude, resource.longitude])
                       .addTo(resourceMarkers)
                       .bindPopup(popupDiv);


                });

            })

                .catch(error => {
                    resultsDiv.textContent = "Unable to load nearby food resources. Please try again.";
                });
        },

                error => {
                    resultsDiv.textContent = "Unable to access your location. Please check your location settings and try again.";
                });


}

findNearbyButton.addEventListener("click", findNearbyResources);

const map = L.map("map");
map.setView([40.7128, -74.0060], 11);
L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'

}).addTo(map);
const resourceMarkers = L.layerGroup().addTo(map);
const userLocationLayer = L.layerGroup().addTo(map);
loadResources();


