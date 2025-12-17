// API Base URL
const API_BASE = '/api';

// DOM Elements
const citizenCardInput = document.getElementById('citizenCardNumber');
const registerBtn = document.getElementById('registerBtn');
const registrationResult = document.getElementById('registrationResult');

const votingCredentialInput = document.getElementById('votingCredential');
const candidatesList = document.getElementById('candidatesList');
const voteBtn = document.getElementById('voteBtn');
const voteResult = document.getElementById('voteResult');

const refreshResultsBtn = document.getElementById('refreshResultsBtn');
const resultsDisplay = document.getElementById('resultsDisplay');

// State
let selectedCandidateId = null;

// Event Listeners
registerBtn.addEventListener('click', handleRegistration);
voteBtn.addEventListener('click', handleVote);
refreshResultsBtn.addEventListener('click', loadResults);

// Initialize
loadCandidates();
loadResults();

// Registration Handler
async function handleRegistration() {
    const citizenCardNumber = citizenCardInput.value.trim();

    if (!citizenCardNumber) {
        showResult(registrationResult, 'Por favor, insira o seu número de cartão de cidadão', 'error');
        return;
    }

    registerBtn.disabled = true;
    registerBtn.textContent = 'A registar...';

    try {
        const response = await fetch(`${API_BASE}/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ citizenCardNumber })
        });

        if (!response.ok) {
            throw new Error('Registo falhou');
        }

        const data = await response.json();

        if (data.eligible && data.votingCredential) {
            votingCredentialInput.value = data.votingCredential;
            voteBtn.disabled = false;
            showResult(registrationResult,
                `Sucesso! A sua credencial de voto: ${data.votingCredential}`,
                'success');
        } else {
            showResult(registrationResult,
                'Registo falhou. Pode não ser elegível para votar.',
                'error');
        }
    } catch (error) {
        showResult(registrationResult,
            `Erro: ${error.message}`,
            'error');
    } finally {
        registerBtn.disabled = false;
        registerBtn.textContent = 'Obter Credencial de Voto';
    }
}

// Load Candidates
async function loadCandidates() {
    candidatesList.innerHTML = '<div class="loading">A carregar candidatos...</div>';

    try {
        const response = await fetch(`${API_BASE}/candidates`);

        if (!response.ok) {
            throw new Error('Falha ao carregar candidatos');
        }

        const candidates = await response.json();

        candidatesList.innerHTML = '';

        candidates.forEach(candidate => {
            const option = document.createElement('div');
            option.className = 'candidate-option';
            option.innerHTML = `
                <input type="radio" name="candidate" value="${candidate.id}" id="candidate${candidate.id}">
                <label for="candidate${candidate.id}">${candidate.name}</label>
            `;

            option.addEventListener('click', () => {
                document.querySelectorAll('.candidate-option').forEach(opt => {
                    opt.classList.remove('selected');
                });
                option.classList.add('selected');
                option.querySelector('input').checked = true;
                selectedCandidateId = candidate.id;
            });

            candidatesList.appendChild(option);
        });
    } catch (error) {
        candidatesList.innerHTML = `<div class="result-box error show">Erro ao carregar candidatos: ${error.message}</div>`;
    }
}

// Vote Handler
async function handleVote() {
    const credential = votingCredentialInput.value.trim();

    if (!credential) {
        showResult(voteResult, 'Por favor, registe-se primeiro para obter a sua credencial de voto', 'error');
        return;
    }

    if (!selectedCandidateId) {
        showResult(voteResult, 'Por favor, seleccione um candidato', 'error');
        return;
    }

    voteBtn.disabled = true;
    voteBtn.textContent = 'A submeter...';

    try {
        const response = await fetch(`${API_BASE}/vote`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                votingCredential: credential,
                candidateId: selectedCandidateId
            })
        });

        if (!response.ok) {
            throw new Error('Submissão de voto falhou');
        }

        const data = await response.json();

        if (data.success) {
            showResult(voteResult, data.message, 'success');
            // Refresh results after successful vote
            setTimeout(loadResults, 500);
        } else {
            showResult(voteResult, data.message, 'error');
        }
    } catch (error) {
        showResult(voteResult, `Erro: ${error.message}`, 'error');
    } finally {
        voteBtn.disabled = false;
        voteBtn.textContent = 'Submeter Voto';
    }
}

// Load Results
async function loadResults() {
    resultsDisplay.innerHTML = '<div class="loading">A carregar resultados...</div>';

    try {
        const response = await fetch(`${API_BASE}/results`);

        if (!response.ok) {
            throw new Error('Falha ao carregar resultados');
        }

        const results = await response.json();

        resultsDisplay.innerHTML = '';

        if (results.length === 0) {
            resultsDisplay.innerHTML = '<div class="result-box info show">Ainda não foram submetidos votos</div>';
            return;
        }

        results.forEach(result => {
            const item = document.createElement('div');
            item.className = 'result-item';
            item.innerHTML = `
                <h3>${result.name}</h3>
                <div class="votes">${result.votes} voto(s)</div>
            `;
            resultsDisplay.appendChild(item);
        });
    } catch (error) {
        resultsDisplay.innerHTML = `<div class="result-box error show">Erro ao carregar resultados: ${error.message}</div>`;
    }
}

// Utility: Show Result Message
function showResult(element, message, type) {
    element.textContent = message;
    element.className = `result-box show ${type}`;

    setTimeout(() => {
        element.classList.remove('show');
    }, 5000);
}
