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
            body: JSON.stringify({ question })
        });

        if (!response.ok) {
            throw new Error("Request failed");
        }

        const answer = await response.text();
        aiResponse.textContent = answer;

    } catch (error) {
        aiResponse.textContent = "Something went wrong. Please try again.";
    } finally {
        askAiButton.disabled = false;
    }

}

askAiButton.addEventListener("click", askAI);