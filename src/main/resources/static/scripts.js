document.addEventListener('DOMContentLoaded', () => {
    loadFileList();
});

function uploadFile() {
    const fileInput = document.getElementById('fileInput');
    const file = fileInput.files[0];
    if (!file) {
        alert('Please select the file!');
        return;
    }

    const formData = new FormData();
    formData.append('file', file);

    fetch('http://localhost:8080/api/blob/upload', {
        method: 'POST',
        body: formData
    })
    .then(response => response.text())
    .then(data => {
        alert(data);
        loadFileList();
    })
    .catch(error => alert('Error uploading file: ' + error));
}

function loadFileList() {
    const fileListDiv = document.getElementById('fileList');
    fileListDiv.innerHTML = ''; // Clear current list

    fetch('http://localhost:8080/api/blob/list', {
        method: 'GET'
    })
    .then(response => response.json())
    .then(files => {
        if (!Array.isArray(files)) {
            console.error('Expected an array of files, got:', files);
            fileListDiv.innerHTML = '<p>Error loading files.</p>';
            return;
        }
        files.forEach(file => {
            const div = document.createElement('div');
            div.style.margin = '10px 0'; // Add some spacing for readability

            const fileNameSpan = document.createElement('span');
            fileNameSpan.textContent = file + ' ';

            const downloadButton = document.createElement('button');
            downloadButton.textContent = 'Download';
            downloadButton.onclick = () => downloadFile(file);

            const deleteButton = document.createElement('button');
            deleteButton.textContent = 'Delete';
            deleteButton.onclick = () => deleteFile(file);

            div.appendChild(fileNameSpan);
            div.appendChild(downloadButton);
            div.appendChild(deleteButton);
            fileListDiv.appendChild(div);
        });
    })
    .catch(error => {
        console.error('Error loading file list:', error);
        fileListDiv.innerHTML = '<p>Error loading files. Check console for details.</p>';
    });
}

function downloadFile(blobName) {
    fetch(`http://localhost:8080/api/blob/download/${blobName}`, {
        method: 'GET'
    })
    .then(response => response.blob())
    .then(blob => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = blobName;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
    })
    .catch(error => alert('Error downloading file: ' + error));
}

function deleteFile(blobName) {
    if (confirm(`Are you sure you want to delete ${blobName}?`)) {
        fetch(`http://localhost:8080/api/blob/delete/${blobName}`, {
            method: 'DELETE'
        })
        .then(response => response.text())
        .then(data => {
            alert(data);
            loadFileList();
        })
        .catch(error => alert('Error deleting file: ' + error));
    }
}