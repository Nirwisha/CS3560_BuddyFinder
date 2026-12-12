const classmateForm = document.querySelector('#classmate-search-form');
const classmateStatus = document.querySelector('#classmate-status');
const studentResults = document.querySelector('#student-results');
const resourceForm = document.querySelector('#resource-form');
const resourceStatus = document.querySelector('#resource-status');
const resourceResult = document.querySelector('#resource-result');

classmateForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const type = document.querySelector('#match-type').value;
    const query = document.querySelector('#match-query').value.trim();

    studentResults.replaceChildren();
    setStatus(classmateStatus, 'Searching for classmates...');
    try {
        const response = await fetch(`/api/classmates?type=${encodeURIComponent(type)}&query=${encodeURIComponent(query)}`);
        const students = await readResponse(response);
        if (students.length === 0) {
            setStatus(classmateStatus, 'No classmates found. Try another search.');
            return;
        }
        setStatus(classmateStatus, `${students.length} classmate${students.length === 1 ? '' : 's'} found.`, 'success');
        students.forEach((student) => studentResults.appendChild(createStudentCard(student)));
    } catch (error) {
        setStatus(classmateStatus, error.message, 'error');
    }
});

resourceForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const subject = document.querySelector('#resource-subject').value.trim();
    resourceResult.replaceChildren();
    setStatus(resourceStatus, 'Finding a study resource...');
    try {
        const response = await fetch(`/api/resources?subject=${encodeURIComponent(subject)}`);
        const resource = await readResponse(response);
        setStatus(resourceStatus, 'Study resource found.', 'success');
        const title = document.createElement('strong');
        title.textContent = resource.title;
        resourceResult.append('Recommended book: ', title);
    } catch (error) {
        if (error.code === 'SUBJECT_NOT_FOUND') {
            setStatus(resourceStatus, 'Subject not found. Try another subject.');
        } else if (error.code === 'RESOURCE_NOT_FOUND') {
            setStatus(resourceStatus, 'No study resources found. Try another subject.');
        } else if (error.code === 'UPSTREAM_UNAVAILABLE') {
            setStatus(resourceStatus, 'Study resources are temporarily unavailable. Please try again later.', 'error');
        } else {
            setStatus(resourceStatus, 'The study resource request could not be completed.', 'error');
        }
    }
});

function createStudentCard(student) {
    const card = document.createElement('article');
    card.className = 'student-card';
    const name = document.createElement('h3');
    name.textContent = student.name;
    const id = document.createElement('p');
    id.textContent = `ID: ${student.id}`;
    const subject = document.createElement('p');
    subject.textContent = `Subject: ${student.subject}`;
    const connectButton = document.createElement('button');
    connectButton.type = 'button';
    connectButton.textContent = 'Connect';
    connectButton.addEventListener('click', () => connectWithStudent(student, connectButton));
    card.append(name, id, subject, connectButton);
    return card;
}

async function connectWithStudent(student, button) {
    button.disabled = true;
    button.classList.add('loading');
    button.textContent = 'Connecting...';
    setStatus(classmateStatus, `Sending a connection request to ${student.name}...`);
    try {
        const response = await fetch(`/api/connections/${encodeURIComponent(student.id)}`, { method: 'POST' });
        await readResponse(response);
        if (response.status !== 202) throw new Error('The connection request was not accepted.');
        button.classList.remove('loading');
        button.classList.add('completed');
        button.textContent = '✓ Request sent';
        setStatus(classmateStatus, `Connection request for ${student.name} accepted.`, 'success');
    } catch (error) {
        button.classList.remove('loading');
        button.disabled = false;
        button.textContent = 'Connect';
        setStatus(classmateStatus, error.message, 'error');
    }
}

async function readResponse(response) {
    const body = await response.json().catch(() => ({}));
    if (!response.ok) {
        const error = new Error(body.message || 'The request could not be completed.');
        error.code = body.error;
        throw error;
    }
    return body;
}

function setStatus(element, message, type = '') {
    element.textContent = message;
    element.className = `status ${type}`.trim();
}
